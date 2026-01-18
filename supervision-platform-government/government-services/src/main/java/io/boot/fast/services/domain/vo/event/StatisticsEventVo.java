package io.boot.fast.services.domain.vo.event;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 异常记录
 *
 * @author qq
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class StatisticsEventVo {
    @ApiModelProperty("异常个数")
    private List<Count> total;
    @ApiModelProperty("申述个数")
    private List<Count> appealed;
    @ApiModelProperty("处理个数")
    private List<Count> processed;


    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Count {
        @ApiModelProperty("统计时间x月")
        private String item;
        @ApiModelProperty("统计数量")
        private Integer number;

    }
}
