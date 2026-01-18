package io.boot.fast.services.service;
import com.baomidou.mybatisplus.extension.service.IService;
import io.boot.fast.api.government.model.res.TaskErrorInfoRes;
import io.boot.fast.common.domain.R;
import io.boot.fast.dao.domain.vo.ComplanyFractionBaseVo;
import io.boot.fast.dao.domain.entity.ComplanyFractionBase;
import io.boot.fast.dao.domain.entity.TaskErrorInfo;
import java.util.List;

public interface ITaskErrorInfoService extends IService<TaskErrorInfo>{
    /**
     * 异常数据表列表接口
     *
     * @param taskErrorBase
     * @return
     */
    List<TaskErrorInfo> selectList(TaskErrorInfo taskErrorBase);


    /**
     * 详情接口
     *
     * @param id 主键ID
     * @return
     */
    TaskErrorInfo detailsById(Long id);

    /**
     * 添加接口
     *
     * @param taskErrorBase
     * @return
     */
    R<TaskErrorInfo> insert(TaskErrorInfo taskErrorBase);

    /**
     * 更新接口
     *
     * @param taskErrorBase
     * @return
     */
    R<TaskErrorInfo> update(TaskErrorInfo taskErrorBase);

    /**
     * 删除接口
     *
     * @param ids 主键
     * @return
     */
    R<Void> deleteByIds(Long[] ids);

    /*
     * 获取加分减分基础表
     */
    List<ComplanyFractionBaseVo> SelectFractionBase(ComplanyFractionBase fractionbase);

    /*
     * 获取减分减分的具体数据
     */
    List<TaskErrorInfo> getFractionData(String bigtype,String subType);

    TaskErrorInfo selectByErrorCode(String taskErrorCode, String companyType);

    List<TaskErrorInfoRes> selectListByCode(String companyType, String taskErrorCode);
}
