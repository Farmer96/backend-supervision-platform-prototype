package io.boot.fast.resttemplate.core;

import io.boot.fast.common.exception.RemoteBusinessException;
import io.boot.fast.common.exception.RemoteRequestException;
import com.alibaba.fastjson.JSON;
import org.springframework.lang.NonNull;

/**
 * @author qq on 2021/11/25
 */
public interface BaseResult<T> {

    /**
     * 判断请求返回是否成功
     *
     * @return 是否成功
     */
    boolean hasSuccess();

    /**
     * 获取失败消息
     *
     * @return 失败消息
     */
    String errorMsg();

    /**
     * 获取结果体
     *
     * @return 结果体
     */
    T resultData();

    /**
     * 返回本身或抛出异常
     *
     * @param result      结果
     * @param nullMessage 结果为空时的提示
     * @return 结果本身
     * @throws RemoteRequestException 远程请求异常
     */
    static <D, E extends BaseResult<D>> E returnOrThrow(E result, @NonNull String nullMessage) throws RemoteRequestException {
        if (result == null) {
            throw new RemoteRequestException(nullMessage);
        }
        if (result.hasSuccess()) {
            return result;
        }
        throw new RemoteBusinessException(result.errorMsg(), JSON.toJSONString(result));
    }

    /**
     * 获取结果内容或抛出异常
     *
     * @param result      结果
     * @param nullMessage 结果为空时的提示
     * @param <E>         结果体
     * @return 结果体
     * @throws RemoteRequestException 远程请求异常
     */
    static <E> E getOrThrow(BaseResult<E> result, @NonNull String nullMessage) throws RemoteRequestException {
        if (result == null) {
            throw new RemoteRequestException(nullMessage);
        }
        if (result.hasSuccess()) {
            return result.resultData();
        }
        throw new RemoteBusinessException(result.errorMsg(), JSON.toJSONString(result));
    }
}
