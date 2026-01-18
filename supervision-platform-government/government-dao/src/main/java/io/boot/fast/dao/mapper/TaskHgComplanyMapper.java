package io.boot.fast.dao.mapper;

import io.boot.fast.dao.domain.entity.TaskInfo;
import org.apache.ibatis.annotations.Mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;

import io.boot.fast.dao.domain.entity.TaskHgComplany;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface TaskHgComplanyMapper extends BaseMapper<TaskHgComplany> {

    /**
     * 统计任务数量
     *
     * @param busineCode  合规业务编码
     * @param techCode    合规技术编码
     * @param companyId   企业Id
     * @param status      任务状态
     * @return
     */
   Integer getTaskInfoCount(@Param("busineCode") String busineCode, @Param("techCode") String techCode,
                          @Param("companyId") Long companyId, @Param("status") Integer status);

    /**
     * 查询任务信息
     *
     * @param busineCode  合规业务编码
     * @param techCode    合规技术编码
     * @param companyId   企业Id
     * @param status      任务状态
     * @return
     */
    List<TaskInfo> getTaskInfoBybusineCodeqAndTechCode(@Param("busineCode") String busineCode, @Param("techCode") String techCode,
                                                       @Param("companyId") Long companyId, @Param("status") Integer status);
}
