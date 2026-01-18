package io.boot.fast.services.domain.vo.dashboard;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author qq
 */
@Data
@NoArgsConstructor
public class BusinessOverviewVo {

    @ApiModelProperty("采集公里数(m)")
    private Double mileage;
    @ApiModelProperty("采集车辆")
    private Integer cars;
    @ApiModelProperty("日合规车辆")
    private Integer dayCompliance;
    @ApiModelProperty("月合规车辆")
    private Integer moonCompliance;
    @ApiModelProperty("年合规车辆")
    private Integer yearCompliance;
    @ApiModelProperty("日不合规车辆")
    private Integer dayNoncompliance;
    @ApiModelProperty("月不合规车辆")
    private Integer moonNoncompliance;
    @ApiModelProperty("年不合规车辆")
    private Integer yearNoncompliance;

    @ApiModelProperty("日活")
    private Integer dayCarNum;
    @ApiModelProperty("月活")
    private Integer moonCarNum;
    @ApiModelProperty("年度")
    private Integer yearCarNum;

    @ApiModelProperty("日采集里程")
    private Integer dayMileage;
    @ApiModelProperty("月采集里程")
    private Integer moonMileage;
    @ApiModelProperty("年采集里程")
    private Integer yearMileage;

    @ApiModelProperty("车端")
    private EnvVo carEnv;
    @ApiModelProperty("云端")
    private EnvVo cloudEnv;
    @ApiModelProperty("传输端")
    private EnvVo transportEnv;

    @ApiModelProperty("采集数据大小(M)")
    private Double sumFetch;
    @ApiModelProperty("处理数据大小(M)")
    private Double sumProcess;
    @ApiModelProperty("存储数据大小(M)")
    private Double sumStore;
    @ApiModelProperty("传输数据大小(M)")
    private Double sumTransport;
    @ApiModelProperty("使用数据大小(M)")
    private Double sumUse;
    @ApiModelProperty("分享数据大小(M)")
    private Double sumShare;
    @ApiModelProperty("出境数据大小(M)")
    private Double sumOutbound;
    @ApiModelProperty("销毁数据大小(M)")
    private Double sumDestroy;


    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class EnvVo{
        @ApiModelProperty("异常数")
        private Integer count;
        @ApiModelProperty("合规状态码")
        private String status;
        @ApiModelProperty("合规状态")
        private String statusText;
    }


}
