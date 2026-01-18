package io.boot.fast.dao.domain.dto;

import javax.validation.constraints.NotNull;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;

import io.boot.fast.common.utils.validation.UpdateGroup;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class BusinessTaskInfoDto {
    /**
     * 主键ID
     */
    @ApiModelProperty(value = "主键ID")
    private Long id;

    /**
     * 业务编号
     */
    @ApiModelProperty(value = "业务编号")
    private String businessCode;

    /**
     * 业务名称
     */
    @ApiModelProperty(value = "业务名称")
    private String businessName;

    /**
     * 任务编码
     */
    @ApiModelProperty(value = "任务编码")
    private String taskCode;

    /**
     * 任务名称
     */
    @ApiModelProperty(value = "任务名称")
    private String taskName;

    /**
     * 任务类型
     */
    @ApiModelProperty(value = "任务类型")
    private String taskType;

    /**
     * 任务开始时间
     */
    @ApiModelProperty(value = "任务开始时间")
    private String taskStart;

    /**
     * 任务结束时间
     */
    @ApiModelProperty(value = "任务结束时间")
    private String taskEnd;
}
