package io.boot.fast.services.feign.client;

import io.boot.fast.api.company.NoticeGovApi;
import io.boot.fast.services.feign.FeignRequestInterceptor;
import org.springframework.cloud.openfeign.FeignClient;

/**
 * @author wzg
 */
@FeignClient(name = "NoticeGovClient", url = "${government.url}",configuration = {FeignRequestInterceptor.class})
public interface NoticeGovClient extends NoticeGovApi {
}
