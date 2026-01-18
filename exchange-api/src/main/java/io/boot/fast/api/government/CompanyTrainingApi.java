package io.boot.fast.api.government;

import io.boot.fast.api.government.model.res.CompanyTrainingRes;
import io.boot.fast.common.domain.R;
import io.swagger.annotations.ApiOperation;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

public interface CompanyTrainingApi {

    /**
     * 企业培训上传更新
     *
     * @param res 查询实体
     * @return
     */
    @PostMapping("/business/companyTraining/trainingPush")
    @ApiOperation("企业培训上传更新")
    R<Boolean> trainingPush(@Validated @RequestBody CompanyTrainingRes res);
}
