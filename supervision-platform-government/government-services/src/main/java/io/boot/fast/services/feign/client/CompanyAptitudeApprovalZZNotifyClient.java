package io.boot.fast.services.feign.client;
import io.boot.fast.api.supportunit.CompanyAptiudeNotifyApi;
import io.boot.fast.services.feign.FeignRequestInterceptor;
import org.springframework.cloud.openfeign.FeignClient;

@FeignClient(name = "CompanyAptitudeApprovalZZNotifyClient", url = "/", configuration = {FeignRequestInterceptor.class})
public interface CompanyAptitudeApprovalZZNotifyClient extends CompanyAptiudeNotifyApi{

}
