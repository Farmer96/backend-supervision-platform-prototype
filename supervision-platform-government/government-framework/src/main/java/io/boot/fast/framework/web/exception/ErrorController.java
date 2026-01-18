package io.boot.fast.framework.web.exception;

import com.alibaba.fastjson.JSON;
import io.boot.fast.common.domain.R;
import io.boot.fast.common.exception.ExceptionMsg;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.web.ServerProperties;
import org.springframework.boot.autoconfigure.web.servlet.error.BasicErrorController;
import org.springframework.boot.web.servlet.error.ErrorAttributes;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;

import javax.servlet.http.HttpServletRequest;
import java.util.Map;

/**
 * filter 异常封装
 *
 * @author qq on 2022/1/4
 */
@Controller
public class ErrorController extends BasicErrorController {

    private static final Logger log = LoggerFactory.getLogger(ErrorController.class);

    public ErrorController(ErrorAttributes errorAttributes, ServerProperties serverProperties) {
        super(errorAttributes, serverProperties.getError());
    }

    @Override
    public ResponseEntity<Map<String, Object>> error(HttpServletRequest request) {
        Throwable e = (Throwable) request.getAttribute("javax.servlet.error.exception");
        R<?> result = R.error();
        String detailMsg = null;
        if (e == null) {
            result.setMsg("未知异常");
        } else {
            result.setMsg(e.getMessage());
            if (e instanceof ExceptionMsg) {
                result.setCode(((ExceptionMsg) e).getCode());
                detailMsg = ((ExceptionMsg) e).getMessageDetail();
            }
        }
        detailMsg = detailMsg == null ? result.getMsg() : detailMsg;
        log.error("error controller,{},result:{}", detailMsg, JSON.toJSON(result), e);
        return ResponseEntity.ok(JSON.parseObject(JSON.toJSONString(result)));

    }
}
