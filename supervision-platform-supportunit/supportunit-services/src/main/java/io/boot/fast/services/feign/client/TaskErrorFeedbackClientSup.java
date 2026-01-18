package io.boot.fast.services.feign.client;

import io.boot.fast.api.government.TaskErrorFeedbackApi;
import io.boot.fast.services.feign.FeignRequestInterceptor;
import org.springframework.cloud.openfeign.FeignClient;

/**
 * @author qq
 */
@FeignClient(name = "TaskErrorFeedbackClientSup", url = "${company.url}", configuration = {FeignRequestInterceptor.class})
public interface TaskErrorFeedbackClientSup extends TaskErrorFeedbackApi {
}
