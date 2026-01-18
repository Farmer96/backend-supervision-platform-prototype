package io.boot.fast.framework.security.handle;

import io.boot.fast.common.constant.HttpStatus;
import io.boot.fast.common.domain.R;
import io.boot.fast.common.utils.ServletUtils;
import io.boot.fast.common.utils.StringUtils;
import com.alibaba.fastjson.JSON;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.Serializable;

/**
 * 认证失败处理类 返回未授权
 *
 * @author admin
 */
@Component
public class AuthenticationEntryPointImpl implements AuthenticationEntryPoint, Serializable {
    private static final long serialVersionUID = -8970718410437077606L;

    @Override
    public void commence(HttpServletRequest request, HttpServletResponse response, AuthenticationException e)
            throws IOException {
        int code = HttpStatus.UNAUTHORIZED;
        String msg = StringUtils.format("{}请求访问：{}，认证失败，无法访问系统资源", request.getMethod(), request.getRequestURI());
        ServletUtils.renderString(response, JSON.toJSONString(R.error(code, msg)));
    }
}
