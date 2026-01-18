package io.boot.fast.services.feign.client;

import io.boot.fast.api.company.CarListApi;
import io.boot.fast.api.government.NoticeCompanyApi;
import io.boot.fast.services.feign.FeignRequestInterceptor;
import org.springframework.cloud.openfeign.FeignClient;

/**
 * @author qq
 */
@FeignClient(name = "NoticeCompanyClient", url = "/", configuration = {FeignRequestInterceptor.class})
public interface NoticeCompanyClient extends NoticeCompanyApi {
}
