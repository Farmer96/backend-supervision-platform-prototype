package io.boot.fast.services.feign.client;

import io.boot.fast.api.government.CompanyInfoGovApi;
import io.boot.fast.services.feign.FeignRequestInterceptor;
import org.springframework.cloud.openfeign.FeignClient;

/**
 * @author wzg
 */
@FeignClient(name = "CompanyInfoClient", url = "${government.url}", configuration = {FeignRequestInterceptor.class})
public interface CompanyInfoClient extends CompanyInfoGovApi {
}
