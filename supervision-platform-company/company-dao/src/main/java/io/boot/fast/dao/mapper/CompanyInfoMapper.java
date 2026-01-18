package io.boot.fast.dao.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import io.boot.fast.dao.domain.dto.CompanyListDto;
import io.boot.fast.dao.domain.entity.CompanyInfo;
import io.boot.fast.dao.domain.vo.CompanyListVo;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @author qq
 */
public interface CompanyInfoMapper extends BaseMapper<CompanyInfo> {

    List<CompanyListVo> selectPageList(CompanyListDto param);

    CompanyInfo getCompanyInfoByUserId(@Param("userId") Long userId);
}
