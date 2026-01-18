package io.boot.fast.services.feign.client;

import org.springframework.cloud.openfeign.FeignClient;

import io.boot.fast.api.government.TaskRunOutApi;
import io.boot.fast.services.feign.FeignRequestInterceptor;

@FeignClient(name = "TaskRunOutClient", url = "${government.url}", configuration = {FeignRequestInterceptor.class})
public interface TaskRunOutClient extends TaskRunOutApi{

}
