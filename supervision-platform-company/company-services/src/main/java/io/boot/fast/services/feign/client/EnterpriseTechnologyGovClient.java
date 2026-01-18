package io.boot.fast.services.feign.client;

import io.boot.fast.api.government.EnterpriseTechnologyGovApi;
import io.boot.fast.services.feign.FeignRequestInterceptor;
import org.springframework.cloud.openfeign.FeignClient;

@FeignClient(name = "EnterpriseTechnologyGovClient", url = "${government.url}", configuration = {FeignRequestInterceptor.class})
public interface EnterpriseTechnologyGovClient extends EnterpriseTechnologyGovApi {
}
