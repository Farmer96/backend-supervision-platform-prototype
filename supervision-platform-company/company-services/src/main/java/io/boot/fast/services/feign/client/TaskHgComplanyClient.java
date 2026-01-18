package io.boot.fast.services.feign.client;
import io.boot.fast.services.feign.FeignRequestInterceptor;
import io.boot.fast.api.government.TaskHgComplanyApi;
import org.springframework.cloud.openfeign.FeignClient;


@FeignClient(name = "TaskHgComplanyClient", url = "${government.url}", configuration = {FeignRequestInterceptor.class})
public interface TaskHgComplanyClient extends TaskHgComplanyApi {

}
