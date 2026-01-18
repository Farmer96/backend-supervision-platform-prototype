package io.boot.fast.services.feign.client;

import io.boot.fast.api.company.ServerVerifyApi;
import io.boot.fast.services.feign.FeignRequestInterceptor;
import org.springframework.cloud.openfeign.FeignClient;

/**
 * @author qq
 */
@FeignClient(name = "ServerVerifyApi", url = "/", configuration = {FeignRequestInterceptor.class})
public interface ServerVerifyClient extends ServerVerifyApi {
}
