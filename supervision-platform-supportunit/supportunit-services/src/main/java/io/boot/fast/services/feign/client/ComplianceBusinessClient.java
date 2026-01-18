package io.boot.fast.services.feign.client;
import org.springframework.cloud.openfeign.FeignClient;
import io.boot.fast.api.government.ComplianceBusinessApi;
import io.boot.fast.services.feign.FeignRequestInterceptor;

@FeignClient(name = "ComplianceBusinessClient", url = "${government.url}", configuration = {FeignRequestInterceptor.class})
public interface ComplianceBusinessClient extends ComplianceBusinessApi{

}
