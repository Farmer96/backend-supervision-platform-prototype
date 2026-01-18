package io.boot.fast.services.domain.vo.dashboard;

import java.time.LocalDateTime;

import lombok.Data;

@Data
public class CityCarLocation {
    private String locationPos;
    private LocalDateTime time;
}
