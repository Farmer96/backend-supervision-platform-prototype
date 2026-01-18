package io.boot.fast.framework.filter;

import io.boot.fast.common.utils.LogUtils;
import io.boot.fast.common.utils.http.HttpHelper;
import lombok.RequiredArgsConstructor;
import org.springframework.core.Ordered;
import org.springframework.web.multipart.MultipartResolver;

import javax.servlet.*;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * @author qq on 2023/12/27
 */
@RequiredArgsConstructor
public class LogTraceFilter implements Filter, Ordered {

    private final MultipartResolver multipartResolver;

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) throws IOException, ServletException {
        if (!(request instanceof HttpServletRequest)) {
            chain.doFilter(request, response);
            return;
        }
        LogUtils.initTrace((HttpServletRequest) request);
        doFilterInner(request, response, chain);
    }

    @Override
    public int getOrder() {
        return Ordered.HIGHEST_PRECEDENCE;
    }

    private void doFilterInner(ServletRequest request, ServletResponse response, FilterChain chain) throws ServletException, IOException {

        RepeatedlyRequestWrapper requestWrapper = new RepeatedlyRequestWrapper(resolveRequest(request));
        RepeatedlyResponseWrapper responseWrapper = new RepeatedlyResponseWrapper((HttpServletResponse) response);

        long s = System.currentTimeMillis();
        chain.doFilter(requestWrapper, responseWrapper);
        try {
            String requestURI = requestWrapper.getRequestURI();
            if (!requestURI.substring(requestURI.lastIndexOf("/")).contains(".")) {
                LogUtils.info("接口日志", "接口地址", requestURI, "入参header", HttpHelper.getHeaderJsonString(requestWrapper), "入参param", HttpHelper.getParamJsonString(requestWrapper), "入参body", requestWrapper.getBodyLogString(), "响应", responseWrapper.getContentString(), "耗时", System.currentTimeMillis() - s);
            }
            //回写response
            response.getOutputStream().write(responseWrapper.getContent());
        } catch (Exception e) {
            LogUtils.warn("接口日志记录失败", "失败原因", e.getMessage());
        }
    }

    private HttpServletRequest resolveRequest(ServletRequest request) {
        HttpServletRequest httpServletRequest = (HttpServletRequest) request;
        boolean isMultipart = HttpHelper.isMultipart(httpServletRequest);
        if (isMultipart) {
            //处理文件,防止后续spring取不到文件
            httpServletRequest = multipartResolver.resolveMultipart(httpServletRequest);
        }
        return httpServletRequest;
    }
}
