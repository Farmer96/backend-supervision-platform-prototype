package io.boot.fast.dao.domain.vo;

import io.boot.fast.dao.domain.entity.FlowConfigApp;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

@Data
@EqualsAndHashCode(callSuper = true)
public class FlowConfigAppVO extends FlowConfigApp {
    // 节点列表

    private List<FlowConfigCompanyVO> companyList;
}

