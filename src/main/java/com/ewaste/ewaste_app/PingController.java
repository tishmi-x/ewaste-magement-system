package com.ewaste.ewaste_app;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class PingController {

    private final JdbcTemplate jdbc;

    public PingController(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @GetMapping("/api/ping")
    public String ping() {
        Integer n = jdbc.queryForObject("SELECT COUNT(*) FROM REQUESTER", Integer.class);
        return "Connected to Oracle via JDBC. Requesters in database: " + n;
    }
}