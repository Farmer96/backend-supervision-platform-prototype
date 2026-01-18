package io.boot.fast.common.domain;

import io.boot.fast.common.constant.HttpStatus;
import io.boot.fast.common.exception.ExceptionMsg;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import java.io.Serializable;

/**
 * 操作消息提醒
 *
 * @author admin
 */
@ApiModel("请求返回")
public class R<T> implements Serializable {
    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "返回码,200为成功，其余异常", required = true)
    private int code = HttpStatus.SUCCESS;
    @ApiModelProperty(value = "返回提示消息")
    private String msg = "";
    @ApiModelProperty(value = "返回体")
    private T data;

    /**
     * 初始化一个新创建的 {@link R} 对象，使其表示一个空消息。
     */
    public R() {
    }

    /**
     * 初始化一个新创建的 {@link R} 对象
     *
     * @param code 状态码
     * @param msg  返回内容
     */
    public R(int code, String msg) {
        this.code = code;
        this.msg = msg;
    }

    /**
     * 初始化一个新创建的 {@link R} 对象
     *
     * @param code 状态码
     * @param msg  返回内容
     * @param data 数据对象
     */
    public R(int code, String msg, T data) {
        this.code = code;
        this.msg = msg;
        this.data = data;
    }

    /**
     * 返回成功消息
     *
     * @return 成功消息
     */
    public static <D> R<D> success() {
        return R.success("操作成功", null);
    }

    /**
     * 返回成功数据
     *
     * @return 成功消息
     */
    public static <D> R<D> success(D data) {
        return R.success("操作成功", data);
    }

    /**
     * 返回成功消息
     *
     * @param msg  返回内容
     * @param data 数据对象
     * @return 成功消息
     */
    public static <D> R<D> success(String msg, D data) {
        return new R<>(HttpStatus.SUCCESS, msg, data);
    }

    /**
     * 返回错误消息
     *
     * @return 警告消息
     */
    public static <D> R<D> error() {
        return R.error("操作失败");
    }

    /**
     * 返回错误消息
     *
     * @param msg 返回内容
     * @return 警告消息
     */
    public static <D> R<D> error(String msg) {
        return R.error(HttpStatus.ERROR, msg);
    }

    /**
     * 返回错误消息
     *
     * @param code 状态码
     * @param msg  返回内容
     * @return 警告消息
     */
    public static <D> R<D> error(int code, String msg) {
        return new R<>(code, msg);
    }

    /**
     * 返回错误消息
     *
     * @param exceptionMsg 异常消息
     * @return 警告消息
     */
    public static <D> R<D> error(ExceptionMsg exceptionMsg) {
        return error(exceptionMsg.getCode(), exceptionMsg.getMessage());
    }

    /**
     * 判断返回是否成功
     *
     * @return
     */
    public boolean isSuccess() {
        return code == HttpStatus.SUCCESS;
    }

    public int getCode() {
        return code;
    }

    public void setCode(int code) {
        this.code = code;
    }

    public String getMsg() {
        return msg;
    }

    public void setMsg(String msg) {
        this.msg = msg;
    }

    public T getData() {
        return data;
    }

    public void setData(T data) {
        this.data = data;
    }

}
