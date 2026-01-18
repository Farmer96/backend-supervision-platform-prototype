package io.boot.fast.dao.domain.vo;

import java.time.LocalDateTime;

import lombok.Data;

@Data
public class QueryCityCarPos {
    private String carVim;
    private String locationPos;
    private LocalDateTime time;
}
