package io.boot.fast.services.feign.client;

import io.boot.fast.api.government.TaskHgComplanyApi;
import io.boot.fast.services.feign.FeignRequestInterceptor;
import org.springframework.cloud.openfeign.FeignClient;

@FeignClient(name = "BusinessTaskClient", url = "${government.url}", configuration = {FeignRequestInterceptor.class})
public interface BusinessTaskClient extends TaskHgComplanyApi {

}
