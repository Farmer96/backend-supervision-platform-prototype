package io.boot.fast.services.feign.client;

import io.boot.fast.api.supportunit.CompanyTrainingApi;
import io.boot.fast.services.feign.FeignRequestInterceptor;
import org.springframework.cloud.openfeign.FeignClient;

/**
 * @author qq
 */
@FeignClient(name = "CompanyTrainingApprovalNotifyClient", url = "/", configuration = {FeignRequestInterceptor.class})
public interface CompanyTrainingApprovalNotifyClient extends CompanyTrainingApi {
}
