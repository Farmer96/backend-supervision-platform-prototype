package io.boot.fast.services.feign.client;

import io.boot.fast.api.company.CompanyTaskInfoApi;
import io.boot.fast.services.feign.FeignRequestInterceptor;
import org.springframework.cloud.openfeign.FeignClient;

@FeignClient(name = "CompanyTaskInfoClient", url = "/", configuration = {FeignRequestInterceptor.class})
public interface CompanyTaskInfoClient extends CompanyTaskInfoApi {
}
