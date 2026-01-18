package io.boot.fast.dao.domain.dto;

import javax.validation.constraints.NotNull;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;

import io.boot.fast.common.utils.validation.UpdateGroup;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class FeedbackReplyDto {
    /**
     * 主键ID
     */
    @ApiModelProperty(value = "主键ID")
    private Long id;

    /**
     * 问题编号
     */
    @ApiModelProperty(value = "问题编号")
    private String problemCode;

    /**
     * 回复内容
     */
    @ApiModelProperty(value = "回复内容")
    private String feedbackreply;

    /**
     * 用户名
     */
    @ApiModelProperty(value = "用户名")
    private String username;
}
