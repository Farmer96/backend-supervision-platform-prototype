package io.boot.fast.dao.domain.vo;

import io.boot.fast.dao.domain.entity.FlowCustomConfig;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

@Data
@EqualsAndHashCode(callSuper = true)
public class FlowCustomConfigVO extends FlowCustomConfig {
    // 应用端列表
    private List<FlowConfigAppVO> appList;

    private Integer allConfigured;
    // 流程类型状态
    private Integer flowTypeStatus;
}