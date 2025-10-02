package com.example.iceberg.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.Map;

public class TableMetadata {
    @JsonProperty("name")
    private String name;

    @JsonProperty("location")
    private String location;

    @JsonProperty("schema")
    private Object schema;

    @JsonProperty("current-schema-id")
    private Integer currentSchemaId;

    @JsonProperty("schemas")
    private Object schemas;

    @JsonProperty("partition-spec")
    private Object partitionSpec;

    @JsonProperty("default-spec-id")
    private Integer defaultSpecId;

    @JsonProperty("partition-specs")
    private Object partitionSpecs;

    @JsonProperty("last-column-id")
    private Integer lastColumnId;

    @JsonProperty("properties")
    private Map<String, String> properties;

    @JsonProperty("metadata-location")
    private String metadataLocation;

    @JsonProperty("previous-metadata-location")
    private String previousMetadataLocation;

    @JsonProperty("format-version")
    private Integer formatVersion;

    @JsonProperty("last-updated-ms")
    private Long lastUpdatedMs;

    @JsonProperty("last-updated-field")
    private Integer lastUpdatedField;

    // Getters and setters
    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public Object getSchema() {
        return schema;
    }

    public void setSchema(Object schema) {
        this.schema = schema;
    }

    public Integer getCurrentSchemaId() {
        return currentSchemaId;
    }

    public void setCurrentSchemaId(Integer currentSchemaId) {
        this.currentSchemaId = currentSchemaId;
    }

    public Object getSchemas() {
        return schemas;
    }

    public void setSchemas(Object schemas) {
        this.schemas = schemas;
    }

    public Object getPartitionSpec() {
        return partitionSpec;
    }

    public void setPartitionSpec(Object partitionSpec) {
        this.partitionSpec = partitionSpec;
    }

    public Integer getDefaultSpecId() {
        return defaultSpecId;
    }

    public void setDefaultSpecId(Integer defaultSpecId) {
        this.defaultSpecId = defaultSpecId;
    }

    public Object getPartitionSpecs() {
        return partitionSpecs;
    }

    public void setPartitionSpecs(Object partitionSpecs) {
        this.partitionSpecs = partitionSpecs;
    }

    public Integer getLastColumnId() {
        return lastColumnId;
    }

    public void setLastColumnId(Integer lastColumnId) {
        this.lastColumnId = lastColumnId;
    }

    public Map<String, String> getProperties() {
        return properties;
    }

    public void setProperties(Map<String, String> properties) {
        this.properties = properties;
    }

    public String getMetadataLocation() {
        return metadataLocation;
    }

    public void setMetadataLocation(String metadataLocation) {
        this.metadataLocation = metadataLocation;
    }

    public String getPreviousMetadataLocation() {
        return previousMetadataLocation;
    }

    public void setPreviousMetadataLocation(String previousMetadataLocation) {
        this.previousMetadataLocation = previousMetadataLocation;
    }

    public Integer getFormatVersion() {
        return formatVersion;
    }

    public void setFormatVersion(Integer formatVersion) {
        this.formatVersion = formatVersion;
    }

    public Long getLastUpdatedMs() {
        return lastUpdatedMs;
    }

    public void setLastUpdatedMs(Long lastUpdatedMs) {
        this.lastUpdatedMs = lastUpdatedMs;
    }

    public Integer getLastUpdatedField() {
        return lastUpdatedField;
    }

    public void setLastUpdatedField(Integer lastUpdatedField) {
        this.lastUpdatedField = lastUpdatedField;
    }
}