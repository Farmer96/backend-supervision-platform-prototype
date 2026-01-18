package io.boot.fast.common.utils.verify;

import java.util.regex.Pattern;
import java.util.regex.Matcher;

public class Regex {
    //^:匹配字符串是否以制定表达式开头
    //如：^[0-9]+
    //$:匹配字符串是否以制定表达式结尾
    //如：[0-9]+$
    public static void RegexFile(String fileUrl,String text)
    {
        Pattern pattern = Pattern.compile("^abc\\d+$"); // 匹配以"abc"开始，以一个或多个数字结束的字符串
        Matcher matcher = pattern.matcher(text);
 
        if (matcher.matches()) { // 检查整个字符串是否完全匹配模式
            System.out.println("The string matches the pattern.");
        } else {
            System.out.println("The string does not match the pattern.");
        }
    }

    public static boolean RegexText(String regex,String text)
    {
        boolean flag = false;
        do
        {
            if( text.isEmpty() || regex.isEmpty()) break;
            Pattern pattern = Pattern.compile("^abc\\d+$"); // 匹配以"abc"开始，以一个或多个数字结束的字符串
            Matcher matcher = pattern.matcher(text);
            if (matcher.matches()) { // 检查整个字符串是否完全匹配模式
                //System.out.println("The string matches the pattern.");
                flag = true;
            }
        }while(false);
        return flag;
    }

}
