package com.example.iceberg.controller;

import com.example.iceberg.model.CatalogConfig;
import com.example.iceberg.model.Namespace;
import com.example.iceberg.model.TableMetadata;
import com.example.iceberg.service.CatalogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/v1")
public class CatalogController {

    public final CatalogService catalogService;

    @Autowired
    public CatalogController(CatalogService catalogService) {
        this.catalogService = catalogService;
    }

    @GetMapping("/config")
    public ResponseEntity<CatalogConfig> getConfig(@RequestParam(required = false) String warehouse) {
        CatalogConfig config = catalogService.getConfig(warehouse);
        return ResponseEntity.ok(config);
    }

    @GetMapping("/namespaces")
    public ResponseEntity<List<Namespace>> listNamespaces() {
        List<Namespace> namespaces = catalogService.listNamespaces();
        return ResponseEntity.ok(namespaces);
    }

    @PostMapping("/namespaces")
    public ResponseEntity<Void> createNamespace(@RequestBody Namespace namespace) {
        catalogService.createNamespace(namespace);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @GetMapping("/namespaces/{namespace}")
    public ResponseEntity<Namespace> getNamespace(@PathVariable String namespace) {
        Namespace ns = catalogService.getNamespace(namespace);
        if (ns != null) {
            return ResponseEntity.ok(ns);
        }
        return ResponseEntity.notFound().build();
    }

    @DeleteMapping("/namespaces/{namespace}")
    public ResponseEntity<Void> dropNamespace(@PathVariable String namespace) {
        catalogService.dropNamespace(namespace);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/namespaces/{namespace}/tables")
    public ResponseEntity<List<String>> listTables(@PathVariable String namespace) {
        List<String> tables = catalogService.listTables(namespace);
        return ResponseEntity.ok(tables);
    }

    @GetMapping("/namespaces/{namespace}/tables/{table}")
    public ResponseEntity<TableMetadata> loadTable(@PathVariable String namespace, @PathVariable String table) {
        TableMetadata metadata = catalogService.loadTable(namespace, table);
        return ResponseEntity.ok(metadata);
    }

    @PostMapping("/namespaces/{namespace}/tables/{table}")
    public ResponseEntity<Void> createTable(
            @PathVariable String namespace,
            @PathVariable String table,
            @RequestBody TableMetadata metadata) {
        catalogService.createTable(namespace, table, metadata);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @DeleteMapping("/namespaces/{namespace}/tables/{table}")
    public ResponseEntity<Void> dropTable(@PathVariable String namespace, @PathVariable String table) {
        catalogService.dropTable(namespace, table);
        return ResponseEntity.noContent().build();
    }

    // Update namespace properties
    @PostMapping("/namespaces/{namespace}/properties")
    public ResponseEntity<Map<String, String>> updateNamespaceProperties(
            @PathVariable String namespace,
            @RequestBody Map<String, String> properties) {
        // Simple implementation - return the properties as confirmation
        return ResponseEntity.ok(properties);
    }

    // Rename table
    @PostMapping("/tables/rename")
    public ResponseEntity<Void> renameTable(@RequestBody Map<String, String> request) {
        // Implementation for table renaming would go here
        return ResponseEntity.ok().build();
    }
}