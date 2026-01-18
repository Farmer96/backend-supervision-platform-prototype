package io.boot.fast.dao.repository;

import io.boot.fast.dao.domain.entity.ApiLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * @author qq on 2022/3/18
 */
@Repository
public interface ApiLogRepository extends JpaRepository<ApiLog, Long> {
}
