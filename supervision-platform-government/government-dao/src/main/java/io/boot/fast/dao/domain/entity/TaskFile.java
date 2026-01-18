package io.boot.fast.dao.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import io.boot.fast.common.domain.entity.BaseEntity;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.persistence.Entity;
import javax.persistence.Table;
import java.io.Serializable;

@ApiModel(description = "采集任务表")
@Table(name = "task_file")
@Data
@EqualsAndHashCode(callSuper = true)
@Entity
public class TaskFile extends BaseEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键ID
     */
    @ApiModelProperty(value = "主键ID")
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 任务ID
     */
    @ApiModelProperty("任务ID")
    private Long taskId;

    /**
     * 任务Code
     */
    @ApiModelProperty("任务Code")
    private String taskCode;

    /**
     * 文件类型
     */
    @ApiModelProperty("文件类型")
    private String fileType;

    /**
     * 文件地址
     */
    @ApiModelProperty("文件地址")
    private String fileAddr;

    /**
     * 文件MD5
     */
    @ApiModelProperty("文件MD5")
    private String fileMd5;

    /**
     * 企业ID
     */
    @ApiModelProperty("企业ID")
    private Long companyId;
    /**
     * 文件说明
     */
    @ApiModelProperty("文件说明")
    private String fileDesc;

    @Override
    public String cacheFormat() {
        return null;
    }
}
