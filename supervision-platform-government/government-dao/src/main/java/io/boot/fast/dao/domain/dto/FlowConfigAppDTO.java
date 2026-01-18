package io.boot.fast.dao.domain.dto;

import lombok.Data;
import javax.validation.constraints.NotBlank;
import java.util.List;

@Data
public class FlowConfigAppDTO {
    private Long id;

    @NotBlank(message = "应用类型不能为空")
    private String typeCode;

    private String typeName;
    private Integer sort;
    private String remarks;

    /**
     * 是否已配置 0:未配置 1：已配置
     */
    private Integer configured;

    // 节点配置
    private List<FlowConfigNodeDTO> nodeList;
}