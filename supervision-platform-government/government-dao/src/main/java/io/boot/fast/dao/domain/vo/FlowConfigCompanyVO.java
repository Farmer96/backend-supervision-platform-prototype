package io.boot.fast.dao.domain.vo;

import io.boot.fast.dao.domain.entity.FlowConfigApp;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

@Data
public class FlowConfigCompanyVO  {
    private Long companyId;
    private String companyName;
    private List<FlowConfigNodeVO> nodeList;
}

