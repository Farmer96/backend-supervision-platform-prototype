package io.boot.fast.services.service;

import com.baomidou.mybatisplus.extension.service.IService;
import java.util.List;
import io.boot.fast.common.domain.R;
import io.boot.fast.dao.domain.dto.BusinessTaskInfoDto;
import io.boot.fast.dao.domain.entity.BusinessTaskInfo;

public interface IBusinessTaskInfoService extends IService<BusinessTaskInfo>{
    /**
     * 分页查询列表
     *
     * @return
     */
    List<BusinessTaskInfo> selectList(BusinessTaskInfoDto portinfo);

    /**
     * 通过id查询详细信息
     *
     * @param id 主键ID
     * @return
     */
    BusinessTaskInfo detailsById(Long id);

    /**
     * 批量删除数据
     *
     * @param ids 需要删除的主键ID
     * @return 结果
     */
    R<Void> deleteByIds(Long[] ids);

    /**
     * 新增接口
     *
     * @param portinfo 新增数据
     * @return 结果
     */
    R<BusinessTaskInfo> insert(BusinessTaskInfo portinfo);

    /**
     * 修改接口
     *
     * @param portinfo 删除数据
     * @return 结果
     */
    R<BusinessTaskInfo> update(BusinessTaskInfo portinfo);
}
