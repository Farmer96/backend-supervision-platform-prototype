package io.boot.fast.common.utils.sign;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * 签名工具
 *
 * @author qq on 2022/1/11
 */
public class SignUtils {
    private static final Logger log = LoggerFactory.getLogger(SignUtils.class);

    /**
     * 参数签名字符串 e.g. a=a&b=b&c=c
     *
     * @param params 参数
     * @return string
     */
    public static String signString(Map<String, String> params) {
        List<String> keys = new ArrayList<>(params.keySet());
        Collections.sort(keys);
        StringBuilder preStr = new StringBuilder();
        for (int i = 0; i < keys.size(); i++) {
            String key = keys.get(i);
            String value = params.get(key);
            value = value == null ? "" : value;
            //拼接时，不包括最后一个&字符
            if (i == keys.size() - 1) {
                preStr.append(key).append("=").append(value);
            } else {
                preStr.append(key).append("=").append(value).append("&");
            }
        }
        return preStr.toString();
    }

}
