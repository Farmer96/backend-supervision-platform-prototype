package io.boot.fast.services.feign.client;

import io.boot.fast.api.government.TaskInfoApi;
import io.boot.fast.services.feign.FeignRequestInterceptor;
import org.springframework.cloud.openfeign.FeignClient;

@FeignClient(name = "TaskInfoClient", url = "${government.url}", configuration = {FeignRequestInterceptor.class})
public interface TaskInfoClient extends TaskInfoApi {
}
