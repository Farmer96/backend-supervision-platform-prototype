package io.boot.fast.services.domain.vo.event;

import io.boot.fast.api.government.model.res.TaskErrorInfoRes;
import io.boot.fast.dao.domain.vo.workflow.CurrentNodeVo;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * @author qq
 */
@Data
public class EventListVo {
    @ApiModelProperty("id")
    private Long id;
    @ApiModelProperty("企业类型，字典company_type")
    private String companyType;
    @ApiModelProperty("企业类型文本")
    private String companyTypeText;
    @ApiModelProperty("企业名称")
    private String companyName;
    @ApiModelProperty("任务名称")
    private String taskName;
    @ApiModelProperty("任务类型，字典task_type")
    private String taskType;
    @ApiModelProperty("任务类型文本")
    private String taskTypeText;
    @ApiModelProperty("任务环节,字典business_type")
    private String businessType;
    @ApiModelProperty("任务环节文本")
    private String businessTypeText;
    @ApiModelProperty("任务状态,字典task_status")
    private String taskStatus;
    @ApiModelProperty("任务状态文本")
    private String taskStatusText;
    @ApiModelProperty("申诉状态,字典event_appeal_status")
    private String appealStatus;
    @ApiModelProperty("申诉状态文本")
    private String appealStatusText;
    @ApiModelProperty(value = "异常码，字典task_data_validation")
    private String errorCode;
    @ApiModelProperty(value = "异常原因")
    private String errorText;
    @ApiModelProperty(value = "申诉回执(退回原因)")
    private String appealRemark;
    @ApiModelProperty("异常时间")
    private LocalDateTime createTime;
    @ApiModelProperty(value = "安全类别，字典task_log_error_type")
    private String errorTypeCode;
    @ApiModelProperty(value = "安全类别文本")
    private String errorTypeText;
    @ApiModelProperty(value = "是否问题反馈")
    private String isFeedBack;
    @ApiModelProperty(value = "异常处理状态")
    private String processStatus;
    @ApiModelProperty(value = "异常编码 ")
    private String exceptionCode;
    @ApiModelProperty("风险等级")
    private Integer priorityLevel;
    @ApiModelProperty("任务编码")
    private String taskCode;
    @ApiModelProperty(value = "异常类型")
    private String exceptionCategory;
    @ApiModelProperty(value = "审批时间")
    private LocalDateTime approvalTime;
    @ApiModelProperty("流程ID")
    private Long flowProcessId;
    @ApiModelProperty("当前节点")
    private CurrentNodeVo currentNode;
    @ApiModelProperty(value = "异常信息详情列表")
    private List<TaskErrorInfoRes> taskErrorInfoResList;
}
