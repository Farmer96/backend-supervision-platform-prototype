package io.boot.fast.dao.domain.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 车辆管理详情数据
 */
@ApiModel("车辆管理详情数据")
@Data
public class CarManageDetailsVo {
    /**
     * 任务名称
     */
    @ApiModelProperty(value = "任务名称")
    private String taskName;
    /**
     * 任务类型描述,字典task_type
     */
    @ApiModelProperty("任务类型描述,字典task_type")
    private String taskTypeLabel;
    /**
     * 车辆vim码
     */
    @ApiModelProperty("车辆vim码")
    private String carVim;
    /**
     * 围栏编码
     */
    @ApiModelProperty("围栏编码")
    private String electronicFenceCode;
//    /**
//     * 围栏名称
//     */
//    @ApiModelProperty("围栏名称")
//    private String fenceName;
    /**
     * 任务周期,字典:task_cycle
     */
    @ApiModelProperty("任务周期,字典:task_cycle")
    private Integer taskCycle;
    /**
     * 开始时间
     */
    @ApiModelProperty("开始时间")
    private LocalDateTime startTime;
    /**
     * 结束时间
     */
    @ApiModelProperty("结束时间")
    private LocalDateTime endTime;
//    /**
//     * 围栏区域名称
//     */
//    @ApiModelProperty("围栏区域名称")
//    private String fenceCityName;
//
//    /**
//     * 围栏区域编码
//     */
//    @ApiModelProperty("围栏区域编码")
//    private String fenceCityCode;
    /**
     * 算法版本
     */
    @ApiModelProperty("算法版本")
    private String carVersionSf;
    /**
     * 加密版本
     */
    @ApiModelProperty("加密版本")
    private String carVersionJm;
    /**
     * 加偏版本
     */
    @ApiModelProperty("加偏版本")
    private String carVersionJp;

    
    @ApiModelProperty(value="起点坐标")
    private String taskCoordinate;
    /**
     * 数据大小(KB)
     */
    @ApiModelProperty(value = "采集数据大小(KB)")
    private BigDecimal taskDataSize;

    @ApiModelProperty(value = "传输数据大小(KB)")
    private BigDecimal transDataSize;

    @ApiModelProperty(value = "存储数据大小(KB)")
    private BigDecimal saveDataSize;

    @ApiModelProperty(value = "处理数据大小(KB)")
    private BigDecimal processDataSize;

    @ApiModelProperty(value = "使用数据大小(KB)")
    private BigDecimal useDataSize;

    /**
     * 采集行驶里程
     */
    @ApiModelProperty(value = "采集行驶里程")
    private Integer taskDataMileage;
    /**
     * 异常数量
     */
    @ApiModelProperty(value = "异常数量")
    private Integer errorCount;
    /**
     * 区域编码
     */
    @ApiModelProperty("区域编码")
    private String cityCode;
    /**
     * 区域名称
     */
    @ApiModelProperty("区域名称")
    private String cityName;
}
