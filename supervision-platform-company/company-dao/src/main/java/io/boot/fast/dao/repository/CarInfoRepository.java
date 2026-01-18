package io.boot.fast.dao.repository;

import io.boot.fast.dao.domain.entity.CarInfo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * @author qq
 */
@Repository
public interface CarInfoRepository extends JpaRepository<CarInfo, Long> {
}
