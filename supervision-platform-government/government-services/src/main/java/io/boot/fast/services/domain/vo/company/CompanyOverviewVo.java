package io.boot.fast.services.domain.vo.company;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author qq
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CompanyOverviewVo {
    @ApiModelProperty("车企数")
    private Integer carTypeNum;
    @ApiModelProperty("服务商数")
    private Integer supportTypeNum;
    @ApiModelProperty("异常企业数")
    private Integer abnormalNum;
}
