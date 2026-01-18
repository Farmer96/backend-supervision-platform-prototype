package io.boot.fast.services.feign.client;

import io.boot.fast.api.government.TaskErrorInfoApi;
import io.boot.fast.services.feign.FeignRequestInterceptor;
import org.springframework.cloud.openfeign.FeignClient;

@FeignClient(name = "TaskErrorInfoClient", url = "${government.url}", configuration = {FeignRequestInterceptor.class})
public interface TaskErrorInfoClient extends TaskErrorInfoApi {
}
