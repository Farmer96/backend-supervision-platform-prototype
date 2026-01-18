package io.boot.fast.common.utils;

import java.util.regex.Pattern;

public class CompanyCodeValiUtil {

    // 编译正则表达式以提高性能（推荐用于频繁调用的场景）
    private static final Pattern PATTERN = Pattern.compile("^(?![0-9]+$)[A-Z0-9]+$");

    /**
     * 校验字符串是否符合“数字加大写英文”或“全大写英文”格式
     * @param input 待校验的字符串
     * @return true 表示符合要求，false 表示不符合
     */
    public static boolean isValid(String input) {
        // 处理 null 或空字符串的情况，根据业务需求决定是否返回 false
        if (input == null || input.isEmpty()) {
            return false;
        }
        return PATTERN.matcher(input).matches();
    }

    // --- 测试方法 ---
    public static void main(String[] args) {
        // 测试用例
        String[] testCases = {
                "ABC",      // ✅ 全大写英文
                "ABC123",   // ✅ 数字加大写英文
                "A1B2C3",   // ✅ 混合
                "123ABC",   // ✅ 数字加大写英文
                "12345",    // ❌ 全是数字（不符合，因为没有字母）
                "abc",      // ❌ 包含小写
                "Abc123",   // ❌ 包含小写
                "",         // ❌ 空字符串
                "ABC_"      // ❌ 包含下划线等非法字符
        };

        for (String test : testCases) {
            System.out.println(test + " -> " + isValid(test));
        }
    }
}
