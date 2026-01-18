package io.boot.fast.dao.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import io.boot.fast.dao.domain.entity.CompanyScoreLog;
import org.apache.ibatis.annotations.Param;

/**
 * @author wzg
 */
public interface CompanyScoreLogMapper extends BaseMapper<CompanyScoreLog> {

    Integer countTotalNum (@Param("companyId") Long companyId
            , @Param("businessType") String businessType
            , @Param("taskErrorCode") String taskErrorCode);

}
