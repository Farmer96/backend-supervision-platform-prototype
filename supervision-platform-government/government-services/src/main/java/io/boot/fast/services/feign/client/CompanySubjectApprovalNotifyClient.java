package io.boot.fast.services.feign.client;

import io.boot.fast.api.supportunit.CompanySubjectApi;
import io.boot.fast.services.feign.FeignRequestInterceptor;
import org.springframework.cloud.openfeign.FeignClient;

/**
 * @author wzg
 */
@FeignClient(name = "CompanySubjectApprovalNotifyClient", url = "/", configuration = {FeignRequestInterceptor.class})
public interface CompanySubjectApprovalNotifyClient extends CompanySubjectApi {
}
