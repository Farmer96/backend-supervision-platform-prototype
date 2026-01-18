package io.boot.fast.resttemplate;


import io.boot.fast.common.exception.BusinessException;
import io.boot.fast.common.extension.ThrowableFunction;
import io.boot.fast.resttemplate.log.RestLog;
import io.boot.fast.common.utils.LogParamUtil;
import io.boot.fast.resttemplate.util.RestLogUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.TypeReference;
import org.springframework.core.log.LogFormatUtils;
import org.springframework.http.*;
import org.springframework.http.client.ClientHttpResponse;
import org.springframework.lang.NonNull;
import org.springframework.lang.Nullable;
import org.springframework.util.CollectionUtils;
import org.springframework.util.MultiValueMap;
import org.springframework.util.ObjectUtils;
import org.springframework.web.client.DefaultResponseErrorHandler;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URLEncoder;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 接口请求
 *
 * @author qq on 2021/11/16
 */
@SuppressWarnings("all")
public abstract class RestRequest {

    @Nullable
    public static <T> T post(String url, Map<String, ?> params, Class<T> clazz, RestTemplate restTemplate) {
        return post(url, null, params, clazz, restTemplate);
    }

    @Nullable
    public static <T> T post(String url, Map<String, ?> params, TypeReference<T> type, RestTemplate restTemplate) {
        return post(url, null, params, restTemplate, r -> JSONObject.parseObject(r, type));
    }

    @Nullable
    public static <T> T post(String url, Map<String, String> headers, Map<String, ?> params, Class<T> clazz, RestTemplate restTemplate) {
        return post(url, headers, params, restTemplate, s -> String.class == clazz ? (T) s : JSONObject.parseObject(s, clazz));
    }

    @Nullable
    public static <T> T post(String url, Map<String, String> headers, Map<String, ?> params, RestTemplate restTemplate, ThrowableFunction<String, T> successTransfer) {
        RequestHeader requestHeader = RequestHeader.create();
        requestHeader = CollectionUtils.isEmpty(headers) ? requestHeader : requestHeader.add(headers);
        ResponseEntity<String> responseEntity;
        if (requestHeader.isApplicationJson()) {
            responseEntity = exchange(url, requestHeader.applicationJson(), RequestBody.create(JSON.toJSONString(params)), HttpMethod.POST, restTemplate, String.class);
        } else {
            responseEntity = exchange(url, requestHeader.applicationFormUrlencoded(), RequestBody.create(urlencoded(params)), HttpMethod.POST, restTemplate, String.class);
        }
        return responseSuccessTransfer(responseEntity, successTransfer);
    }

    @Nullable
    public static <T> T postJson(String url, Map<String, String> headers, String json, TypeReference<T> type, RestTemplate restTemplate) {
        return postJson(url, headers, json, restTemplate, s -> JSONObject.parseObject(s, type));
    }

    @Nullable
    public static <T> T postJson(String url, Map<String, String> headers, String json, RestTemplate restTemplate, ThrowableFunction<String, T> successTransfer) {
        RequestHeader requestHeader = RequestHeader.create();
        requestHeader = CollectionUtils.isEmpty(headers) ? requestHeader : requestHeader.add(headers);
        ResponseEntity<String> responseEntity = exchange(url, requestHeader.applicationJson(), RequestBody.create(json), HttpMethod.POST, restTemplate, String.class);
        return responseSuccessTransfer(responseEntity, successTransfer);
    }

    @Nullable
    public static <T> T get(String url, Class<T> clazz, RestTemplate restTemplate) {
        return get(url, null, clazz, restTemplate);
    }

    @Nullable
    public static <T> T get(String url, Map<String, String> params, Class<T> clazz, RestTemplate restTemplate) {
        return get(url, null, params, clazz, restTemplate);
    }

    @Nullable
    public static <T> T get(String url, Map<String, String> params, TypeReference<T> type, RestTemplate restTemplate) {
        return get(url, null, params, restTemplate, s -> JSONObject.parseObject(s, type));
    }

    @Nullable
    public static <T> T get(String url, Map<String, String> headers, Map<String, String> params, Class<T> clazz, RestTemplate restTemplate) {
        return get(url, headers, params, restTemplate, s -> String.class == clazz ? (T) s : JSONObject.parseObject(s, clazz));
    }

    @Nullable
    public static <T> T get(String url, Map<String, String> headers, Map<String, String> params, RestTemplate restTemplate, ThrowableFunction<String, T> successTransfer) {
        RequestHeader requestHeader = RequestHeader.create();
        requestHeader = CollectionUtils.isEmpty(headers) ? requestHeader : requestHeader.add(headers);
        ResponseEntity<String> responseEntity = exchange(url, requestHeader, RequestParameter.create().addAll(params), HttpMethod.GET, restTemplate, String.class);
        return responseSuccessTransfer(responseEntity, successTransfer);
    }

    @Nullable
    public static <T> ResponseEntity<T> exchange(String url, RequestHeader requestHeader, RequestParameter requestParameter, HttpMethod httpMethod, RestTemplate restTemplate, Class<T> clazz) {
        RequestEntity<String> requestEntity = createRequestEntity(url, requestHeader, requestParameter, httpMethod);
        return exchange(requestEntity, restTemplate, clazz);
    }

    @Nullable
    public static <T, E> ResponseEntity<T> exchange(String url, @NonNull RequestHeader requestHeader, RequestBody<E> requestBody, HttpMethod httpMethod, RestTemplate restTemplate, Class<T> clazz) {
        //调用方应明确知道body的类型
        if (CollectionUtils.isEmpty(requestHeader.getHeaders().get(HttpHeaders.CONTENT_TYPE))) {
            throw new IllegalArgumentException("请设置Content-Type");
        }
        RequestEntity<E> requestEntity = createRequestEntity(url, requestHeader, requestBody, httpMethod);
        return exchange(requestEntity, restTemplate, clazz);
    }

    @Nullable
    public static <T, E> ResponseEntity<T> exchange(String url, @NonNull RequestHeader requestHeader, RequestParameter requestParameter, RequestBody<E> requestBody, HttpMethod httpMethod, RestTemplate restTemplate, Class<T> clazz) {
        //调用方应明确知道body的类型
        if (CollectionUtils.isEmpty(requestHeader.getHeaders().get(HttpHeaders.CONTENT_TYPE))) {
            throw new IllegalArgumentException("请设置Content-Type");
        }
        RequestEntity<E> requestEntity = createRequestEntity(url, requestHeader, requestParameter, requestBody, httpMethod);
        return exchange(requestEntity, restTemplate, clazz);
    }

    @Nullable
    public static <T, E> ResponseEntity<T> exchange(RequestEntity<E> requestEntity, RestTemplate restTemplate, Class<T> clazz) {
        long begin = System.currentTimeMillis();
        ResponseEntity<T> responseEntity = null;
        String url = requestEntity.getUrl().toString();
        HttpHeaders headers = requestEntity.getHeaders();
        Object body = LogParamUtil.shortParam(requestEntity.getBody());
        RestLog logBody = new RestLog();
        logBody.setMethod(requestEntity.getMethod().name());
        logBody.setUrl(url);
        logBody.setRequest("->header<-" + headers + "\n->body<-" + body);
        try {
            responseEntity = restTemplate.exchange(requestEntity, clazz);
            long takeTime = System.currentTimeMillis() - begin;
            String rep = responseEntity.toString();
            T body1 = responseEntity.getBody();
            if (body1 instanceof byte[]) {
                rep = rep + "->byte大小[" + ((byte[]) body1).length + "]";
            }
            boolean success = isHttpSuccess(responseEntity);
            logBody.setStatus(responseEntity.getStatusCodeValue());
            logBody.setResponse(rep);
            logBody.setTakeTime(takeTime);
        } catch (Throwable e) {
            long takeTime = System.currentTimeMillis() - begin;
            logBody.setStatus(HttpStatus.INTERNAL_SERVER_ERROR.value());
            logBody.setTakeTime(takeTime);
            if (e instanceof BusinessException) {
                logBody.setException(((BusinessException) e).getMessageDetail());
                throw e;
            } else {
                logBody.setException(e.getMessage());
            }
        } finally {
            RestLogUtil.log(logBody);
        }
        return responseEntity;
    }

    protected static RequestEntity<String> createRequestEntity(String url, RequestHeader requestHeader, RequestParameter requestParameter, HttpMethod httpMethod) {
        return createRequestEntity(url, requestHeader, requestParameter, null, httpMethod);
    }

    protected static <E> RequestEntity<E> createRequestEntity(String url, RequestHeader requestHeader, RequestBody<E> requestBody, HttpMethod httpMethod) {
        return createRequestEntity(url, requestHeader, null, requestBody, httpMethod);
    }

    protected static <E> RequestEntity<E> createRequestEntity(String url, RequestHeader requestHeader, RequestParameter requestParameter, RequestBody<E> requestBody, HttpMethod httpMethod) {
        requestHeader = null == requestHeader ? RequestHeader.create() : requestHeader;
        List<String> contentTypes = requestHeader.getHeaders().get(HttpHeaders.CONTENT_TYPE);
        if (CollectionUtils.isEmpty(contentTypes)) {
            //默认为表单提交的内容类型
            requestHeader.applicationFormUrlencoded();
        }
        //将requestParameter的参数(如有)拼接在url上
        URI uri = createRequestUri(url, requestParameter);
        if (requestBody == null) {
            return new RequestEntity<>(requestHeader.getHeaders(), httpMethod, uri);
        }
        return new RequestEntity<>(requestBody.getBody(), requestHeader.getHeaders(), httpMethod, uri);
    }

    protected static URI createRequestUri(String url, RequestParameter requestParameter) {
        Map<String, String> urlParameters = null == requestParameter ? null : requestParameter.getParameters();
        if (urlParameters == null || urlParameters.isEmpty()) {
            return createRequestUri(url);
        }
        //url请求链接参数
        StringBuilder parameterBuilder = new StringBuilder();
        for (Map.Entry<String, String> entry : urlParameters.entrySet()) {
            parameterBuilder.append(entry.getKey()).append("=").append(entry.getValue()).append("&");
        }
        parameterBuilder.deleteCharAt(parameterBuilder.length() - 1);
        return createRequestUri(url + (!url.contains("?") ? "?" : "&") + parameterBuilder);
    }

    protected static URI createRequestUri(String url) {
        try {
            return new URI(url);
        } catch (URISyntaxException e) {
            throw new RestClientException("请求链接错误:" + url);
        }
    }

    protected static String urlencoded(RequestParameter requestParameter) {
        if (null == requestParameter || CollectionUtils.isEmpty(requestParameter.getParameters())) {
            return null;
        }
        StringBuilder encodedStr = new StringBuilder();
        requestParameter.getParameters().forEach((key, value) -> encodedStr.append(encodeValue(key)).append("=").append(encodeValue(value)).append("&"));
        return encodedStr.deleteCharAt(encodedStr.length() - 1).toString();
    }

    protected static String urlencoded(Map<String, ?> requestParameter) {
        if (null == requestParameter || CollectionUtils.isEmpty(requestParameter)) {
            return null;
        }
        StringBuilder encodedStr = new StringBuilder();
        requestParameter.forEach((key, value) -> encodedStr.append(encodeValue(key)).append("=").append(encodeValue(value)).append("&"));
        return encodedStr.deleteCharAt(encodedStr.length() - 1).toString();
    }

    private static String encodeValue(Object value) {
        if (value == null) {
            return "";
        }
        try {
            return URLEncoder.encode(value.toString(), StandardCharsets.UTF_8.toString());
        } catch (UnsupportedEncodingException e) {
            e.printStackTrace();
        }
        return null;
    }

    public static boolean isHttpSuccess(ResponseEntity<?> responseEntity) {
        return responseEntity != null && responseEntity.getStatusCode() == HttpStatus.OK;
    }

    public static <T, R> R responseSuccessTransfer(ResponseEntity<T> responseEntity, ThrowableFunction<T, R> successTransfer) {
        if (isHttpSuccess(responseEntity)) {
            try {
                return successTransfer.apply(responseEntity.getBody());
            } catch (Throwable e) {
                throw BusinessException.Builder.create(e).setMessage("请求结果解析异常")
                        .addParam("responseEntity", responseEntity)
                        .addParam("e", e.getMessage())
                        .build();
            }
        }
        return null;
    }

    /**
     * 请求头参数对象,header域
     */
    public static class RequestHeader {
        private HttpHeaders headers = new HttpHeaders();

        private RequestHeader() {
        }

        public RequestHeader add(String key, String value) {
            headers.add(key, value);
            return this;
        }

        public RequestHeader add(Map<String, String> headerMap) {
            if (CollectionUtils.isEmpty(headerMap)) {
                return this;
            }
            for (Map.Entry<String, String> entry : headerMap.entrySet()) {
                headers.add(entry.getKey(), entry.getValue());
            }
            return this;
        }

        /**
         * application/json
         */
        public RequestHeader applicationJson() {
            headers.add(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE);
            return this;
        }

        /**
         * application/json;charset=UTF-8
         */
        public RequestHeader applicationJsonUtf8() {
            headers.add(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_UTF8_VALUE);
            return this;
        }

        public boolean isApplicationJson() {
            List<String> contentTypes = headers.get(HttpHeaders.CONTENT_TYPE);
            return !CollectionUtils.isEmpty(contentTypes) && contentTypes.stream().allMatch(x -> x.contains(MediaType.APPLICATION_JSON_VALUE));
        }

        /**
         * application/x-www-form-urlencoded
         */
        public RequestHeader applicationFormUrlencoded() {
            headers.add(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_FORM_URLENCODED_VALUE);
            return this;
        }

        /**
         * multipart/form-data
         */
        public RequestHeader multipartFormData() {
            headers.add(HttpHeaders.CONTENT_TYPE, MediaType.MULTIPART_FORM_DATA_VALUE);
            return this;
        }

        /**
         * 设置ContentType
         */
        public RequestHeader contentType(MediaType contentType) {
            headers.add(HttpHeaders.CONTENT_TYPE, contentType.toString());
            return this;
        }

        /**
         * 添加cookie头
         */
        public RequestHeader cookie(String value) {
            headers.add(HttpHeaders.COOKIE, value);
            return this;
        }

        public RequestHeader remove(String key) {
            headers.remove(key);
            return this;
        }

        public RequestHeader put(String key, List<String> value) {
            headers.put(key, value);
            return this;
        }

        public RequestHeader putAll(Map<String, List<String>> headerMap) {
            if (CollectionUtils.isEmpty(headerMap)) {
                return this;
            }
            headers.putAll(headerMap);
            return this;
        }

        public MultiValueMap<String, String> getHeaders() {
            MultiValueMap<String, String> unModifyMap = new HttpHeaders();
            headers.forEach((key, value) -> unModifyMap.put(key, Collections.unmodifiableList(value)));
            return unModifyMap;
        }

        /**
         * 谨慎使用
         */
        public MultiValueMap<String, String> getHeaders0() {
            return headers;
        }

        @Override
        public String toString() {
            return headers + "";
        }

        public void clear() {
            headers.clear();
            headers = null;
        }

        public static RequestHeader create() {
            return new RequestHeader();
        }
    }

    /**
     * 请求参数对象,query域
     */
    public static class RequestParameter {
        private Map<String, String> parameters = new HashMap<>();

        private RequestParameter() {
        }

        public RequestParameter add(String key, String value) {
            parameters.put(key, value);
            return this;
        }

        public RequestParameter addAll(Map<String, String> parameter) {
            if (!CollectionUtils.isEmpty(parameter)) {
                parameters.putAll(parameter);
            }
            return this;
        }

        public Map<String, String> getParameters() {
            return Collections.unmodifiableMap(parameters);
        }

        /**
         * 谨慎使用
         */
        public Map<String, String> getParameters0() {
            return parameters;
        }

        public RequestParameter remove(String key) {
            parameters.remove(key);
            return this;
        }

        public RequestParameter remove(String key, String value) {
            parameters.remove(key, value);
            return this;
        }

        @Override
        public String toString() {
            return parameters + "";
        }

        public String toJsonString() {
            return JSON.toJSONString(parameters);
        }

        public void clear() {
            parameters.clear();
            parameters = null;
        }

        public static RequestParameter create() {
            return new RequestParameter();
        }
    }

    /**
     * 请求参数对象,body域
     */
    public static class RequestBody<T> {
        private final T body;

        private RequestBody(T body) {
            this.body = body;
        }

        public T getBody() {
            return body;
        }

        public static <T> RequestBody<T> create(T body) {
            return new RequestBody<>(body);
        }
    }

    /**
     * rest 请求状态码为 4XX 和 5XX 时的异常处理
     */
    public static class RestErrorHandler extends DefaultResponseErrorHandler {

        @Override
        protected void handleError(ClientHttpResponse response, HttpStatus statusCode) throws IOException {
            String statusText = response.getStatusText();
            HttpHeaders headers = response.getHeaders();
            byte[] body = getResponseBody(response);
            Charset charset = getCharset(response);
            String message = getErrorMessage(statusCode.value(), statusText, body, charset);
            throw BusinessException.Builder.create("服务器开小差了，请稍后再试！")
                    .setCode(statusCode.value())
                    .addParam("返回头", headers)
                    .addParam("详细错误", message)
                    .build();
        }

        private String getErrorMessage(int rawStatusCode, String statusText, @Nullable byte[] responseBody, @Nullable Charset charset) {
            String preface = "-->code->" + rawStatusCode + " " + statusText + "-->body-> ";
            if (ObjectUtils.isEmpty(responseBody)) {
                return preface + "[no body]";
            }
            charset = (charset != null ? charset : StandardCharsets.UTF_8);
            String bodyText = new String(responseBody, charset);
            bodyText = LogFormatUtils.formatValue(bodyText, -1, true);
            return preface + bodyText;
        }
    }
}
