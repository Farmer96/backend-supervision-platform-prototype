package io.boot.fast.services.domain.vo.dashboard;

import io.boot.fast.api.government.model.res.CompanyListRes;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author qq
 */
@Data
@NoArgsConstructor
public class CompanyOverviewVo {
    @ApiModelProperty("资质情况码 0 异常 1 正常")
    private String status;
    @ApiModelProperty("资质情况")
    private String statusText;
    @ApiModelProperty("信用分数")
    private double companyScore;
    @ApiModelProperty("资质列表")
    List<Aptitude> aptitudes;
    @ApiModelProperty("合作商列表")
    List<CompanyListRes> companyList;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Aptitude {
        @ApiModelProperty("资质名称")
        private String aptitudeFileName;
        @ApiModelProperty("资质类型码")
        private String aptitude;
        @ApiModelProperty("资质类型")
        private String aptitudeText;
        @ApiModelProperty("资质描述")
        private String aptitudeInfo;
    }
}
