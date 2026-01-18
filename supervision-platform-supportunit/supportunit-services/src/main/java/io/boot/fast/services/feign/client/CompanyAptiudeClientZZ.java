package io.boot.fast.services.feign.client;
import org.springframework.cloud.openfeign.FeignClient;
import io.boot.fast.api.government.CompanyAptiudeZZApi;
import io.boot.fast.services.feign.FeignRequestInterceptor;

@FeignClient(name = "CompanyAptiudeClientZZ", url = "${government.url}", configuration = {FeignRequestInterceptor.class})
public interface CompanyAptiudeClientZZ extends CompanyAptiudeZZApi{

}
