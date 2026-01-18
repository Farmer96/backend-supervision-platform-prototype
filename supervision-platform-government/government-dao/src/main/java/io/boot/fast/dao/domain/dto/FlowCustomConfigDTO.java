package io.boot.fast.dao.domain.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.List;

@Data
public class FlowCustomConfigDTO {
    private Long id;

    @NotBlank(message = "流程配置名称不能为空")
    private String flowCustomConfigName;

    @NotNull(message = "流程类型ID不能为空")
    private Long flowTypeId;

    private String flowTypeName;
    private String flowTypeCode;
    private String remarks;
    private Integer status;

    // 应用端配置
    private List<FlowConfigAppDTO> appList;
}