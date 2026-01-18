package io.boot.fast.services.feign.client;

import io.boot.fast.api.government.FlowConfigApi;
import io.boot.fast.services.feign.FeignRequestInterceptor;
import org.springframework.cloud.openfeign.FeignClient;

@FeignClient(name = "FlowCustomConfigCompanyClient", url = "${government.url}", configuration = {FeignRequestInterceptor.class})
public interface FlowCustomConfigCompanyClient extends FlowConfigApi {
}
