package io.boot.fast.dao.domain.vo;

import com.baomidou.mybatisplus.annotation.TableField;
import io.boot.fast.dao.domain.vo.workflow.CurrentNodeVo;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.persistence.Transient;
import java.time.LocalDateTime;

/**
 * @author qq
 */
@Data
public class AptitudeFlowListVo {

    @ApiModelProperty("资质id")
    private Long id;

    /**
     * 资质文件名称
     */
    @ApiModelProperty("资质文件名称")
    private String aptitudeFileName;
    /**
     * 资质文件地址
     */
    @ApiModelProperty("资质文件地址")
    private String aptitudeFileUrl;

    @ApiModelProperty("资质编码")
    private String aptitudeCode;

    /**
     * 企业类型 字典 {@link io.boot.fast.common.constant.DictTypeConstants#COMPANY_TYPE}
     */
    @ApiModelProperty("企业类型,字典company_type")
    private String companyType;

    @ApiModelProperty("企业类型文本")
    private String companyTypeText;
    /**
     * 企业名称
     */
    @ApiModelProperty("企业名称")
    private String companyName;

    @ApiModelProperty("资质类型 字典aptitude_type")
    private String aptitudeType;

    @ApiModelProperty("资质类型文本")
    private String aptitudeTypeText;

    /**
     * 资质描述
     */
    @ApiModelProperty("资质描述")
    private String aptitudeInfo;

    /**
     * 流程ID
     */
    @ApiModelProperty("流程ID")
    private Long flowProcessId;

    @ApiModelProperty("审核状态:字典:process_status")
    private Integer flowProcessStatus;

    @ApiModelProperty("审核状态文本")
    private String flowProcessStatusText;

    @ApiModelProperty("上报时间")
    private LocalDateTime createTime;

    @ApiModelProperty("审批时间")
    private LocalDateTime aptitudeApprovalTime;

    @ApiModelProperty("审核备注")
    private String aptitudeApprovalRemark;

    /**
     * 当前节点
     */
    @ApiModelProperty("当前审批节点")
    @TableField(exist = false)
    @Transient
    private CurrentNodeVo currentNode;
}
