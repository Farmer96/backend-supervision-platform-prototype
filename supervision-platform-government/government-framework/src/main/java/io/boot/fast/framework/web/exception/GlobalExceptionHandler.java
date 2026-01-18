package io.boot.fast.framework.web.exception;

import feign.FeignException;
import io.boot.fast.common.constant.HttpStatus;
import io.boot.fast.common.domain.R;
import io.boot.fast.common.exception.BaseException;
import io.boot.fast.common.exception.BaseThrowException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.validation.BindException;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingRequestValueException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import javax.servlet.http.HttpServletRequest;
import javax.validation.ConstraintViolation;
import javax.validation.ConstraintViolationException;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * 全局异常处理器
 *
 * @author admin
 */
@RestControllerAdvice
public class GlobalExceptionHandler {
    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    /**
     * 业务异常
     */
    @ExceptionHandler(BaseException.class)
    public R<?> handleBaseException(BaseException e, HttpServletRequest request) {
        String requestUri = request.getRequestURI();
        log.error("请求地址'{}',发生业务异常.{}", requestUri, e.getMessageDetail(), e);
        return R.error(e.getCode(), e.getMessage());
    }

    /**
     * 未处理异常
     */
    @ExceptionHandler(BaseThrowException.class)
    public R<?> handleBaseThrowException(BaseThrowException e, HttpServletRequest request) {
        String requestUri = request.getRequestURI();
        log.error("请求地址'{}',发生未处理异常.{}", requestUri, e.getMessageDetail(), e);
        return R.error(e.getCode(), e.getMessage());
    }

    /**
     * 权限校验异常
     */
    @ExceptionHandler(AccessDeniedException.class)
    public R<?> handleAccessDeniedException(AccessDeniedException e, HttpServletRequest request) {
        return R.error(HttpStatus.FORBIDDEN, "没有权限，请联系管理员授权");
    }

    /**
     * 请求方式不支持
     */
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public R<?> handleHttpRequestMethodNotSupported(HttpRequestMethodNotSupportedException e,
                                                    HttpServletRequest request) {
        return R.error(e.getMessage());
    }

    /**
     * 缺少请求参数
     */
    @ExceptionHandler(MissingRequestValueException.class)
    public R<?> handleMissingRequestValueException(MissingRequestValueException e,
                                                   HttpServletRequest request) {
        return R.error(e.getMessage());
    }

    /**
     * 拦截未知的运行时异常
     */
    @ExceptionHandler(RuntimeException.class)
    public R<?> handleRuntimeException(RuntimeException e, HttpServletRequest request) {
        String requestUri = request.getRequestURI();
        log.error("请求地址'{}',发生未知异常.", requestUri, e);
        return R.error("未知异常");
    }

    /**
     * 系统异常
     */
    @ExceptionHandler(Exception.class)
    public R<?> handleException(Exception e, HttpServletRequest request) {
        String requestUri = request.getRequestURI();
        log.error("请求地址'{}',发生系统异常.", requestUri, e);
        return R.error("系统异常2");
    }

    /**
     * 自定义验证异常
     */
    @ExceptionHandler(BindException.class)
    public R<?> handleBindException(BindException e) {
        String message = e.getAllErrors().get(0).getDefaultMessage();
        return R.error(message);
    }

    /**
     * 自定义验证异常
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public Object handleMethodArgumentNotValidException(MethodArgumentNotValidException e) {
        Optional<FieldError> optional = Optional.ofNullable(e.getBindingResult().getFieldError());
        String message = "验证错误";
        if (optional.isPresent()) {
            message = optional.get().getDefaultMessage();
        }
        return R.error(message);
    }

    /**
     * 自定义验证异常
     */
    @ExceptionHandler(ConstraintViolationException.class)
    public Object handleConstraintViolationException(ConstraintViolationException e) {
        Optional<ConstraintViolation<?>> first = e.getConstraintViolations().stream().findFirst();
        String message = "验证错误";
        if (first.isPresent()) {
            ConstraintViolation<?> violation = first.get();
            message = violation.getMessageTemplate();
            if (message.startsWith("{")) {
                message = violation.getPropertyPath().toString().split("\\.")[1] + violation.getMessage();
            }
        }
        return R.error(message);
    }

    @ExceptionHandler(SecurityException.class)
    public ResponseEntity<?> handleCaptchaException(SecurityException ex) {

        Map<String, Object> map = new HashMap<>();
        map.put("code", 403);
        map.put("message", ex.getMessage());
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(map);
    }

    @ExceptionHandler(FeignException.class)
    public ResponseEntity<?> handleFeignException(FeignException e) {

        Map<String, Object> map = new HashMap<>();
        map.put("cod", e.status());
        map.put("message", e.contentUTF8());
        return ResponseEntity.status(e.status()).body(map);
    }
}
