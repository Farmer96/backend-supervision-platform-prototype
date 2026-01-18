package io.boot.fast.framework.filter;

import io.boot.fast.common.utils.StringUtils;
import io.boot.fast.common.utils.html.EscapeUtil;
import io.boot.fast.common.utils.http.HttpHelper;
import lombok.Getter;
import org.apache.commons.io.IOUtils;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.util.Assert;
import org.springframework.web.multipart.support.StandardMultipartHttpServletRequest;

import javax.servlet.ReadListener;
import javax.servlet.ServletException;
import javax.servlet.ServletInputStream;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletRequestWrapper;
import javax.servlet.http.Part;
import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

/**
 * 构建可重复读取inputStream的request
 *
 * @author admin
 */
public class RepeatedlyRequestWrapper extends HttpServletRequestWrapper {
    @Getter
    private final byte[] body;
    private final boolean isMultipart;
    private final boolean xss;

    public RepeatedlyRequestWrapper(HttpServletRequest request) throws IOException, ServletException {
        this(request, false);
    }

    public RepeatedlyRequestWrapper(HttpServletRequest request, boolean xss) throws IOException, ServletException {
        super(request);
        request.setCharacterEncoding("UTF-8");
        this.isMultipart = HttpHelper.isMultipart(request);
        this.xss = xss;
        try (ServletInputStream is = request.getInputStream()) {
            if (xss) {
                this.body = EscapeUtil.clean(IOUtils.toString(is, StandardCharsets.UTF_8)).trim().getBytes(StandardCharsets.UTF_8);
            } else {
                this.body = IOUtils.toByteArray(is);
            }
        }
    }

    public String getBodyLogString() throws ServletException, IOException {
        if (isMultipart) {
            StringBuilder builder = new StringBuilder();
            for (Part part : super.getParts()) {
                String submittedFileName = part.getSubmittedFileName();
                if (submittedFileName == null) {
                    builder.append(part.getName()).append("=").append(IOUtils.toString(part.getInputStream(),StandardCharsets.UTF_8));
                    builder.append(",");
                    continue;
                }
                builder.append("文件信息=>[").append(submittedFileName).append(":").append(part.getSize()).append("]");
                builder.append(",");
            }
            return builder.toString();
        } else {
            return new String(body, StandardCharsets.UTF_8);
        }
    }

    public Map<String, Object> getBodyToMap() throws ServletException, IOException {
        Map<String, Object> map = new HashMap<>();
        if (isMultipart) {

            for (Part part : super.getParts()) {
                String submittedFileName = part.getSubmittedFileName();
                if (submittedFileName == null) {
                    map.put(part.getName(),IOUtils.toString(part.getInputStream(),StandardCharsets.UTF_8));
                }
            }
            return map;
        } else {
            return map;
        }
    }

    @Override
    public BufferedReader getReader() throws IOException {
        return new BufferedReader(new InputStreamReader(getInputStream()));
    }

    @Override
    public ServletInputStream getInputStream() throws IOException {
        return new WrapperInputStream(body);
    }

//    @Override
//    public String[] getParameterValues(String name) {
//        String[] values = super.getParameterValues(name);
//        if (xss) {
//            int length = values.length;
//            String[] escapeValues = new String[length];
//            for (int i = 0; i < length; i++) {
//                // 防xss攻击和过滤前后空格
//                escapeValues[i] = EscapeUtil.clean(values[i]).trim();
//            }
//            return escapeValues;
//        }
//        return values;
//    }

    /**
     * 是否是Json请求
     */
    private boolean isJsonRequest() {
        String header = super.getHeader(HttpHeaders.CONTENT_TYPE);
        return StringUtils.startsWithIgnoreCase(header, MediaType.APPLICATION_JSON_VALUE);
    }

    public static class WrapperInputStream extends ServletInputStream {
        private final int length;
        private final ByteArrayInputStream bis;

        public WrapperInputStream(byte[] bytes) {
            Assert.notNull(bytes, "null input is not allowed");
            this.length = bytes.length;
            this.bis = new ByteArrayInputStream(bytes);
        }

        @Override
        public boolean isFinished() {
            return false;
        }

        @Override
        public boolean isReady() {
            return false;
        }

        @Override
        public void setReadListener(ReadListener listener) {
            //do nothing
        }

        @Override
        public int read() throws IOException {
            return bis.read();
        }

        @Override
        public int available() throws IOException {
            return length;
        }
    }
}
