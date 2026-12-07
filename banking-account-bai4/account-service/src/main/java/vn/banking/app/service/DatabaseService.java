package vn.banking.app.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

@Service
public class DatabaseService implements ApplicationRunner {
    private static final Logger log = LoggerFactory.getLogger(DatabaseService.class);
    private final JdbcTemplate jdbcTemplate;

    public DatabaseService(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public String getDatabaseName() {
        return jdbcTemplate.queryForObject("SELECT current_database()", String.class);
    }

    @Override
    public void run(ApplicationArguments args) {
        // Execute a real query at startup; fail startup if the connection is invalid.
        log.info("Database connection successful: {}", getDatabaseName());
    }
}
