package io.boot.fast.dao.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import io.boot.fast.dao.domain.entity.ElectronicFenceFile;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @author PC
 * @description 针对表【electronic_fence_file(电子围栏文件表)】的数据库操作Mapper
 * @createDate 2025-03-21 16:53:45
 * @Entity io.boot.fast.dao.domain.entity.ElectronicFenceFile
 */

@Mapper
public interface ElectronicFenceFileMapper extends BaseMapper<ElectronicFenceFile> {

}




