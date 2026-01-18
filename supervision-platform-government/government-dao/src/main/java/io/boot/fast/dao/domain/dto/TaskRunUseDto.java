package io.boot.fast.dao.domain.dto;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;

import io.boot.fast.common.utils.validation.InsertGroup;
import io.boot.fast.common.utils.validation.UpdateGroup;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class TaskRunUseDto {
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

    
    @ApiModelProperty(value = "车辆vim")
    private String carVim;

    /**
     * 文件路径
     */
    @ApiModelProperty(value = "文件名称")
    private String fileName;

    /**
     * 数据大小
     */
    @ApiModelProperty(value = "数据大小")
    private Integer fileDataSize;

    /**
     * 存储文件的MD5码
     */
    @ApiModelProperty(value = "存储文件的MD5码")
    private String fileDataMd5;

    /**
     * 加密算法名称
     */
    @ApiModelProperty(value = "数据类型")
    private String fileDatType;

    /**
     * 文件类型
     */
    @ApiModelProperty(value = "文件类型")
    private String fileType;

    /**
     * 文件的使用方
     */
    @ApiModelProperty(value = "文件的使用方")
    private String fileUseName;

    /*
     * 数据等级
     */
    @ApiModelProperty(value = "数据等级")
    private String fileGrade;
    /**
     * 文件使用目的
     */
    @ApiModelProperty(value = "文件使用目的")
    private String fileUseContent;

    /**
     * 本次使用环境说明
     */
    @ApiModelProperty(value = "本次使用环境说明")
    private String fileUseEnv;


    @ApiModelProperty(value = "日志数据校验结果")
    private String taskDataValidation;
    /**
     * 企业ID
     */
    @ApiModelProperty("企业ID")
    private Long companyId;
}
