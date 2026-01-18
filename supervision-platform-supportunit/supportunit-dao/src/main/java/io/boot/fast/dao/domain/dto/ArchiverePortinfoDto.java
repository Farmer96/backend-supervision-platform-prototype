package io.boot.fast.dao.domain.dto;

import javax.validation.constraints.NotNull;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;

import io.boot.fast.common.utils.validation.UpdateGroup;
import io.swagger.annotations.ApiModelProperty;
import io.swagger.annotations.ApiModel;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@ApiModel("归档报告表提交参数")
public class ArchiverePortinfoDto {
    /**
     * 主键ID
     */
    @ApiModelProperty(value = "主键ID")
    private Long id;

    /**
     * 报告类型
     */
    @ApiModelProperty(value = "报告类型")
    private String reportType;

    /**
     * 报告类型名称
     */
    @ApiModelProperty(value = "报告类型名称")
    private String reportTypeName;

    /**
     * 合作企业
     */
    @ApiModelProperty(value = "合作企业")
    private String complanyCode;

    /**
     * 合作企业名称
     */
    @ApiModelProperty(value = "合作企业名称")
    private String complanyName;

    /**
     * 审查时间
     */
    @ApiModelProperty(value = "审查时间")
    private LocalDateTime revieTime;

    /**
     * 归档日期
     */
    @ApiModelProperty(value = "归档日期")
    private LocalDateTime archiveTime;

    /**
     * 报告文件
     */
    @ApiModelProperty(value = "报告文件")
    private String archiveFile;

}
