package io.boot.fast.dao.domain.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.temporal.TemporalAdjusters;
import java.util.List;
import java.util.Objects;

/**
 * @author qq
 */
@Data
public class DashboardBaseParam {
    @ApiModelProperty("区域选择")
    private String areaCode;
    @ApiModelProperty("开始日期")
    private LocalDateTime startDate;
    @ApiModelProperty("结束日期")
    private LocalDateTime endDate;
    @ApiModelProperty("日期格式1年2月3日")
    private Integer dateType;
    @ApiModelProperty("地区层级")
    private Integer level;
    private List<String> childrenAreaCodes;
    public DashboardBaseParam formatTime() {
        if (Objects.nonNull(startDate)) {
            startDate = startDate.withDayOfMonth(1).with(LocalTime.MIN);
            endDate = startDate.with(TemporalAdjusters.lastDayOfMonth()).with(LocalTime.MAX);
        } else if (Objects.nonNull(endDate)) {
            startDate = endDate.withDayOfMonth(1).with(LocalTime.MIN);
            endDate = endDate.with(TemporalAdjusters.lastDayOfMonth()).with(LocalTime.MAX);
        }
        return this;
    }
}
