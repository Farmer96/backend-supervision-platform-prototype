package io.boot.fast.services.feign.client;

import io.boot.fast.api.company.CarListApi;
import io.boot.fast.services.feign.FeignRequestInterceptor;
import org.springframework.cloud.openfeign.FeignClient;

/**
 * @author qq
 */
@FeignClient(name = "CarListClient", url = "/", configuration = {FeignRequestInterceptor.class})
public interface CarListClient extends CarListApi {
}
