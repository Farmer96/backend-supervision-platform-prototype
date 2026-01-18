package io.boot.fast.services.feign.client;

import io.boot.fast.api.company.CompanySwitchApi;
import io.boot.fast.services.feign.FeignRequestInterceptor;
import org.springframework.cloud.openfeign.FeignClient;

/**
 * @author qq
 */
@FeignClient(name = "CompanySwitchClient", url = "/", configuration = {FeignRequestInterceptor.class})
public interface CompanySwitchClient extends CompanySwitchApi {
}
