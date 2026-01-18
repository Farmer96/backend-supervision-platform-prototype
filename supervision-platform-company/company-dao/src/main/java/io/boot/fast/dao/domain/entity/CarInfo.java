package io.boot.fast.dao.domain.entity;

import io.boot.fast.common.annotation.Excel;
import io.boot.fast.common.domain.entity.BaseEntity;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.persistence.Entity;
import javax.persistence.Table;
import javax.validation.constraints.NotBlank;
import java.time.LocalDateTime;

/**
 * @author qq
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "car_info")
public class CarInfo extends BaseEntity {
    private static final long serialVersionUID = 1L;

    /**
     * 车架号
     */
    @Excel(name = "车架号", type = Excel.Type.IMPORT)
    @NotBlank(message = "车架号不能为空")
    @ApiModelProperty("车架号")
    private String carVin;
    /**
     * 车辆类型
     */
    @Excel(name = "车辆类型", type = Excel.Type.IMPORT)
    @ApiModelProperty("车辆类型,字典car_type")
    private String carType;
    /**
     * 车辆属性
     */
    @Excel(name = "车辆属性", type = Excel.Type.IMPORT)
    @ApiModelProperty("车辆属性")
    private String carParam;
    /**
     * 车辆设备
     */
    @Excel(name = "车辆设备", type = Excel.Type.IMPORT)
    @ApiModelProperty("车辆设备")
    private String carService;

    /**
     * 车辆型号
     */
    @Excel(name = "车辆型号", type = Excel.Type.IMPORT)
    @ApiModelProperty("车辆型号")
    private String carModel;
    /**
     * 合规状态 0 异常 1 合规
     */
    private Integer complianceStatus;
    /**
     * 用户协议
     */
    @ApiModelProperty("用户协议")
    private String licenseStatus;
    /**
     * 车辆监管插件,为空为未知
     */
    @ApiModelProperty("车辆监管插件")
    private String regulatoryPlugin;
    /**
     * 备注
     */
    @ApiModelProperty("备注")
    private String remark;
    /**
     * 收集状态,0:关闭,1:开启
     */
    @ApiModelProperty("收集状态,0:关闭,1:开启")
    private Integer collectStatus;
    /**
     * 车辆硬件配置
     */
    @ApiModelProperty("车辆硬件配置")
    private String carHardwareConfig;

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

    @ApiModelProperty("记录最后一次关闭是否是政府操作")
    private Integer lastClose;

    @ApiModelProperty("记录最后一次政府操作关闭时间")
    private LocalDateTime lastCloseTime;

    public CarInfo() {

    }

    @Override
    public String cacheFormat() {
        return null;
    }
}
