package io.boot.fast.services.feign.client;

import io.boot.fast.api.company.CompanyElectronicFenceApi;
import io.boot.fast.services.feign.FeignRequestInterceptor;
import org.springframework.cloud.openfeign.FeignClient;

@FeignClient(name = "CompanyElectronicFenceApi", url = "/", configuration = {FeignRequestInterceptor.class})
public interface CompanyElectronicFenceClient extends CompanyElectronicFenceApi {
}
