package io.boot.fast.common.utils;

import io.boot.fast.common.utils.uuid.UUID;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ArrayUtils;
import org.slf4j.MDC;
import org.springframework.util.Assert;
import org.springframework.util.StringUtils;

import javax.servlet.http.HttpServletRequest;

/**
 * 处理并记录日志文件
 *
 * @author admin
 */
@Slf4j
public class LogUtils {

    private static final String TRACE_KEY = "traceId";

    public static void initTrace() {
        initTrace(ServletUtils.getRequest());
    }

    public static void initTrace(HttpServletRequest request) {
        String trace = null;
        if (request != null) {
            trace = request.getHeader(TRACE_KEY);
        }
        MDC.put(TRACE_KEY, StringUtils.hasText(trace) ? trace : UUID.fastUUID().toString(true));
    }

    public static String getBlock(Object msg) {
        if (msg == null) {
            msg = "";
        }
        return "[" + msg + "]";
    }


    /**
     * {@link LogUtils#exec}
     */
    public static void error(String desc, Object... keyValues) {
        exec(log::error, desc, keyValues);
    }

    /**
     * {@link LogUtils#exec}
     */
    public static void info(String desc, Object... keyValues) {
        exec(log::info, desc, keyValues);
    }

    /**
     * {@link LogUtils#exec}
     */
    public static void warn(String desc, Object... keyValues) {
        exec(log::warn, desc, keyValues);
    }

    /**
     * {@link LogUtils#exec}
     */
    public static void debug(String desc, Object... keyValues) {
        exec(log::debug, desc, keyValues);
    }

    /**
     * {@link LogUtils#exec}
     */
    public static void trace(String desc, Object... keyValues) {
        exec(log::trace, desc, keyValues);
    }

    /**
     * 普通日志输出
     *
     * @param biRun     {@link BiRun}
     * @param desc      功能名称
     * @param keyValues 参数键值对：要么不出现，要么成对出现；如果只出现单数参数，则最后一个必须是异常
     */
    private static void exec(BiRun biRun, String desc, Object... keyValues) {
        Assert.notNull(desc, "名称不能为空");
        if (null != keyValues && 0 != keyValues.length % 2) {
            if (!(keyValues[keyValues.length - 1] instanceof Throwable)) {
                throw new IllegalArgumentException("日志自定义格式不正确,key values应该成对出现或者不成对出现但是最后一个参数必须是异常");
            }
        }
        //参数信息
        Object[] args = {};
        //日志内容拼接
        StringBuilder infoMsg = new StringBuilder();
        infoMsg.append(desc);
        args = conditionJoin(keyValues, args, infoMsg);
        biRun.exec(infoMsg.toString(), args);
    }


    /**
     * {@link LogUtils#reqExec}
     */
    public static void reqError(String desc, String url, Object headers, Object params, Object result, Object... keyValues) {
        reqExec(log::error, desc, url, headers, params, result, keyValues);
    }

    /**
     * {@link LogUtils#reqExec}
     */
    public static void reqInfo(String desc, String url, Object headers, Object params, Object result, Object... keyValues) {
        reqExec(log::info, desc, url, headers, params, result, keyValues);
    }

    /**
     * {@link LogUtils#reqExec}
     */
    public static void reqWarn(String desc, String url, Object headers, Object params, Object result, Object... keyValues) {
        reqExec(log::warn, desc, url, headers, params, result, keyValues);
    }

    /**
     * {@link LogUtils#reqExec}
     */
    public static void reqDebug(String desc, String url, Object headers, Object params, Object result, Object... keyValues) {
        reqExec(log::debug, desc, url, headers, params, result, keyValues);
    }

    /**
     * {@link LogUtils#reqExec}
     */
    public static void reqTrace(String desc, String url, Object headers, Object params, Object result, Object... keyValues) {
        reqExec(log::trace, desc, url, headers, params, result, keyValues);
    }

    /**
     * 远程请求日志输出
     *
     * @param biRun     {@link BiRun}
     * @param desc      请求的应用名称
     * @param url       请求地址
     * @param headers   请求头
     * @param params    请求的参数
     * @param result    返回的结果
     * @param keyValues 参数键值对：要么不出现，要么成对出现；如果只出现单数参数，则最后一个必须是异常
     */
    private static void reqExec(BiRun biRun, String desc, String url, Object headers, Object params, Object result, Object... keyValues) {
        Assert.notNull(desc, "名称不能为空");
        Assert.notNull(url, "请求地址不能为空");
        if (null != keyValues && 0 != keyValues.length % 2) {
            if (!(keyValues[keyValues.length - 1] instanceof Throwable)) {
                throw new IllegalArgumentException("日志自定义格式不正确,key values应该成对出现或者不成对出现但是最后一个参数必须是异常");
            }
        }
        //日志内容拼接
        StringBuilder infoMsg = new StringBuilder();
        infoMsg.append(desc).append(",");
        infoMsg.append("\n请求地址:{},");
        infoMsg.append("\n请求头:{},");
        infoMsg.append("\n请求参数:{},");
        infoMsg.append("\n返回结果:{}");
        //参数信息
        Object[] args = {};
        args = ArrayUtils.add(args, url);
        args = ArrayUtils.add(args, headers);
        args = ArrayUtils.add(args, LogParamUtil.shortParam(params));
        args = ArrayUtils.add(args, result);
        //key value
        args = conditionJoin(keyValues, args, infoMsg);
        biRun.exec(infoMsg.toString(), args);
    }

    private static Object[] conditionJoin(Object[] keyValues, Object[] args, StringBuilder infoMsg) {
        if (keyValues == null || keyValues.length == 0) {
            return args;
        }
        infoMsg.append(",");
        //如果是奇数个参数，且最后一个参数是异常对象
        boolean hasException = 0 != keyValues.length % 2;
        for (int i = 0, len = keyValues.length; i < len; i++) {
            if (0 == i % 2) {
                if (!hasException || i != len - 1) {
                    infoMsg.append("\n").append(keyValues[i]).append(":{},");
                } else {
                    args = ArrayUtils.add(args, LogParamUtil.shortParam(keyValues[i]));
                }
            } else {
                args = ArrayUtils.add(args, LogParamUtil.shortParam(keyValues[i]));
            }
        }
        if (-1 != infoMsg.lastIndexOf(",")) {
            infoMsg.deleteCharAt(infoMsg.length() - 1);
        }
        return args;
    }

    interface BiRun {
        void exec(String msg, Object[] args);
    }

    public static void main(String[] args) {
        //do noting
    }
}
