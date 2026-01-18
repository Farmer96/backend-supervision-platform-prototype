package io.boot.fast.common.utils;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;

/**
 * @author qq on 2022/1/22
 */
public abstract class CardNoValidUtils {

    public static final int ID_CARD_LENGTH_18 = 18;
    public static final int ID_CARD_LENGTH_15 = 15;
    public static final String DATE_DELIMITER = "-";
    public static final HashMap<String, String> ID_CARD_AREA_CODE;

    static {
        ID_CARD_AREA_CODE = new HashMap<>();
        ID_CARD_AREA_CODE.put("11", "北京");
        ID_CARD_AREA_CODE.put("12", "天津");
        ID_CARD_AREA_CODE.put("13", "河北");
        ID_CARD_AREA_CODE.put("14", "山西");
        ID_CARD_AREA_CODE.put("15", "内蒙古");
        ID_CARD_AREA_CODE.put("21", "辽宁");
        ID_CARD_AREA_CODE.put("22", "吉林");
        ID_CARD_AREA_CODE.put("23", "黑龙江");
        ID_CARD_AREA_CODE.put("31", "上海");
        ID_CARD_AREA_CODE.put("32", "江苏");
        ID_CARD_AREA_CODE.put("33", "浙江");
        ID_CARD_AREA_CODE.put("34", "安徽");
        ID_CARD_AREA_CODE.put("35", "福建");
        ID_CARD_AREA_CODE.put("36", "江西");
        ID_CARD_AREA_CODE.put("37", "山东");
        ID_CARD_AREA_CODE.put("41", "河南");
        ID_CARD_AREA_CODE.put("42", "湖北");
        ID_CARD_AREA_CODE.put("43", "湖南");
        ID_CARD_AREA_CODE.put("44", "广东");
        ID_CARD_AREA_CODE.put("45", "广西");
        ID_CARD_AREA_CODE.put("46", "海南");
        ID_CARD_AREA_CODE.put("50", "重庆");
        ID_CARD_AREA_CODE.put("51", "四川");
        ID_CARD_AREA_CODE.put("52", "贵州");
        ID_CARD_AREA_CODE.put("53", "云南");
        ID_CARD_AREA_CODE.put("54", "西藏");
        ID_CARD_AREA_CODE.put("61", "陕西");
        ID_CARD_AREA_CODE.put("62", "甘肃");
        ID_CARD_AREA_CODE.put("63", "青海");
        ID_CARD_AREA_CODE.put("64", "宁夏");
        ID_CARD_AREA_CODE.put("65", "新疆");
        ID_CARD_AREA_CODE.put("71", "台湾");
        ID_CARD_AREA_CODE.put("81", "香港");
        ID_CARD_AREA_CODE.put("82", "澳门");
        ID_CARD_AREA_CODE.put("91", "国外");
    }

    /**
     * 身份证校验位
     */
    public static final String[] ID_CARD_LAST_CODE = {"1", "0", "x", "9", "8", "7", "6", "5", "4", "3", "2"};
    /**
     * 身份证加权因子
     */
    public static final Integer[] ID_CARD_FACTOR = {7, 9, 10, 5, 8, 4, 2, 1, 6, 3, 7, 9, 10, 5, 8, 4, 2};

    /**
     * 统一社会信用代码校验位
     */
    private static final List<String> UNI_CERT_LAST_CODE = Arrays.asList(
            "0", "1", "2", "3", "4", "5", "6", "7", "8", "9",
            "A", "B", "C", "D", "E", "F", "G", "H", "J", "K",
            "L", "M", "N", "P", "Q", "R", "T", "U", "W", "X", "Y");
    /**
     * 统一社会信用代码加权因子
     */
    private static final Integer[] UNI_CERT_FACTOR = {1, 3, 9, 27, 19, 26, 16, 17, 20, 29, 25, 13, 8, 24, 10, 30, 28};


    /**
     * 校验规则：
     * 如果为15位，只能是15位数字；前两位满足省/直辖市的行政区划代码。
     * 如果为18位，允许为18位数字，如出现字母只能在最后一位，且仅能为“X”；
     * 18位中包含年月的字段满足日期的构成规则；前两位满足省/直辖市的行政区划代码；
     * 最后一位校验位满足身份证的校验规则（身份证校验规则见附录）。
     * 附录：身份证校验规则
     * 公民身份证号码校验公式为RESULT = ∑( A[i] * W[i] ) mod 11。
     * 其中,i表示号码字符从右至左包括校验码在内的位置序号;A[i]表示第I位置上的数字的数值;W[i]表示第i位置上的加权因子,其值如下:
     * <p>
     * i 18 17 16 15 14 13 12 11 10 9 8 7 6 5 4 3 2
     * W[i] 7 9 10 5 8 4 2 1 6 3 7 9 10 5 8 4 2
     * <p>
     * RESULT 0 1 2 3 4 5 6 7 8 9 10
     * 校验码A[1] 1 0 X 9 8 7 6 5 4 3 2
     *
     * @param idCard 待校验身份证
     * @return bool
     */
    public static boolean isIdCard(String idCard) {
        String ai = "";

        // 号码的长度 15位或18位
        if (idCard.length() != ID_CARD_LENGTH_15 && idCard.length() != ID_CARD_LENGTH_18) {
            return false;
        }

        // 数字 除最后以为都为数字
        if (idCard.length() == ID_CARD_LENGTH_18) {
            ai = idCard.substring(0, 17);
        } else {
            ai = idCard.substring(0, 6) + "19" + idCard.substring(6, 15);
        }
        if (!RegexUtils.isNumber(ai)) {
            return false;
        }

        // 出生年月是否有效
        String strYear = ai.substring(6, 10); // 年份
        String strMonth = ai.substring(10, 12); // 月份
        String strDay = ai.substring(12, 14); // 月份
        if (!RegexUtils.isDate(strYear + DATE_DELIMITER + strMonth + DATE_DELIMITER + strDay)) {
            return false;
        }

        if (Integer.parseInt(strMonth) > 12 || Integer.parseInt(strMonth) == 0) {
            return false;
        }

        if (Integer.parseInt(strDay) > 31 || Integer.parseInt(strDay) == 0) {
            return false;
        }

        // 地区码是否有效
        if (!ID_CARD_AREA_CODE.containsKey(ai.substring(0, 2))) {
            return false;
        }

        // 判断最后一位的值
        int totalMulAiWi = 0;
        for (int i = 0; i < 17; i++) {
            totalMulAiWi = totalMulAiWi + Integer.parseInt(String.valueOf(ai.charAt(i))) * ID_CARD_FACTOR[i];
        }
        int modValue = totalMulAiWi % 11;
        String strVerifyCode = ID_CARD_LAST_CODE[modValue];
        String validIdCard = ai + strVerifyCode;
        if (idCard.length() == ID_CARD_LENGTH_18) {
            return validIdCard.equalsIgnoreCase(idCard);
        }
        return true;
    }

    /**
     * 是否统一社会信用代码
     *
     * @param uniCert 待校验社会信用代码
     * @return bool
     */
    public static boolean isUniCert(String uniCert) {
        uniCert = trim(uniCert);
        // 校验身份证
        if (StringUtils.isBlank(uniCert) || uniCert.length() != 18) {
            return false;
        }
        final String upperCaseCode = uniCert.toUpperCase();
        // 统一社会信用代码由18位阿拉伯数字或英文大写字母表示（不包括I,O,Z,S,V以防止和阿拉伯字母混淆）
        if (upperCaseCode.contains("I") || upperCaseCode.contains("O") || upperCaseCode.contains("Z") || upperCaseCode.contains("S") || upperCaseCode.contains("V")) {
            return false;
        }
        char[] chars = upperCaseCode.toCharArray();
        int sumCode = 0;
        for (int i = 0; i < 17; i++) {
            String code = String.valueOf(chars[i]);
            int lastCodeIndex = UNI_CERT_LAST_CODE.indexOf(code);
            Integer factorNum = UNI_CERT_FACTOR[i];
            sumCode += (lastCodeIndex * factorNum);
        }
        int modCode = 31 - sumCode % 31;
        String lastCode = UNI_CERT_LAST_CODE.get(modCode % 31);
        return lastCode.equals(String.valueOf(chars[17]));
    }

    private static String trim(String str) {
        return str.replace("\n", "").replace(" ", "").trim();
    }

    public static void main(String[] args) {
        System.out.println(isUniCert("91350100M000100Y43"));
    }

}
