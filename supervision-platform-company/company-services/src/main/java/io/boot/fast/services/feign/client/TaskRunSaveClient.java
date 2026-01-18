package io.boot.fast.services.feign.client;
import org.springframework.cloud.openfeign.FeignClient;
import io.boot.fast.api.government.TaskRunSaveApi;
import io.boot.fast.services.feign.FeignRequestInterceptor;

@FeignClient(name = "TaskRunSaveClient", url = "${government.url}", configuration = {FeignRequestInterceptor.class})
public interface TaskRunSaveClient  extends TaskRunSaveApi {

}
