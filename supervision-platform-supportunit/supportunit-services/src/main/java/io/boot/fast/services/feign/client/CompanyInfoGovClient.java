package io.boot.fast.services.feign.client;

import io.boot.fast.api.government.CompanyInfoGovApi;
import io.boot.fast.services.feign.FeignRequestInterceptor;
import org.springframework.cloud.openfeign.FeignClient;


@FeignClient(name = "CompanyInfoGovClient", url = "${government.url}", configuration = {FeignRequestInterceptor.class})
public interface CompanyInfoGovClient extends CompanyInfoGovApi {
}
