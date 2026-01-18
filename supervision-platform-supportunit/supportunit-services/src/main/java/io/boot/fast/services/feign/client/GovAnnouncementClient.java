package io.boot.fast.services.feign.client;

import io.boot.fast.api.government.GovAnnouncementApi;
import io.boot.fast.services.feign.FeignRequestInterceptor;
import org.springframework.cloud.openfeign.FeignClient;

@FeignClient(name = "GovAnnouncementClient1", url = "${government.url}", configuration = {FeignRequestInterceptor.class})
public interface GovAnnouncementClient extends GovAnnouncementApi {


}
