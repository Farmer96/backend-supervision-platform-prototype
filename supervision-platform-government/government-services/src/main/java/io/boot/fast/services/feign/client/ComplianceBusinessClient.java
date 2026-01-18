package io.boot.fast.services.feign.client;

import io.boot.fast.api.supportunit.ComplianceBusinessApi;
import io.boot.fast.services.feign.FeignRequestInterceptor;
import org.springframework.cloud.openfeign.FeignClient;

@FeignClient(name = "ComplianceBusinessClient", url = "/", configuration = {FeignRequestInterceptor.class})
public interface ComplianceBusinessClient extends ComplianceBusinessApi{

}
