package io.boot.fast.services.feign.client;

import io.boot.fast.api.company.TaskErrorAppealNotifyApi;
import io.boot.fast.services.feign.FeignRequestInterceptor;
import org.springframework.cloud.openfeign.FeignClient;

/**
 * @author qq
 */
@FeignClient(name = "TaskErrorAppealNotifyClient", url = "/", configuration = {FeignRequestInterceptor.class})
public interface TaskErrorAppealNotifyClient extends TaskErrorAppealNotifyApi {
}
