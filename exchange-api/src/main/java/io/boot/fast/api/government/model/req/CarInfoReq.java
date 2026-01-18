package io.boot.fast.api.government.model.req;

import io.boot.fast.common.annotation.Excel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;

@Data
public class CarInfoReq {
    /**
     * 车架号
     */
    @ApiModelProperty("车架号")
    @NotBlank(message = "车架号不能为空")
    private String carVin;
    /**
     * 车辆类型
     */
    @ApiModelProperty("车辆类型")
    private String carType;
    /**
     * 车辆属性
     */
    @ApiModelProperty("车辆属性")
    private String carParam;
    /**
     * 车辆设备
     */
    @ApiModelProperty("车辆设备")
    private String carService;
    /**
     * 车辆型号
     */
    @ApiModelProperty("车辆型号")
    private String carModel;
    /**
     * 合规状态 0 异常 1 合规
     */
    @ApiModelProperty("合规状态 0 异常 1 合规")
    private Integer complianceStatus;
    /**
     * 用户协议
     */
    @ApiModelProperty("用户协议")
    private String licenseStatus;
    /**
     * 车辆监管插件,为空为未知
     */
    @ApiModelProperty("车辆监管插件,为空为未知")
    private String regulatoryPlugin;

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
     * 备注
     */
    @ApiModelProperty("备注")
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
     * 车辆硬件配置
     */
    @ApiModelProperty("车辆硬件配置")
    private String carHardwareConfig;
}
