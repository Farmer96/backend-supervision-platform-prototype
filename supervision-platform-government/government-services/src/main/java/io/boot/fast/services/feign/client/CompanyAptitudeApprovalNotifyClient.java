package io.boot.fast.services.feign.client;

import io.boot.fast.api.company.CompanyAptitudeApprovalNotifyApi;
import io.boot.fast.services.feign.FeignRequestInterceptor;
import org.springframework.cloud.openfeign.FeignClient;

/**
 * @author qq
 */
@FeignClient(name = "CompanyAptitudeApprovalNotifyClient", url = "/", configuration = {FeignRequestInterceptor.class})
public interface CompanyAptitudeApprovalNotifyClient extends CompanyAptitudeApprovalNotifyApi {
}
