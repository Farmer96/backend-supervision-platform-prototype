package io.boot.fast.dao.domain.entity;

import javax.persistence.Entity;
import javax.persistence.Table;
import javax.validation.constraints.NotNull;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;

import io.boot.fast.common.domain.entity.BaseEntity;
import io.boot.fast.common.utils.validation.UpdateGroup;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import java.io.Serializable;
import java.time.LocalDateTime;
import lombok.EqualsAndHashCode;


@ApiModel(description = "合作企业表")
@Table(name = "cooperative_enterprise")
@Data
@EqualsAndHashCode(callSuper = true)
@Entity
public class CooperativeEnterprise extends BaseEntity implements Serializable{
    /**
     * 主键ID
     */
    @NotNull(message = "主键ID不能为空", groups = {UpdateGroup.class})
    @ApiModelProperty(value = "主键ID")
    @TableId(type = IdType.AUTO)
    private Long id;

    @ApiModelProperty(value = "服务商ID")
    private Long serviceCompanyId;

    /**
     * 合作企业
     */
    @ApiModelProperty(value = "合作企业")
    private String complanyCode;

    /**
     * 企业名称
     */
    @ApiModelProperty(value = "企业名称")
    private String complanyName;

    /**
     * 企业Logo
     */
    @ApiModelProperty(value = "企业Logo")
    private String complanyLogo;

    /**
     * 合规技术数量
     */
    @ApiModelProperty(value = "合规技术数量")
    private Integer techCount;

    /**
     * 合规业务数量
     */
    @ApiModelProperty(value = "合规业务数量")
    private Integer businessCount;

    /**
     * 违规数量
     */
    @ApiModelProperty(value = "违规数量")
    private Integer violationCount;

    /**
     * 问题数量
     */
    @ApiModelProperty(value = "问题数量")
    private Integer problemCount;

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
     * 合作状态
     */
    @ApiModelProperty(value = "合作状态 0未申请 1 已通过 2申请中 3未通过 4已解除 5已过期")
    private Integer status;

    /**
     * 接口授权key
     */
    private String accessKey;
    /**
     * 接口授权secret
     */
    private String accessSecret;

    /**
     * 企业服务url地址
     */
    private String companyUrl;
    
    /**
     * 备注
     */
    @ApiModelProperty(value = "备注")
    private String describe;

    @Override
    public String cacheFormat() {
        return null;
    }
}
