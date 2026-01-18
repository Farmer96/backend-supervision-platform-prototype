package io.boot.fast.api.government.model.res;


import lombok.Data;
import java.util.List;

@Data
public class FlowConfigAppRes {
    private Long id;
    private String typeCode;
    private String typeName;
    private Integer sort;
    private String remarks;

    /**
     * 是否已配置 0:未配置 1：已配置
     */
    private Integer configured;
    // 节点列表
    private List<FlowConfigNodeRes> nodeList;
}