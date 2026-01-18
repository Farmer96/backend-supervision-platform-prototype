package io.boot.fast.web.config;

import io.boot.fast.common.utils.DateUtil;
import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.*;
import com.fasterxml.jackson.datatype.jdk8.Jdk8Module;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.convert.converter.Converter;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Date;

/**
 * jackson 序列化/反序列化配置
 * 参数接收配置等
 */
@Component
@Configuration
@SuppressWarnings("all")
public class JacksonConverter {

    /**
     * json 格式处理 @RequestBody注解使用
     */
    @Bean
    public ObjectMapper getObjectMapper() {
        ObjectMapper om = new ObjectMapper();

        JavaTimeModule javaTimeModule = new JavaTimeModule();
        javaTimeModule.addSerializer(LocalDateTime.class, new LocalDateTimeSerializer());
        javaTimeModule.addDeserializer(LocalDateTime.class, new LocalDateTimeDeserializer());
        javaTimeModule.addSerializer(LocalDate.class, new LocalDateSerializer());
        javaTimeModule.addDeserializer(LocalDate.class, new LocalDateDeserializer());
        javaTimeModule.addSerializer(LocalTime.class, new LocalTimeSerializer());
        javaTimeModule.addDeserializer(LocalTime.class, new LocalTimeDeserializer());
        javaTimeModule.addSerializer(Date.class, new DateSerializer());
        javaTimeModule.addDeserializer(Date.class, new DateDeserializer());

//        SimpleModule longModule = new SimpleModule();
//        longModule.addSerializer(Long.class, ToStringSerializer.instance);
//        longModule.addDeserializer(Long.class, new LongDeserializer());

        om.registerModule(new Jdk8Module());
        om.registerModule(javaTimeModule);
//        om.registerModule(longModule);

        om.configure(DeserializationFeature.READ_UNKNOWN_ENUM_VALUES_AS_NULL, true);
        om.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
        return om;
    }

    //Date 反序列化
    public static class DateDeserializer extends JsonDeserializer<Date> {
        @Override
        public Date deserialize(JsonParser jsonParser, DeserializationContext deserializationContext) throws IOException {
            String valueAsString = jsonParser.getValueAsString();
            if (!StringUtils.hasText(valueAsString)) {
                return null;
            }
            return DateUtil.parseDate(valueAsString);
//            long timestamp = Long.parseLong(valueAsString);
//            return new Date(timestamp);
        }
    }

    //Date 序列化
    public static class DateSerializer extends JsonSerializer<Date> {
        @Override
        public void serialize(Date date, JsonGenerator jsonGenerator, SerializerProvider serializerProvider) throws IOException {
//            Long timestamp = date.getTime();
//            jsonGenerator.writeString(String.valueOf(timestamp));
            jsonGenerator.writeString(DateUtil.parseDateToStr(DateUtil.YYYY_MM_DD_HH_MM_SS, date));
        }
    }

    //LocalDateTime 反序列化
    public static class LocalDateTimeDeserializer extends JsonDeserializer<LocalDateTime> {
        @Override
        public LocalDateTime deserialize(JsonParser jsonParser, DeserializationContext deserializationContext) throws IOException {
            String valueAsString = jsonParser.getValueAsString();
            if (!StringUtils.hasText(valueAsString)) {
                return null;
            }
//            long timestamp = Long.parseLong(valueAsString);
//            Instant instant = Instant.ofEpochMilli(timestamp);
//            ZoneId zone = ZoneId.systemDefault();
//            return LocalDateTime.ofInstant(instant, zone);
            return DateUtil.toLocalDateTime(valueAsString);
        }
    }

    //LocalDateTime 序列化
    public static class LocalDateTimeSerializer extends JsonSerializer<LocalDateTime> {
        @Override
        public void serialize(LocalDateTime localDateTime, JsonGenerator jsonGenerator, SerializerProvider serializerProvider) throws IOException {
//            Long timestamp = localDateTime.toInstant(ZoneOffset.ofHours(8)).toEpochMilli();
//            jsonGenerator.writeString(String.valueOf(timestamp));
            jsonGenerator.writeString(DateUtil.toString(localDateTime));
        }
    }

    //LocalDate 反序列化
    public static class LocalDateDeserializer extends JsonDeserializer<LocalDate> {
        @Override
        public LocalDate deserialize(JsonParser jsonParser, DeserializationContext deserializationContext) throws IOException {
            String valueAsString = jsonParser.getValueAsString();
            if (!StringUtils.hasText(valueAsString)) {
                return null;
            }
//            long timestamp = Long.parseLong(valueAsString);
//            Instant instant = Instant.ofEpochMilli(timestamp);
//            ZoneId zone = ZoneId.systemDefault();
//            return LocalDateTime.ofInstant(instant, zone).toLocalDate();
            return DateUtil.toLocalDate(valueAsString);
        }
    }

    //LocalDate 序列化
    public static class LocalDateSerializer extends JsonSerializer<LocalDate> {
        @Override
        public void serialize(LocalDate localDate, JsonGenerator jsonGenerator, SerializerProvider serializerProvider) throws IOException {
//            Long timestamp = localDate.atStartOfDay().toInstant(ZoneOffset.ofHours(8)).toEpochMilli();
//            jsonGenerator.writeString(String.valueOf(timestamp));
            jsonGenerator.writeString(DateUtil.toString(localDate));
        }
    }

    //LocalTime 反序列化
    public static class LocalTimeDeserializer extends JsonDeserializer<LocalTime> {
        @Override
        public LocalTime deserialize(JsonParser jsonParser, DeserializationContext deserializationContext) throws IOException {
            String valueAsString = jsonParser.getValueAsString();
            if (!StringUtils.hasText(valueAsString)) {
                return null;
            }
//            long seconds = Long.parseLong(valueAsString);
//            //大于一天的秒数则认为是时间戳
//            if (seconds > LocalTime.MAX.toSecondOfDay()) {
//                Instant instant = Instant.ofEpochMilli(seconds);
//                ZoneId zone = ZoneId.systemDefault();
//                return LocalDateTime.ofInstant(instant, zone).toLocalTime();
//            }
//            return LocalTime.ofSecondOfDay(seconds);
            return DateUtil.toLocalTime(valueAsString);
        }
    }

    //LocalTime 序列化
    public static class LocalTimeSerializer extends JsonSerializer<LocalTime> {
        @Override
        public void serialize(LocalTime localtime, JsonGenerator jsonGenerator, SerializerProvider serializerProvider) throws IOException {
//            int seconds = localtime.toSecondOfDay();
//            jsonGenerator.writeString(String.valueOf(seconds));
            jsonGenerator.writeString(DateUtil.toString(localtime));
        }
    }

    //Long反序列化字符串
    public static class LongDeserializer extends JsonDeserializer<Long> {
        @Override
        public Long deserialize(JsonParser jsonParser, DeserializationContext deserializationContext) throws IOException {

            String valueAsString = jsonParser.getValueAsString();
            if (!StringUtils.hasText(valueAsString)) {
                return null;
            }
            return Long.valueOf(valueAsString);
        }
    }

    @Bean
    MappingJackson2HttpMessageConverter mappingJackson2HttpMessageConverter(ObjectMapper objectMapper) {
        return new MappingJackson2HttpMessageConverter(objectMapper);
    }

    /**
     * 单独时间格式处理 @RequestParam注解使用
     */
    @Bean
    public Converter<String, LocalDateTime> localDateTimeConvert() {
        return new Converter<String, LocalDateTime>() {
            @Override
            public LocalDateTime convert(String source) {

                try {
                    if (!StringUtils.hasText(source)) {
                        return null;
                    }
//                    Instant instant = Instant.ofEpochMilli(Long.parseLong(source));
//                    ZoneId zone = ZoneId.systemDefault();
//                    return LocalDateTime.ofInstant(instant, zone);
                    return DateUtil.toLocalDateTime(source);

                } catch (Exception e) {
                    e.printStackTrace();
                }
                return null;
            }
        };
    }

    @Bean
    public Converter<String, LocalDate> localDateConvert() {
        return new Converter<String, LocalDate>() {
            @Override
            public LocalDate convert(String source) {

                try {
                    if (!StringUtils.hasText(source)) {
                        return null;
                    }
//                    long timestamp = Long.parseLong(source);
//                    Instant instant = Instant.ofEpochMilli(timestamp);
//                    ZoneId zone = ZoneId.systemDefault();
//                    return LocalDateTime.ofInstant(instant, zone).toLocalDate();
                    return DateUtil.toLocalDate(source);
                } catch (Exception e) {
                    e.printStackTrace();
                }
                return null;
            }
        };
    }

    @Bean
    public Converter<String, LocalTime> localTimeConvert() {
        return new Converter<String, LocalTime>() {
            @Override
            public LocalTime convert(String source) {

                try {
                    if (!StringUtils.hasText(source)) {
                        return null;
                    }
//                    long seconds = Long.parseLong(source);
//                    //大于一天的秒数则认为是时间戳
//                    if (seconds > LocalTime.MAX.toSecondOfDay()) {
//                        Instant instant = Instant.ofEpochMilli(seconds);
//                        ZoneId zone = ZoneId.systemDefault();
//                        return LocalDateTime.ofInstant(instant, zone).toLocalTime();
//                    }
//                    return LocalTime.ofSecondOfDay(seconds);
                    return DateUtil.toLocalTime(source);
                } catch (Exception e) {
                    e.printStackTrace();
                }
                return null;
            }
        };
    }

    @Bean
    public Converter<String, Date> dateConvert() {
        return new Converter<String, Date>() {
            @Override
            public Date convert(String source) {
                try {
                    if (!StringUtils.hasText(source)) {
                        return null;
                    }
//                    long timestamp = Long.parseLong(source);
//                    return new Date(timestamp);
                    return DateUtil.parseDate(source);
                } catch (Exception e) {
                    e.printStackTrace();
                }
                return null;
            }
        };
    }

    public static void main(String[] args) {
        // Do nothing
    }

}
