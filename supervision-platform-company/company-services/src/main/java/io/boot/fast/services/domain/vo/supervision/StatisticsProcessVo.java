package io.boot.fast.services.domain.vo.supervision;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * 处理记录
 *
 * @author qq
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class StatisticsProcessVo {
    @ApiModelProperty("已处理")
    private List<Count> processed;
    @ApiModelProperty("未处理")
    private List<Count> unprocessed;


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
