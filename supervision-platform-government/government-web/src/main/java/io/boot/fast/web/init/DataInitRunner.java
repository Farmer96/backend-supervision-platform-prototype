package io.boot.fast.web.init;

import io.boot.fast.dao.repository.SysConfigRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.io.Resource;
import org.springframework.jdbc.datasource.init.ScriptUtils;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.sql.Connection;

/**
 * @author qq on 2022/8/4
 */
@Component
@Slf4j
public class DataInitRunner implements ApplicationRunner {

    @Autowired
    private DataSource dataSource;

    @Autowired
    private SysConfigRepository sysConfigRepository;

    @Value("classpath:data-init.sql")
    private Resource resource;

    @Override
    public void run(ApplicationArguments args) throws Exception {
//        if (sysConfigRepository.findById(1L).isPresent()) {
//            return;
//        }
//        try (Connection connection = dataSource.getConnection()) {
//            ScriptUtils.executeSqlScript(connection, resource);
//            log.info("执行初始化数据sql成功");
//        } catch (Exception e) {
//            log.error("执行初始化sql失败", e);
//        }
    }
}
