package io.boot.fast.services.feign;

import cn.hutool.core.codec.Base64;
import feign.RequestInterceptor;
import feign.RequestTemplate;
import io.boot.fast.common.constant.Constants;
import io.boot.fast.common.utils.sign.DigestUtils;
import io.boot.fast.dao.domain.entity.CompanyInfo;

import java.util.Objects;

/**
 * @author qq
 */
public class FeignRequestInterceptor implements RequestInterceptor {
    @Override
    public void apply(RequestTemplate requestTemplate) {
        CompanyInfo companyInfo = CompanyInfoContext.getCompanyInfo();
        if (Objects.isNull(companyInfo)) {
            return;
        }
        String dynamicUrl = companyInfo.getCompanyUrl();
        requestTemplate.target(dynamicUrl);

        requestTemplate.header(Constants.TOKEN_HEADER, crateBasicToken(companyInfo));
    }

    private String crateBasicToken(CompanyInfo companyInfo) {
        String accessKey = companyInfo.getAccessKey();
        String accessSecret = companyInfo.getAccessSecret();
        return Constants.TOKEN_PREFIX_BASIC + Base64.encode(accessKey + ":" + accessSecret);
    }

    private String crateCustomToken(CompanyInfo companyInfo) {
        String accessKey = companyInfo.getAccessKey();
        String accessSecret = companyInfo.getAccessSecret();
        String timestamp = String.valueOf(System.currentTimeMillis());
        String key = DigestUtils.md5DigestAsHex(accessKey + timestamp + accessSecret);
        return Constants.TOKEN_PREFIX_CUSTOM + Base64.encode(key + ":" + timestamp);
    }
}
