package io.boot.fast.services.feign.client;

import io.boot.fast.api.government.FlowProcessApi;
import io.boot.fast.services.feign.FeignRequestInterceptor;
import org.springframework.cloud.openfeign.FeignClient;

@FeignClient(name = "FlowProcessClient", url = "${government.url}", configuration = {FeignRequestInterceptor.class})
public interface FlowProcessClient extends FlowProcessApi {
}
