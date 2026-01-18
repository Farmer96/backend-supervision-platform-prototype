package io.boot.fast.services.feign.client;

import io.boot.fast.api.government.TaskErrorBaseApi;
import io.boot.fast.services.feign.FeignRequestInterceptor;
import org.springframework.cloud.openfeign.FeignClient;

/**
 * @author qq
 */
@FeignClient(name = "TaskErrorBaseClientGovern", url = "/", configuration = {FeignRequestInterceptor.class})
public interface TaskErrorBaseClientGovern extends TaskErrorBaseApi {
}
