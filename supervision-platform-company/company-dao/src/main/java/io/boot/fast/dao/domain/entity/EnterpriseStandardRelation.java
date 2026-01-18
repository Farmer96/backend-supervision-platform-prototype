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
import javax.validation.constraints.NotNull;
import java.time.LocalDateTime;

@ApiModel(description = "企业标准关联关系")
@Table(name = "enterprise_standard_relation")
@Data
@EqualsAndHashCode(callSuper = true)
@Entity
public class EnterpriseStandardRelation extends BaseEntity {
    /**
     * 主键ID
     */
    @NotNull(message = "主键ID不能为空", groups = {UpdateGroup.class})
    @ApiModelProperty(value = "主键ID")
    @TableId(type = IdType.AUTO)
    private Long id;

    @ApiModelProperty("企业名称")
    private String companyName;

    @ApiModelProperty("企业id")
    private String companyId;

    @ApiModelProperty("企业编码")
    private String companyCode;

    @ApiModelProperty("计划实施日期")
    private LocalDateTime plannedImplementDate;

    @ApiModelProperty("是否关联")
    private Integer isRelated;

    @ApiModelProperty("备注")
    private String relationRemark;

    @ApiModelProperty("标准id")
    private Long standardId;

    @ApiModelProperty("标准编号")
    private String standardCode;

    @ApiModelProperty("标准名称")
    private String standardName;

    @Override
    public String cacheFormat() {
        return "";
    }

    public void createBaseInfo() {
        this.setCreateTime(LocalDateTime.now());
    }

    public void updateBaseInfo() {
        this.setUpdateTime(LocalDateTime.now());
    }
}