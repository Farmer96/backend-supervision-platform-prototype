package io.boot.fast.services.feign.client;

import io.boot.fast.api.company.CompanyAnnouncementApi;
import io.boot.fast.services.feign.FeignRequestInterceptor;
import org.springframework.cloud.openfeign.FeignClient;

@FeignClient(name = "UnitAnnouncementClient", url = "${supportUnit.url}", configuration = {FeignRequestInterceptor.class})
public interface UnitAnnouncementClient extends CompanyAnnouncementApi {


}
