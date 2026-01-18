package io.boot.fast.dao.domain.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author wzg
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CompanyTrainingAuditDto {
    @ApiModelProperty("id")
    private Long id;
    @ApiModelProperty("通过/驳回")
    private Boolean result;
    @ApiModelProperty("驳回原因")
    private String remark;
    /**
     * 流程ID
     */
    @ApiModelProperty(value = "流程ID")
    private Long processId;

    /**
     * 流程状态
     */
    @ApiModelProperty(value = "流程状态")
    private Integer processStatus;
}
