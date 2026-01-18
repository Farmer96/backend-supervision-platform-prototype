package io.boot.fast.services.domain.vo.dashboard;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author qq
 */
@Data
@NoArgsConstructor
public class CompanyVo {
    /**
     * 企业唯一 ID
     */
    @ApiModelProperty("企业唯一 ID")
    private Long id;
    /**
     * 企业名称
     */
    @ApiModelProperty("企业名称")
    private String name;
    /**
     * 企业类型（主机厂/地图商等）
     */
    @ApiModelProperty("企业类型（主机厂/地图商等）")
    private String type;

    /**
     * 企业类型（主机厂/地图商等）
     */
    @ApiModelProperty("企业类型")
    private String companyType;

    /**
     * 企业类型（主机厂/地图商等）
     */
    @ApiModelProperty("企业Code")
    private String companyCode;


    /**
     * 合规状态（合规/审核中等）
     */
    @ApiModelProperty("合规状态文本")
    private String status;
    @ApiModelProperty("合规状态code(1 合规)")
    private String statusCode;
    /**
     * 企业信誉评分（0-100）
     */
    @ApiModelProperty("企业信誉评分（0-100）")
    private double score;
}
