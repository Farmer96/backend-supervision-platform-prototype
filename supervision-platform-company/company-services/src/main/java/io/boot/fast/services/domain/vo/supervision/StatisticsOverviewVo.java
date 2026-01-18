package io.boot.fast.services.domain.vo.supervision;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 记录统计
 *
 * @author qq
 */
@Data
public class StatisticsOverviewVo {
    @ApiModelProperty("采集数据条数")
    private Integer countFetch;
    @ApiModelProperty("处理数据条数")
    private Integer countProcess;
    @ApiModelProperty("存储数据条数")
    private Integer countStore;
    @ApiModelProperty("传输数据条数")
    private Integer countTransport;
    @ApiModelProperty("使用数据条数")
    private Integer countUse;
    @ApiModelProperty("分享数据条数")
    private Integer countShare;
    @ApiModelProperty("出境数据条数")
    private Integer countOutbound;
    @ApiModelProperty("销毁数据条数")
    private Integer countDestroy;

    public StatisticsOverviewVo() {
        this.countFetch = 0;
        this.countProcess = 0;
        this.countStore = 0;
        this.countTransport = 0;
        this.countUse = 0;
        this.countShare = 0;
        this.countOutbound = 0;
        this.countDestroy = 0;
    }
}
