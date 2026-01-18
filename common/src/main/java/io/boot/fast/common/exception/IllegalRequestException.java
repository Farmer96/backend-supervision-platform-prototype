package io.boot.fast.common.exception;

import io.boot.fast.common.utils.ip.IpUtils;

import javax.servlet.http.HttpServletRequest;

/**
 * @author qq on 2022/1/6
 */
public class IllegalRequestException extends BaseException {

    public IllegalRequestException(HttpServletRequest request) {
        super("非法访问", "访问IP->" + IpUtils.getIpAddr(request));
    }

    public IllegalRequestException(String msg, HttpServletRequest request) {
        super(msg, "访问IP->" + IpUtils.getIpAddr(request));
    }
}
