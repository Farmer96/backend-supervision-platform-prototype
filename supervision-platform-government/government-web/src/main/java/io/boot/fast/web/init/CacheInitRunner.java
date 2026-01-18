package io.boot.fast.web.init;

import io.boot.fast.services.service.ISysConfigService;
import io.boot.fast.services.service.ISysDictTypeService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

/**
 * @author qq on 2022/8/4
 */
@Component
@Slf4j
public class CacheInitRunner implements ApplicationRunner {

    @Autowired
    private ISysDictTypeService dictTypeService;

    @Autowired
    private ISysConfigService sysConfigService;


    @Override
    public void run(ApplicationArguments args) throws Exception {

        sysConfigService.loadingConfigCache();

        dictTypeService.loadingDictCache();

    }
}
