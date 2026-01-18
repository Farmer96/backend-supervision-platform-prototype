package io.boot.fast.services.domain.vo.supervision;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 监管环节
 *
 * @author qq
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class StatisticsComplianceVo {
    @ApiModelProperty("合规")
    private List<Count> compliance;
    @ApiModelProperty("违规")
    private List<Count> noncompliance;
    @ApiModelProperty("违规已处理")
    private List<Count> processed;


    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Count {
        @ApiModelProperty("统计环节")
        private String item;
        @ApiModelProperty("统计数量")
        private Integer number;
    }
}
