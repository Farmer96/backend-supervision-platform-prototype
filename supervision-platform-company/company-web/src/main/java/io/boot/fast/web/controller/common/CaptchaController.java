package io.boot.fast.web.controller.common;

import com.google.code.kaptcha.Producer;
import io.boot.fast.cache.redis.RedisService;
import io.boot.fast.common.annotation.NoAuthRequited;
import io.boot.fast.common.domain.R;
import io.boot.fast.common.utils.StringUtils;
import io.boot.fast.common.utils.sign.Base64;
import io.boot.fast.common.utils.uuid.IdUtils;
import io.boot.fast.services.service.ISysConfigService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.util.FastByteArrayOutputStream;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.imageio.ImageIO;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.awt.image.BufferedImage;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * 验证码操作处理
 *
 * @author admin
 */
@RestController
@Api(tags = "图形验证码")
public class CaptchaController {
    @Resource(name = "captchaProducer")
    private Producer captchaProducer;

    @Resource(name = "captchaProducerMath")
    private Producer captchaProducerMath;

    @Autowired
    private RedisService redisService;

    @Value("${project-config.captchaType:char}")
    private String captchaType;

    @Autowired
    private ISysConfigService configService;

    @Autowired
    private RedisTemplate<String, String> redisTemplate;

    /**
     * 生成验证码
     */
    @GetMapping("/captchaImage")
    @ApiOperation("生成图形验证码")
    @NoAuthRequited
    public R<Map<String, String>> generateCaptcha(@RequestParam(value = "uuid", required = false) String uuid, HttpServletRequest request, HttpServletResponse response) throws Exception {
        // 生成验证码文本
        String captchaText = captchaProducer.createText();

        // 获取captchaToken
        String captchaToken = StringUtils.isNotEmpty(uuid) ? uuid : IdUtils.simpleUUID();

        // 存储到Redis，5分钟过期
        redisTemplate.opsForValue().set(
                "captcha:" + captchaToken,
                captchaText,
                5, TimeUnit.MINUTES
        );

        // 生成验证码图片并转换为base64
        BufferedImage image = captchaProducer.createImage(captchaText);
        FastByteArrayOutputStream os = new FastByteArrayOutputStream();
        ImageIO.write(image, "jpg", os);
        String base64Image = Base64.encode(os.toByteArray());

        // 返回JSON数据
        Map<String, String> result = new HashMap<>();
        result.put("captchaToken", captchaToken);
        result.put("captchaImage", "data:image/jpg;base64," + base64Image);

        return R.success(result);
    }

    @ApiModel("图形验证码")
    public static class CaptchaVo {
        @ApiModelProperty("图形验证码是否关闭")
        private boolean captchaOnOff;
        @ApiModelProperty("图形验证码唯一标识")
        private String uuid;
        @ApiModelProperty("图形验证码base64")
        private String img;

        public boolean isCaptchaOnOff() {
            return captchaOnOff;
        }

        public void setCaptchaOnOff(boolean captchaOnOff) {
            this.captchaOnOff = captchaOnOff;
        }

        public String getUuid() {
            return uuid;
        }

        public void setUuid(String uuid) {
            this.uuid = uuid;
        }

        public String getImg() {
            return img;
        }

        public void setImg(String img) {
            this.img = img;
        }
    }
}
