package io.boot.fast.web.init;

import io.boot.fast.api.government.model.CompanyRegisterBody;
import io.boot.fast.api.government.model.CompanyRegisterResult;
import io.boot.fast.common.domain.R;
import io.boot.fast.common.enums.CompanySwitch;
import io.boot.fast.dao.domain.entity.CompanyInfo;
import io.boot.fast.services.feign.client.CompanyRegisterClient;
import io.boot.fast.services.service.ICompanyInfoService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import javax.annotation.Resource;

/**
 * @author qq
 */
@Component
@Slf4j
public class CompanyInit implements ApplicationRunner {

    @Value("${company.name}")
    private String companyName;

    @Value("${company.type:}")
    private String companyType;

    @Value("${company.url}")
    private String companyUrl;

    @Value("${government.url}")
    private String governmentUrl;

    @Resource
    private CompanyRegisterClient companyRegisterClient;

    @Resource
    private ICompanyInfoService companyInfoService;


    @Override
    public void run(ApplicationArguments args) throws Exception {
        try {
            companyInfoService.getCompanyInfoDefault();

        } catch (Exception ex) {
            try {
                R<CompanyRegisterResult> register = companyRegisterClient.companyRegister(new CompanyRegisterBody(companyName, companyType, companyUrl));
                if (register.isSuccess()) {
                    CompanyInfo companyInfo = new CompanyInfo();
                    CompanyRegisterResult data = register.getData();
                    companyInfo.setId(data.getCompanyId());
                    companyInfo.setAccessKey(data.getAccessKey());
                    companyInfo.setAccessSecret(data.getAccessSecret());
                    companyInfo.setCompanyCode(data.getCompanyCode());
                    companyInfo.setCompanySwitch(CompanySwitch.OPEN.getIntCode());
                    companyInfo.setCompanyName(companyName);
                    companyInfo.setCompanyType(companyType);
                    companyInfo.setCompanyUrl(companyUrl);
                    companyInfoService.initCompanyInfo(companyInfo);
                } else {
                    log.error("companyRegister error:{}", register.getMsg());
                }
            } finally {
            }
        }
    }
}
