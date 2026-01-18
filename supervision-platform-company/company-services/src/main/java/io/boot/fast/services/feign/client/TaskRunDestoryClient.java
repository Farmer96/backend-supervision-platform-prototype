package io.boot.fast.services.feign.client;

import org.springframework.cloud.openfeign.FeignClient;

import io.boot.fast.api.government.TaskRunDestoryApi;
import io.boot.fast.services.feign.FeignRequestInterceptor;

@FeignClient(name = "TaskRunDestoryClient", url = "${government.url}", configuration = {FeignRequestInterceptor.class})
public interface TaskRunDestoryClient extends TaskRunDestoryApi {

}
