package io.boot.fast.services.feign;

import io.boot.fast.dao.domain.entity.CompanyInfo;

/**
 * @author qq
 */
public class CompanyInfoContext {
    private static final ThreadLocal<CompanyInfo> TENANT_HOLDER = new ThreadLocal<>();

    public static void setCompanyInfo(CompanyInfo companyInfo) {
        TENANT_HOLDER.set(companyInfo);
    }

    public static CompanyInfo getCompanyInfo() {
        return TENANT_HOLDER.get();
    }

    public static void removeCompanyInfo() {
        TENANT_HOLDER.remove();
    }

}
