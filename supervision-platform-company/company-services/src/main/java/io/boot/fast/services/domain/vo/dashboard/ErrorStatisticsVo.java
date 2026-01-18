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
public class ErrorStatisticsVo {
    @ApiModelProperty("异常总数量")
    private Integer total;
    @ApiModelProperty("已处理")
    private Integer processed;
    @ApiModelProperty("未处理")
    private Integer unprocess;

    public ErrorStatisticsVo(Integer total, Integer processed) {
        this.total = total;
        this.processed = processed;
        this.unprocess = total - processed;
    }
}
