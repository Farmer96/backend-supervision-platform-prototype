package io.boot.fast.services.domain.vo.supervision;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 日志详情
 *
 * @author qq
 */
@Data
public class ListSupervisionDetailVo {
    @ApiModelProperty("任务名称")
    private String taskName;
    @ApiModelProperty("任务类型")
    private String taskType;
    @ApiModelProperty("任务环节")
    private String businessType;
    @ApiModelProperty("车辆vin码")
    private String vin;
    @ApiModelProperty("电子围栏")
    private String fenceName;
    @ApiModelProperty("任务周期")
    private String taskCycle;
    @ApiModelProperty("开始时间")
    private LocalDateTime startTime;
    @ApiModelProperty("结束时间")
    private LocalDateTime endTime;
    @ApiModelProperty("地区")
    private String area;
    @ApiModelProperty("偏转算法")
    private String pzAlgorithm;
    @ApiModelProperty("脱敏算法")
    private String tmAlgorithm;
    @ApiModelProperty("加密算法")
    private String jmAlgorithm;
    @ApiModelProperty("数据大小")
    private Double dataSize;
    @ApiModelProperty("数据地址")
    private String dataFile;
    @ApiModelProperty("采集里程")
    private Double mileage;
    @ApiModelProperty("异常数量")
    private Integer errorCount;
}
