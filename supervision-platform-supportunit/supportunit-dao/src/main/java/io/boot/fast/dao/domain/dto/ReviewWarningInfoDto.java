package io.boot.fast.dao.domain.dto;

import java.time.LocalDateTime;
import javax.validation.constraints.NotNull;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import io.boot.fast.common.utils.validation.UpdateGroup;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class ReviewWarningInfoDto {
    /**
     * 主键ID
     */
    @ApiModelProperty(value = "主键ID")
    private Long id;

    /**
     * 审查时间
     */
    @ApiModelProperty(value = "审查时间")
    private LocalDateTime revieTime;

    /**
     * 合作企业编码
     */
    @ApiModelProperty(value = "合作企业编码")
    private String complanyCode;

    /**
     * 合作企业名称
     */
    @ApiModelProperty(value = "合作企业名称")
    private String complanyName;

    /**
     * 审查结果
     */
    @ApiModelProperty(value = "审查结果")
    private String revietstate;

    /**
     * 发现问题
     */
    @ApiModelProperty(value = "发现问题")
    private String problem;

    /**
     * 整改措施
     */
    @ApiModelProperty(value = "整改措施")
    private String correction;

    /**
     * 审查类型
     */
    @ApiModelProperty(value = "审查类型")
    private String reviewType;

    /**
     * 风险等级
     */
    @ApiModelProperty(value = "风险等级")
    private String riskLevel;

    /**
     * 上报状态
     */
    @ApiModelProperty(value = "上报状态")
    private String status;
}
