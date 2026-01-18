package io.boot.fast.services.feign.client;

import io.boot.fast.api.government.PolicyStandardsApi;
import io.boot.fast.services.feign.FeignRequestInterceptor;
import org.springframework.cloud.openfeign.FeignClient;


@FeignClient(name = "PolicyStandardsUnitClient", url = "${government.url}", configuration = {FeignRequestInterceptor.class})
public interface PolicyStandardsUnitClient extends PolicyStandardsApi {
}
