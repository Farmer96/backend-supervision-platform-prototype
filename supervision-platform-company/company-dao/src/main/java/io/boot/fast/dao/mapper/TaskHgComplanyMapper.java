package io.boot.fast.dao.mapper;
import io.boot.fast.dao.domain.entity.TaskInfo;
import org.apache.ibatis.annotations.Mapper;
import io.boot.fast.dao.domain.entity.TaskHgComplany;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

@Mapper
public interface TaskHgComplanyMapper extends BaseMapper<TaskHgComplany>{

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
     * 统计任务数量
     *
     * @param companyId   企业Id
     * @param status      任务状态
     * @return
     */
    Map<String, Object> getTaskInfoUseCount(@Param("companyId") String companyId, @Param("status") Integer status);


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
