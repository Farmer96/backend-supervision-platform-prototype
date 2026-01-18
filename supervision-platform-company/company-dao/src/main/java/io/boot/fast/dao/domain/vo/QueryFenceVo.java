package io.boot.fast.dao.domain.vo;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 多类型查询围栏数据
 */
@Data
public class QueryFenceVo {
    //
    /**
     * 围栏类型
     */
    @ApiModelProperty("围栏类型")
    private String fenceType;
    @ApiModelProperty("围栏类型1")
    private String fenceType1;
    @ApiModelProperty("围栏类型2")
    private String fenceType2;
    @ApiModelProperty("围栏类型3")
    private String fenceType3;
}