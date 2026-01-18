package io.boot.fast.services.service;

import java.util.List;
import com.baomidou.mybatisplus.extension.service.IService;
import io.boot.fast.common.domain.R;
import io.boot.fast.dao.domain.entity.ComplanyFractionBase;

public interface IComplanyFractionBaseService extends IService<ComplanyFractionBase>{

    /**
     * 加分减分基础表
     *
     * @param fractionBase
     * @return
     */
    List<ComplanyFractionBase> selectList(ComplanyFractionBase fractionBase);

    /**
     * 详情接口
     *
     * @param id 主键ID
     * @return
     */
    ComplanyFractionBase detailsById(Long id);


    /**
        删除接口
     */
    R<Void> deleteById(Long id);

    /**
     * 删除接口
     *
     * @param ids 主键
     * @return
     */
    R<Void> deleteByIds(Long[] ids);

    /**
     * 添加接口
     *
     * @param fractionBase
     * @return
     */
    R<ComplanyFractionBase> insert(ComplanyFractionBase fractionBase);

    /**
     * 更新接口
     *
     * @param fractionBase
     * @return
     */
    R<ComplanyFractionBase> update(ComplanyFractionBase fractionBase);
}
