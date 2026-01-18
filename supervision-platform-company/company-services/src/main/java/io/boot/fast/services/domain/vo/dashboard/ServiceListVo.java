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
@AllArgsConstructor
public class ServiceListVo {
    @ApiModelProperty("服务商名称")
    private String name;
    @ApiModelProperty("资质（正常/异常）")
    private String aptitudeStatus;
    @ApiModelProperty("信用分")
    private Integer score;

}
