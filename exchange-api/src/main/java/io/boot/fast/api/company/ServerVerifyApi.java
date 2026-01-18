package io.boot.fast.api.company;

import io.boot.fast.common.domain.R;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * @author qq
 */
public interface ServerVerifyApi {

    /**
     * 企业验证
     */
    @GetMapping("/exchange/company/server-verify")
    R<Boolean> serverVerify();
}
