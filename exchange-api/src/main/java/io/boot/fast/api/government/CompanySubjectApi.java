package io.boot.fast.api.government;

import io.boot.fast.api.government.model.res.CompanySubjectRes;
import io.boot.fast.common.domain.R;
import io.swagger.annotations.ApiOperation;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

public interface CompanySubjectApi {

    /**
     * 企业课题上传更新
     *
     * @param res 查询实体
     * @return
     */
    @PostMapping("/business/companySubject/subjectPush")
    @ApiOperation("企业课题上传更新")
    R<Boolean> subjectPush(@Validated @RequestBody CompanySubjectRes res);
}
