package io.boot.fast.services.feign.client;
import org.springframework.cloud.openfeign.FeignClient;
import io.boot.fast.api.government.TaskRunCompleteApi;
import io.boot.fast.services.feign.FeignRequestInterceptor;

@FeignClient(name = "TaskRunCompleteClient", url = "${government.url}", configuration = {FeignRequestInterceptor.class})
public interface TaskRunCompleteClient extends TaskRunCompleteApi{

}
