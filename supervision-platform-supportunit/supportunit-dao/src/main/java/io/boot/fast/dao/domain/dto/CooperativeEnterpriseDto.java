package io.boot.fast.dao.domain.dto;

import java.time.LocalDateTime;
import javax.validation.constraints.NotNull;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import io.boot.fast.common.utils.validation.UpdateGroup;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class CooperativeEnterpriseDto {
    /**
     * 主键ID
     */
    @ApiModelProperty(value = "主键ID")
    private Long id;

    /**
     * 合作企业
     */
    @ApiModelProperty(value = "合作企业")
    private String complanyCode;

    /**
     * 企业名称
     */
    @ApiModelProperty(value = "企业名称")
    private String complanyName;

     /**
     * 企业Logo
     */
    @ApiModelProperty(value = "企业Logo")
    private String complanyLogo;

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

    /**
     * 开始时间
     */
    @ApiModelProperty(value = "开始时间")
    private LocalDateTime starttime;

    /**
     * 终止时间
     */
    @ApiModelProperty(value = "终止时间")
    private LocalDateTime endtime;

    /**
     * 合作状态
     */
    @ApiModelProperty(value = "合作状态")
    private Integer status;

    /**
     * 备注
     */
    @ApiModelProperty(value = "备注")
    private String describe;
}
