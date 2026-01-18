package io.boot.fast.web.controller.exchange;

import io.boot.fast.api.company.ServerVerifyApi;
import io.boot.fast.common.annotation.NoAuthRequited;
import io.boot.fast.common.domain.R;
import io.boot.fast.framework.web.controller.BaseController;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author qq
 */
@RestController
public class ServerVerifyExchangeController extends BaseController implements ServerVerifyApi {

    @Override
    @NoAuthRequited
    public R<Boolean> serverVerify() {
        return R.success(true);
    }
}
