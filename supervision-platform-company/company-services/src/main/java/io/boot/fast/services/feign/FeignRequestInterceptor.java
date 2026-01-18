package io.boot.fast.services.feign;

import cn.hutool.core.codec.Base64;
import feign.RequestInterceptor;
import feign.RequestTemplate;
import io.boot.fast.common.constant.Constants;
import io.boot.fast.common.utils.sign.DigestUtils;
import io.boot.fast.dao.domain.entity.CompanyInfo;
import io.boot.fast.services.service.ICompanyInfoService;

/**
 * @author qq
 */
public class FeignRequestInterceptor implements RequestInterceptor {

    private final ICompanyInfoService companyInfoService;

    public FeignRequestInterceptor(ICompanyInfoService companyInfoService) {
        this.companyInfoService = companyInfoService;
    }

    @Override
    public void apply(RequestTemplate requestTemplate) {
        requestTemplate.header(Constants.TOKEN_HEADER, crateBasicToken());
    }

    private String crateBasicToken() {
        CompanyInfo companyInfo = companyInfoService.getCompanyInfo();
        String accessKey = companyInfo.getAccessKey();
        String accessSecret = companyInfo.getAccessSecret();
        return Constants.TOKEN_PREFIX_BASIC + Base64.encode(accessKey + ":" + accessSecret);
    }

    private String crateCustomToken() {
        CompanyInfo companyInfo = companyInfoService.getCompanyInfo();
        String accessKey = companyInfo.getAccessKey();
        String accessSecret = companyInfo.getAccessSecret();
        String timestamp = String.valueOf(System.currentTimeMillis());
        String key = DigestUtils.md5DigestAsHex(accessKey + timestamp + accessSecret);
        return Constants.TOKEN_PREFIX_CUSTOM + Base64.encode(key + ":" + timestamp);
    }
}
