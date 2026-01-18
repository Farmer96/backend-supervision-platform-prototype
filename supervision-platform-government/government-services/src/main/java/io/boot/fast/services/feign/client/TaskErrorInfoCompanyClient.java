package io.boot.fast.services.feign.client;

import io.boot.fast.api.company.TaskErrorInfoCompanyApi;
import io.boot.fast.services.feign.FeignRequestInterceptor;
import org.springframework.cloud.openfeign.FeignClient;

@FeignClient(name = "TaskErrorInfoCompanyClient", url = "/", configuration = {FeignRequestInterceptor.class})
public interface TaskErrorInfoCompanyClient extends TaskErrorInfoCompanyApi {
}
