package io.boot.fast.services.feign.client;

import io.boot.fast.api.supportunit.CooperativeEnterpriseApi;
import io.boot.fast.services.feign.FeignRequestInterceptor;
import org.springframework.cloud.openfeign.FeignClient;

/**
 * @author wzg
 */
@FeignClient(name = "CooperativeEnterpriseClient", url = "${supportUnit.url}", configuration = {FeignRequestInterceptor.class})
public interface CooperativeEnterpriseClient extends CooperativeEnterpriseApi {
}
