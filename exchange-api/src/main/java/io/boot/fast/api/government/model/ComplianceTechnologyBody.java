package io.boot.fast.api.government.model;
import java.io.Serializable;
import java.time.LocalDateTime;

import javax.validation.constraints.NotBlank;

import io.boot.fast.common.utils.validation.InsertGroup;
import io.boot.fast.common.utils.validation.UpdateGroup;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class ComplianceTechnologyBody implements Serializable{
    private static final long serialVersionUID = 1L;
    /**
     * 主键ID
     */
    @ApiModelProperty(value = "主键ID")
    private Long id;

    /**
     * 技术编码
     */
    @ApiModelProperty(value = "技术编码")
    private String techCode;


    /**
     * 合作企业Code
     */
    @ApiModelProperty(value = "合作企业Code")
    private String companyCode;

    @ApiModelProperty(value = "合作企业ID")
    private Long companyId;

    /**
     * 合作企业名称
     */
    @ApiModelProperty(value = "合作企业名称")
    private String companyName;

    @ApiModelProperty(value = "服务商ID")
    private Long serviceCompanyId;

    /**
     * 服务商名称
     */
    @ApiModelProperty(value = "服务商名称")
    private String serviceCompanyName;

    /**
     * 技术名称
     */
    @ApiModelProperty(value = "技术名称")
    private String techName;

    /**
     * 技术版本号
     */
    @ApiModelProperty(value = "技术版本号")
    private String techVersion;

    /**
     * 审批状态
     */
    @ApiModelProperty(value = "审批状态")
    private Integer status;

    /**
     * 任务子环节编码
     */
    @ApiModelProperty(value = "任务子环节编码")
    private Integer taskSonCode;

    /**
     * 应用范围
     */
    @ApiModelProperty(value = "应用范围")
    private String range;

    /**
     * 合规性
     */
    @ApiModelProperty(value = "合规性")
    private String compliance;

    /**
     * 负责人
     */
    @ApiModelProperty(value = "负责人")
    private String superintendent;

    /**
     * 技术类型
     */
    @ApiModelProperty(value = "技术类型")
    private String techType;

    /**
     * 技术类型名称
     */
    @ApiModelProperty(value = "技术类型名称")
    private String techTypeName;

    /**
     * 说明
     */
    @ApiModelProperty(value = "说明")
    private String describe;

    /**
     * 附件
     */
    @ApiModelProperty(value = "附件")
    private String attach;

    /**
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
     * 流程开始时间
     */
    @ApiModelProperty(value = "流程开始时间")
    private LocalDateTime prostartTime;

    @ApiModelProperty(value = "是否是最新版本")
    private Integer historyStatus;

    /**
     * 关联资质编码
     */
    @ApiModelProperty("资质编码")
    private String aptitudeCode;

    /**
     * 资质文件名称
     */
    @ApiModelProperty("资质文件名称")
    private String aptitudeFileName;
}
