package io.boot.fast.services.feign.client;

import io.boot.fast.api.company.EnterpriseStandardApi;
import io.boot.fast.services.feign.FeignRequestInterceptor;
import org.springframework.cloud.openfeign.FeignClient;

@FeignClient(name = "EnterpriseStandardClient", url = "/", configuration = {FeignRequestInterceptor.class})
public interface EnterpriseStandardClient extends EnterpriseStandardApi {
}
