package io.boot.fast.services.feign.client;


import io.boot.fast.api.supportunit.TaskErrorInfoSupportApi;
import io.boot.fast.services.feign.FeignRequestInterceptor;
import org.springframework.cloud.openfeign.FeignClient;

@FeignClient(name = "TaskErrorInfoSupportClient", url = "/", configuration = {FeignRequestInterceptor.class})
public interface TaskErrorInfoSupportClient extends TaskErrorInfoSupportApi {
}
