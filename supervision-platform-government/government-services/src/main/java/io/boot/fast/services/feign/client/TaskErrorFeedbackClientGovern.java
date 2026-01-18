package io.boot.fast.services.feign.client;

import io.boot.fast.api.government.TaskErrorFeedbackApi;
import io.boot.fast.services.feign.FeignRequestInterceptor;
import org.springframework.cloud.openfeign.FeignClient;

/**
 * @author qq
 */
@FeignClient(name = "TaskErrorFeedbackClientGovern", url = "/", configuration = {FeignRequestInterceptor.class})
public interface TaskErrorFeedbackClientGovern extends TaskErrorFeedbackApi {
}
