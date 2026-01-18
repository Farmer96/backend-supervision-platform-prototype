package io.boot.fast.common.utils.sql;

import io.boot.fast.common.exception.util.UtilException;
import io.boot.fast.common.utils.StringUtils;
import org.springframework.util.CollectionUtils;

import java.util.Collection;
import java.util.stream.Collectors;

/**
 * sql操作工具类
 *
 * @author admin
 */
public class SqlUtil {
    /**
     * 仅支持字母、数字、下划线、空格、逗号、小数点（支持多个字段排序）
     */
    public static String SQL_PATTERN = "[a-zA-Z0-9_\\ \\,\\.]+";

    /**
     * 检查字符，防止注入绕过
     */
    public static String escapeOrderBySql(String value) {
        if (StringUtils.isNotEmpty(value) && !isValidOrderBySql(value)) {
            throw new UtilException("参数不符合规范，不能进行查询");
        }
        return value;
    }

    /**
     * 验证 order by 语法是否符合规范
     */
    public static boolean isValidOrderBySql(String value) {
        return value.matches(SQL_PATTERN);
    }


    public static String intIn(Collection<Integer> joins) {
        if (CollectionUtils.isEmpty(joins)) {
            return "";
        }
        return joins.stream().map(Object::toString).collect(Collectors.joining(","));
    }

    public static String stringIn(Collection<String> joins) {
        if (CollectionUtils.isEmpty(joins)) {
            return "";
        }
        return joins.stream().map(x -> "'" + x + "'").collect(Collectors.joining(","));
    }
}
