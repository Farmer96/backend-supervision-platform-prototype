package io.boot.fast.dao.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import io.boot.fast.common.domain.entity.BaseEntity;
import io.boot.fast.common.enums.ProcessStatus;
import io.boot.fast.common.utils.validation.UpdateGroup;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Table;
import javax.persistence.Transient;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.time.LocalDateTime;

@ApiModel(description = "企业技术")
@Table(name = "enterprise_technology")
@Data
@EqualsAndHashCode(callSuper = true)
@Entity
public class EnterpriseTechnology extends BaseEntity {
    /**
     * 主键ID
     */
    @NotNull(message = "主键ID不能为空", groups = {UpdateGroup.class})
    @ApiModelProperty(value = "主键ID")
    @TableId(type = IdType.AUTO)
    private Long id;

    @ApiModelProperty("技术编号")
    private String technologyCode;

    @ApiModelProperty("证书编号")
    private String certCode;

    @NotBlank(message = "技术名称不能为空")
    @ApiModelProperty("技术名称")
    private String techName;

    @ApiModelProperty("类型")
    private String techType;

    @ApiModelProperty("类型名称")
    private String techTypeName;

    @ApiModelProperty("技术证书")
    @Column(columnDefinition = "text")
    private String techCertificate;

    @ApiModelProperty("技术文件")
    private String techFile;

    @ApiModelProperty("上报状态")
    private Integer reportStatus;

    @ApiModelProperty("审核状态")
    private Integer auditStatus;

    @ApiModelProperty("审核时间")
    private LocalDateTime auditTime;

    @ApiModelProperty("上报时间")
    private LocalDateTime reportTime;

    @ApiModelProperty("企业id")
    private Long companyId;

    @ApiModelProperty("企业名称")
    private String companyName;

    @ApiModelProperty("企业编码")
    private String companyCode;

    @ApiModelProperty("流程ID,重新发起时调用")
    private Long processId;

    /**
     * 退回时间
     */
    @ApiModelProperty("退回时间")
    private LocalDateTime returnTime;
    /**
     * 退回原因
     */
    @ApiModelProperty("退回原因")
    private String returnReason;

    @ApiModelProperty("开始时间")
    @TableField(exist = false)
    @Transient
    private LocalDateTime startTime;

    @ApiModelProperty("结束时间")
    @TableField(exist = false)
    @Transient
    private LocalDateTime endTime;

    @ApiModelProperty("审核开始时间")
    @TableField(exist = false)
    @Transient
    private LocalDateTime auditStartTime;

    @ApiModelProperty("审核结束时间")
    @TableField(exist = false)
    @Transient
    private LocalDateTime auditEndTime;

    @Override
    public String cacheFormat() {
        return "";
    }

    public void createBaseInfo() {
        this.setCreateTime(LocalDateTime.now());
        this.setAuditStatus(ProcessStatus.DRAFT.getCode());
        this.setReportStatus(0); // 0未上报，1表示已上报
    }

    public void updateBaseInfo() {
        this.setUpdateTime(LocalDateTime.now());
    }
}