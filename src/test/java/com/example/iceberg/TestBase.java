package com.example.iceberg;

import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;

@SpringBootTest
@ActiveProfiles("test")
public abstract class TestBase {

    @Autowired
    protected JdbcTemplate jdbcTemplate;

    @BeforeEach
    void setUp() throws IOException {
        // Load and execute schema
        String schemaPath = "src/test/resources/schema-h2.sql";
        String schema = new String(Files.readAllBytes(Paths.get(schemaPath)));

        // Split by semicolon and execute each statement
        String[] statements = schema.split(";");
        for (String statement : statements) {
            if (!statement.trim().isEmpty() && !statement.trim().startsWith("--")) {
                try {
                    jdbcTemplate.execute(statement.trim());
                } catch (Exception e) {
                    // Ignore duplicate table errors and continue
                    if (!e.getMessage().contains("already exists")) {
                        System.err.println("Error executing statement: " + statement);
                        System.err.println("Error: " + e.getMessage());
                    }
                }
            }
        }
    }
}