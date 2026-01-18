package io.boot.fast.services.feign.client;

import io.boot.fast.api.government.GovCarInfoApi;
import io.boot.fast.services.feign.FeignRequestInterceptor;
import org.springframework.cloud.openfeign.FeignClient;

@FeignClient(name = "GovCarInfoClient", url = "${government.url}", configuration = {FeignRequestInterceptor.class})
public interface GovCarInfoClient extends GovCarInfoApi {
}
