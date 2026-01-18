package io.boot.fast.dao.domain.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * @author qq
 */
@Data
public class EventListParam {
    @ApiModelProperty("任务编码")
    private String taskCode;
    @ApiModelProperty("任务类型，字典task_type")
    private String taskType;
    @ApiModelProperty("任务环节,字典business_type")
    private String businessType;
    @ApiModelProperty("数据类型,字典task_file_type")
    private String dataType;
    @ApiModelProperty("上报状态,字典event_report_status")
    private String reportStatus;
    @ApiModelProperty("车辆vin码")
    private String vin;
    @ApiModelProperty("开始时间")
    private LocalDateTime startTime;
    @ApiModelProperty("结束时间")
    private LocalDateTime endTime;

    private List<Long> ids;
}
