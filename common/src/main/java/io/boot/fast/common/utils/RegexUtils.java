package io.boot.fast.common.utils;

import org.springframework.util.StringUtils;

import javax.annotation.Nonnull;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * @author qq on 2022/1/13
 */
public abstract class RegexUtils {

    public static final Pattern ID_CARD_PATTERN = Pattern.compile("(^[1-9]\\d{5}(18|19|([23]\\d))\\d{2}((0[1-9])|(10|11|12))(([0-2][1-9])|10|20|30|31)\\d{3}[0-9Xx]$)|(^[1-9]\\d{5}\\d{2}((0[1-9])|(10|11|12))(([0-2][1-9])|10|20|30|31)\\d{2}$)");
    public static final Pattern NUMBER_PATTERN = Pattern.compile("[0-9]*");
    public static final Pattern DATE_PATTERN = Pattern.compile("^((\\d{2}(([02468][048])|([13579][26]))[\\-/\\s]?((((0?[13578])|(1[02]))[\\-/\\s]?((0?[1-9])|([1-2][0-9])|(3[01])))|(((0?[469])|(11))[\\-/\\s]?((0?[1-9])|([1-2][0-9])|(30)))|(0?2[\\-/\\s]?((0?[1-9])|([1-2][0-9])))))|(\\d{2}(([02468][1235679])|([13579][01345789]))[\\-/\\s]?((((0?[13578])|(1[02]))[\\-/\\s]?((0?[1-9])|([1-2][0-9])|(3[01])))|(((0?[469])|(11))[\\-/\\s]?((0?[1-9])|([1-2][0-9])|(30)))|(0?2[\\-/\\s]?((0?[1-9])|(1[0-9])|(2[0-8]))))))(\\s(((0?[0-9])|([1-2][0-3])):([0-5]?[0-9])((\\s)|(:([0-5]?[0-9])))))?$");


    /**
     * 校验身份证
     *
     * @param text 身份证号码验证
     * @return bool
     */
    public static boolean isIdCardNo(String text) {
        if (!StringUtils.hasText(text)) {
            return false;
        }
        return match(text, ID_CARD_PATTERN);
    }

    /**
     * 是否数字
     *
     * @param number
     * @return
     */
    public static boolean isNumber(String number) {
        Matcher matcher = NUMBER_PATTERN.matcher(number);
        return matcher.matches();
    }

    /**
     * 是否日期
     *
     * @param date
     * @return
     */
    public static boolean isDate(String date) {
        Matcher matcher = DATE_PATTERN.matcher(date);
        return matcher.matches();
    }

    public static boolean match(@Nonnull String text, @Nonnull String reg) {
        return match(text, Pattern.compile(reg));
    }

    private static boolean match(@Nonnull String text, @Nonnull Pattern pattern) {
        return pattern.matcher(text).matches();
    }

    public static void main(String[] args) {

    }
}
