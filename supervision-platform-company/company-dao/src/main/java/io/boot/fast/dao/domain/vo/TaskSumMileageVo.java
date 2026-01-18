package io.boot.fast.dao.domain.vo;

import io.boot.fast.dao.domain.dto.StatisticsDataDto;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * 任务里程统计
 */
@ApiModel("任务里程统计")
@Data
public class TaskSumMileageVo {
    /**
     * 采集总里程
     */
    @ApiModelProperty("采集总里程")
    private Integer sumMileage;
    /**
     * 各区域统计数据,key:省份,value_one里程数
     */
    @ApiModelProperty("各区域统计数据,key:省份,value_one里程数")
    private List<StatisticsDataDto> areaSumMileageList;
}
