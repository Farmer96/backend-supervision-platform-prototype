
package io.boot.fast.dao.domain.dto;
import io.boot.fast.common.utils.validation.InsertGroup;
import io.boot.fast.common.utils.validation.UpdateGroup;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import java.time.LocalDateTime;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;

@Data
public class TaskRunSaveDto {
    /**
     * 主键ID
     */
    @ApiModelProperty(value = "主键ID")
    private Long id;

    /**
     * 任务编码
     */
    @ApiModelProperty(value = "任务编码")
    private String taskCode;

    @ApiModelProperty(value = "车辆vim")
    private String carVim;


    @ApiModelProperty(value = "文件名称")
    private String storageFileName;

    /**
     * 数据存储的物理或逻辑位置标识
     */
    @ApiModelProperty(value = "数据存储的物理位置")
    private String storageAddr;

    /**
     * 数据被存入存储介质的时间
     */
    @ApiModelProperty(value = "存储介质的时间")
    private LocalDateTime storageTime;

    /**
     * 数据类型:如视频、音频、位置信息等，明确数据的类别
     */
    @ApiModelProperty(value = "数据类型(视频、音频、位置)")
    private String storageDataType;

    /**
     * 数据类型:如视频、音频、位置信息等，明确数据的类别
     */
    @ApiModelProperty(value = "数据类型(视频、音频、位置)")
    private String storageDataContent;

    /**
     * 存储环境
     */
    @ApiModelProperty(value = "存储环境:如SSD、HDD、磁带等，明确存储设备类型。合规云、私有云")
    private String storageDataEnv;

    /**
     * 数据大小
     */
    @ApiModelProperty(value = "数据大小")
    private long storageDataSize;

    /**
     * 存储文件类型 （压缩包，源文件）
     */
    @ApiModelProperty(value = "存储文件类型")
    private String storageFileType;

    /**
     * 存储文件的MD5码
     */
    @ApiModelProperty(value = "存储文件的MD5码")
    private String storageDataMd5;

    /**
     * 存储的类型
     */
    @ApiModelProperty(value = "存储的类型100:车端->云端 101:云端->云端")
    private String storageType;

    /**
     * 操作员
     */
    @ApiModelProperty(value = "操作员")
    private String storageUser;

    @ApiModelProperty(value = "日志数据校验结果")
    private String taskDataValidation;
}