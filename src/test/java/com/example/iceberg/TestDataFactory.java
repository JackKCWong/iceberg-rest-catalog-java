package com.example.iceberg;

import com.example.iceberg.model.Namespace;
import com.example.iceberg.model.TableMetadata;

import java.util.HashMap;
import java.util.Map;

public class TestDataFactory {

    public static Namespace createTestNamespace(String name) {
        Namespace namespace = new Namespace();
        namespace.setName(name);

        Map<String, String> properties = new HashMap<>();
        properties.put("location", "/tmp/" + name);
        properties.put("owner", "test_user");
        properties.put("description", "Test namespace: " + name);
        namespace.setProperties(properties);

        return namespace;
    }

    public static TableMetadata createTestTableMetadata(String name, String location) {
        TableMetadata metadata = new TableMetadata();
        metadata.setName(name);
        metadata.setLocation(location != null ? location : "/tmp/test_db/" + name);

        Map<String, String> properties = new HashMap<>();
        properties.put("format", "iceberg");
        properties.put("owner", "test_user");
        properties.put("created-at", String.valueOf(System.currentTimeMillis()));
        metadata.setProperties(properties);

        metadata.setFormatVersion(2);
        metadata.setLastUpdatedMs(System.currentTimeMillis());
        metadata.setCurrentSchemaId(0);
        metadata.setDefaultSpecId(0);
        metadata.setLastColumnId(1);

        return metadata;
    }

    public static void insertTestNamespace(com.example.iceberg.service.CatalogService service, String name) {
        Namespace namespace = createTestNamespace(name);
        service.createNamespace(namespace);
    }

    public static void insertTestTable(com.example.iceberg.service.CatalogService service,
                                      String namespace, String table) {
        TableMetadata metadata = createTestTableMetadata(table, "/tmp/" + namespace + "/" + table);
        service.createTable(namespace, table, metadata);
    }
}