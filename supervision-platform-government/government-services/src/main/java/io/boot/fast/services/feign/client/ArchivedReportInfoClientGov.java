package io.boot.fast.services.feign.client;

import io.boot.fast.api.government.ArchivedReportInfoApi;
import io.boot.fast.api.government.TaskErrorFeedbackApi;
import io.boot.fast.services.feign.FeignRequestInterceptor;
import org.springframework.cloud.openfeign.FeignClient;

/**
 * @author fjm
 */
@FeignClient(name = "ArchivedReportInfoClientGov", url = "/", configuration = {FeignRequestInterceptor.class})
public interface ArchivedReportInfoClientGov extends ArchivedReportInfoApi {
}
