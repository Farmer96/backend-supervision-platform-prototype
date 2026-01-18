package io.boot.fast.services.feign.client;

import io.boot.fast.api.company.CompanyAnnouncementApi;
import io.boot.fast.services.feign.FeignRequestInterceptor;
import org.springframework.cloud.openfeign.FeignClient;

@FeignClient(name = "AnnouncementNoticeCompanyClient", url = "/", configuration = {FeignRequestInterceptor.class})
public interface AnnouncementNoticeCompanyClient extends CompanyAnnouncementApi {
}
