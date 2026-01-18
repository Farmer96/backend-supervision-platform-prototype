package io.boot.fast.services.feign.client;

import io.boot.fast.api.government.TaskRunCarInfoApi;
import io.boot.fast.services.feign.FeignRequestInterceptor;
import org.springframework.cloud.openfeign.FeignClient;

/**
 * @author qq
 */
@FeignClient(name = "TaskRunCarInfoClient", url = "${government.url}", configuration = {FeignRequestInterceptor.class})
public interface TaskRunCarInfoClient extends TaskRunCarInfoApi {

}

