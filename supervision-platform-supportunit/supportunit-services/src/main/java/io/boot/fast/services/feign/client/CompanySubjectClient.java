package io.boot.fast.services.feign.client;

import io.boot.fast.api.government.CompanySubjectApi;
import io.boot.fast.services.feign.FeignRequestInterceptor;
import org.springframework.cloud.openfeign.FeignClient;

@FeignClient(name = "CompanySubjectClient", url = "${government.url}", configuration = {FeignRequestInterceptor.class})
public interface CompanySubjectClient extends CompanySubjectApi {

}
