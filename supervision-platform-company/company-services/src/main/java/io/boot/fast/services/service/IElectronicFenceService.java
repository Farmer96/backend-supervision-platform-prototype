package io.boot.fast.services.service;

import com.baomidou.mybatisplus.extension.service.IService;
import io.boot.fast.api.company.model.req.ApproveNotifyReq;
import io.boot.fast.api.company.model.req.ElectronicFenceReq;
import io.boot.fast.common.domain.R;
import io.boot.fast.dao.domain.dto.*;
import io.boot.fast.dao.domain.entity.ElectronicFence;
import io.boot.fast.dao.domain.entity.TaskFence;
import io.boot.fast.dao.domain.vo.*;
import io.boot.fast.services.domain.model.LoginUser;
import org.springframework.web.multipart.MultipartFile;

import javax.validation.Valid;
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

    //add hb 20250613
    List<ElectronicFence> selectListForids(Long[] ids);

    /*
     *
     */
    List<ElectronicFence> selectListForCodes(String[] fenceCodes);

    /*
     *
     */
    List<ElectronicFence> selectListForCodes(Set<String> fenceCoSet);

    /**
     * 根据围栏编号查询围栏详情接口
     *
     * @param fenceCode 围栏编号
     * @return
     */
    ElectronicFence detailsByFenceCode(String fenceCode);

    /**
     * 根据围栏编号删除围栏数据接口
     *
     * @param fenceCode 围栏编号
     * @return
     */
    R<Void> deleteByFenceCode(String fenceCode);

    /**
     * 更新和保存围栏数据
     *
     * @param addElectronicFenceDto
     * @return
     */
    R<ElectronicFence> insertAndUpdate(AddElectronicFenceDto addElectronicFenceDto, LoginUser loginUser);

    R<ElectronicFence> validTimeSetting(AddElectronicFenceDto addElectronicFenceDto, LoginUser loginUser);

    /*
     * 回调政府下发围栏
     */
    boolean inserDownGovFenceData(List<ElectronicFenceReq> list);

    /*
     * 围栏导入
     */
    R<List<AddElectroincFenceListDto>> SaveFenceList(List<AddElectroincFenceListDto> addfences, LoginUser loginUser);

//    /**
//     * 获取一个新的围栏编号
//     *
//     * @return
//     */
//    String getNewFenceCode();

    /**
     * 关闭接口
     *
     * @param fenceCode
     * @return
     */
    R<Void> closeFence(String fenceCode);

    /**
     * 开启接口
     *
     * @param fenceCode
     * @return
     */
    R<Void> openFence(String fenceCode);

    /*
     * @param fenceCode
     * @return
     */
    R<Void> caculeFence(String fenceCode);

    /**
     * 开启接口
     *
     * @return
     */
    R<Void> closeAllFence(String fenceType);

    /**
     * 围栏数据统计
     *
     * @param areaCode 区域编码,不传默认全国
     * @return
     */
    R<FenceDataStatisticsVo> fenceStatistics(String areaCode, Integer fenceType);

    /**
     * 围栏省市区域面积数量统计
     *
     * @return
     */
    R<FenceProvinceAreaCountVo> fenceProvinceAreaCountList(String areaCode, Integer fenceType, LocalDateTime startTime, LocalDateTime endTime);

    //提交或重新提交流程

    /**
     * 将围栏数据提交到工作流
     *
     * @param fenceId 围栏ID
     * @return
     */
    R<Void> submitFlow(Long fenceId, LoginUser loginUser);

    /**
     * 流程审批回调
     *
     * @return
     */
    R<Void> approveNotify(ApproveNotifyReq approveNotifyReq);

    /**
     * 根据围栏编码查询围栏数据
     *
     * @param fenceCodeSet
     * @return
     */
    Map<String, ElectronicFence> queryElectronicFenceByFenceCode(Set<String> fenceCodeSet);

    /**
     * 查询有效的围栏数量
     *
     * @return
     */
    Integer queryEffectiveFenceCount(List<String> areaCodeList);

    /**
     * 多类型查询电子围栏列表
     *
     * @param queryQueryFenceVo
     * @return
     */
    List<ReqFenceTreeVo> fenceTreeDataList(QueryFenceVo queryQueryFenceVo);

    /**
     * 多类型查询电子围栏所有列表,支持区域查询
     */
    List<ReqFenceTreeAllVo> fenceTreeAllDataList(String[] earecodes);

    /**
     * 将企业端数据发送到政府端
     *
     * @param FenceCode
     */
    void electronicFencePush(String FenceCode);

    //
    ElectronicFence selectByFenceCode(String fenceCode);

    /*
     * 导入文件判断是否合规
     */
    R<List<InputTaskFenceDto>> inputFenceFile(String fencefile);

    List<InputTaskFenceDto> CheckInPutFenceData(String[] fenceList);

    void insetTaskFence(List<TaskFence> taskFenceList);

    R<ElectronicFence> saveFence(AddElectronicFenceDto addElectronicFenceDto, LoginUser loginUser);

    R<List<InputTaskFenceDto>> exportFenceFile(MultipartFile fencefile);

    R<List<InputTaskFenceDto>> inputFenceFiles(List<String> fenceFiles);

    R<Void> openFenceByGov(String fenceCode);

    R<Void> closeFenceByGov(String fenceCode);

    R<Void> closeAllFenceByGov(String fenceType);
}
