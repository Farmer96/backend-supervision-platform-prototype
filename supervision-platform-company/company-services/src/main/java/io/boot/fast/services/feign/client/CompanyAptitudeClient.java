package io.boot.fast.services.feign.client;

import io.boot.fast.api.government.CompanyAptitudeApi;
import io.boot.fast.services.feign.FeignRequestInterceptor;
import org.springframework.cloud.openfeign.FeignClient;

/**
 * @author qq
 */
@FeignClient(name = "CompanyAptitudeClient", url = "${government.url}", configuration = {FeignRequestInterceptor.class})
public interface CompanyAptitudeClient extends CompanyAptitudeApi {
}
