package io.boot.fast.services.service;

import com.baomidou.mybatisplus.extension.service.IService;
import io.boot.fast.api.government.model.req.AddTaskFenceReq;
import io.boot.fast.api.government.model.req.ElectronicFencePushReq;
import io.boot.fast.common.domain.R;
import io.boot.fast.dao.domain.dto.InputTaskFenceDto;
import io.boot.fast.dao.domain.dto.QueryCompanyInfoDto;
import io.boot.fast.dao.domain.dto.QueryElectronicFenceDto;
import io.boot.fast.dao.domain.entity.ElectronicFence;
import io.boot.fast.dao.domain.vo.ElectronicFenceStatisticsVo;
import io.boot.fast.dao.domain.vo.FenceDataStatisticsVo;
import io.boot.fast.dao.domain.vo.FenceProvinceAreaCountVo;
import io.boot.fast.services.domain.model.LoginUser;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * @author PC
 * @description 针对表【electronic_fence(电子围栏表)】的数据库操作Service
 * @createDate 2025-03-21 16:34:42
 */
public interface IElectronicFenceService extends IService<ElectronicFence> {

    /**
     * 查询电子围栏列表
     *
     * @param queryElectronicFenceDto
     * @return
     */
    List<ElectronicFence> selectList(QueryElectronicFenceDto queryElectronicFenceDto);

    /**
     * 围栏数据统计
     *
     * @param areaCode 区域编码,不传默认全国
     * @return
     */
    R<FenceDataStatisticsVo> fenceStatistics(Long companyId, String areaCode,Integer fenceType);

    /**
     * 围栏省市区域面积数量统计
     *
     * @return
     */
    R<FenceProvinceAreaCountVo> fenceProvinceAreaCountList(Long companyId,String areaCode,Integer fenceType,LocalDateTime startTime,LocalDateTime endTime);

    /**
     * 根据围栏id查询围栏详情接口
     *
     * @param fenceId 围栏ID
     * @return
     */
    ElectronicFence detailsByFenceId(Long fenceId, LoginUser currentUser);

    /**
     * 根据围栏编号查询围栏详情接口
     *
     * @param fenceCode 围栏编号
     * @return
     */
    ElectronicFence detailsByFenceCode(Long companyId, String fenceCode);


    /**
     * 更新和保存围栏数据
     *
     * @param electronicFencePushReq
     * @return
     */
    R<Void> electronicFencePush(ElectronicFencePushReq electronicFencePushReq);

    /**
     * 批量更新和保存围栏数据
     *
     * @param electronicFenceList
     * @return
     */
    R<Void> electronicFenceUpdates(List<ElectronicFence> electronicFenceList);

    /**
     * 根据围栏编码查询围栏ID
     *
     * @param companyId
     * @param fenceCodeSet
     * @return
     */
    Map<String, Long> getFenceIdByFenceCode(Long companyId, Set<String> fenceCodeSet);


    /**
     * 查询所有企业的围栏数据
     *
     * @param queryCompanyInfoDto
     * @return
     */
    List<ElectronicFenceStatisticsVo> queryFenceCompanyList(QueryCompanyInfoDto queryCompanyInfoDto);

    /**
     * 查询有效的围栏数量
     *
     * @return
     */
    Integer queryEffectiveFenceCount(Long companyId,Integer fenceType);

    /**
     * 围栏统计
     *
     * @param companyId 企业ID,为空查询所有企业
     * @return
     */
    ElectronicFenceStatisticsVo electronicFenceStatistics(Long companyId,Integer fenceType);

    /**
     * 围栏审批列表
     *
     * @param queryElectronicFenceDto
     * @return
     */
    List<ElectronicFence> fenceApproveList(QueryElectronicFenceDto queryElectronicFenceDto, LoginUser currentUser);

    /**
     * 根据围栏编码查询围栏数据
     *
     * @param fenceCodeSet
     * @return
     */
    Map<String, ElectronicFence> queryElectronicFenceByFenceCode(Long companyId, Set<String> fenceCodeSet);

    /**
     * 关闭接口
     *
     * @param fenceCode
     * @return
     */
    R<Void> closeFence(Long companyId, String fenceCode);

    /**
     * 开启接口
     *
     * @param fenceCode
     * @return
     */
    R<Void> openFence(Long companyId, String fenceCode);

    /**
     * 开启接口
     *
     * @return
     */
    R<Void> closeAllFence(Long companyId,String fenceType);


    R<Boolean> validTimeSetting(String companyCodes, LocalDateTime startTime, LocalDateTime endTime, String fenceCode);

    //
    R<List<ElectronicFence>> inputFenceFile(MultipartFile fencefile, String fenceName, String fileType, String areaCode,String areaName) throws IOException;

    void insetTaskFence(List<AddTaskFenceReq> taskFenceList);

    R<Void> closeAllFenceByCompany(Long companyId, String fenceType);

    R<Void> closeFenceByCompany(Long companyId, String fenceCode);

    R<Void> openFenceByCompany(Long companyId, String fenceCode);

    R<Void> synFence();

}
