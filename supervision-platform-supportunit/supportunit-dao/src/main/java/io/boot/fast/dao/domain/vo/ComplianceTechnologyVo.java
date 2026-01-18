package io.boot.fast.dao.domain.vo;

import com.baomidou.mybatisplus.annotation.TableField;
import io.boot.fast.api.government.model.res.FlowProcessVoRes;
import io.boot.fast.dao.domain.entity.CompanyAptitude;
import io.boot.fast.dao.domain.entity.ComplianceTechnology;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;

import javax.persistence.Transient;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

@ApiModel(description = "合规技术表")
@Data
public class ComplianceTechnologyVo  implements Serializable {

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

    @ApiModelProperty(value = "企业ID")
    private Long companyId;


    @ApiModelProperty(value = "合作企业编码")
    private String companyCode;

    @ApiModelProperty(value = "服务商ID")
    private Long serviceCompanyId;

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
     * 任务开始时间
     */
    @ApiModelProperty(value = "任务开始时间")
    private LocalDateTime prostartTime;


    @ApiModelProperty(value = "审批记录")
    private String returnReason;

    @ApiModelProperty(value = "是否是最新版本")
    private Integer historyStatus;

    @ApiModelProperty(value = "上个历史版本ID")
    private Long technologyId;

    @ApiModelProperty(value = "历史技术编码")
    private String historyTechCode;

    /**
     * 服务商名称
     */
    @ApiModelProperty(value = "服务商名称")
    private String serviceCompanyName;

    /**
     * 合作企业名称
     */
    @ApiModelProperty(value = "合作企业名称")
    private String companyName;

    /**
     * 当前节点
     */
    @ApiModelProperty("当前审批节点")
    @TableField(exist = false)
    @Transient
    private CurrentNodeVo currentNode;

    /**
     * 使用状态
     */
    @TableField(exist = false)
    @Transient
    @ApiModelProperty(value = "使用状态 0 未使用 1 已使用")
    private Integer useStatus;

    /**
     * 资质详情
     */
    @TableField(exist = false)
    @Transient
    @ApiModelProperty(value = "企业资质详情列表")
    private List<CompanyAptitude> companyAptitudeList;

    /**
     * 历史版本
     */
    @TableField(exist = false)
    @Transient
    @ApiModelProperty(value = "历史版本列表")
    private List<ComplianceTechnology> technologyhistoryList;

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

    /**
     * 流程日志
     */
    @Transient
    @TableField(exist = false)
    @ApiModelProperty(value = "流程日志")
    private FlowProcessVoRes flowProcessVo;

    @CreatedDate
    //@Column(columnDefinition = "datetime COMMENT ''")
    @ApiModelProperty(value = "创建时间")
    private LocalDateTime createTime;

    @LastModifiedDate
    //@Column(columnDefinition = "datetime COMMENT '修改时间'")
    @ApiModelProperty(value = "updateTime")
    private LocalDateTime updateTime;
}
