package io.boot.fast.dao.repository;

import io.boot.fast.dao.domain.entity.CompanyAptitude;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * @author qq
 */
@Repository
public interface CompanyAptitudeRepository extends JpaRepository<CompanyAptitude, Long> {
}
