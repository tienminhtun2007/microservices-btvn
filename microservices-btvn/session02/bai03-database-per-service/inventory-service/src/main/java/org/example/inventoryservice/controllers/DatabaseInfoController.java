package org.example.inventoryservice.controllers;

import com.zaxxer.hikari.HikariDataSource;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/db-info")
@RequiredArgsConstructor
public class DatabaseInfoController {
    private final DataSource dataSource;

    @GetMapping
    public ResponseEntity<Map<String, Object>> getDatabaseInfo() throws SQLException {
        Map<String, Object> info = new LinkedHashMap<>();
        if (dataSource instanceof HikariDataSource hikari) {
            info.put("poolName", hikari.getPoolName());
            info.put("jdbcUrl", hikari.getJdbcUrl());
        }
        try (Connection connection = dataSource.getConnection();
             Statement statement = connection.createStatement();
             ResultSet rs = statement.executeQuery("SELECT current_database(), pg_backend_pid()")) {
            if (rs.next()) {
                info.put("currentDatabase", rs.getString(1));
                info.put("backendPid", rs.getInt(2));
            }
        }
        return ResponseEntity.ok(info);
    }
}
