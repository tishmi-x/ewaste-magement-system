package com.ewaste.ewaste_app;

import java.util.*;

/** Describes the 12 tables (columns, keys, dropdown values) so the API and website can work generically. */
public class TableMeta {

    public record Col(String name, String label, String type, boolean pk, boolean readonly,
                      boolean required, List<String> options, String fk) {}

    public record Tbl(String key, String title, String labelCol, boolean updatable, List<Col> cols) {}

    // ---- column helpers ----
    static Col text(String n, String l, boolean req) { return new Col(n, l, "text", false, false, req, null, null); }
    static Col num(String n, String l, boolean req)  { return new Col(n, l, "num", false, false, req, null, null); }
    static Col date(String n, String l, boolean req) { return new Col(n, l, "date", false, false, req, null, null); }
    static Col sel(String n, String l, boolean req, String... opts) { return new Col(n, l, "text", false, false, req, List.of(opts), null); }
    static Col fk(String n, String l, String table, boolean req) { return new Col(n, l, "num", false, false, req, null, table); }
    static Col virt(String n, String l) { return new Col(n, l, "num", false, true, false, null, null); }
    static Col pkAuto(String n, String l) { return new Col(n, l, "num", true, false, false, null, null); }          // identity / auto number
    static Col pkFk(String n, String l, String table) { return new Col(n, l, "num", true, false, true, null, table); }
    static Col pkNum(String n, String l) { return new Col(n, l, "num", true, false, true, null, null); }
    static Col pkText(String n, String l) { return new Col(n, l, "text", true, false, true, null, null); }

    public static final Map<String, Tbl> TABLES = new LinkedHashMap<>();

    static void add(String key, String title, String labelCol, boolean updatable, Col... cols) {
        TABLES.put(key, new Tbl(key, title, labelCol, updatable, List.of(cols)));
    }

    static {
        add("REQUESTER", "Requesters", "Name", true,
            pkAuto("Requester_ID", "Requester ID"), text("Name", "Name", true), text("Email", "Email", false),
            sel("Requester_Type", "Type", true, "Individual", "Bulk Generator"),
            text("Street", "Street", false), text("City", "City", false), text("State", "State", false));

        add("REQUESTER_PHONE", "Requester Phones", "Phone_No", false,
            pkFk("Requester_ID", "Requester", "REQUESTER"), pkText("Phone_No", "Phone No"));

        add("PICKUP_REQUEST", "Pickup Requests", "Status", true,
            pkAuto("Request_ID", "Request ID"), date("Request_Date", "Request Date", false), date("Pickup_Date", "Pickup Date", false),
            sel("Status", "Status", false, "Requested", "Scheduled", "Picked Up", "Completed", "Cancelled"),
            text("Remarks", "Remarks", false), fk("Requester_ID", "Requester", "REQUESTER", true));

        add("ITEM", "Items", "Name", true,
            pkFk("Request_ID", "Pickup Request", "PICKUP_REQUEST"), pkAuto("Item_No", "Item No"),
            text("Name", "Item Name", true),
            sel("Category", "Category", true, "Computer", "Mobile", "Battery", "Appliance", "Other"),
            sel("Hazard_Level", "Hazard Level", true, "Low", "Medium", "High"),
            num("Quantity", "Quantity", false), num("Weight", "Weight (kg)", true),
            sel("Item_Condition", "Condition", true, "Working", "Repairable", "Scrap"),
            virt("Estimated_Value", "Estimated Value"),
            fk("Centre_ID", "Collection Centre", "COLLECTION_CENTRE", true));

        add("COLLECTION_CENTRE", "Collection Centres", "City", true,
            pkAuto("Centre_ID", "Centre ID"), text("Street", "Street", false), text("City", "City", false),
            text("State", "State", false), num("Capacity", "Capacity", false));

        add("CENTRE_PHONE", "Centre Phones", "Phone_No", false,
            pkFk("Centre_ID", "Collection Centre", "COLLECTION_CENTRE"), pkText("Phone_No", "Phone No"));

        add("RECYCLER", "Recyclers", "Name", true,
            pkAuto("Recycler_ID", "Recycler ID"), text("Name", "Name", true), text("Licence_No", "Licence No", true),
            text("Street", "Street", false), text("City", "City", false), text("State", "State", false));

        add("RECYCLER_PHONE", "Recycler Phones", "Phone_No", false,
            pkFk("Recycler_ID", "Recycler", "RECYCLER"), pkText("Phone_No", "Phone No"));

        add("RECYCLED_MATERIAL", "Recycled Materials", "Name", true,
            pkAuto("Material_ID", "Material ID"), text("Name", "Material", true), num("Quantity", "Quantity", false),
            num("Weight", "Weight (kg)", false), fk("Recycler_ID", "Recycler", "RECYCLER", true));

        add("YIELDS", "Yields (Item \u2192 Material)", null, false,
            pkFk("Request_ID", "Pickup Request", "PICKUP_REQUEST"), pkNum("Item_No", "Item No"),
            pkFk("Material_ID", "Recycled Material", "RECYCLED_MATERIAL"));

        add("ASSIGNS", "Assigns (Centre \u2194 Recycler)", null, false,
            pkFk("Centre_ID", "Collection Centre", "COLLECTION_CENTRE"), pkFk("Recycler_ID", "Recycler", "RECYCLER"));

        add("CERTIFICATE", "Certificates", "Certificate_No", true,
            pkAuto("Certificate_No", "Certificate No"), date("Issue_Date", "Issue Date", true),
            date("Valid_Upto", "Valid Upto", true), fk("Material_ID", "Recycled Material", "RECYCLED_MATERIAL", true));
    }
}
