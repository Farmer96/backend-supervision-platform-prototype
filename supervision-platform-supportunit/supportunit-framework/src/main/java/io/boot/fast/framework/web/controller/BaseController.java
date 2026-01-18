package io.boot.fast.framework.web.controller;

import io.boot.fast.common.domain.R;
import io.boot.fast.common.domain.page.PageRequest;
import io.boot.fast.services.domain.model.LoginUser;
import io.boot.fast.common.domain.page.PageResult;
import io.boot.fast.common.domain.page.PageSupport;
import io.boot.fast.services.helper.SecurityUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

/**
 * web层通用数据处理
 *
 * @author admin
 */
public class BaseController {
    protected final Logger logger = LoggerFactory.getLogger(this.getClass());

    /**
     * 设置请求分页数据
     */
    protected void startPage() {
        PageSupport.buildPageRequest().startEfficientPage();
    }

    /**
     * 设置请求分页数据
     */
    protected void startPage(PageRequest request) {
        PageSupport.buildPageRequest().startEfficientPage(request);
    }

    /**
     * 分页数据封装
     */
    protected <T> R<PageResult<T>> toPage(List<T> list) {
        return R.success(PageResult.of(list));
    }

    /**
     * 普通数据封装
     */
    protected R<?> toResult(boolean success) {
        return success ? R.success() : R.error();
    }

    /**
     * 普通数据封装
     */
    protected R<?> toResult(int row) {
        return toResult(row > 0);
    }

    /**
     * 获取用户缓存信息
     */
    protected LoginUser getLoginUser() {
        return SecurityUtils.getLoginUser();
    }

    /**
     * 获取登录用户id
     */
    protected Long getUserId() {
        return getLoginUser().getUserId();
    }

    /**
     * 获取登录用户名
     */
    protected String getUsername() {
        return getLoginUser().getUsername();
    }


    /**
     * 获取企业id(企业调用接口)
     */
    protected Long getCompanyId() {
        return getLoginUser().getCompanyId();
    }

    /**
     * 获取企业名称(企业调用接口)
     */
    protected String getCompanyName() {
        return getLoginUser().getCompanyName();
    }

    /**
     * 获取合作企业code(企业调用接口)
     */
    protected String getCooperativeCompanyCode() {
        return getLoginUser().getCooperativeCompanyCode();
    }

}

