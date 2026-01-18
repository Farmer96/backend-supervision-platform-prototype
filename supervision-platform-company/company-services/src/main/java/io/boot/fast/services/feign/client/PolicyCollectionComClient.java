package io.boot.fast.services.feign.client;

import io.boot.fast.api.government.PolicyCollectionApi;
import io.boot.fast.services.feign.FeignRequestInterceptor;
import org.springframework.cloud.openfeign.FeignClient;

@FeignClient(name = "PolicyCollectionComClient", url = "${government.url}", configuration = {FeignRequestInterceptor.class})
public interface PolicyCollectionComClient extends PolicyCollectionApi {

}
