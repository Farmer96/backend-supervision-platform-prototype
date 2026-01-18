package io.boot.fast.common.utils;

import com.alibaba.fastjson.JSON;
import org.springframework.util.StringUtils;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author qq on 2022/4/26
 */
@SuppressWarnings("all")
public class LogParamUtil {

    private static final int MAX_STR_LENGTH = 2000;

    public static Object shortParam(Object param) {
        if (param instanceof byte[]) {
            return "[byte大小：" + ((byte[]) param).length + "byte]";
        }
        if (param instanceof String) {
            return param;
//            String str = (String) param;
//            try {
//                str = URLDecoder.decode(str, StandardCharsets.UTF_8.toString());
//            } catch (UnsupportedEncodingException ignore) {
//            }
//            int length = str.length();
//            if (length < MAX_STR_LENGTH) {
//                return str;
//            }
//            Object o = parseJsonParam(str);
//            if (o != null) {
//                return shortParam(o);
//            }
//            Map map = parseFormUrlencodedParam(str);
//            if (!map.isEmpty()) {
//                return shortParam(map);
//            }
//
//            //字符串长度限制
//            return "[总长" + length + ",前" + MAX_STR_LENGTH + "为]->" + str.substring(0, MAX_STR_LENGTH);
        }
        if (param instanceof Map) {
            Map<?, Object> map = (Map<?, Object>) param;
            map.replaceAll((k, v) -> shortParam(v));
        }
        if (param instanceof List) {
            List<Object> list = (List<Object>) param;
            list.forEach(LogParamUtil::shortParam);
        }
        return param;
    }

    private static Object parseJsonParam(String param) {
        try {
            return JSON.parse(param);
        } catch (Exception ignore) {
            return null;
        }
    }

    private static Map parseFormUrlencodedParam(String param) {
        Map map = new HashMap();
        try {
            String[] kvs = StringUtils.tokenizeToStringArray(param, "&");
            for (String kv : kvs) {
                String[] s = StringUtils.tokenizeToStringArray(kv, "=");
                map.put(s[0], s[1]);
            }
        } catch (Exception ignore) {
            map.clear();
        }
        return map;
    }
}
