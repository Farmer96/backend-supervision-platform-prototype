package io.boot.fast.common.utils;

import org.apache.commons.lang3.time.DateFormatUtils;

import java.lang.management.ManagementFactory;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.Calendar;
import java.util.Date;

/**
 * 时间工具类
 *
 * @author admin
 */
public class DateUtil extends org.apache.commons.lang3.time.DateUtils {
    public static final String YYYY = "yyyy";

    public static final String YYYY_MM = "yyyy-MM";

    public static final String YYYY_MM_DD = "yyyy-MM-dd";

    public static final String YYYYMMDDHHMMSS = "yyyyMMddHHmmss";

    public static final String YYYYMMDD = "yyyyMMdd";

    public static final String YYYY_MM_DD_HH_MM_SS = "yyyy-MM-dd HH:mm:ss";

    public static String HH_MM_SS = "HH:mm:ss";

    public static final DateTimeFormatter DATETIME_FORMATTER = DateTimeFormatter.ofPattern(YYYY_MM_DD_HH_MM_SS);
    public static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern(YYYY_MM_DD);
    public static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern(HH_MM_SS);

    private static final String[] PARSE_PATTERNS = {
            YYYY_MM_DD, YYYY_MM_DD_HH_MM_SS, "yyyy-MM-dd HH:mm", YYYY_MM,
            "yyyy/MM/dd", "yyyy/MM/dd HH:mm:ss", "yyyy/MM/dd HH:mm", "yyyy/MM",
            "yyyy.MM.dd", "yyyy.MM.dd HH:mm:ss", "yyyy.MM.dd HH:mm", "yyyy.MM"};

    public static LocalDateTime toLocalDateTime(String timeStr) {
        return LocalDateTime.parse(timeStr, DATETIME_FORMATTER);
    }

    public static LocalDate toLocalDate(String timeStr) {
        return LocalDateTime.parse(timeStr, DATE_FORMATTER).toLocalDate();
    }

    public static LocalTime toLocalTime(String timeStr) {
        return LocalTime.parse(timeStr, TIME_FORMATTER);
    }

    public static String toString(LocalDateTime localDateTime) {
        return localDateTime.format(DATETIME_FORMATTER);
    }

    public static String toString(LocalDate localDate) {
        return localDate.format(DATE_FORMATTER);
    }

    public static String toString(LocalTime localTime) {
        return localTime.format(TIME_FORMATTER);
    }

    /**
     * LocalDateTime ==> Date
     */
    public static Date toDate(LocalDateTime temporalAccessor) {
        if (temporalAccessor == null) {
            return null;
        }
        ZonedDateTime zdt = temporalAccessor.atZone(ZoneId.systemDefault());
        return Date.from(zdt.toInstant());
    }

    /**
     * LocalDate ==> Date
     */
    public static Date toDate(LocalDate temporalAccessor) {
        if (temporalAccessor == null) {
            return null;
        }
        LocalDateTime localDateTime = LocalDateTime.of(temporalAccessor, LocalTime.of(0, 0, 0));
        ZonedDateTime zdt = localDateTime.atZone(ZoneId.systemDefault());
        return Date.from(zdt.toInstant());
    }

    /**
     * Date ==> LocalDateTime
     */
    public static LocalDateTime toLocalDateTime(Date date) {
        if (date == null) {
            return null;
        }
        ZonedDateTime zdt = date.toInstant().atZone(ZoneId.systemDefault());
        return zdt.toLocalDateTime();
    }

    /**
     * Date ==> LocalDate
     */
    public static LocalDate toLocalDate(Date date) {
        if (date == null) {
            return null;
        }
        ZonedDateTime zdt = date.toInstant().atZone(ZoneId.systemDefault());
        return zdt.toLocalDate();
    }

    /**
     * 结束时刻
     */
    public static Date toDayEnding(Date date) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);
        calendar.set(Calendar.HOUR_OF_DAY, 23);
        calendar.set(Calendar.MINUTE, 59);
        calendar.set(Calendar.SECOND, 59);
        calendar.set(Calendar.MILLISECOND, 999);
        return calendar.getTime();
    }

    /**
     * 开始时刻
     */
    public static Date toDayBeginning(Date date) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);
        return calendar.getTime();
    }

    /**
     * 获取七天前日期
     */
    public static Date getSevenDaysAgo() {
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(new Date()); // 设置为当前日期
        calendar.add(Calendar.DAY_OF_MONTH, -7); // 减去7天
        return calendar.getTime();
    }

    /**
     * 获取当前Date型日期
     *
     * @return Date() 当前日期
     */
    public static Date getNowDate() {
        return new Date();
    }

    /**
     * 获取当前日期, 默认格式为yyyy-MM-dd
     *
     * @return String
     */
    public static String getDate() {
        return dateTimeNow(YYYY_MM_DD);
    }

    public static String getTime() {
        return dateTimeNow(YYYY_MM_DD_HH_MM_SS);
    }

    public static String dateTimeNow() {
        return dateTimeNow(YYYYMMDDHHMMSS);
    }

    public static String dateTimeNow(final String format) {
        return parseDateToStr(format, new Date());
    }

    public static String dateTime(final Date date) {
        return parseDateToStr(YYYY_MM_DD, date);
    }

    public static String parseDateToStr(final String format, final Date date) {
        return new SimpleDateFormat(format).format(date);
    }

    public static Date dateTime(final String format, final String ts) {
        try {
            return new SimpleDateFormat(format).parse(ts);
        } catch (ParseException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * 时间转字符串
     */
    public static String dateTimeToStr(final Date time, final String ts) {
        // 定义日期格式
        SimpleDateFormat sdf = new SimpleDateFormat(ts);

        return  sdf.format(time);
    }

    /**
     * 日期路径 即年/月/日 如2018/08/08
     */
    public static String datePath() {
        Date now = new Date();
        return DateFormatUtils.format(now, "yyyy/MM/dd");
    }

    /**
     * 日期路径 即年/月/日 如20180808
     */
    public static String dateTime() {
        Date now = new Date();
        return DateFormatUtils.format(now, "yyyyMMdd");
    }

    /**
     * 日期型字符串转化为日期 格式
     */
    public static Date parseDate(Object str) {
        if (str == null) {
            return null;
        }
        try {
            return parseDate(str.toString(), PARSE_PATTERNS);
        } catch (ParseException e) {
            return null;
        }
    }

    /**
     * 获取服务器启动时间
     */
    public static Date getServerStartDate() {
        long time = ManagementFactory.getRuntimeMXBean().getStartTime();
        return new Date(time);
    }

    // 获取指定年月的开始时间（当月第一天的 00:00:00）
    public static LocalDateTime getStartOfMonth(int year, int month) {
        return LocalDate.of(year, month, 1)
                .atStartOfDay(); // 返回当天的起始时间（00:00:00）
    }

    // 获取指定年月的结束时间（当月最后一天的 23:59:59.999999999）
    public static LocalDateTime getEndOfMonth(int year, int month) {
        return YearMonth.of(year, month)
                .atEndOfMonth() // 返回当月最后一天的日期
                .atTime(23, 59, 59, 999999999); // 设置到当天最后一纳秒
    }

    // 获取指定年月的开始时间（字符串格式）
    public static String getStartOfMonth(String yearMonth, String pattern) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern(pattern);
        YearMonth ym = YearMonth.parse(yearMonth, DateTimeFormatter.ofPattern("yyyy-MM"));
        return ym.atDay(1).format(formatter);
    }

    // 获取指定年月的结束时间（字符串格式）
    public static String getEndOfMonth(String yearMonth, String pattern) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern(pattern);
        YearMonth ym = YearMonth.parse(yearMonth, DateTimeFormatter.ofPattern("yyyy-MM"));
        return ym.atEndOfMonth().format(formatter);
    }

    // 获取上月年月（字符串格式）
    public static String getLastYearMonth() {
        LocalDate currentDate = LocalDate.now();
        LocalDate lastMonthDate = currentDate.minusMonths(1);
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern(YYYY_MM);
        return lastMonthDate.format(formatter);
    }

    /**
     * 计算两个时间差
     */
    public static String getDatePoor(Date endDate, Date nowDate) {
        long nd = 1000L * 24 * 60 * 60L;
        long nh = 1000L * 60 * 60L;
        long nm = 1000L * 60L;
        // long ns = 1000;
        // 获得两个时间的毫秒时间差异
        long diff = endDate.getTime() - nowDate.getTime();
        // 计算差多少天
        long day = diff / nd;
        // 计算差多少小时
        long hour = diff % nd / nh;
        // 计算差多少分钟
        long min = diff % nd % nh / nm;
        // 计算差多少秒//输出结果
        // long sec = diff % nd % nh % nm / ns;
        return day + "天" + hour + "小时" + min + "分钟";
    }

    public static void main(String[] args) {
        //do nothing
    }
}
