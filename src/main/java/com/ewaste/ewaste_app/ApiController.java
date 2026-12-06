package com.ewaste.ewaste_app;

import com.ewaste.ewaste_app.TableMeta.Col;
import com.ewaste.ewaste_app.TableMeta.Tbl;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.*;
import java.util.stream.Collectors;

/**
 * REST API used by the website. Every database call goes through JdbcTemplate (JDBC) with
 * bind variables; table and column names come only from the TableMeta whitelist.
 */
@RestController
@RequestMapping("/api")
public class ApiController {

    private final JdbcTemplate jdbc;

    public ApiController(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    // ---------- helpers ----------
    private Tbl tbl(String key) {
        Tbl t = TableMeta.TABLES.get(key.toUpperCase());
        if (t == null) throw new IllegalArgumentException("Unknown table: " + key);
        return t;
    }

    private static boolean isBlank(Object v) { return v == null || v.toString().isBlank(); }

    private static BigDecimal toNum(Object v) {
        try { return new BigDecimal(v.toString().trim()); }
        catch (NumberFormatException e) { throw new IllegalArgumentException("Invalid number: " + v); }
    }

    private static String selectExpr(Col c) {
        return c.type().equals("date") ? "TO_CHAR(" + c.name() + ",'YYYY-MM-DD') AS " + c.name() : c.name();
    }

    private static String searchExpr(Col c) {
        return c.type().equals("date") ? "TO_CHAR(" + c.name() + ",'YYYY-MM-DD')" : "TO_CHAR(" + c.name() + ")";
    }

    private static String pkList(Tbl t) {
        return t.cols().stream().filter(Col::pk).map(Col::name).collect(Collectors.joining(", "));
    }

    private Map<String, Object> row(Tbl t, ResultSet rs) throws SQLException {
        Map<String, Object> m = new LinkedHashMap<>();
        for (Col c : t.cols()) m.put(c.name(), rs.getObject(c.name()));
        return m;
    }

    // ---------- metadata ----------
    @GetMapping("/meta")
    public Collection<Tbl> meta() {
        return TableMeta.TABLES.values();
    }

    // ---------- DISPLAY + SEARCH ----------
    @GetMapping("/{table}")
    public List<Map<String, Object>> list(@PathVariable String table, @RequestParam(required = false) String q) {
        Tbl t = tbl(table);
        StringBuilder sql = new StringBuilder("SELECT "
                + t.cols().stream().map(ApiController::selectExpr).collect(Collectors.joining(", "))
                + " FROM " + t.key());
        List<Object> args = new ArrayList<>();
        if (q != null && !q.isBlank()) {
            sql.append(" WHERE ").append(t.cols().stream()
                    .map(c -> "UPPER(" + searchExpr(c) + ") LIKE ?").collect(Collectors.joining(" OR ")));
            String like = "%" + q.trim().toUpperCase() + "%";
            t.cols().forEach(c -> args.add(like));
        }
        sql.append(" ORDER BY ").append(pkList(t));
        return jdbc.query(sql.toString(), (rs, i) -> row(t, rs), args.toArray());
    }

    // ---------- INSERT ----------
    @PostMapping("/{table}")
    public Map<String, String> insert(@PathVariable String table, @RequestBody Map<String, Object> body) {
        Tbl t = tbl(table);
        // Item_No is a partial key: number it automatically within its pickup request
        if (t.key().equals("ITEM") && isBlank(body.get("Item_No")) && !isBlank(body.get("Request_ID"))) {
            Integer next = jdbc.queryForObject(
                    "SELECT NVL(MAX(Item_No),0)+1 FROM ITEM WHERE Request_ID = ?",
                    Integer.class, toNum(body.get("Request_ID")));
            body.put("Item_No", next);
        }
        List<String> names = new ArrayList<>(), marks = new ArrayList<>();
        List<Object> args = new ArrayList<>();
        for (Col c : t.cols()) {
            if (c.readonly()) continue;
            Object v = body.get(c.name());
            if (isBlank(v)) continue;           // let identity / DEFAULT values apply
            names.add(c.name());
            if (c.type().equals("date")) {
                marks.add("TO_DATE(?, 'YYYY-MM-DD')");
                args.add(v.toString());
            } else {
                marks.add("?");
                args.add(c.type().equals("num") ? toNum(v) : v.toString());
            }
        }
        jdbc.update("INSERT INTO " + t.key() + " (" + String.join(", ", names) + ") VALUES ("
                + String.join(", ", marks) + ")", args.toArray());
        return Map.of("message", "Record added");
    }

    // ---------- UPDATE ----------
    @PutMapping("/{table}")
    public Map<String, String> update(@PathVariable String table, @RequestBody Map<String, Object> body) {
        Tbl t = tbl(table);
        if (!t.updatable())
            throw new IllegalArgumentException("This table only has key columns - delete the row and add a new one.");
        List<String> sets = new ArrayList<>(), where = new ArrayList<>();
        List<Object> args = new ArrayList<>();
        for (Col c : t.cols()) {
            if (c.pk() || c.readonly()) continue;
            Object v = body.get(c.name());
            if (isBlank(v)) {
                sets.add(c.name() + " = NULL");
            } else if (c.type().equals("date")) {
                sets.add(c.name() + " = TO_DATE(?, 'YYYY-MM-DD')");
                args.add(v.toString());
            } else {
                sets.add(c.name() + " = ?");
                args.add(c.type().equals("num") ? toNum(v) : v.toString());
            }
        }
        for (Col c : t.cols()) {
            if (!c.pk()) continue;
            Object v = body.get(c.name());
            if (isBlank(v)) throw new IllegalArgumentException("Missing key value: " + c.name());
            where.add(c.name() + " = ?");
            args.add(c.type().equals("num") ? toNum(v) : v.toString());
        }
        int n = jdbc.update("UPDATE " + t.key() + " SET " + String.join(", ", sets)
                + " WHERE " + String.join(" AND ", where), args.toArray());
        if (n == 0) throw new IllegalArgumentException("No matching record found");
        return Map.of("message", "Record updated");
    }

    // ---------- DELETE ----------
    @DeleteMapping("/{table}")
    public Map<String, String> delete(@PathVariable String table, @RequestParam Map<String, String> keys) {
        Tbl t = tbl(table);
        List<String> where = new ArrayList<>();
        List<Object> args = new ArrayList<>();
        for (Col c : t.cols()) {
            if (!c.pk()) continue;
            String v = keys.get(c.name());
            if (v == null || v.isBlank()) throw new IllegalArgumentException("Missing key value: " + c.name());
            where.add(c.name() + " = ?");
            args.add(c.type().equals("num") ? toNum(v) : v);
        }
        int n = jdbc.update("DELETE FROM " + t.key() + " WHERE " + String.join(" AND ", where), args.toArray());
        if (n == 0) throw new IllegalArgumentException("No matching record found");
        return Map.of("message", "Record deleted");
    }

    // ---------- dropdown options for foreign keys ----------
    @GetMapping("/options/{table}")
    public List<Map<String, Object>> options(@PathVariable String table) {
        Tbl t = tbl(table);
        Col pk = t.cols().stream().filter(Col::pk).findFirst().orElseThrow();
        String sql = "SELECT " + pk.name() + " AS ID, " + t.labelCol() + " AS LBL FROM " + t.key()
                + " ORDER BY " + pk.name();
        return jdbc.query(sql, (rs, i) -> {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("value", rs.getObject("ID"));
            m.put("label", rs.getString("ID") + " - " + Objects.toString(rs.getString("LBL"), ""));
            return m;
        });
    }

    // ---------- dashboard ----------
    @GetMapping("/stats")
    public Map<String, Object> stats() {
        return jdbc.queryForMap("SELECT "
                + "(SELECT COUNT(*) FROM REQUESTER) AS REQUESTERS, "
                + "(SELECT COUNT(*) FROM PICKUP_REQUEST) AS REQUESTS, "
                + "(SELECT COUNT(*) FROM ITEM) AS ITEMS, "
                + "(SELECT COUNT(*) FROM COLLECTION_CENTRE) AS CENTRES, "
                + "(SELECT COUNT(*) FROM RECYCLER) AS RECYCLERS, "
                + "(SELECT COUNT(*) FROM CERTIFICATE) AS CERTIFICATES, "
                + "(SELECT NVL(SUM(Weight),0) FROM ITEM) AS TOTAL_WEIGHT, "
                + "(SELECT NVL(SUM(Estimated_Value),0) FROM ITEM) AS TOTAL_VALUE "
                + "FROM dual");
    }

    @GetMapping("/stats/status")
    public List<Map<String, Object>> statusCounts() {
        return jdbc.queryForList("SELECT Status, COUNT(*) AS CNT FROM PICKUP_REQUEST GROUP BY Status ORDER BY CNT DESC");
    }

    // ---------- traceability: requester -> request -> item -> centre -> material -> recycler -> certificate ----------
    @GetMapping("/trace/{requestId}")
    public List<Map<String, Object>> trace(@PathVariable long requestId) {
        String sql = "SELECT p.Request_ID, TO_CHAR(p.Request_Date,'YYYY-MM-DD') AS Request_Date, p.Status, "
                + "r.Name AS Requester_Name, r.Requester_Type, "
                + "i.Item_No, i.Name AS Item_Name, i.Category, i.Hazard_Level, i.Estimated_Value, "
                + "cc.Centre_ID, cc.City AS Centre_City, "
                + "m.Name AS Material_Name, m.Weight AS Material_Weight, rec.Name AS Recycler_Name, "
                + "cert.Certificate_No, TO_CHAR(cert.Valid_Upto,'YYYY-MM-DD') AS Valid_Upto "
                + "FROM PICKUP_REQUEST p "
                + "JOIN REQUESTER r ON r.Requester_ID = p.Requester_ID "
                + "JOIN ITEM i ON i.Request_ID = p.Request_ID "
                + "JOIN COLLECTION_CENTRE cc ON cc.Centre_ID = i.Centre_ID "
                + "LEFT JOIN YIELDS y ON y.Request_ID = i.Request_ID AND y.Item_No = i.Item_No "
                + "LEFT JOIN RECYCLED_MATERIAL m ON m.Material_ID = y.Material_ID "
                + "LEFT JOIN RECYCLER rec ON rec.Recycler_ID = m.Recycler_ID "
                + "LEFT JOIN CERTIFICATE cert ON cert.Material_ID = m.Material_ID "
                + "WHERE p.Request_ID = ? ORDER BY i.Item_No, m.Material_ID";
        return jdbc.queryForList(sql, requestId);
    }

    // ---------- friendly error messages (shows the real Oracle message, e.g. ORA-02291) ----------
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, String>> handle(Exception e) {
        Throwable root = e;
        while (root.getCause() != null) root = root.getCause();
        String msg = Objects.toString(root.getMessage(), Objects.toString(e.getMessage(), "Unexpected error"));
        return ResponseEntity.badRequest().body(Map.of("error", msg.split("\n")[0]));
    }
}
