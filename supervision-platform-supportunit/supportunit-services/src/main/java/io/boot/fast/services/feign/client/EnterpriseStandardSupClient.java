package io.boot.fast.services.feign.client;


import io.boot.fast.api.government.EnterpriseStandardGovApi;
import io.boot.fast.services.feign.FeignRequestInterceptor;
import org.springframework.cloud.openfeign.FeignClient;

@FeignClient(name = "EnterpriseStandardSupClient", url = "${government.url}", configuration = {FeignRequestInterceptor.class})
public interface EnterpriseStandardSupClient extends EnterpriseStandardGovApi {
}
