package io.boot.fast.api.government.model.res;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class FlowCustomConfigRes {
    private Long id;
    private String flowCustomConfigName;
    private Long flowTypeId;
    private String flowTypeName;
    private String flowTypeCode;
    private String remarks;
    private Integer status;
    private LocalDateTime createTime;
    /**
     * 汇总是否已配置 0:未配置 1：已配置
     * 只要有一个应用端已配置，就返回1
     */
    private Integer allConfigured;
    // 应用端列表
    private List<FlowConfigAppRes> appList;
}
