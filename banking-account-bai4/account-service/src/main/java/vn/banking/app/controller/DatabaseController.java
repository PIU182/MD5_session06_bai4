package vn.banking.app.controller;

import java.util.Map;
import org.springframework.dao.DataAccessException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import vn.banking.app.service.DatabaseService;

@RestController
@RequestMapping("/api/health")
public class DatabaseController {
    private final DatabaseService databaseService;

    public DatabaseController(DatabaseService databaseService) {
        this.databaseService = databaseService;
    }

    @GetMapping("/db")
    public ResponseEntity<Map<String, String>> checkDatabase() {
        try {
            String database = databaseService.getDatabaseName();
            return ResponseEntity.ok(Map.of("status", "UP", "database", database));
        } catch (DataAccessException exception) {
            return ResponseEntity.status(503).body(Map.of("status", "DOWN"));
        }
    }
}
