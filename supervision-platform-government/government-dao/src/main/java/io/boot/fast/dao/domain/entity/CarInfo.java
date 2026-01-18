package io.boot.fast.dao.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import io.boot.fast.common.annotation.Excel;
import io.boot.fast.common.domain.entity.BaseEntity;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.persistence.Entity;
import javax.persistence.Table;
import javax.validation.constraints.NotBlank;

/**
 * @author qq
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "car_info")
public class CarInfo extends BaseEntity {
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 车架号
     */
    @Excel(name = "车架号", type = Excel.Type.IMPORT)
    @NotBlank(message = "车架号不能为空")
    private String carVin;
    /**
     * 车辆类型
     */
    @Excel(name = "车辆类型", type = Excel.Type.IMPORT)
    private String carType;
    /**
     * 车辆属性
     */
    @Excel(name = "车辆属性", type = Excel.Type.IMPORT)
    private String carParam;
    /**
     * 车辆设备
     */
    @Excel(name = "车辆设备", type = Excel.Type.IMPORT)
    private String carService;
    /**
     * 车辆型号
     */
    @Excel(name = "车辆型号", type = Excel.Type.IMPORT)
    private String carModel;
    /**
     * 合规状态 0 异常 1 合规
     */
    private Integer complianceStatus;
    /**
     * 用户协议
     */
    private String licenseStatus;
    /**
     * 车辆监管插件,为空为未知
     */
    private String regulatoryPlugin;
    /**
     * 备注
     */
    private String remark;
    /**
     * 企业ID
     */
    @ApiModelProperty(value = "企业ID")
    private Long companyId;
    /**
     * 收集状态,0:关闭,1:开启
     */
    @ApiModelProperty("收集状态,0:关闭,1:开启")
    private Integer collectStatus;

    /**
     * 算法版本
     */
    @ApiModelProperty("算法版本")
    private String carVersionSf;

    /**
     * 加密版本
     */
    @ApiModelProperty("加密版本")
    private String carVersionJm;

    /**
     * 加偏版本
     */
    @ApiModelProperty("加偏版本")
    private String carVersionJp;
    /**
     * 车辆硬件配置
     */
    @ApiModelProperty("车辆硬件配置")
    private String carHardwareConfig;

    @Override
    public String cacheFormat() {
        return null;
    }
}
