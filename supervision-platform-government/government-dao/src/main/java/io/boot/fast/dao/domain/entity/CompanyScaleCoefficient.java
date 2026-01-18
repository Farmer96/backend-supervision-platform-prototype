package io.boot.fast.dao.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import io.boot.fast.common.domain.entity.BaseEntity;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.persistence.Entity;
import javax.persistence.Table;

/**
 * @author wzg
 * table 企业规模系数关联表
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "company_scale_coefficient")
public class CompanyScaleCoefficient extends BaseEntity {

    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 合作企业id
     */
    @ApiModelProperty("合作企业ID")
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

    /**
     * 上月车辆活跃数
     */
    @ApiModelProperty("上月车辆活跃数")
    private Integer lastMonthCarNum;

    /**
     * 规模系数
     */
    @ApiModelProperty("规模系数")
    private Double scaleCoefficient;

    /**
     * 年月
     */
    @ApiModelProperty("年月")
    private String yearMonth;


    @Override
    public String cacheFormat() {
        return null;
    }
}
