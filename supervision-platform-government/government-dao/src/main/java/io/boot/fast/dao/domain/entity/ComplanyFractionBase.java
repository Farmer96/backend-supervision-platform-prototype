package io.boot.fast.dao.domain.entity;

import java.io.Serializable;
import java.time.LocalDateTime;
import javax.persistence.Entity;
import javax.persistence.Table;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;

import cn.hutool.core.date.DateTime;
import io.boot.fast.common.domain.entity.BaseEntity;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

@ApiModel(description = "企业加分减分配置总表")
@Table(name = "complany_fraction_base")
@Data
@EqualsAndHashCode(callSuper = true)
@Entity
public class ComplanyFractionBase extends BaseEntity implements Serializable{

    private static final long serialVersionUID = 1L;
    /**
     * 主键ID
     */
    @ApiModelProperty(value = "主键ID")
    @TableId(type = IdType.AUTO)
    private Long id;

    @ApiModelProperty("类型")
    private String type;

    @ApiModelProperty("类型名称")
    private String typeName;

    @ApiModelProperty("开始时间")
    private LocalDateTime startTime;

    @ApiModelProperty("结束时间")
    private LocalDateTime endTime;

    @ApiModelProperty("权重")
    private Integer weight;

    @ApiModelProperty("周期")
    private Integer cycleYears;

    @ApiModelProperty("排序号")
    private Integer orderId;

    @ApiModelProperty("状态：0关闭1启用")
    private Integer status;

    @Override
    public String cacheFormat() {
        return null;
    }
}
