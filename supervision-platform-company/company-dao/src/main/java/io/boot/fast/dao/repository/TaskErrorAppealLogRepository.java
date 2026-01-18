package io.boot.fast.dao.repository;

import io.boot.fast.dao.domain.entity.TaskErrorAppealLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * @author qq on 2022/3/18
 */
@Repository
public interface TaskErrorAppealLogRepository extends JpaRepository<TaskErrorAppealLog, Long> {
}
