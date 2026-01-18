package io.boot.fast.dao.domain.dto;

import lombok.Data;

import javax.validation.constraints.NotNull;
import java.util.List;

@Data
public class CompanyFlowConfigDTO {

    @NotNull(message = "流程配置ID不能为空")
    private Long flowConfigId;

    @NotNull(message = "应用类型不能为空")
    private String appTypeCode;

    // 节点配置
    private List<FlowConfigNodeDTO> nodeList;
}