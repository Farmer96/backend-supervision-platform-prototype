package io.boot.fast.services.feign.client;

import io.boot.fast.api.government.TaskErrorReviewApi;
import io.boot.fast.services.feign.FeignRequestInterceptor;
import org.springframework.cloud.openfeign.FeignClient;

/**
 * @author qq
 */
@FeignClient(name = "TaskErrorReviewClientSup", url = "${company.url}", configuration = {FeignRequestInterceptor.class})
public interface TaskErrorReviewClientSup extends TaskErrorReviewApi {
}
