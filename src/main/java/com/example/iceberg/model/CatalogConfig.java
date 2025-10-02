package com.example.iceberg.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.Map;

public class CatalogConfig {
    @JsonProperty("defaults")
    private Map<String, String> defaults;

    @JsonProperty("overrides")
    private Map<String, String> overrides;

    public CatalogConfig() {}

    public CatalogConfig(Map<String, String> defaults, Map<String, String> overrides) {
        this.defaults = defaults;
        this.overrides = overrides;
    }

    public Map<String, String> getDefaults() {
        return defaults;
    }

    public void setDefaults(Map<String, String> defaults) {
        this.defaults = defaults;
    }

    public Map<String, String> getOverrides() {
        return overrides;
    }

    public void setOverrides(Map<String, String> overrides) {
        this.overrides = overrides;
    }
}