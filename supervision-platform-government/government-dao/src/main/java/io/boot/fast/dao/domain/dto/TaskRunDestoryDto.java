package io.boot.fast.dao.domain.dto;
import java.time.LocalDateTime;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;

import io.boot.fast.common.utils.validation.InsertGroup;
import io.boot.fast.common.utils.validation.UpdateGroup;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class TaskRunDestoryDto {
    /**
     * 主键ID
     */
    @ApiModelProperty(value = "主键ID")
    private Long id;
    /**
     * 子任务编码
     */
    @ApiModelProperty(value = "子任务编码")
    private String taskCode;

    /**
     * 数据大小
     */
    @ApiModelProperty(value = "数据大小")
    private Integer destoryDataSize;

    /**
     * 数据类型
     */
    @ApiModelProperty(value = "数据类型")
    private String destoryDataType;

    /**
     * 存储文件的MD5码
     */
    @ApiModelProperty(value = "存储文件的MD5码")
    private String destoryDataMd5;

    /**
     * 文件类型
     */
    @ApiModelProperty(value = "文件类型")
    private String destoryFileType;

    /**
     * 文件列表
     */
    @ApiModelProperty(value = "文件列表")
    private String destoryFileList;

    /**
     * 销毁文件环境
     */
    @ApiModelProperty(value = "销毁文件环境")
    private String destoryEnvInfo;

    /**
     * 销毁人
     */
    @ApiModelProperty(value = "销毁人")
    private String destoryUsename;


    /**
     * 销毁原因
     */
    @ApiModelProperty(value = "销毁原因")
    private String destoryCause;

    /**
     * 销毁时间
     */
    @ApiModelProperty(value = "销毁时间")
    private LocalDateTime destoryTime;
    /**
     * 数据等级
     */
    @ApiModelProperty(value = "数据等级")
    private String destoryDataGrade;

    @ApiModelProperty(value = "日志数据校验结果")
    private String taskDataValidation;
    /**
     * 企业ID
     */
    @ApiModelProperty("企业ID")
    private Long companyId;

}
