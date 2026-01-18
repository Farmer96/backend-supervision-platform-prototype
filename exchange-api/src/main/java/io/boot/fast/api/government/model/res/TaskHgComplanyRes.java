package io.boot.fast.api.government.model.res;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class TaskHgComplanyRes {
    @ApiModelProperty("合规企业编码")
    private String complanyCode;

   @ApiModelProperty("合规企业名称")
    private String complanyName;

    @ApiModelProperty("合规企业状态")
    private String status;

    @ApiModelProperty("合规企业ID")
    private Long complanyId;
}
