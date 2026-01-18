package io.boot.fast.services.feign.client;

import io.boot.fast.api.government.CompanyTrainingApi;
import io.boot.fast.services.feign.FeignRequestInterceptor;
import org.springframework.cloud.openfeign.FeignClient;

@FeignClient(name = "CompanyTrainingClient", url = "${government.url}", configuration = {FeignRequestInterceptor.class})
public interface CompanyTrainingClient extends CompanyTrainingApi {

}
