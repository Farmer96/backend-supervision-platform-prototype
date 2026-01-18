package io.boot.fast.common.utils;

import net.sourceforge.pinyin4j.PinyinHelper;
import net.sourceforge.pinyin4j.format.HanyuPinyinCaseType;
import net.sourceforge.pinyin4j.format.HanyuPinyinOutputFormat;
import net.sourceforge.pinyin4j.format.HanyuPinyinToneType;
import net.sourceforge.pinyin4j.format.exception.BadHanyuPinyinOutputFormatCombination;

import java.util.HashMap;
import java.util.Map;

public class ChineseInitialsUtil {


    public static String getInitials(String chinese) {

        // 特殊多音字处理
        Map<String, String> customDict = new HashMap<>();
        customDict.put("重庆", "cq"); // 重庆→cq
        customDict.put("长安", "ca"); // 长安→ca
        // 先检查自定义词典
        if(customDict.containsKey(chinese.substring(0,2))) {
            return customDict.get(chinese.substring(0,2)) + getFirstLetter(chinese.substring(2));
        }

        // 先检查自定义词典
        if(customDict.containsKey(chinese.substring(0,1))) {
            return customDict.get(chinese.substring(0,1)) + getFirstLetter(chinese.substring(1));
        }
        return getFirstLetter(chinese);
    }

    /**
     * 获取中文字符的首字母
     */
    public static String getFirstLetter(String chinese) {

        StringBuilder pinyin = new StringBuilder();
        HanyuPinyinOutputFormat format = new HanyuPinyinOutputFormat();
        format.setCaseType(HanyuPinyinCaseType.LOWERCASE); // 输出小写字母
        format.setToneType(HanyuPinyinToneType.WITHOUT_TONE); // 不带声调

        char[] charArray = chinese.trim().toCharArray();
        try {
            for (char c : charArray) {
                // 判断是否是汉字
                if (Character.toString(c).matches("[\\u4E00-\\u9FA5]+")) {
                    String[] pinyinArray = PinyinHelper.toHanyuPinyinStringArray(c, format);
                    if (pinyinArray != null && pinyinArray.length > 0) {
                        pinyin.append(pinyinArray[0].charAt(0)); // 取第一个拼音的首字母
                    }
                } else {
                    pinyin.append(c); // 非汉字直接保留
                }
            }
        } catch (BadHanyuPinyinOutputFormatCombination e) {
            e.printStackTrace();
        }
        return pinyin.toString();
    }


    public static void main(String[] args) {
        System.out.println(getInitials("张三"));       // 输出: ZS
        System.out.println(getInitials("长安"));       // 输出: ZS
        System.out.println(getInitials("诸葛亮"));     // 输出: ZGL
        System.out.println(getInitials("重庆"));       // 输出: CQ
        System.out.println(getInitials("重要"));       // 输出: CQ
        System.out.println(getInitials("中国航天CNSA")); // 输出: ZGHT CNSA
        System.out.println(getInitials("Hello 世界"));  // 输出: H S
    }
}
