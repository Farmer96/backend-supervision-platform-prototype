package io.boot.fast.api.government.model.req;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class EnterpriseStandardReq {

    @ApiModelProperty("标准编号")
    private String standardCode;

    @ApiModelProperty("标准名称")
    private String standardName;

    @ApiModelProperty("标准背景")
    private String standardBackground;

    @ApiModelProperty("标准分类")
    private Integer standardCategory;

    @ApiModelProperty("标准类型")
    private String standardType;

    @ApiModelProperty("发布单位")
    private String publishUnit;

    @ApiModelProperty("实施日期")
    private LocalDateTime implementDate;

    @ApiModelProperty("上报时间")
    private LocalDateTime reportTime;

    @ApiModelProperty("审核阶段")
    private Integer auditStage;

    @ApiModelProperty("审核状态")
    private Integer auditStatus;

    @ApiModelProperty("审核时间")
    private LocalDateTime auditTime;

    @ApiModelProperty("范围")
    private String scopeContent;

    @ApiModelProperty("技术要求")
    private String technicalRequirements;

    @ApiModelProperty("检验规则")
    private String inspectionRules;

    @ApiModelProperty("引用文件")
    private String referenceDocuments;

    @ApiModelProperty("附录")
    private String appendixContent;

    @ApiModelProperty("企业id")
    private Long companyId;

    @ApiModelProperty("企业名称")
    private String companyName;

    @ApiModelProperty("企业编码")
    private String companyCode;

    /**
     *
     * 流程ID
     */
    @ApiModelProperty(value = "流程ID")
    private Long processId;

    /**
     * 流程状态
     */
    @ApiModelProperty(value = "流程状态")
    private Integer processStatus;

    /**
     * 退回时间
     */
    @ApiModelProperty("退回时间")
    private LocalDateTime returnTime;
    /**
     * 退回原因
     */
    @ApiModelProperty("退回原因")
    private String returnReason;

    @ApiModelProperty("终审流程ID,重新发起时调用")
    private Long finalProcessId;

    @ApiModelProperty("终审审核时间")
    private LocalDateTime finalAuditTime;

    /**
     * 退回时间
     */
    @ApiModelProperty("终审退回时间")
    private LocalDateTime finalReturnTime;

    /**
     * 退回原因
     */
    @ApiModelProperty("终审退回原因")
    private String finalReturnReason;

    private Long creatorId;

    private String creator;

    private LocalDateTime createTime;

    private Long updaterId;

    private String updater;

    private LocalDateTime updateTime;

    private Integer pageNum;

    private Integer pageSize;

    @ApiModelProperty("上报开始时间")
    private LocalDateTime reportTimeStart;


    @ApiModelProperty("上报结束时间")
    private LocalDateTime reportTimeEnd;

    @ApiModelProperty("审核开始时间")
    private LocalDateTime auditTimeStart;

    @ApiModelProperty("审核结束时间")
    private LocalDateTime auditTimeEnd;

    @ApiModelProperty(value = "是否关联")
    private Integer isRelated;

    @ApiModelProperty("历史审批")
    private String historyProcessId;
}
