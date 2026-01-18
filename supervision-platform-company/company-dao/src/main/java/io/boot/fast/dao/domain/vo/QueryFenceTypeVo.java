package io.boot.fast.dao.domain.vo;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class QueryFenceTypeVo {
    /**
     * 围栏类型
     */
    @ApiModelProperty("围栏类型编码")
    private String fenceCode;
    /**
     * 围栏类型
     */
    @ApiModelProperty("围栏类型名称")
    private String fenceName;

    @ApiModelProperty("围栏状态")
    private String fenceStatus;
}
