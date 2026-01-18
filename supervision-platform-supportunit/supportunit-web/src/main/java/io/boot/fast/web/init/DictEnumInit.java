package io.boot.fast.web.init;

import com.google.common.collect.Lists;
import io.boot.fast.common.config.ProjectConfig;
import io.boot.fast.common.enums.dict.EnumDictInitType;
import io.boot.fast.common.enums.dict.EnumDictScanner;
import io.boot.fast.dao.domain.dto.SysDictDataDto;
import io.boot.fast.dao.domain.dto.SysDictTypeDto;
import io.boot.fast.services.service.ISysDictDataService;
import io.boot.fast.services.service.ISysDictTypeService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * @author qq on 2023/8/23
 */
@Component
@Slf4j
public class DictEnumInit implements ApplicationRunner {

    @Resource
    private ISysDictTypeService iSysDictTypeService;
    @Resource
    private ISysDictDataService iSysDictDataService;
    @Resource
    private ProjectConfig projectConfig;


    @Override
    public void run(ApplicationArguments args) throws Exception {
        EnumDictInitType initType = projectConfig.getEnumDictInitType();
        if (initType == EnumDictInitType.NONE) {
            return;
        }
        long s = System.currentTimeMillis();
        enumRegister();
        log.info("字典转枚举初始化耗时{}ms", System.currentTimeMillis() - s);
    }

    //枚举注册为字典
    private void enumRegister() {
        EnumDictInitType initType = projectConfig.getEnumDictInitType();
        if (initType == EnumDictInitType.NONE) {
            return;
        }
        Map<String, List<EnumDictScanner.Dict>> dictMap = EnumDictScanner.scan();
        if (CollectionUtils.isEmpty(dictMap)) {
            return;
        }
        for (Map.Entry<String, List<EnumDictScanner.Dict>> entry : dictMap.entrySet()) {
            List<EnumDictScanner.Dict> dictList = entry.getValue();
            SysDictTypeDto type = null;
            List<SysDictDataDto> dataList = Lists.newArrayList();
            for (EnumDictScanner.Dict dict : dictList) {
                if (Objects.isNull(type)) {
                    type = new SysDictTypeDto();
                    type.setDictType(dict.getTypeCode());
                    type.setDictName(dict.getTypeName());
                    type.setStatus("0");
                }
                SysDictDataDto data = new SysDictDataDto();
                data.setDictType(dict.getTypeCode());
                data.setDictLabel(dict.getDictLabel());
                data.setDictValue(dict.getDictCode());
                data.setDictSort(0L);
                data.setStatus(0);
                data.setIsDefault("N");
                dataList.add(data);
            }
            if (type != null) {
                iSysDictTypeService.addIfNotExist(initType, type);
                iSysDictDataService.addIfNotExist(initType, dataList);
            }
        }

        iSysDictTypeService.resetDictCache();
    }
}
