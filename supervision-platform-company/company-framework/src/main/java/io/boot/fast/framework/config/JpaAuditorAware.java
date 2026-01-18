package io.boot.fast.framework.config;

import io.boot.fast.services.helper.SecurityUtils;
import org.springframework.data.domain.AuditorAware;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.stereotype.Component;

import java.util.Optional;

/**
 * @author qq on 2021/11/30
 */
@Component
@EnableJpaAuditing
public class JpaAuditorAware implements AuditorAware<Long> {

    @Override
    public Optional<Long> getCurrentAuditor() {
        try {
            return Optional.of(SecurityUtils.getUserId());
        } catch (Exception ignore) {
        }
        return Optional.empty();
    }
}
