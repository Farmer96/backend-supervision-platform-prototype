package io.boot.fast.services.service;

import com.baomidou.mybatisplus.extension.service.IService;
import io.boot.fast.api.government.model.req.ElectronicFenceFilePushReq;
import io.boot.fast.common.domain.R;
import io.boot.fast.dao.domain.dto.AddElectronicFenceFileDto;
import io.boot.fast.dao.domain.dto.ElectronicFenceFileDto;
import io.boot.fast.dao.domain.entity.ElectronicFenceFile;
import io.boot.fast.services.domain.model.LoginUser;

import java.util.List;

/**
 * @author PC
 * @description 针对表【electronic_fence_file(电子围栏文件表)】的数据库操作Service
 * @createDate 2025-03-21 16:53:45
 */
public interface IElectronicFenceFileService extends IService<ElectronicFenceFile> {

    /**
     * 查询文件列表
     *
     * @param electronicFenceFileDto
     * @return
     */
    List<ElectronicFenceFile> selectList(ElectronicFenceFileDto electronicFenceFileDto);

    /**
     * 新增文件
     *
     * @param electronicFenceFile
     */
    R<Void> insert(ElectronicFenceFile electronicFenceFile);

    /**
     * 修改文件
     *
     * @param electronicFenceFile
     */
    R<Void> update(ElectronicFenceFile electronicFenceFile);

    /**
     * 根据文件ID删除文件
     *
     * @param id 文件ID
     */
    R<Void> deleteById(Long id);

    /**
     * 根据围栏编号删除所有文件
     *
     * @param fenceCode 围栏编号
     */
    R<Void> deleteByFenceCode(String fenceCode);

    /**
     * 批量保存和更新文件数据
     *
     * @param fenceCode     围栏编码
     * @param fenceFileList 需要保存的围栏列表
     * @param companyId     企业ID
     * @return
     */
    void insertAndUpdate(String fenceCode, Long companyId, List<ElectronicFenceFilePushReq> fenceFileList);
}
