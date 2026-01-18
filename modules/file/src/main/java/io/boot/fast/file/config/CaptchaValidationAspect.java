package io.boot.fast.file.config;

import io.boot.fast.common.utils.StringUtils;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.servlet.http.HttpServletRequest;
import java.util.concurrent.TimeUnit;

@Aspect
@Component
public class CaptchaValidationAspect {

    @Autowired
    private RedisTemplate<String, String> redisTemplate;

    @Pointcut("@annotation(requireCaptcha)")
    public void captchaPointcut(RequireCaptcha requireCaptcha) {
    }

    @Around("captchaPointcut(requireCaptcha)")
    public Object validateCaptcha(ProceedingJoinPoint joinPoint, RequireCaptcha requireCaptcha) throws Throwable {
        HttpServletRequest request = ((ServletRequestAttributes) RequestContextHolder.currentRequestAttributes()).getRequest();

        // 1. 从请求参数或请求头获取captchaToken
        String captchaToken = request.getParameter("captchaToken");
        if (StringUtils.isEmpty(captchaToken)) {
            captchaToken = request.getHeader("X-Captcha-Token");
        }

        // 2. 从请求参数或请求头获取captcha
        String captcha = request.getParameter("captcha");
        if (StringUtils.isEmpty(captcha)) {
            captcha = request.getHeader("X-Captcha");
        }

        // 3. 检查验证码是否为空
        if (StringUtils.isEmpty(captcha)) {
            throw new SecurityException("验证码不能为空");
        }

        // 4. 从Redis获取存储的验证码
        String storedCaptcha = redisTemplate.opsForValue().get("captcha:" + captchaToken);

        // 5. 检查验证码是否存在
        if (storedCaptcha == null) {
            throw new SecurityException("验证码已过期，请刷新");
        }

        // 6. 验证验证码
        if (!storedCaptcha.equalsIgnoreCase(captcha)) {
            // 验证码错误时进行频率限制
            String rateKey = "captcha_rate:" + captchaToken;
            Long count = redisTemplate.opsForValue().increment(rateKey, 1);
            if (count != null && count == 1) {
                redisTemplate.expire(rateKey, 1, TimeUnit.MINUTES);
            }
            if (count != null && count > 3) {
                throw new SecurityException("操作过于频繁，请稍后再试");
            }
            throw new SecurityException("验证码错误");
        }

        // 7. 验证成功，删除验证码
        redisTemplate.delete("captcha:" + captchaToken);

        // 8. 清除频率计数器（如果有的话）
        String rateKey = "captcha_rate:" + captchaToken;
        redisTemplate.delete(rateKey);

        // 9. 继续执行业务逻辑
        return joinPoint.proceed();
    }
}