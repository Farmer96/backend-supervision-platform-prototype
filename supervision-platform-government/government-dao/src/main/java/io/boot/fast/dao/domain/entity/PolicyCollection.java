package io.boot.fast.dao.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import io.boot.fast.common.domain.entity.BaseEntity;
import io.boot.fast.common.utils.validation.UpdateGroup;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.persistence.Entity;
import javax.persistence.Table;
import javax.persistence.UniqueConstraint;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.Date;

/**
 * @author wzg
 */
@ApiModel(description = "政策收集表")
@Data
@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "policy_collection", uniqueConstraints = {
        @UniqueConstraint(name = "uidx_policy_collection_data", columnNames = {"companyType", "dataId"}),
})
public class PolicyCollection extends BaseEntity {

    /**
     * 主键ID
     */
    @NotNull(message = "主键ID不能为空", groups = {UpdateGroup.class})
    @ApiModelProperty(value = "主键ID")
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 政策收集id
     */
    private String dataId;

    /**
     * 企业类型 字典 {@link io.boot.fast.common.constant.DictTypeConstants#COMPANY_TYPE}
     */
    @ApiModelProperty("企业类型 字典")
    private String companyType;

    /**
     * 合作企业Id
     */
    @ApiModelProperty("合作企业Id")
    private Long companyId;

    /**
     * 合作企业名称
     */
    @ApiModelProperty(value = "合作企业名称")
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
     * 标题
     */
    @NotBlank(message = "标题不能为空")
    @ApiModelProperty(value = "标题")
    private String title;


    /**
     * 简介
     */
    @ApiModelProperty(value = "简介")
    private String Introduction;

    /**
     * 详情
     */
    @NotBlank(message = "详情不能为空")
    @ApiModelProperty(value = "详情")
    private String content;

    /**
     * 技术名称
     */
    @ApiModelProperty(value = "状态 0新增 1 已发布")
    private Integer status;

    /**
     * 发布时间
     */
    @ApiModelProperty(value = "发布时间")
    private Date publishTime;


    @Override
    public String cacheFormat() {
        return null;
    }
}
