package io.boot.fast.services.domain.res;


import com.baomidou.mybatisplus.annotation.TableField;
import io.boot.fast.dao.domain.vo.CurrentNodeVo;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.persistence.Transient;
import java.io.Serializable;
import java.time.LocalDateTime;

@Data
public class ComplianceTechnologyRes implements Serializable {

    /**
     * 技术编码
     */
    @ApiModelProperty(value = "技术编码")
    private String techCode;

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

    @ApiModelProperty(value = "合规性代码")
    private Integer complianceStatus;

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
     * 当前节点
     */
    @ApiModelProperty("当前审批节点")
    @TableField(exist = false)
    @Transient
    private CurrentNodeVo currentNode;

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
     * 任务开始时间
     */
    @ApiModelProperty(value = "任务开始时间")
    private LocalDateTime prostartTime;

    /**
     * 企业ID
     */
    @ApiModelProperty(value = "企业ID")
    private Long companyId;

}
