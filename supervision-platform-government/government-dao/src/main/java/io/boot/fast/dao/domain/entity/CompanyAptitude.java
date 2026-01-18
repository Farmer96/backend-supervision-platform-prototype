package io.boot.fast.dao.domain.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import io.boot.fast.common.domain.entity.BaseEntity;
import io.boot.fast.dao.domain.vo.workflow.FlowProcessVo;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.persistence.Entity;
import javax.persistence.Table;
import javax.persistence.Transient;
import javax.persistence.UniqueConstraint;
import java.time.LocalDateTime;
import java.util.Date;

/**
 * @author qq
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "company_aptitude", uniqueConstraints = {
        @UniqueConstraint(name = "uidx_company_aptitude_company_data", columnNames = {"companyId", "dataId"}),
})
public class CompanyAptitude extends BaseEntity {
    /**
     * 企业id
     */
    private Long companyId;
    /**
     * 企业资质id
     */
    private String dataId;

    /**
     * 资质类型 字典 {@link io.boot.fast.common.constant.DictTypeConstants#APTITUDE_TYPE}
     */
    @ApiModelProperty("资质类型 字典aptitude_type")
    private String aptitudeType;

    @ApiModelProperty("资质编码")
    private String aptitudeCode;

    /**
     * 企业名称
     */
    @ApiModelProperty("企业名称")
    private String companyName;

    /**
     * 企业编码
     */
    @ApiModelProperty("企业编码")
    private String companyCode;

    /**
     * 企业类型 字典 {@link io.boot.fast.common.constant.DictTypeConstants#COMPANY_TYPE}
     */
    private String companyType;

    /**
     * 资质文件名称
     */
    @ApiModelProperty("资质文件名称")
    private String aptitudeFileName;

    /**
     * 资质文件类型
     */
    @ApiModelProperty("资质文件类型")
    private String aptitudeFileType;

    /**
     * 资质文件地址
     */
    @ApiModelProperty("资质文件地址")
    private String aptitudeFileUrl;
    /**
     * 资质描述
     */
    @ApiModelProperty("资质描述")
    private String aptitudeInfo;
    /**
     * 资质有效期起
     */
    @ApiModelProperty("资质有效期起")
    private Date aptitudeStartTime;
    /**
     * 资质有效期止
     */
    @ApiModelProperty("资质有效期止")
    private Date aptitudeEndTime;

    /**
     * 审核状态 字典 {@link io.boot.fast.common.constant.DictTypeConstants#APTITUDE_APPROVAL_STATUS}
     */
    @ApiModelProperty("审核状态，字典aptitude_approval_status")
    private String aptitudeApprovalStatus;

    @ApiModelProperty("审核时间")
    private LocalDateTime aptitudeApprovalTime;

    @ApiModelProperty("审核备注")
    private String aptitudeApprovalRemark;

    /**
     * 流程ID
     */
    @ApiModelProperty("流程ID")
    private Long flowProcessId;

    /**
     * 流程状态
     * {@link io.boot.fast.common.enums.FlowProcessStatusEnum}
     * {@link io.boot.fast.common.constant.DictTypeConstants#PROCESS_STATUS}
     */
    @ApiModelProperty("流程状态:字典:process_status")
    private Integer flowProcessStatus;

    /**
     * 流程日志
     */
    @Transient
    @TableField(exist = false)
    @ApiModelProperty(value = "流程日志")
    private FlowProcessVo flowProcessVo;

    @Override
    public String cacheFormat() {
        return null;
    }
}
