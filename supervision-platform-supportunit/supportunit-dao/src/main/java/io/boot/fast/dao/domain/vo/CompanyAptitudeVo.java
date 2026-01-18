package io.boot.fast.dao.domain.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class CompanyAptitudeVo {
    /*
     *  const data = [
            {
                title: '采集合规资质',
                pending: 10,
                compliant: 20,
                nonCompliant: 5,
            }
        ]
    */
    @ApiModelProperty("资质名称")
    private String title;

    @ApiModelProperty("资质数量")
    private Integer count;

    @ApiModelProperty("本地数量")
    private Integer pending;

    @ApiModelProperty("合规数量")
    private Integer compliant;

    @ApiModelProperty("草稿数量")
    private Integer draftCount;

    @ApiModelProperty("不合规数量")
    private Integer nonCompliant;
}
