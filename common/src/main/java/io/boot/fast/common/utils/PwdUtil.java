package io.boot.fast.common.utils;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/**
 * @author qq on 2022/3/24
 */
public class PwdUtil {

    /**
     * 弱密码判断
     *
     * @param password password
     * @return bool
     */
    public static boolean isWeakPwd(String password) {
        Map<String, String> map = new HashMap<>();
        for (int i = 0; i < password.length(); i++) {
            int a = password.charAt(i);
            if (a >= 48 && a <= 57) {// 数字
                map.put("数字", "数字");
            } else if (a >= 65 && a <= 90) {// 大写
                map.put("大写", "大写");
            } else if (a >= 97 && a <= 122) {// 小写
                map.put("小写", "小写");
            } else {
                map.put("特殊", "特殊");
            }
        }
        Set<String> sets = map.keySet();
        int pwdSize = sets.size();// 密码字符种类数
        int pwdLength = password.length();// 密码长度
        return pwdSize < 3 || pwdLength < 8;
    }
}
