package io.boot.fast.services.feign.client;

import io.boot.fast.api.government.ArchivedReportInfoApi;
import io.boot.fast.api.government.TaskErrorBaseExchangeApi;
import io.boot.fast.services.feign.FeignRequestInterceptor;
import org.springframework.cloud.openfeign.FeignClient;

/**
 * @author fjm
 */
@FeignClient(name = "ArchivedReportInfoSupClient", url = "${government.url}", configuration = {FeignRequestInterceptor.class})
public interface ArchivedReportInfoSupClient extends ArchivedReportInfoApi {

}

