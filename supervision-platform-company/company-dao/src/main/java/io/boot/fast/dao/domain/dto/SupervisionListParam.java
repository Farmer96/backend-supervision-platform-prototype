package io.boot.fast.dao.domain.dto;

import io.boot.fast.common.domain.page.PageRequest;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * @author qq
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class SupervisionListParam extends PageRequest {
    @ApiModelProperty("区域编码，为空则为全国")
    private String areaCode;
    @ApiModelProperty("车辆vin码")
    private String vin;
    @ApiModelProperty("任务环节，business_type字典")
    private String businessType;
    @ApiModelProperty("任务情况，1:正常，0:异常")
    private String executeStatus;
    @ApiModelProperty("开始时间")
    private LocalDateTime startTime;
    @ApiModelProperty("结束时间")
    private LocalDateTime endTime;
    @ApiModelProperty("详情数据-开始时间")
    private LocalDateTime detailStartTime;
    @ApiModelProperty("详情数据-结束时间")
    private LocalDateTime detailEndTime;
    @ApiModelProperty("时间间隔")
    private String useTimesec;
    @ApiModelProperty("任务情况（中文传参）")
    private String taskStatus;
    @ApiModelProperty("地区级别")
    private Integer level;
    @ApiModelProperty(value = "事件类型")
    private String eventType;
    @ApiModelProperty(value = "任务编码")
    private String taskCode;
    @ApiModelProperty(value = "任务状态")
    private Integer status;
    @ApiModelProperty(value = "违规原因")
    private String errorText;
    @ApiModelProperty(value = "分页参数")
    private Integer pageNum;
    private Integer pageSize;
    @ApiModelProperty("开始时间")
    private LocalDateTime start;
    @ApiModelProperty("结束时间")
    private LocalDateTime end;

}
