package io.boot.fast.services.feign.client;

import io.boot.fast.api.government.ElectronicFenceApi;
import io.boot.fast.services.feign.FeignRequestInterceptor;
import org.springframework.cloud.openfeign.FeignClient;

@FeignClient(name = "ElectronicFenceClient", url = "${government.url}", configuration = {FeignRequestInterceptor.class})
public interface ElectronicFenceClient extends ElectronicFenceApi {
}
