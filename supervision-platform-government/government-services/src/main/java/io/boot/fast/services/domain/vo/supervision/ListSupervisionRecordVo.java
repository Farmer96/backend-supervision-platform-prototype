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
    @ApiModelProperty("开始时间")
    private LocalDateTime startTime;
    @ApiModelProperty("结束时间")
    private LocalDateTime endTime;
    @ApiModelProperty("耗时")
    private Integer duration;
    @ApiModelProperty("数据类型")
    private String dataType;
    @ApiModelProperty("数据类型码")
    private String dataTypeCode;
    @ApiModelProperty("数据大小（M）")
    private Double dataSize;
    @ApiModelProperty("数据文件地址")
    private String dataFile;
    @ApiModelProperty("采集里程（米）")
    private Double mileage;
    @ApiModelProperty("异常状态（异常原因）")
    private String status;
    @ApiModelProperty("异常状态码(不为空即为异常)")
    private String statusCode;
    @ApiModelProperty(value = "安全类别，字典task_log_error_type")
    private String errorTypeCode;
    @ApiModelProperty(value = "安全类别文本")
    private String errorTypeText;
    @ApiModelProperty("电子围栏编码")
    private String fenceCode;
}
