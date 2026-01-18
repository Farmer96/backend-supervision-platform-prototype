package io.boot.fast.services.feign.client;

import io.boot.fast.api.government.TaskErrorBaseExchangeApi;
import io.boot.fast.services.feign.FeignRequestInterceptor;
import org.springframework.cloud.openfeign.FeignClient;

/**
 * @author qq
 */
@FeignClient(name = "TaskErrorBaseClient", url = "${government.url}", configuration = {FeignRequestInterceptor.class})
public interface TaskErrorBaseExchangeSupClient extends TaskErrorBaseExchangeApi {

}

