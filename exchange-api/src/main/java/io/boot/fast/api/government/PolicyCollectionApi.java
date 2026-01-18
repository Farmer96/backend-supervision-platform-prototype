package io.boot.fast.api.government;

import io.boot.fast.api.government.model.res.PolicyCollectionRes;
import io.boot.fast.common.domain.R;
import io.swagger.annotations.ApiOperation;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

public interface PolicyCollectionApi {

    /**
     * 政策收集上传更新
     *
     * @param body 查询实体
     * @return
     */
    @PostMapping("/business/policyCollection/collectionPush")
    @ApiOperation("政策收集上传更新")
    R<Boolean> collectionPush(@Validated @RequestBody PolicyCollectionRes body);
}
