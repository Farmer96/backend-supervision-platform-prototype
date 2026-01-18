package io.boot.fast.services.feign.client;

import org.springframework.cloud.openfeign.FeignClient;
import io.boot.fast.api.government.ComplianceTechnologyApi;
import io.boot.fast.services.feign.FeignRequestInterceptor;

@FeignClient(name = "ComplianceTechnologyClient", url = "${government.url}", configuration = {FeignRequestInterceptor.class})
public interface ComplianceTechnologyClient extends ComplianceTechnologyApi{

}
