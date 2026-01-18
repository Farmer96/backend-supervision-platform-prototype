package io.boot.fast.services.feign.client;

import io.boot.fast.api.supportunit.ComplianceTechnologyApi;
import io.boot.fast.services.feign.FeignRequestInterceptor;
import org.springframework.cloud.openfeign.FeignClient;


@FeignClient(name = "ComplianceTechnologyClient", url = "/", configuration = {FeignRequestInterceptor.class})
public interface ComplianceTechnologyClient extends ComplianceTechnologyApi {

}
