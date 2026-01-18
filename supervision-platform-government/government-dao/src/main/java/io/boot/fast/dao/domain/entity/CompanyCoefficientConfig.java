package io.boot.fast.dao.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import io.boot.fast.common.domain.entity.BaseEntity;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.persistence.Entity;
import javax.persistence.Table;
import javax.validation.constraints.NotNull;

/**
 * @author wzg
 * table 企业规模系数设置
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "company_coefficient_config")
public class CompanyCoefficientConfig extends BaseEntity {
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 扣分周期触发节点
     */
    @ApiModelProperty("扣分周期触发节点")
    @NotNull(message = "扣分周期触发节点不能为空")
    private Double deductionCycle = 7.0;

    /**
     * 初始权重值
     */
    @ApiModelProperty("初始权重值")
    @NotNull(message = "初始权重值不能为空")
    private Double initialWeight = 0.7;

    /**
     * 基础权重值
     */
    @NotNull(message = "基础权重值不能为空")
    @ApiModelProperty("基础权重值")
    private Double basicWeight = 0.3;

    /**
     * 衰减因子值
     */
    @ApiModelProperty("衰减因子值")
    @NotNull(message = "衰减因子值不能为空")
    private Double attenuationFactor = 0.8;

    /**
     * 累计周期
     */
    @ApiModelProperty("累计周期,默认为0 长期")
    @NotNull(message = "累计周期不能为空")
    private Integer cumulativeCycle = 0;

    /**
     * 是否启用衰减系数  0:关闭,1:开启
     */
    @ApiModelProperty("是否启用衰减系数 0:关闭,1:开启")
    private Integer attenuationCoefficientStatus = 1;

    /**
     * 规模系数下限值
     */
    @ApiModelProperty("规模系数下限值")
    @NotNull(message = "规模系数下限值不能为空")
    private Double scaleCoefficientMin = 0.1;

    /**
     * 规模系数上限值
     */
    @ApiModelProperty("规模系数上限值")
    @NotNull(message = "规模系数上限值不能为空")
    private Double scaleCoefficientMax = 1.0;

    /**
     * 缓冲常数
     */
    @ApiModelProperty("缓冲常数")
    @NotNull(message = "缓冲常数不能为空")
    private Integer bufferConstant = 10;

    /**
     * 基准值
     */
    @ApiModelProperty("基准值")
    @NotNull(message = "基准值不能为空")
    private Double benchmarkValue = 2.0;

    /**
     * 规模系数状态,0:关闭,1:开启
     */
    @ApiModelProperty("规模系数状态,0:关闭,1:开启")
    private Integer scaleCoefficientStatus = 1;

    @Override
    public String cacheFormat() {
        return null;
    }
}
