package io.boot.fast.api.government.model.req;

import io.boot.fast.api.government.model.res.FlowConfigAppRes;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.util.List;

@Data
public class CompanyFlowConfigSubmitReq {
    @NotNull(message = "流程配置ID不能为空")
    private Long flowConfigId;

    private Long companyId;

    private String companyName;

    private String companyCode;

    private String creator;

    private Long creatorId;

    private List<FlowConfigAppRes> appResList;
}

