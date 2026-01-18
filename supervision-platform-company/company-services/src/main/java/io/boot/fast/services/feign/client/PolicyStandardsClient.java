package io.boot.fast.services.feign.client;

import io.boot.fast.api.government.PolicyStandardsApi;
import io.boot.fast.services.feign.FeignRequestInterceptor;
import org.springframework.cloud.openfeign.FeignClient;


@FeignClient(name = "PolicyStandardsClient", url = "${government.url}", configuration = {FeignRequestInterceptor.class})
public interface PolicyStandardsClient extends PolicyStandardsApi {
}
