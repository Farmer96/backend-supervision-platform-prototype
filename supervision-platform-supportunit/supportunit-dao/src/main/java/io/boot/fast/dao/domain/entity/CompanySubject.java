package io.boot.fast.dao.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import io.boot.fast.api.government.model.res.FlowProcessVoRes;
import io.boot.fast.common.domain.entity.BaseEntity;
import io.boot.fast.common.utils.validation.UpdateGroup;
import io.boot.fast.dao.domain.dto.ProblemsSolutionsDto;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.persistence.Entity;
import javax.persistence.Table;
import javax.persistence.Transient;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

@ApiModel(description = "企业课题")
@Table(name = "company_subject")
@Data
@EqualsAndHashCode(callSuper = true)
@Entity
public class CompanySubject extends BaseEntity implements Serializable {

    /**
     * 主键ID
     */
    @NotNull(message = "主键ID不能为空", groups = {UpdateGroup.class})
    @ApiModelProperty(value = "主键ID")
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 合作企业Id
     */
    @ApiModelProperty("合作企业Id")
    private Long companyId;

    /**
     * 合作企业名称
     */
    @ApiModelProperty("合作企业名称")
    private String companyName;

    /**
     * 合作企业编码
     */
    @ApiModelProperty("合作企业编码")
    private String companyCode;

    @ApiModelProperty(value = "服务商ID")
    private Long serviceCompanyId;

    /**
     * 服务商名称
     */
    @ApiModelProperty(value = "服务商名称")
    private String serviceCompanyName;

    /**
     * 课题主题
     */
    @NotBlank(message = "课题主题不能为空")
    @ApiModelProperty(value = "课题主题")
    private String subjectTitle;

    /**
     * 课题编码
     */
    @ApiModelProperty(value = "课题编码")
    private String subjectCode;

    /**
     * 背景和意义
     */
    @ApiModelProperty(value = "背景和意义")
    private String background;

    /**
     * 目标和内容
     */
    @NotBlank(message = "目标和内容不能为空")
    @ApiModelProperty(value = "目标和内容")
    private String content;

    /**
     * 成果和创新点
     */
    @NotBlank(message = "成果和创新点不能为空")
    @ApiModelProperty(value = "成果和创新点")
    private String achievementsInnovations;

    /**
     * 问题和解决方案
     */
    @NotBlank(message = "问题和解决方案不能为空")
    @ApiModelProperty(value = "问题和解决方案 JSON字符串")
    private String problemsSolutions;

    /**
     * 未来发展方向
     */
    @NotBlank(message = "未来发展方向不能为空")
    @ApiModelProperty(value = "未来发展方向")
    private String limitationsFuture;

    /**
     * 结论和建议
     */
    @NotBlank(message = "结论和建议不能为空")
    @ApiModelProperty(value = "结论和建议")
    private String conclusionsRecommendations;

    /**
     * 结论和展望
     */
    @NotBlank(message = "结论和展望不能为空")
    @ApiModelProperty(value = "结论和展望")
    private String conclusionsProspects;

    /**
     * 审核状态 字典 {@link io.boot.fast.common.constant.DictTypeConstants#APTITUDE_APPROVAL_STATUS}
     */
    @ApiModelProperty("审核状态，字典aptitude_approval_status")
    private Integer approvalStatus;

    @ApiModelProperty("审核备注")
    private String approvalRemark;

    /**
     * 审批时间
     */
    @ApiModelProperty(value = "审批时间")
    private LocalDateTime approvalTime ;

    /**
     * 上报时间
     */
    @ApiModelProperty(value = "上报时间")
    private LocalDateTime reportTime ;

    /**
     * 是否上报 字典 {@link io.boot.fast.common.constant.DictTypeConstants#APTITUDE_REPORT_STATUS}
     */
    @ApiModelProperty("是否上报 字典aptitude_report_status")
    private Integer reportStatus;

    /**
     * 附件信息url
     */
    @ApiModelProperty(value = "附件信息url")
    private String attach ;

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
     * 问题解决方案数组列表
     */
    @Transient
    @TableField(exist = false)
    @ApiModelProperty(value = "问题解决方案数组列表")
    private List<ProblemsSolutionsDto> problemsSolutionsDtoList;

    /**
     * 流程日志
     */
    @Transient
    @TableField(exist = false)
    @ApiModelProperty(value = "流程日志")
    private FlowProcessVoRes flowProcessVo;

    @Override
    public String cacheFormat() {
        return null;
    }
}
