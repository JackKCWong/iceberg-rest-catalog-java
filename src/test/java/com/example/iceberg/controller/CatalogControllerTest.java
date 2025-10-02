package com.example.iceberg.controller;

import com.example.iceberg.TestBase;
import com.example.iceberg.TestDataFactory;
import com.example.iceberg.model.CatalogConfig;
import com.example.iceberg.model.Namespace;
import com.example.iceberg.model.TableMetadata;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureWebMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureWebMvc
class CatalogControllerTest extends TestBase {

    @Autowired
    private WebApplicationContext webApplicationContext;

    CatalogController catalogController;

    private MockMvc mockMvc;
    private ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    void setup() {
        mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();
        catalogController = webApplicationContext.getBean(CatalogController.class);
    }

    @Test
    void testGetConfig_withWarehouse() throws Exception {
        mockMvc.perform(get("/v1/config")
                        .param("warehouse", "/custom/warehouse"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.defaults.warehouse.location", value("/custom/warehouse")))
                .andExpect(jsonPath("$.overrides.uri", value("jdbc:postgresql://localhost:5432/hive")));
    }

    @Test
    void testGetConfig_withoutWarehouse() throws Exception {
        mockMvc.perform(get("/v1/config"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.defaults.warehouse.location", value("/tmp/warehouse")));
    }

    @Test
    void testListNamespaces_empty() throws Exception {
        mockMvc.perform(get("/v1/namespaces"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    void testCreateAndListNamespaces() throws Exception {
        Namespace namespace = TestDataFactory.createTestNamespace("test_db");

        // Create namespace
        mockMvc.perform(post("/v1/namespaces")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(namespace)))
                .andExpect(status().isCreated());

        // List namespaces
        mockMvc.perform(get("/v1/namespaces"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].name", value("test_db")))
                .andExpect(jsonPath("$[0].properties.catalog", value("hive")));
    }

    @Test
    void testGetNamespace() throws Exception {
        // Create namespace first
        TestDataFactory.insertTestNamespace(catalogController.catalogService, "test_db");

        // Get namespace
        mockMvc.perform(get("/v1/namespaces/test_db"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name", value("test_db")))
                .andExpect(jsonPath("$.properties", notNullValue()));
    }

    @Test
    void testGetNamespace_notFound() throws Exception {
        mockMvc.perform(get("/v1/namespaces/nonexistent_db"))
                .andExpect(status().isNotFound());
    }

    @Test
    void testCreateNamespace() throws Exception {
        Namespace namespace = TestDataFactory.createTestNamespace("new_db");

        mockMvc.perform(post("/v1/namespaces")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(namespace)))
                .andExpect(status().isCreated());

        // Verify creation
        mockMvc.perform(get("/v1/namespaces/new_db"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name", value("new_db")));
    }

    @Test
    void testCreateNamespace_invalidRequest() throws Exception {
        Namespace namespace = new Namespace();
        namespace.setName("");  // Empty name should cause issues

        mockMvc.perform(post("/v1/namespaces")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(namespace)))
                .andExpect(status().is4xxClientError());
    }

    @Test
    void testDropNamespace() throws Exception {
        // Create namespace first
        TestDataFactory.insertTestNamespace(catalogController.catalogService, "db_to_drop");

        // Verify it exists
        mockMvc.perform(get("/v1/namespaces/db_to_drop"))
                .andExpect(status().isOk());

        // Drop it
        mockMvc.perform(delete("/v1/namespaces/db_to_drop"))
                .andExpect(status().isNoContent());

        // Verify it's gone
        mockMvc.perform(get("/v1/namespaces/db_to_drop"))
                .andExpect(status().isNotFound());
    }

    @Test
    void testListTables_empty() throws Exception {
        // Create namespace first
        TestDataFactory.insertTestNamespace(catalogController.catalogService, "test_db");

        mockMvc.perform(get("/v1/namespaces/test_db/tables"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    void testCreateAndListTables() throws Exception {
        // Create namespace first
        TestDataFactory.insertTestNamespace(catalogController.catalogService, "test_db");

        // Create table
        TableMetadata metadata = TestDataFactory.createTestTableMetadata("test_table", "/tmp/test_db/test_table");

        mockMvc.perform(post("/v1/namespaces/test_db/tables/test_table")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(metadata)))
                .andExpect(status().isCreated());

        // List tables
        mockMvc.perform(get("/v1/namespaces/test_db/tables"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0]", value("test_table")));
    }

    @Test
    void testLoadTable() throws Exception {
        // Create namespace and table
        TestDataFactory.insertTestNamespace(catalogController.catalogService, "test_db");
        TestDataFactory.insertTestTable(catalogController.catalogService, "test_db", "test_table");

        // Load table
        mockMvc.perform(get("/v1/namespaces/test_db/tables/test_table"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name", value("test_table")))
                .andExpect(jsonPath("$.location", value("/tmp/test_db/test_table")))
                .andExpect(jsonPath("$.properties.format", value("iceberg")))
                .andExpect(jsonPath("$.properties.catalog", value("hive")));
    }

    @Test
    void testCreateTable() throws Exception {
        // Create namespace first
        TestDataFactory.insertTestNamespace(catalogController.catalogService, "test_db");

        // Create table
        TableMetadata metadata = TestDataFactory.createTestTableMetadata("new_table", "/tmp/test_db/new_table");

        mockMvc.perform(post("/v1/namespaces/test_db/tables/new_table")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(metadata)))
                .andExpect(status().isCreated());

        // Verify creation
        mockMvc.perform(get("/v1/namespaces/test_db/tables/new_table"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name", value("new_table")));
    }

    @Test
    void testCreateTable_withCustomProperties() throws Exception {
        // Create namespace first
        TestDataFactory.insertTestNamespace(catalogController.catalogService, "test_db");

        // Create table with custom properties
        TableMetadata metadata = TestDataFactory.createTestTableMetadata("custom_table", "/tmp/test_db/custom_table");
        Map<String, String> customProps = new HashMap<>();
        customProps.put("custom-prop", "custom-value");
        customProps.put("partitioning", "by-date");
        customProps.put("owner", "test-user");
        metadata.setProperties(customProps);

        mockMvc.perform(post("/v1/namespaces/test_db/tables/custom_table")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(metadata)))
                .andExpect(status().isCreated());

        // Verify custom properties
        mockMvc.perform(get("/v1/namespaces/test_db/tables/custom_table"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.properties.custom-prop", value("custom-value")))
                .andExpect(jsonPath("$.properties.partitioning", value("by-date")))
                .andExpect(jsonPath("$.properties.owner", value("test-user")));
    }

    @Test
    void testDropTable() throws Exception {
        // Create namespace and table
        TestDataFactory.insertTestNamespace(catalogController.catalogService, "test_db");
        TestDataFactory.insertTestTable(catalogController.catalogService, "test_db", "table_to_drop");

        // Verify it exists
        mockMvc.perform(get("/v1/namespaces/test_db/tables/table_to_drop"))
                .andExpect(status().isOk());

        // Drop it
        mockMvc.perform(delete("/v1/namespaces/test_db/tables/table_to_drop"))
                .andExpect(status().isNoContent());

        // Verify it's gone
        mockMvc.perform(get("/v1/namespaces/test_db/tables/table_to_drop"))
                .andExpect(status().isNotFound());
    }

    @Test
    void testUpdateNamespaceProperties() throws Exception {
        // Create namespace first
        TestDataFactory.insertTestNamespace(catalogController.catalogService, "test_db");

        // Update properties
        Map<String, String> properties = new HashMap<>();
        properties.put("new-prop", "new-value");
        properties.put("updated-prop", "updated-value");

        mockMvc.perform(post("/v1/namespaces/test_db/properties")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(properties)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.new-prop", value("new-value")))
                .andExpect(jsonPath("$.updated-prop", value("updated-value")));
    }

    @Test
    void testRenameTable() throws Exception {
        // Create namespace and table
        TestDataFactory.insertTestNamespace(catalogController.catalogService, "test_db");
        TestDataFactory.insertTestTable(catalogController.catalogService, "test_db", "old_table");

        // Rename table
        Map<String, String> renameRequest = new HashMap<>();
        renameRequest.put("source_namespace", "test_db");
        renameRequest.put("source_table", "old_table");
        renameRequest.put("destination_namespace", "test_db");
        renameRequest.put("destination_table", "new_table");

        mockMvc.perform(post("/v1/tables/rename")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(renameRequest)))
                .andExpect(status().isOk());
    }

    @Test
    void testMultipleNamespacesAndTables() throws Exception {
        // Create multiple namespaces and tables
        TestDataFactory.insertTestNamespace(catalogController.catalogService, "db1");
        TestDataFactory.insertTestNamespace(catalogController.catalogService, "db2");

        TestDataFactory.insertTestTable(catalogController.catalogService, "db1", "table1");
        TestDataFactory.insertTestTable(catalogController.catalogService, "db1", "table2");
        TestDataFactory.insertTestTable(catalogController.catalogService, "db2", "table1");

        // List namespaces
        mockMvc.perform(get("/v1/namespaces"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));

        // List tables in db1
        mockMvc.perform(get("/v1/namespaces/db1/tables"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$", containsInAnyOrder("table1", "table2")));

        // List tables in db2
        mockMvc.perform(get("/v1/namespaces/db2/tables"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0]", value("table1")));
    }

    @Test
    void testErrorHandling_invalidJson() throws Exception {
        mockMvc.perform(post("/v1/namespaces")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{invalid json}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void testErrorHandling_nonexistentTable() throws Exception {
        mockMvc.perform(get("/v1/namespaces/nonexistent_db/tables/nonexistent_table"))
                .andExpect(status().isNotFound());
    }

    @Test
    void testErrorHandling_nonexistentNamespace_listTables() throws Exception {
        mockMvc.perform(get("/v1/namespaces/nonexistent_db/tables"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    void testComplexWorkflow() throws Exception {
        // 1. Create namespace
        Namespace namespace = TestDataFactory.createTestNamespace("complex_db");
        mockMvc.perform(post("/v1/namespaces")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(namespace)))
                .andExpect(status().isCreated());

        // 2. Verify namespace exists
        mockMvc.perform(get("/v1/namespaces/complex_db"))
                .andExpect(status().isOk());

        // 3. Create multiple tables
        TableMetadata table1 = TestDataFactory.createTestTableMetadata("users", "/tmp/complex_db/users");
        TableMetadata table2 = TestDataFactory.createTestTableMetadata("orders", "/tmp/complex_db/orders");

        mockMvc.perform(post("/v1/namespaces/complex_db/tables/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(table1)))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/v1/namespaces/complex_db/tables/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(table2)))
                .andExpect(status().isCreated());

        // 4. List tables
        mockMvc.perform(get("/v1/namespaces/complex_db/tables"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$", containsInAnyOrder("users", "orders")));

        // 5. Load individual tables
        mockMvc.perform(get("/v1/namespaces/complex_db/tables/users"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name", value("users")));

        mockMvc.perform(get("/v1/namespaces/complex_db/tables/orders"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name", value("orders")));

        // 6. Drop one table
        mockMvc.perform(delete("/v1/namespaces/complex_db/tables/users"))
                .andExpect(status().isNoContent());

        // 7. Verify only one table remains
        mockMvc.perform(get("/v1/namespaces/complex_db/tables"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0]", value("orders")));

        // 8. Drop namespace
        mockMvc.perform(delete("/v1/namespaces/complex_db"))
                .andExpect(status().isNoContent());

        // 9. Verify namespace is gone
        mockMvc.perform(get("/v1/namespaces/complex_db"))
                .andExpect(status().isNotFound());
    }
}