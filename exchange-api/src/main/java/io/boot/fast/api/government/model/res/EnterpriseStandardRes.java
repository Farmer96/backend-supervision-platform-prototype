package io.boot.fast.api.government.model.res;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class EnterpriseStandardRes {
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

    @ApiModelProperty("标准分类名称")
    private String standardCategoryName;

    @ApiModelProperty("计划实施日期")
    private LocalDateTime plannedImplementDate;

    @ApiModelProperty("是否关联")
    private Integer isRelated;

    @ApiModelProperty("备注")
    private String relationRemark;

    @ApiModelProperty
    private List<EnterpriseStandardRelationRes> relationResList;

    @ApiModelProperty("历史审批")
    private String historyProcessId;
}
