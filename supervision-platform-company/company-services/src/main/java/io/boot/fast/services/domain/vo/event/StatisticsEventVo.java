package io.boot.fast.services.domain.vo.event;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * 异常统计
 *
 * @author qq
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class StatisticsEventVo {
    @ApiModelProperty("异常数量")
    private List<Count> total;
    @ApiModelProperty("处理数量")
    private List<Count> processed;
    @ApiModelProperty("退回数量")
    private List<Count> rejected;


    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Count {
        @ApiModelProperty("统计时间")
        private String item;
        @ApiModelProperty("统计数量")
        private Integer number;

        private static final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MM/dd");

        public Count(LocalDate item, Integer number) {
            this.item = item.format(formatter);
            this.number = number;
        }
    }
}
