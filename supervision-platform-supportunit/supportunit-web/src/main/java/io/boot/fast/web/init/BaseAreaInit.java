package io.boot.fast.web.init;

import cn.hutool.core.io.FileUtil;
import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import io.boot.fast.dao.domain.entity.BaseArea;
import io.boot.fast.dao.mapper.BaseAreaMapper;
import io.boot.fast.dao.repository.BaseAreaRepository;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.IOUtils;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;
import org.springframework.util.ResourceUtils;

import javax.annotation.Resource;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * @author qq
 */
@Component
@Slf4j
public class BaseAreaInit implements ApplicationRunner {


    @Resource
    private BaseAreaMapper baseAreaMapper;

    @Resource
    private BaseAreaRepository baseAreaRepository;


    @Override
    public void run(ApplicationArguments args) throws Exception {
        try {
            List<BaseArea> area = baseAreaMapper.selectList(Wrappers.<BaseArea>lambdaQuery().eq(BaseArea::getAreaCode, "110000"));
            if (CollectionUtils.isEmpty(area)) {
                InputStream inputStream = new ClassPathResource("base_area.json").getInputStream();
                String json = IOUtils.toString(inputStream, StandardCharsets.UTF_8);
                List<BaseArea> baseAreas = JSON.parseArray(json, BaseArea.class);
                baseAreaRepository.saveAll(baseAreas);
            }
        } catch (Exception ex) {
            log.error("初始化行政区划数据失败", ex);
        }
    }
}
