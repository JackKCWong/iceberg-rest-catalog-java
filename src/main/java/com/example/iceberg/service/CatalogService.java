package com.example.iceberg.service;

import com.example.iceberg.model.CatalogConfig;
import com.example.iceberg.model.Namespace;
import com.example.iceberg.model.TableMetadata;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class CatalogService {

    private final JdbcTemplate jdbcTemplate;

    @Autowired
    public CatalogService(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public CatalogConfig getConfig(String warehouse) {
        Map<String, String> defaults = new HashMap<>();
        defaults.put("warehouse.location", warehouse != null ? warehouse : "/tmp/warehouse");
        defaults.put("implementation", "com.example.iceberg.rest.JdbcCatalog");

        Map<String, String> overrides = new HashMap<>();
        overrides.put("uri", "jdbc:postgresql://localhost:5432/hive");

        return new CatalogConfig(defaults, overrides);
    }

    public List<Namespace> listNamespaces() {
        String sql = "SELECT NAME, CTLG_NAME FROM DBS";
        return jdbcTemplate.query(sql, (rs, rowNum) -> {
            Namespace namespace = new Namespace();
            namespace.setName(rs.getString("NAME"));
            Map<String, String> properties = new HashMap<>();
            properties.put("catalog", rs.getString("CTLG_NAME"));
            namespace.setProperties(properties);
            return namespace;
        });
    }

    public Namespace getNamespace(String namespace) {
        String sql = "SELECT NAME, CTLG_NAME FROM DBS WHERE NAME = ?";
        return jdbcTemplate.queryForObject(sql, (rs, rowNum) -> {
            Namespace ns = new Namespace();
            ns.setName(rs.getString("NAME"));
            Map<String, String> properties = new HashMap<>();
            properties.put("catalog", rs.getString("CTLG_NAME"));
            ns.setProperties(properties);
            return ns;
        }, namespace);
    }

    public void createNamespace(Namespace namespace) {
        String sql = "INSERT INTO DBS (NAME, DB_LOCATION_URI, OWNER_NAME, CTLG_NAME) " +
                     "VALUES (?, ?, ?, ?)";

        String location = namespace.getProperties() != null ?
            namespace.getProperties().getOrDefault("location", "/tmp/" + namespace.getName()) :
            "/tmp/" + namespace.getName();

        jdbcTemplate.update(sql, namespace.getName(), location, "hive", "hive");
    }

    public void dropNamespace(String namespace) {
        // Simple implementation - in production, you'd need to handle foreign keys
        String sql = "DELETE FROM DBS WHERE NAME = ?";
        jdbcTemplate.update(sql, namespace);
    }

    public List<String> listTables(String namespace) {
        String sql = "SELECT T.TBL_NAME FROM TBLS T JOIN DBS D ON T.DB_ID = D.DB_ID WHERE D.NAME = ?";
        return jdbcTemplate.queryForList(sql, String.class, namespace);
    }

    public TableMetadata loadTable(String namespace, String table) {
        String sql = "SELECT T.TBL_NAME, TP.PARAM_KEY, TP.PARAM_VALUE " +
                     "FROM TBLS T " +
                     "JOIN DBS D ON T.DB_ID = D.DB_ID " +
                     "LEFT JOIN TABLE_PARAMS TP ON T.TBL_ID = TP.TBL_ID " +
                     "WHERE D.NAME = ? AND T.TBL_NAME = ?";

        Map<String, Object> resultMap = jdbcTemplate.queryForMap(sql, namespace, table);

        TableMetadata metadata = new TableMetadata();
        metadata.setName(table);
        metadata.setLocation((String) resultMap.getOrDefault("location", "/tmp/" + namespace + "/" + table));

        Map<String, String> properties = new HashMap<>();
        properties.put("format", "iceberg");
        properties.put("catalog", "hive");
        metadata.setProperties(properties);

        metadata.setFormatVersion(2);
        metadata.setLastUpdatedMs(System.currentTimeMillis());

        return metadata;
    }

    public void createTable(String namespace, String table, TableMetadata metadata) {
        // First ensure namespace exists
        if (getNamespace(namespace) == null) {
            Namespace ns = new Namespace();
            ns.setName(namespace);
            createNamespace(ns);
        }

        // Get database ID
        String getDbIdSql = "SELECT DB_ID FROM DBS WHERE NAME = ?";
        Long dbId = jdbcTemplate.queryForObject(getDbIdSql, Long.class, namespace);

        // Insert table
        String sql = "INSERT INTO TBLS (TBL_NAME, DB_ID, CREATE_TIME, LAST_ACCESS_TIME, OWNER, TBL_TYPE) " +
                     "VALUES (?, ?, ?, ?, ?, 'MANAGED_TABLE')";

        long currentTime = System.currentTimeMillis();
        jdbcTemplate.update(sql, table, dbId, currentTime, currentTime, "hive");

        // Get table ID and insert table parameters
        String getTableIdSql = "SELECT TBL_ID FROM TBLS WHERE TBL_NAME = ? AND DB_ID = ?";
        Long tableId = jdbcTemplate.queryForObject(getTableIdSql, Long.class, table, dbId);

        if (metadata.getProperties() != null) {
            String paramSql = "INSERT INTO TABLE_PARAMS (TBL_ID, PARAM_KEY, PARAM_VALUE) VALUES (?, ?, ?)";
            for (Map.Entry<String, String> entry : metadata.getProperties().entrySet()) {
                jdbcTemplate.update(paramSql, tableId, entry.getKey(), entry.getValue());
            }
        }
    }

    public void dropTable(String namespace, String table) {
        String sql = "DELETE FROM TBLS WHERE TBL_NAME = ? AND DB_ID = " +
                    "(SELECT DB_ID FROM DBS WHERE NAME = ?)";
        jdbcTemplate.update(sql, table, namespace);
    }
}