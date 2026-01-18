package io.boot.fast.dao.domain.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * @author qq
 */
@Data
public class TaskRunCarInfoStatisticsDto {
    private String vin;
    private String fenceName;
    private BigDecimal sumMileage;
    private LocalDateTime createTime;
    private Integer errorCount;
    private Integer fenceCount;
    private String taskCode;
    private String eareCode; //add hb 20250630
    private String eareName; //add hb 20250630
}
