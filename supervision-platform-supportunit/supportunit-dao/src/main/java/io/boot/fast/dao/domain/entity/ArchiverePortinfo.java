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


@ApiModel(description = "归档报告表")
@Table(name = "archivere_portinfo")
@Data
@EqualsAndHashCode(callSuper = true)
@Entity
public class ArchiverePortinfo extends BaseEntity implements Serializable {
    /**
     * 主键ID
     */
    @NotNull(message = "主键ID不能为空", groups = {UpdateGroup.class})
    @ApiModelProperty(value = "主键ID")
    @TableId(type = IdType.AUTO)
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

    
    @Override
    public String cacheFormat() {
        return null;
    }
}
