package io.boot.fast.services.feign.client;

import io.boot.fast.api.government.TaskErrorReviewApi;
import io.boot.fast.services.feign.FeignRequestInterceptor;
import org.springframework.cloud.openfeign.FeignClient;

/**
 * @author qq
 */
@FeignClient(name = "TaskErrorReviewClientGovern", url = "/", configuration = {FeignRequestInterceptor.class})
public interface TaskErrorReviewClientGovern extends TaskErrorReviewApi {
}
