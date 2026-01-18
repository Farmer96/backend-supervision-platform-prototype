package io.boot.fast.common.utils;

import java.util.regex.Pattern;

public class PhoneUtil {
    /**
     * 中国大陆手机号码正则表达式
     *
     * 解析：
     * ^1       : 以 1 开头
     * [3-9]     : 第二位是 3 到 9 之间的数字（覆盖了 13x, 14x, 15x, 16x, 17x, 18x, 19x 所有号段）
     * \\d{9}    : 后面跟着 9 个数字
     * $         : 结束
     */
    private static final String REGEX_MOBILE = "^1[3-9]\\d{9}$";

    // 编译正则表达式以提高性能
    private static final Pattern PATTERN_MOBILE = Pattern.compile(REGEX_MOBILE);

    /**
     * 验证手机号码是否有效
     *
     * @param phone 待验证的手机号字符串
     * @return true 如果是符合格式的手机号，false 不是
     */
    public static boolean isMobilePhone(String phone) {
        // 首先判空
        if (phone == null || phone.isEmpty()) {
            return false;
        }

        // 去除前后空格
        phone = phone.trim();

        // 使用正则匹配
        return PATTERN_MOBILE.matcher(phone).matches();
    }


    /**
     * 手机号脱敏：保留前三位和后四位，中间替换为 ****
     * @param phone 手机号
     * @return 脱敏后的手机号
     */
    public static String maskPhone(String phone) {
        if (phone == null || phone.length() != 11) {
            return phone; // 如果为空或长度不对，直接返回原值
        }
        // 方法1：使用正则替换 (代码简洁)
        return phone.replaceAll("(\\d{3})\\d{4}(\\d{4})", "$1****$2");

        // 方法2：使用 substring (性能略高)
        // return phone.substring(0, 3) + "****" + phone.substring(7);
    }

    // --- 测试 ---
    public static void main(String[] args) {
        // 测试用例
        String[] testNumbers = {
                "13800138000", // 有效 - 移动
                "15200152000", // 有效 - 移动
                "18700187000", // 有效 - 移动/联通/电信
                "19900199000", // 有效 - 电信 (重点测试)
                "19800198000", // 有效 - 联通
                "16600166000", // 有效 - 联通
                "13000130000", // 无效 - 第二位是 0 (虽然理论上130是联通，但为了兼容新规，通常用[3-9]更稳妥，或者单独加规则)
                "12800128000", // 无效 - 第二位是 2
                "1380013800",  // 无效 - 只有10位
                "138001380000",// 无效 - 12位
                "abc12345678", // 无效 - 包含字母
                ""             // 无效 - 空
        };

        for (String num : testNumbers) {
            System.out.println(num + " -> " + isMobilePhone(num));
        }

        System.out.println("手机号脱敏"+maskPhone("13912345678")); // 输出: 139****5678
    }
}
