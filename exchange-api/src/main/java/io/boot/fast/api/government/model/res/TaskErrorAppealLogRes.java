package io.boot.fast.api.government.model.res;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 异常数据申诉日志表
 */
@Data
public class TaskErrorAppealLogRes {

    private static final long serialVersionUID = 1L;

    /**
     * 主键ID
     */
    @ApiModelProperty("主键ID")
    private Long id;

    @ApiModelProperty(value = "异常日志id")
    private Long taskErrorBaseId;
    /**
     * {@link io.boot.fast.common.constant.DictTypeConstants#EVENT_APPEAL_STATUS}
     */
    @ApiModelProperty(value = "申诉状态 字典event_appeal_status")
    private String appealStatus;

    @ApiModelProperty(value = "申诉类型 1 企业申诉  2合规申诉")
    private Integer appealType;

    @ApiModelProperty(value = "申诉附件")
    private String appealAttach;

    @ApiModelProperty(value = "申诉描述")
    private String appealDesc;

    @ApiModelProperty(value = "申诉回执")
    private String appealRemark;

    /**
     * 创建时间
     */
    @ApiModelProperty(value = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")  // 这里匹配你的字符串格式
    private LocalDateTime createTime;
}