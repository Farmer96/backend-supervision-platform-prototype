package io.boot.fast.services.feign.client;

import io.boot.fast.api.company.CooperativeEnterpriseApplyApi;
import io.boot.fast.services.feign.FeignRequestInterceptor;
import org.springframework.cloud.openfeign.FeignClient;

/**
 * @author qq
 */
@FeignClient(name = "CooperativeEnterpriseApplyClientSup", url = "${company.url}", configuration = {FeignRequestInterceptor.class})
public interface CooperativeEnterpriseApplyClientSup extends CooperativeEnterpriseApplyApi {
}
