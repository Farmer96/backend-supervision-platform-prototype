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
public class ListSupervisionRecordVo {
    @ApiModelProperty("id")
    private Long recordId;
    @ApiModelProperty("任务编码")
    private String taskCode;
    @ApiModelProperty("车辆类型")
    private String carType;
    @ApiModelProperty("车辆vin")
    private String carVim;
    @ApiModelProperty("开始时间")
    private LocalDateTime taskStartTIme;
    @ApiModelProperty("结束时间")
    private LocalDateTime endTime;
    @ApiModelProperty("耗时")
    private Integer taskDataDuration;
    @ApiModelProperty("数据类型")
    private String dataType;
    @ApiModelProperty("数据类型码")
    private String dataTypeCode;
    @ApiModelProperty("数据大小（M）")
    private Double taskDataSize;
    @ApiModelProperty("数据文件地址")
    private String taskFileAddr;
    @ApiModelProperty("数据文件名称")
    private String taskFileName;
    @ApiModelProperty("文件类型")
    private String taskFileType;
    @ApiModelProperty("采集里程（米）")
    private Double taskDataMileage;
    @ApiModelProperty("异常状态（异常原因）")
    private String status;
    @ApiModelProperty("异常状态码(不为空即为异常)")
    private String statusCode;
    @ApiModelProperty(value = "安全类别，字典task_log_error_type")
    private String errorTypeCode;
    @ApiModelProperty(value = "安全类别文本")
    private String errorTypeText;
    @ApiModelProperty("电子围栏编码")
    private String electronicFenceCode;
    @ApiModelProperty("采集员")
    private String taskUserName;
    @ApiModelProperty("采集目的")
    private String taskContent;
    @ApiModelProperty("起点坐标")
    private String taskCoordinate;
}
