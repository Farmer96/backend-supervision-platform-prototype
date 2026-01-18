package io.boot.fast.services.feign.client;

import io.boot.fast.api.government.CompanyRegisterApi;
import org.springframework.cloud.openfeign.FeignClient;

/**
 * @author qq
 */
@FeignClient(name = "CompanyRegisterClient", url = "${government.url}")
public interface CompanyRegisterClient extends CompanyRegisterApi {
}
