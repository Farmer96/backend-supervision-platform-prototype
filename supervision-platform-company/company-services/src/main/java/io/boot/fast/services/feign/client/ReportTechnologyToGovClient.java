package io.boot.fast.services.feign.client;

import io.boot.fast.api.company.ReportTechnologyToGovApi;
import io.boot.fast.services.feign.FeignRequestInterceptor;
import org.springframework.cloud.openfeign.FeignClient;

/**
 * @author wzg
 */
@FeignClient(name = "ReportTechnologyToGovClient", url = "${government.url}", configuration = {FeignRequestInterceptor.class})
public interface ReportTechnologyToGovClient extends ReportTechnologyToGovApi {
}
