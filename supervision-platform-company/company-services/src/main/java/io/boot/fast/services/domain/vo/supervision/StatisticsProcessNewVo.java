package io.boot.fast.services.domain.vo.supervision;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 异常处理情况
 *
 * @author qq
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class StatisticsProcessNewVo {
    @ApiModelProperty("已处理")
    private Integer processed;
    @ApiModelProperty("未处理")
    private Integer unprocessed;


}
