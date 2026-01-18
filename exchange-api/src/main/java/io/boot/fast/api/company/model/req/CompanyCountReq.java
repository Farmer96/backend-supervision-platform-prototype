package io.boot.fast.api.company.model.req;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author wzg
 */
@Data
public class CompanyCountReq {

    /**
     * 合规技术数量
     */
    @ApiModelProperty(value = "合规技术数量")
    private Integer techCount;

    /**
     * 合规业务数量
     */
    @ApiModelProperty(value = "合规业务数量")
    private Integer businessCount;

    /**
     * 违规数量
     */
    @ApiModelProperty(value = "违规数量")
    private Integer violationCount;

    /**
     * 问题数量
     */
    @ApiModelProperty(value = "问题数量")
    private Integer problemCount;

}
