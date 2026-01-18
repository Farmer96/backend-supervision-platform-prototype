package io.boot.fast.services.domain.vo.dashboard;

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
@AllArgsConstructor
public class SupervisionStatisticsVo {

    @ApiModelProperty("合规")
    private List<Count> compliance;
    @ApiModelProperty("违规")
    private List<Count> noncompliance;


    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Count {
        @ApiModelProperty("统计条目，例如：按年统计即为年份，2025")
        private String item;
        @ApiModelProperty("统计数量")
        private Integer number;
    }
}
