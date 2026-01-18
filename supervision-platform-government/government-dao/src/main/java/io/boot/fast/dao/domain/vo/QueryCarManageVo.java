package io.boot.fast.dao.domain.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 查询车辆管理数据
 */
@Data
public class QueryCarManageVo {
    /**
     * 车辆vim码
     */
    @ApiModelProperty("车辆vim码")
    private String carVim;
    /**
     * 围栏编码
     */
    @ApiModelProperty("围栏编码")
    private String electronicFenceCode;
    /**
     * 围栏名称
     */
    @ApiModelProperty("围栏名称")
    private String electronicFenceName;
    /**
     * 采集里程
     */
    @ApiModelProperty("采集里程")
    private BigDecimal collectMileage;
    /**
     * 进入围栏时间
     */
    @ApiModelProperty("进入围栏时间")
    private LocalDateTime createTime;
    /**
     * 车辆状态,车辆异常次数
     */
    @ApiModelProperty("车辆状态,车辆异常次数")
    private Integer errorCount;
    /**
     * 采集状态,0关闭,1开启
     */
    @ApiModelProperty("采集状态,0关闭,1开启")
    private Integer collectStatus;
    /**
     * 用户协议,0已签署
     */
    @ApiModelProperty("用户协议,0已签署")
    private Integer userAgreement;

    /**
     * 车辆类型
     */
    @ApiModelProperty("车辆类型")
    private String carType;
    /**
     * 车辆型号
     */
    @ApiModelProperty("车辆型号")
    private String carParam;

    @ApiModelProperty("车辆型号")
    private String carModel;
    /**
     * 车辆硬件配置
     */
    @ApiModelProperty("车辆硬件配置")
    private String carHardwareConfig;
    /**
     * 车辆监管插件
     */
    @ApiModelProperty("车辆监管插件")
    private String regulatoryPlugin;

    @ApiModelProperty("闲置状态 0闲置中  1采集中")
    private String workStatus;

    @ApiModelProperty("配置围栏列表")
    private Map<String, List<String>> configFenceList;
}
