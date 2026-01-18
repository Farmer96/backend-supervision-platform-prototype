package io.boot.fast.services.feign.client;

import io.boot.fast.api.company.EnterpriseTechnologyApi;
import io.boot.fast.services.feign.FeignRequestInterceptor;
import org.springframework.cloud.openfeign.FeignClient;

@FeignClient(name = "EnterpriseTechnologyClient", url = "/", configuration = {FeignRequestInterceptor.class})
public interface EnterpriseTechnologyClient extends EnterpriseTechnologyApi {
}
