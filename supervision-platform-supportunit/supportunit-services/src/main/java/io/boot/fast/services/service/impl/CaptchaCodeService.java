package io.boot.fast.services.service.impl;

import cn.hutool.core.util.RandomUtil;
import cn.hutool.extra.mail.MailAccount;
import cn.hutool.extra.mail.MailUtil;
import io.boot.fast.cache.common.CacheConstant;
import io.boot.fast.cache.redis.RedisService;
import io.boot.fast.common.enums.ProfileType;
import io.boot.fast.common.exception.BusinessException;
import io.boot.fast.common.extension.Function2;
import io.boot.fast.common.utils.DateUtil;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.concurrent.TimeUnit;


/**
 * @author qq on 2022/1/5
 */
@Service
@RequiredArgsConstructor
public class CaptchaCodeService {
    private final RedisService redisService;
    //发送间隔
    private static final long SEND_INTERVAL_MS = 60 * 1000L;
    //最大尝试次数
    private static final int MAX_TRY_TIMES = 5;
    //验证码缓存key user+类型
    public static final String CAPTCHA_CODE_KEY = "captcha_codes:%s:%s";

    @ApiModel("验证码")
    @Data
    @NoArgsConstructor
    public static class Captcha {
        @ApiModelProperty("验证码")
        private String code;
        @ApiModelProperty("发送时间戳")
        private Long sendTimestamp;
        @ApiModelProperty("重试次数")
        private Integer tried;
        @ApiModelProperty("过期时间")
        private Date expireTime;

        public Captcha(String code) {
            this.code = code;
            this.sendTimestamp = System.currentTimeMillis();
            this.tried = 0;
        }

        public Captcha(String code, Date expireTime) {
            this.code = code;
            this.sendTimestamp = System.currentTimeMillis();
            this.tried = 0;
            this.expireTime = expireTime;
        }
    }

    /**
     * 发送邮箱验证码
     *
     * @param user   手机号/邮箱
     * @param type   类型
     * @param sender 发送邮箱
     */
    public void sendMailCode(String user, String type, MailAccount sender) {
        send(user, type, (m, t) -> {
            if (ProfileType.getActiveProfile() == ProfileType.DEV) {
                return new Captcha("111111");
            }
            String code = RandomUtil.randomNumbers(6);
            MailUtil.send(sender, user, "验证码", "验证码为:" + code, false);
            return new Captcha(code);
        });
    }

    /**
     * 发送短信验证码
     *
     * @param user 手机号/邮箱
     * @param type 类型
     */
    public void sendSmsCode(String user, String type) {
        send(user, type, (m, t) -> {
            if (ProfileType.getActiveProfile() == ProfileType.DEV) {
                return new Captcha("111111");
            }
            //todo 短信机
            return null;
        });
    }

    /**
     * 发送验证码
     *
     * @param user         手机号/邮箱
     * @param type         类型
     * @param sendFunction 发送机
     */
    public void send(String user, String type, Function2<String, String, Captcha> sendFunction) {
        String key = CacheConstant.getKey(CAPTCHA_CODE_KEY, user, type);
        Captcha sms = redisService.getCacheObject(key, Captcha.class);
        if (sms != null) {
            Long lastSendTimestamp = sms.getSendTimestamp();
            if (System.currentTimeMillis() - lastSendTimestamp < SEND_INTERVAL_MS) {
                throw new BusinessException("发送太频繁了，请稍后再试");
            }
        }
        sms = sendFunction.apply(user, type);
        String code = sms.getCode();
        if (StringUtils.isBlank(code)) {
            //处理短信机不返回验证码的情况
            sms.setCode(user);
        }
        Date expireTime = sms.getExpireTime();
        if (expireTime == null) {
            //默认5分钟过期
            expireTime = DateUtil.addMinutes(new Date(), 5);
        }
        redisService.setCacheObject(key, sms);
        redisService.expireAt(key, expireTime);
    }

    /**
     * 验证验证码
     *
     * @param user 手机号/邮箱
     * @param type 类型
     * @param code 验证嘛
     */
    public void validate(String user, String type, String code) {
        String key = CacheConstant.getKey(CAPTCHA_CODE_KEY, user, type);
        repeatableValidate(user, type, code);
        redisService.deleteObject(key);
    }

    /**
     * 验证验证码,可重复验证
     *
     * @param user 手机号/邮箱
     * @param type 类型
     * @param code 验证码
     */
    public void repeatableValidate(String user, String type, String code) {
        String key = CacheConstant.getKey(CAPTCHA_CODE_KEY, user, type);
        Captcha sms = redisService.getCacheObject(key, Captcha.class);
        if (sms == null) {
            throw new BusinessException("验证码已失效");
        }
        if (sms.getTried() >= MAX_TRY_TIMES) {
            throw new BusinessException("尝试次数过多，请重新发送");
        }
        if (StringUtils.isBlank(code) || (!code.equalsIgnoreCase(sms.getCode()) && !user.equalsIgnoreCase(sms.getCode()))) {
            sms.setTried(sms.getTried() + 1);
            redisService.setCacheObject(key, sms);
            throw new BusinessException("验证码不正确");
        }
        redisService.expire(key, CacheConstant.CACHE_TIME_M_5, TimeUnit.SECONDS);//续期
    }
}
