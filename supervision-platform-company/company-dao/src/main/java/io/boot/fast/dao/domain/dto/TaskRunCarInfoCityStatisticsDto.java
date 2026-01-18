package io.boot.fast.dao.domain.dto;

import lombok.Data;

import java.math.BigDecimal;

/**
 * @author qq
 */
@Data
public class TaskRunCarInfoCityStatisticsDto {

    private String city;
    private String county;
    private Integer countCars;
    private BigDecimal sumMileage;
}
