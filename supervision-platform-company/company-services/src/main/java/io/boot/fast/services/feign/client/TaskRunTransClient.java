package io.boot.fast.services.feign.client;

import org.springframework.cloud.openfeign.FeignClient;
import io.boot.fast.api.government.TaskRunTransApi;
import io.boot.fast.services.feign.FeignRequestInterceptor;

@FeignClient(name = "TaskRunTransClient", url = "${government.url}", configuration = {FeignRequestInterceptor.class})
public interface TaskRunTransClient extends TaskRunTransApi {

}
