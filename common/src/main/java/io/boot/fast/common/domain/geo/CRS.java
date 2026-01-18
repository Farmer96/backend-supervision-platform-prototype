package io.boot.fast.common.domain.geo;

import lombok.AllArgsConstructor;

@AllArgsConstructor
public class CRS {
    private String type;
    private java.util.Map<String, String> properties;

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public java.util.Map<String, String> getProperties() { return properties; }
    public void setProperties(java.util.Map<String, String> properties) {
        this.properties = properties;
    }
}
