package io.boot.fast.dao.domain.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * @author qq
 */
@Data
public class EventListDto {
    @ApiModelProperty("id")
    private Long id;
    @ApiModelProperty("任务类型，字典task_type")
    private String taskType;
    @ApiModelProperty("任务环节,字典business_type")
    private String businessType;
    @ApiModelProperty("数据类型,字典task_file_type")
    private String dataType;
    @ApiModelProperty("上报状态,字典event_report_status")
    private String reportStatus;
    @ApiModelProperty("任务名称")
    private String taskName;
    @ApiModelProperty("任务编码")
    private String taskCode;
    @ApiModelProperty("车辆vin码")
    private String vin;
    @ApiModelProperty("异常状态,字典event_status")
    private String status;
    @ApiModelProperty("异常时间")
    private LocalDateTime createTime;
    @ApiModelProperty(value = "异常码，字典")
    private String errorCode;
    @ApiModelProperty(value = "异常信息")
    private String errorText;
    @ApiModelProperty(value = "申诉状态，字典event_appeal_status")
    private String appealStatus;
    @ApiModelProperty(value = "是否问题反馈")
    private String isFeedBack;
    @ApiModelProperty(value = "异常处理状态")
    private String processStatus;
}
