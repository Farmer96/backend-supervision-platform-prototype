package io.boot.fast.services.domain.vo.dashboard;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author qq
 */
@Data
public class BusinessStatisticsVo {
    @ApiModelProperty("采集数据大小(M)")
    private Double sumFetch;
    @ApiModelProperty("处理数据大小(M)")
    private Double sumProcess;
    @ApiModelProperty("存储数据大小(M)")
    private Double sumStore;
    @ApiModelProperty("传输数据大小(M)")
    private Double sumTransport;
    @ApiModelProperty("使用数据大小(M)")
    private Double sumUse;
    @ApiModelProperty("分享数据大小(M)")
    private Double sumShare;
    @ApiModelProperty("出境数据大小(M)")
    private Double sumOutbound;
    @ApiModelProperty("销毁数据大小(M)")
    private Double sumDestroy;
}
