package com.example.iceberg;

import com.example.iceberg.model.Namespace;
import com.example.iceberg.model.TableMetadata;
import com.example.iceberg.service.CatalogService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * This is a demonstration test showing how to run integration tests
 * with the in-memory H2 database and real service beans.
 */
class IntegrationTestDemo extends TestBase {

    @Autowired
    private CatalogService catalogService;

    @Test
    void testFullWorkflowIntegration() {
        // 1. Create a namespace
        Namespace namespace = new Namespace();
        namespace.setName("integration_test_db");
        catalogService.createNamespace(namespace);

        // Verify namespace was created
        Namespace createdNamespace = catalogService.getNamespace("integration_test_db");
        assertNotNull(createdNamespace);
        assertEquals("integration_test_db", createdNamespace.getName());

        // 2. Create a table
        TableMetadata metadata = new TableMetadata();
        metadata.setName("test_table");
        metadata.setLocation("/tmp/integration_test_db/test_table");
        metadata.setFormatVersion(2);
        metadata.setLastUpdatedMs(System.currentTimeMillis());

        catalogService.createTable("integration_test_db", "test_table", metadata);

        // 3. List tables
        List<String> tables = catalogService.listTables("integration_test_db");
        assertEquals(1, tables.size());
        assertTrue(tables.contains("test_table"));

        // 4. Load table metadata
        TableMetadata loadedMetadata = catalogService.loadTable("integration_test_db", "test_table");
        assertNotNull(loadedMetadata);
        assertEquals("test_table", loadedMetadata.getName());
        assertEquals("/tmp/integration_test_db/test_table", loadedMetadata.getLocation());

        // 5. List all namespaces
        List<Namespace> allNamespaces = catalogService.listNamespaces();
        assertTrue(allNamespaces.stream().anyMatch(n -> "integration_test_db".equals(n.getName())));

        // 6. Clean up - drop table and namespace
        catalogService.dropTable("integration_test_db", "test_table");
        catalogService.dropNamespace("integration_test_db");

        // Verify cleanup
        assertNull(catalogService.getNamespace("integration_test_db"));
        List<String> remainingTables = catalogService.listTables("integration_test_db");
        assertTrue(remainingTables.isEmpty());
    }

    @Test
    void testMultipleOperations() {
        // Create multiple namespaces
        for (int i = 1; i <= 3; i++) {
            Namespace namespace = new Namespace();
            namespace.setName("test_db_" + i);
            catalogService.createNamespace(namespace);

            // Create multiple tables in each namespace
            for (int j = 1; j <= 2; j++) {
                TableMetadata metadata = new TableMetadata();
                metadata.setName("table_" + j);
                metadata.setLocation("/tmp/test_db_" + i + "/table_" + j);
                metadata.setFormatVersion(2);
                catalogService.createTable("test_db_" + i, "table_" + j, metadata);
            }
        }

        // Verify all namespaces exist
        List<Namespace> namespaces = catalogService.listNamespaces();
        assertEquals(3, namespaces.size());

        // Verify all tables exist in each namespace
        for (int i = 1; i <= 3; i++) {
            List<String> tables = catalogService.listTables("test_db_" + i);
            assertEquals(2, tables.size());
            assertTrue(tables.contains("table_1"));
            assertTrue(tables.contains("table_2"));
        }

        // Clean up
        for (int i = 1; i <= 3; i++) {
            catalogService.dropTable("test_db_" + i, "table_1");
            catalogService.dropTable("test_db_" + i, "table_2");
            catalogService.dropNamespace("test_db_" + i);
        }

        // Verify cleanup
        assertTrue(catalogService.listNamespaces().isEmpty());
    }

    @Test
    void testCatalogConfiguration() {
        // Test configuration endpoints
        com.example.iceberg.model.CatalogConfig config = catalogService.getConfig("/test/warehouse");
        assertNotNull(config);
        assertNotNull(config.getDefaults());
        assertNotNull(config.getOverrides());

        assertEquals("/test/warehouse", config.getDefaults().get("warehouse.location"));
        assertEquals("jdbc:postgresql://localhost:5432/hive", config.getOverrides().get("uri"));
        assertEquals("com.example.iceberg.rest.JdbcCatalog", config.getDefaults().get("implementation"));
    }
}