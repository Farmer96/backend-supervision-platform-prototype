package io.boot.fast.dao.domain.vo;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 下发在电子围栏数据生成政府任务编号
 */
@Data
public class FenceReportGovVo {
    /**
     * 任务编号
     */
    @ApiModelProperty("任务编号")
    private String TaskCode;
    @ApiModelProperty("任务ID")
    private String Taskid;
}
