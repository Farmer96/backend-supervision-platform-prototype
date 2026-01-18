package io.boot.fast.dao.domain.entity;


import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import io.boot.fast.common.domain.entity.BaseEntity;
import io.boot.fast.common.utils.validation.UpdateGroup;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.persistence.Entity;
import javax.persistence.Table;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.time.LocalDateTime;

/**
 * @author wzg
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "cooperative_enterprise_apply")
public class CooperativeEnterpriseApply extends BaseEntity {

    /**
     * 主键ID
     */
    @NotNull(message = "主键ID不能为空", groups = {UpdateGroup.class})
    @ApiModelProperty(value = "主键ID")
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 企业Id
     */
    @NotNull(message = "企业Id不能为空")
    @ApiModelProperty("企业Id")
    private Long companyId;

    /**
     * 企业Code
     */
    @NotNull(message = "企业Code不能为空")
    @ApiModelProperty("企业Code")
    private String cooperativeCompanyCode;
    

    @NotNull(message = "服务商ID不能为空")
    @ApiModelProperty(value = "服务商ID")
    private Long serviceCompanyId;

    @NotNull(message = "服务商名称不能为空")
    @ApiModelProperty(value = "服务商名称")
    private String serviceCompanyName;

    /**
     * 开始时间
     */
    @ApiModelProperty(value = "开始时间")
    private LocalDateTime starttime;

    /**
     * 终止时间
     */
    @ApiModelProperty(value = "终止时间")
    private LocalDateTime endtime;

    /**
     * 企业合作申请状态
     */
    @ApiModelProperty("企业合作申请状态 0申请中 1已通过 2未通过")
    private Integer applyStatus;

    /**
     * 企业合作申请原因
     */
    @NotBlank(message = "企业合作申请原因不能为空")
    @ApiModelProperty("企业合作申请原因")
    private String applyReason;

    /**
     * 企业合作申请时间
     */
    @ApiModelProperty("企业合作申请时间")
    private LocalDateTime applyTime;

    /**
     * 审批备注
     */
    @ApiModelProperty("审批备注")
    private String approvalRemarks;

    /**
     * 企业合作审批时间
     */
    @ApiModelProperty("企业合作审批时间")
    private LocalDateTime approvalTime;


    @Override
    public String cacheFormat() {
        return null;
    }
}
