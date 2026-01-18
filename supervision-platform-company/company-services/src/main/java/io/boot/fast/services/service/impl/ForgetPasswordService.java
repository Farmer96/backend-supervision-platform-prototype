package io.boot.fast.services.service.impl;

import cn.hutool.extra.mail.MailAccount;
import io.boot.fast.cache.redis.RedisService;
import io.boot.fast.common.constant.Constants;
import io.boot.fast.common.domain.R;
import io.boot.fast.common.enums.SmsType;
import io.boot.fast.common.exception.BusinessException;
import io.boot.fast.common.exception.user.CaptchaException;
import io.boot.fast.common.exception.user.CaptchaExpireException;
import io.boot.fast.dao.domain.entity.SysUser;
import io.boot.fast.services.domain.model.ForgetPasswordSmsBody;
import io.boot.fast.services.domain.model.ForgetPasswordSubmitBody;
import io.boot.fast.services.domain.model.ForgetPasswordValidBody;
import io.boot.fast.services.helper.SecurityUtils;
import io.boot.fast.services.service.ISysConfigService;
import io.boot.fast.services.service.ISysUserService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * @author qq
 */
@Service
public class ForgetPasswordService {

    @Resource
    private RedisService redisService;

    @Resource
    private CaptchaCodeService captchaCodeService;


    @Resource
    private ISysUserService userService;

    @Resource
    private ISysConfigService configService;


    public void sendSms(ForgetPasswordSmsBody smsBody) {
        validateCaptcha(smsBody.getCode(), smsBody.getUuid());
        SysUser sysUser = userService.selectUserByUserName(smsBody.getUsername());
        if (sysUser == null || sysUser.getPhonenumber() == null) {
            throw new BusinessException("用户不存在");
        }
        if (!sysUser.getPhonenumber().equals(smsBody.getPhone())) {
            throw new BusinessException("用户名和手机号不一致");
        }
        captchaCodeService.sendSmsCode(smsBody.getPhone(), SmsType.USER_FORGET_PASSWORD.name());
    }

    public void sendMail(ForgetPasswordSmsBody smsBody, MailAccount mailAccount) {
        validateCaptcha(smsBody.getCode(), smsBody.getUuid());
        SysUser sysUser = userService.selectUserByUserName(smsBody.getUsername());
        if (sysUser == null || sysUser.getEmail() == null) {
            throw new BusinessException("用户不存在");
        }
        if (!sysUser.getEmail().equals(smsBody.getPhone())) {
            throw new BusinessException("用户名和邮箱不一致");
        }
        captchaCodeService.sendMailCode(smsBody.getPhone(), SmsType.USER_FORGET_PASSWORD.name(), mailAccount);
    }

    public void validMailCode(ForgetPasswordValidBody validBody) {
        SysUser sysUser = userService.selectUserByUserName(validBody.getUsername());
        if (sysUser == null || sysUser.getEmail() == null) {
            throw new BusinessException("用户不存在");
        }
        if (!sysUser.getEmail().equals(validBody.getPhone())) {
            throw new BusinessException("用户名和邮箱不一致");
        }
        captchaCodeService.repeatableValidate(validBody.getPhone(), SmsType.USER_FORGET_PASSWORD.name(), validBody.getCode());
    }


    public void resetPassword(ForgetPasswordSubmitBody submitBody) {
        if (!submitBody.getPassword().equals(submitBody.getPasswordConfirm())) {
            throw new BusinessException("密码不一致");
        }
        SysUser sysUser = userService.selectUserByUserName(submitBody.getUsername());
        if (sysUser == null || sysUser.getEmail() == null) {
            throw new BusinessException("用户不存在");
        }
        if (!sysUser.getEmail().equals(submitBody.getPhone())) {
            throw new BusinessException("用户名和邮箱不一致");
        }
        captchaCodeService.repeatableValidate(submitBody.getPhone(), SmsType.USER_FORGET_PASSWORD.name(), submitBody.getCode());

        userService.resetUserPwd(submitBody.getUsername(), SecurityUtils.encryptPassword(submitBody.getPassword()));
    }

    public void validateCaptcha(String code, String uuid) {
        boolean captchaOnOff = configService.selectCaptchaOnOff();
        if (!captchaOnOff) {
            return;
        }
        String verifyKey = Constants.CAPTCHA_CODE_KEY + uuid;
        String captcha = redisService.getCacheString(verifyKey);
        redisService.deleteObject(verifyKey);
        if (captcha == null) {
            throw new CaptchaExpireException();
        }
        if (!code.equalsIgnoreCase(captcha)) {
            throw new CaptchaException();
        }
    }
}
