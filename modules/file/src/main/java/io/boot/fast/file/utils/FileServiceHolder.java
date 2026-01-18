package io.boot.fast.file.utils;

import io.boot.fast.common.utils.spring.SpringUtils;
import io.boot.fast.file.service.DefaultFileServiceImpl;
import io.boot.fast.file.service.IFileService;
import org.springframework.context.annotation.Primary;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @author qq on 2021/12/2
 */
public class FileServiceHolder {
    private static final Map<String, IFileService> SERVICE_MAP = new ConcurrentHashMap<>();
    private static final IFileService DEFAULT_SERVICE;

    static {
        SERVICE_MAP.putAll(SpringUtils.getBeanOfType(IFileService.class));
        if (SERVICE_MAP.isEmpty()) {
            DEFAULT_SERVICE = new DefaultFileServiceImpl();
        } else {
            DEFAULT_SERVICE = SERVICE_MAP.entrySet().stream().filter(x -> x.getValue().getClass().getAnnotation(Primary.class) != null).findFirst().orElse(SERVICE_MAP.entrySet().stream().findFirst().get()).getValue();
        }
    }

    public static IFileService getDefault() {
        return DEFAULT_SERVICE;
    }

    public static IFileService getOne(String beanName) {
        return Optional.of(SERVICE_MAP.get(beanName)).orElse(getDefault());
    }
}
