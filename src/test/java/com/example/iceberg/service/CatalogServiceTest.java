package com.example.iceberg.service;

import com.example.iceberg.TestBase;
import com.example.iceberg.TestDataFactory;
import com.example.iceberg.model.CatalogConfig;
import com.example.iceberg.model.Namespace;
import com.example.iceberg.model.TableMetadata;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.EmptyResultDataAccessException;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class CatalogServiceTest extends TestBase {

    @Autowired
    private CatalogService catalogService;

    @Test
    void testGetConfig_withWarehouse() {
        CatalogConfig config = catalogService.getConfig("/custom/warehouse");

        assertNotNull(config);
        assertNotNull(config.getDefaults());
        assertNotNull(config.getOverrides());

        assertEquals("/custom/warehouse", config.getDefaults().get("warehouse.location"));
        assertEquals("jdbc:postgresql://localhost:5432/hive", config.getOverrides().get("uri"));
    }

    @Test
    void testGetConfig_withoutWarehouse() {
        CatalogConfig config = catalogService.getConfig(null);

        assertNotNull(config);
        assertEquals("/tmp/warehouse", config.getDefaults().get("warehouse.location"));
    }

    @Test
    void testListNamespaces_empty() {
        List<Namespace> namespaces = catalogService.listNamespaces();

        assertNotNull(namespaces);
        assertTrue(namespaces.isEmpty());
    }

    @Test
    void testCreateAndListNamespaces() {
        // Create test namespace
        TestDataFactory.insertTestNamespace(catalogService, "test_db");

        // List namespaces
        List<Namespace> namespaces = catalogService.listNamespaces();

        assertNotNull(namespaces);
        assertEquals(1, namespaces.size());
        assertEquals("test_db", namespaces.get(0).getName());
        assertNotNull(namespaces.get(0).getProperties());
        assertEquals("hive", namespaces.get(0).getProperties().get("catalog"));
    }

    @Test
    void testGetNamespace() {
        // Create test namespace
        TestDataFactory.insertTestNamespace(catalogService, "test_db");

        // Get namespace
        Namespace namespace = catalogService.getNamespace("test_db");

        assertNotNull(namespace);
        assertEquals("test_db", namespace.getName());
        assertNotNull(namespace.getProperties());
    }

    @Test
    void testGetNamespace_notFound() {
        Namespace namespace = catalogService.getNamespace("nonexistent_db");

        assertNull(namespace);
    }

    @Test
    void testCreateNamespace() {
        Namespace namespace = TestDataFactory.createTestNamespace("new_db");

        assertDoesNotThrow(() -> catalogService.createNamespace(namespace));

        // Verify namespace was created
        Namespace created = catalogService.getNamespace("new_db");
        assertNotNull(created);
        assertEquals("new_db", created.getName());
    }

    @Test
    void testDropNamespace() {
        // Create test namespace
        TestDataFactory.insertTestNamespace(catalogService, "db_to_drop");

        // Verify it exists
        assertNotNull(catalogService.getNamespace("db_to_drop"));

        // Drop it
        assertDoesNotThrow(() -> catalogService.dropNamespace("db_to_drop"));

        // Verify it's gone
        assertNull(catalogService.getNamespace("db_to_drop"));
    }

    @Test
    void testListTables_empty() {
        // Create namespace first
        TestDataFactory.insertTestNamespace(catalogService, "test_db");

        List<String> tables = catalogService.listTables("test_db");

        assertNotNull(tables);
        assertTrue(tables.isEmpty());
    }

    @Test
    void testCreateAndListTables() {
        // Create namespace and table
        TestDataFactory.insertTestNamespace(catalogService, "test_db");
        TestDataFactory.insertTestTable(catalogService, "test_db", "test_table");

        // List tables
        List<String> tables = catalogService.listTables("test_db");

        assertNotNull(tables);
        assertEquals(1, tables.size());
        assertEquals("test_table", tables.get(0));
    }

    @Test
    void testListTables_nonexistentNamespace() {
        List<String> tables = catalogService.listTables("nonexistent_db");

        assertNotNull(tables);
        assertTrue(tables.isEmpty());
    }

    @Test
    void testLoadTable() {
        // Create namespace and table
        TestDataFactory.insertTestNamespace(catalogService, "test_db");
        TestDataFactory.insertTestTable(catalogService, "test_db", "test_table");

        // Load table
        TableMetadata metadata = catalogService.loadTable("test_db", "test_table");

        assertNotNull(metadata);
        assertEquals("test_table", metadata.getName());
        assertEquals("/tmp/test_db/test_table", metadata.getLocation());
        assertNotNull(metadata.getProperties());
        assertEquals("iceberg", metadata.getProperties().get("format"));
        assertEquals("hive", metadata.getProperties().get("catalog"));
    }

    @Test
    void testCreateTable() {
        // Create namespace first
        TestDataFactory.insertTestNamespace(catalogService, "test_db");

        // Create table
        TableMetadata metadata = TestDataFactory.createTestTableMetadata("new_table", "/tmp/test_db/new_table");
        catalogService.createTable("test_db", "new_table", metadata);

        // Verify table was created
        TableMetadata loaded = catalogService.loadTable("test_db", "new_table");
        assertNotNull(loaded);
        assertEquals("new_table", loaded.getName());
    }

    @Test
    void testCreateTable_namespaceDoesNotExist() {
        // Create table in nonexistent namespace
        TableMetadata metadata = TestDataFactory.createTestTableMetadata("new_table", "/tmp/new_db/new_table");

        // Should create namespace automatically
        assertDoesNotThrow(() -> catalogService.createTable("new_db", "new_table", metadata));

        // Verify both namespace and table were created
        Namespace namespace = catalogService.getNamespace("new_db");
        assertNotNull(namespace);
        assertEquals("new_db", namespace.getName());

        TableMetadata loaded = catalogService.loadTable("new_db", "new_table");
        assertNotNull(loaded);
        assertEquals("new_table", loaded.getName());
    }

    @Test
    void testDropTable() {
        // Create namespace and table
        TestDataFactory.insertTestNamespace(catalogService, "test_db");
        TestDataFactory.insertTestTable(catalogService, "test_db", "table_to_drop");

        // Verify it exists
        assertNotNull(catalogService.loadTable("test_db", "table_to_drop"));

        // Drop it
        assertDoesNotThrow(() -> catalogService.dropTable("test_db", "table_to_drop"));

        // Verify it's gone
        assertThrows(EmptyResultDataAccessException.class, () -> {
            catalogService.loadTable("test_db", "table_to_drop");
        });
    }

    @Test
    void testMultipleNamespacesAndTables() {
        // Create multiple namespaces and tables
        TestDataFactory.insertTestNamespace(catalogService, "db1");
        TestDataFactory.insertTestNamespace(catalogService, "db2");

        TestDataFactory.insertTestTable(catalogService, "db1", "table1");
        TestDataFactory.insertTestTable(catalogService, "db1", "table2");
        TestDataFactory.insertTestTable(catalogService, "db2", "table1");

        // Verify namespaces
        List<Namespace> namespaces = catalogService.listNamespaces();
        assertEquals(2, namespaces.size());
        assertTrue(namespaces.stream().anyMatch(n -> "db1".equals(n.getName())));
        assertTrue(namespaces.stream().anyMatch(n -> "db2".equals(n.getName())));

        // Verify tables in db1
        List<String> db1Tables = catalogService.listTables("db1");
        assertEquals(2, db1Tables.size());
        assertTrue(db1Tables.contains("table1"));
        assertTrue(db1Tables.contains("table2"));

        // Verify tables in db2
        List<String> db2Tables = catalogService.listTables("db2");
        assertEquals(1, db2Tables.size());
        assertTrue(db2Tables.contains("table1"));
    }

    @Test
    void testTableMetadataProperties() {
        // Create namespace and table with custom properties
        TestDataFactory.insertTestNamespace(catalogService, "test_db");

        TableMetadata metadata = TestDataFactory.createTestTableMetadata("prop_table", "/tmp/test_db/prop_table");
        Map<String, String> customProps = new HashMap<>();
        customProps.put("custom-prop", "custom-value");
        customProps.put("partitioning", "by-date");
        metadata.setProperties(customProps);

        catalogService.createTable("test_db", "prop_table", metadata);

        // Load and verify properties
        TableMetadata loaded = catalogService.loadTable("test_db", "prop_table");
        assertNotNull(loaded.getProperties());
        assertEquals("custom-value", loaded.getProperties().get("custom-prop"));
        assertEquals("by-date", loaded.getProperties().get("partitioning"));
    }
}