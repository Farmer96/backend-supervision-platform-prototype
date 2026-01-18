package io.boot.fast.dao.domain.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class TaskErrorReviewReq {
    @ApiModelProperty(value = "问题类型")
    private Integer exceptionType;

    @ApiModelProperty(value = "数据类型文本")
    private String dataType;

    @ApiModelProperty(value = "任务环节")
    private String businessType;

    @ApiModelProperty(value = "任务类型")
    private Integer taskType;

    @ApiModelProperty(value = "车辆VIN码")
    private String vin;

    /**
     * 审查状态
     */
    @ApiModelProperty(value = "审查状态")
    private Integer reviewStatus;

    @ApiModelProperty(value = "审查状态集合")
    private List<Integer> reviewStatusList;

    @ApiModelProperty(value = "id")
    private Integer id;

    /**
     * 合作企业
     */
    @ApiModelProperty(value = "合作企业")
    private Integer companyId;

    @ApiModelProperty("企业名称")
    private String companyName;

    @ApiModelProperty(value = "企业编码")
    private String companyCode;
    @ApiModelProperty(value = "服务企业ID")
    private Long serviceCompanyId;

    @ApiModelProperty(value = "服务名称")
    private String serviceCompanyName;

    private Integer priorityLevel;

    private Integer pageSize;

    private Integer pageNum;

    @ApiModelProperty(value = "异常编码 ")
    private String exceptionCode;

    @ApiModelProperty(value = "任务编号")
    private String taskCode;

    @ApiModelProperty(value = "任务子类编码")
    private String taskSonCode;

    @ApiModelProperty(value = "开始时间")
    private LocalDateTime startTime;

    @ApiModelProperty(value = "结束时间")
    private LocalDateTime endTime;

    @ApiModelProperty(value = "流程状态")
    private Integer processStatus;

    @ApiModelProperty(value = "异常归属")
    private String exceptionCategory;

    @ApiModelProperty(value = "异常原因编码")
    private String errorCode;

    @ApiModelProperty(value = "异常原因")
    private String errorText;

    @ApiModelProperty(value = "异常风险等级")
    private String taskErrorLevel;

    @ApiModelProperty(value = "异常类别")
    private String taskErrorCode;

    /**
     * 审查时间
     */
    @ApiModelProperty(value = "审查开始时间")
    private LocalDateTime reviewStartTime;

    /**
     * 审查时间
     */
    @ApiModelProperty(value = "审查结束时间")
    private LocalDateTime reviewEndTime;

    @ApiModelProperty(value = "异常发起方")
    private String errorSource;
}
