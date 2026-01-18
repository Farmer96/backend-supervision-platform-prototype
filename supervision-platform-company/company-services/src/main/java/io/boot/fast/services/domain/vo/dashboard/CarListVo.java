package io.boot.fast.services.domain.vo.dashboard;

import io.boot.fast.common.enums.YesOrNoStatus;
import io.boot.fast.dao.domain.entity.CarInfo;
import io.boot.fast.dao.domain.entity.CompanyInfo;
import io.boot.fast.dao.domain.entity.TaskInfo;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.util.StringUtils;

import java.util.Objects;

/**
 * @author qq
 */
@Data
@NoArgsConstructor
public class CarListVo {
    @ApiModelProperty("车辆vin码")
    private String carVin;
    @ApiModelProperty("车辆型号")
    private String carType;
    @ApiModelProperty("车辆配置")
    private String carParam;
    @ApiModelProperty("采集设备")
    private String carService;
    @ApiModelProperty("车端保密组件")
    private String jmStatus;
    @ApiModelProperty("偏转加密")
    private String jpStatus;
    @ApiModelProperty("脱敏算法")
    private String sfStatus;
    @ApiModelProperty("围栏信息")
    private String fence;
    @ApiModelProperty("围栏个数")
    private Integer fenceCount;
    @ApiModelProperty("运营状态")
    private String workStatus;
    @ApiModelProperty("采集开关")
    private String fetchSwitch;
    @ApiModelProperty("采集里程")
    private Double mileage;
    @ApiModelProperty("存储位置")
    private String storeLocation;
    @ApiModelProperty("采集人员")
    @Deprecated
    private String userName;
    @ApiModelProperty("车辆状态")
    private String carStatus;
    @ApiModelProperty("用户协议")
    private String userLicenseStatus;
    @ApiModelProperty("采集坐标点")
    private String locationPos;
    @ApiModelProperty("异常次数")
    private Integer errorCount;
    /**
     * 车辆监管插件,为空为未知
     */
    private String regulatoryPlugin;

    public CarListVo build(CarInfo carInfo) {
        if (Objects.nonNull(carInfo)) {
            this.carVin = carInfo.getCarVin();
            //车型
            this.carType = carInfo.getCarModel();
            this.carParam = carInfo.getCarParam();
//            this.userLicenseStatus = YesOrNoStatus.fromBool(StringUtils.hasText(carInfo.getLicenseStatus())).getNormalText();
            this.userLicenseStatus = carInfo.getLicenseStatus();
            this.fetchSwitch = YesOrNoStatus.from(carInfo.getCollectStatus()).getSwitchText();
            this.jmStatus = carInfo.getCarVersionJm();
            this.jpStatus = carInfo.getCarVersionJp();
            this.sfStatus = carInfo.getCarVersionSf();
            this.carService = carInfo.getCarService();
        }
        return this;
    }

    public CarListVo build(CompanyInfo companyInfo) {
        if (Objects.nonNull(companyInfo)) {
            //        this.fetchSwitch = YesOrNoStatus.from(companyInfo.getCompanySwitch()).getSwitchText();
            this.storeLocation = companyInfo.getCompanyNode();
        }
        return this;
    }

    public CarListVo build(TaskInfo taskInfo) {
        if (Objects.nonNull(taskInfo)) {
//            this.jmStatus = taskInfo.getCarVersionJm();
//            this.jpStatus = taskInfo.getCarVersionJp();
//            this.sfStatus = taskInfo.getCarVersionSf();
        }
        return this;
    }
}
