package io.boot.fast.dao.domain.entity;
import javax.persistence.Entity;
import javax.persistence.Table;
import javax.validation.constraints.NotNull;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import javax.validation.constraints.NotBlank;

import io.boot.fast.common.domain.entity.BaseEntity;
import io.boot.fast.common.utils.validation.UpdateGroup;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import java.io.Serializable;
import java.time.LocalDateTime;
import lombok.EqualsAndHashCode;


@ApiModel(description = "反馈信息回复表")
@Table(name = "feedback_reply")
@Data
@EqualsAndHashCode(callSuper = true)
@Entity
public class FeedbackReply extends BaseEntity implements Serializable{
    /**
     * 主键ID
     */
    @NotNull(message = "主键ID不能为空", groups = {UpdateGroup.class})
    @ApiModelProperty(value = "主键ID")
    @TableId(type = IdType.AUTO)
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

    @Override
    public String cacheFormat() {
        return null;
    }
}
