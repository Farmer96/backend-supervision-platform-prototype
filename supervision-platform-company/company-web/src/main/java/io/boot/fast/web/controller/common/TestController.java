package io.boot.fast.web.controller.common;

import com.alibaba.fastjson.JSON;
import io.boot.fast.cache.redis.RedisService;
import io.boot.fast.common.annotation.RepeatSubmit;
import io.boot.fast.common.domain.R;
import io.boot.fast.framework.web.controller.BaseController;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.apache.commons.io.IOUtils;
import org.springframework.boot.autoconfigure.condition.ConditionalOnExpression;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;

/**
 * 测试方法
 *
 * @author admin
 */
@Api(tags = "测试")
@RestController
@RequestMapping("/api/test")
@ConditionalOnExpression("'${spring.profiles.active:dev}' eq 'dev' or '${spring.profiles.active:test}' eq 'test'")
@SuppressWarnings("all")
public class TestController extends BaseController {

    @Resource
    private RedisService redisService;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Json {
        private Long id;
        private String name;
    }

    @PostMapping(value = "/common")
    @ApiOperation("common")
    @RepeatSubmit(interval = 5000)
    public R<?> common(@RequestBody(required = false) Json json) throws Exception {
//        Thread.sleep(10000);
        System.out.println("json=>"+JSON.toJSONString(json));
        return R.success(json);
    }

    @PostMapping(value = "/common1")
    @ApiOperation("common1")
    @RepeatSubmit(interval = 5000)
    public R<?> common1(Json json) throws Exception {
//        Thread.sleep(10000);
        System.out.println("json=>"+JSON.toJSONString(json));
        return R.success(json);
    }

    @PostMapping(value = "/file")
    @ApiOperation("file")
    public R<?> file(@RequestPart MultipartFile file) throws Exception {
        long size = file.getSize();
        byte[] files = new byte[(int)size];
        IOUtils.readFully(file.getInputStream(), files);
        System.out.println("files size=>"+files.length);
        return R.success(size);
    }


    public static void main(String[] args) throws Exception {
        //do nothing

    }
}
