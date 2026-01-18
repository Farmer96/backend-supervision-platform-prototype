package io.boot.fast.dao.domain.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 多类型查询围栏返回数据
 */
@ApiModel("多类型查询围栏返回数据")
@Data
public class ReqFenceTreeVo {
    /**
     * 围栏ID
     */
    @ApiModelProperty("围栏ID")
    private Integer fenceId;
    /*
     * 围栏类型
     */
    @ApiModelProperty("围栏类型")
    private String fencetype;

    /*
     * 围栏类型名称
     */
    @ApiModelProperty("围栏类型名称")
    private String fenceTypeName;

    /**
     * 围栏编码
     */
    @ApiModelProperty("围栏编码")
    private String fenceCode;
    /**
     * 围栏名称
     */
    @ApiModelProperty("围栏名称")
    private String fenceName;
}