package io.boot.fast.resttemplate.log;

/**
 * 请求日志
 *
 * @author qq on 2022/3/18
 */
public class RestLog {

    /**
     * 接口名
     */
    private String name;

    /**
     * 请求类型
     */
    private String method;

    /**
     * 耗时（毫秒）
     */
    private Long takeTime;

    /**
     * 接口路径
     */
    private String url;

    /**
     * 参数
     */
    private String request;

    /**
     * 响应
     */
    private String response;

    /**
     * http状态
     */
    private int status;

    /**
     * 异常信息
     */
    private String exception;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getMethod() {
        return method;
    }

    public void setMethod(String method) {
        this.method = method;
    }

    public Long getTakeTime() {
        return takeTime;
    }

    public void setTakeTime(Long takeTime) {
        this.takeTime = takeTime;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public String getRequest() {
        return request;
    }

    public void setRequest(String request) {
        this.request = request;
    }

    public String getResponse() {
        return response;
    }

    public void setResponse(String response) {
        this.response = response;
    }

    public int getStatus() {
        return status;
    }

    public void setStatus(int status) {
        this.status = status;
    }

    public String getException() {
        return exception;
    }

    public void setException(String exception) {
        this.exception = exception;
    }
}
