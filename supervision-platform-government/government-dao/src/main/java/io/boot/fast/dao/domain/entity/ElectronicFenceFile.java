package io.boot.fast.dao.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.boot.fast.common.domain.entity.BaseEntity;
import io.boot.fast.common.utils.validation.InsertGroup;
import io.boot.fast.common.utils.validation.UpdateGroup;
import io.boot.fast.dao.JsonbTypeHandler;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.time.LocalDateTime;

/**
 * 电子围栏文件表
 *
 * @TableName electronic_fence_file
 */
@ApiModel(value = "电子围栏文件表")
@TableName(value = "electronic_fence_file", autoResultMap = true)
@Data
@EqualsAndHashCode(callSuper = true)
@Entity
public class ElectronicFenceFile extends BaseEntity {
    /**
     * 主键ID
     */
    @NotNull(message = "id不能为空", groups = {UpdateGroup.class})
    @ApiModelProperty("主键ID")
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 围栏编号
     */
    @NotBlank(message = "围栏编号不能为空", groups = {InsertGroup.class, UpdateGroup.class})
    @ApiModelProperty("围栏编号")
    private String fenceCode;

    /**
     * 文件类型,围栏文件类型:wl_file_type
     */
    @ApiModelProperty("文件类型,围栏文件类型:wl_file_type")
    private Integer fenceFileType;

    /**
     * 文件地址
     */
    @ApiModelProperty("文件地址")
    private String fenceFileAddr;

    /**
     * 文件MD5
     */
    @ApiModelProperty("文件MD5")
    private String fenceFileMd5;

    /**
     * 提交时间
     */
    @ApiModelProperty("提交时间")
    private LocalDateTime fenceCreateTime;

    /**
     * 围栏区域点
     */
    @ApiModelProperty("围栏区域点")
    @TableField(typeHandler = JsonbTypeHandler.class)
    @Column(name = "fenceAreaPoint", columnDefinition = "TEXT")
    private String fenceAreaPoint;
    /**
     * 企业ID
     */
    @ApiModelProperty(value = "企业ID")
    private Long companyId;

    @Override
    public String cacheFormat() {
        return null;
    }
}