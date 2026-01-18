package io.boot.fast.dao.domain.dto;

import lombok.Data;

@Data
public class FencePointDto {
    private Double lng;
    private Double lat;

    public Double getLng() { return lng; }
    public Double getLat() { return lat; }

    public void setLng(Double lng) { this.lng = lng; }
    public void setLat(Double lat) { this.lat = lat; }
}
