package io.boot.fast.services.feign.client;

import io.boot.fast.api.company.TaskHgComplanyApi;
import io.boot.fast.services.feign.FeignRequestInterceptor;
import org.springframework.cloud.openfeign.FeignClient;

@FeignClient(name = "TaskHgComplanyComClient", url = "/", configuration = {FeignRequestInterceptor.class})
public interface TaskHgComplanyComClient extends TaskHgComplanyApi {

}
