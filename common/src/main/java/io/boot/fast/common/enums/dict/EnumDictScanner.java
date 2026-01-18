package io.boot.fast.common.enums.dict;

import cn.hutool.core.text.CharSequenceUtil;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import io.boot.fast.common.utils.StringUtils;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.reflections.Reflections;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/**
 * @author qq
 */
@Slf4j
public class EnumDictScanner {

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Dict {
        private String typeCode;
        private String typeName;
        private String dictCode;
        private String dictLabel;
    }

    /**
     * 扫描字典
     *
     * @return 返回按字典类型分组的字典
     */
    public static Map<String, List<Dict>> scan() {
        Reflections reflections = new Reflections("io.boot");
        Set<Class<? extends EnumDict>> subTypesOf = reflections.getSubTypesOf(EnumDict.class);
        Map<String, List<Dict>> result = Maps.newHashMap();
        for (Class<? extends EnumDict> aClass : subTypesOf) {
            EnumDict[] enumConstants = aClass.getEnumConstants();
            String aClassName = aClass.getName();
            if (Objects.isNull(enumConstants)) {
                log.warn("{}不是枚举类型，无法注册为字典", aClassName);
                continue;
            }
            String typeName = aClass.getSimpleName();
            String typeCode = CharSequenceUtil.toUnderlineCase(typeName);
            EnumDictType dictType = aClass.getAnnotation(EnumDictType.class);
            if (Objects.nonNull(dictType)) {
                if (StringUtils.isNotBlank(dictType.typeCode())) {
                    typeCode = dictType.typeCode();
                }
                if (StringUtils.isNotBlank(dictType.typeName())) {
                    typeName = dictType.typeName();
                }
            }
            List<Dict> dictList = Lists.newArrayList();
            for (EnumDict enumConstant : enumConstants) {
                String dictCode = enumConstant.getDictCode();
                String dictLabel = enumConstant.getDictLabel();
                dictList.add(new Dict(typeCode, typeName, dictCode, dictLabel));
            }
            result.put(aClassName, dictList);
        }
        return result;
    }

    public static void main(String[] args) {
        System.out.println(scan());
    }
}
