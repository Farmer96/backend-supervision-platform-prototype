package io.boot.fast.services.service.impl;

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import io.boot.fast.common.domain.R;
import io.boot.fast.common.domain.geo.CaPoint;
import io.boot.fast.common.domain.geo.ConvexHull;
import io.boot.fast.common.enums.DeleteStatus;
import io.boot.fast.common.enums.ProcessStatus;
import io.boot.fast.common.enums.TaskStatusEnum;
import io.boot.fast.common.enums.YesOrNoStatus;
import io.boot.fast.dao.domain.dto.AddElectronicFenceFileDto;
import io.boot.fast.dao.domain.dto.AddTaskFenceDto;
import io.boot.fast.dao.domain.dto.ElectronicFenceFileDto;
import io.boot.fast.dao.domain.dto.AddElectronicFenceDto; //add hb 20250514
import io.boot.fast.dao.domain.entity.ElectronicFence;
import io.boot.fast.dao.domain.entity.ElectronicFenceFile;
import io.boot.fast.dao.domain.entity.TaskInfo;
import io.boot.fast.dao.domain.vo.FenceGeoCheckVo;
import io.boot.fast.dao.domain.vo.FenceReportGovVo;
import io.boot.fast.dao.mapper.ElectronicFenceFileMapper;
import io.boot.fast.dao.mapper.ElectronicFenceMapper;
import io.boot.fast.dao.mapper.TaskInfoMapper;
import io.boot.fast.services.domain.model.LoginUser;
import io.boot.fast.services.helper.GeoHelper;
import io.boot.fast.services.service.IElectronicFenceFileService;
import io.boot.fast.services.service.IElectronicFenceService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;
import java.awt.Polygon;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author PC
 * @description 针对表【electronic_fence_file(电子围栏文件表)】的数据库操作Service实现
 * @createDate 2025-03-21 16:53:45
 */
@Slf4j
@Service
public class ElectronicFenceFileServiceImpl extends ServiceImpl<ElectronicFenceFileMapper, ElectronicFenceFile> implements IElectronicFenceFileService {
    @Autowired
    private TaskInfoMapper taskInfoMapper;
    @Autowired
    private ElectronicFenceFileMapper electronicFenceFileMapper;
    @Autowired
    private TransactionTemplate transactionTemplate;
    @Autowired
    private ElectronicFenceMapper electronicFenceMapper;
    @Autowired
    private IElectronicFenceService iElectronicFenceService;

    @Override
    public List<ElectronicFenceFile> selectList(ElectronicFenceFileDto electronicFenceFileDto) {
        List<ElectronicFenceFile> list = electronicFenceFileMapper.selectList(getQW(electronicFenceFileDto));
        return list;
    }

    @Override
    public R<Void> insert(ElectronicFenceFile electronicFenceFile) {
        log.debug("新增文件：{}", JSON.toJSONString(electronicFenceFile));
        electronicFenceFileMapper.insert(electronicFenceFile);
        return R.success();
    }

    @Override
    public R<Void> update(ElectronicFenceFile electronicFenceFile) {
        log.debug("修改文件：{}", JSON.toJSONString(electronicFenceFile));
        electronicFenceFileMapper.updateById(electronicFenceFile);
        return R.success();
    }

    @Override
    public R<Void> deleteById(Long id) {
        log.debug("删除文件：{}", id);
        if (id == null) {
            return R.error("文件ID不能为空");
        }
        electronicFenceFileMapper.deleteById(id);
        return R.success();
    }

    @Override
    public R<Void> deleteByFenceCode(String fenceCode) {
        log.debug("根据围栏编号删除所有文件：{}", fenceCode);
        if (StringUtils.isBlank(fenceCode)) {
            return R.error("围栏编号不能为空");
        }
        ElectronicFenceFile fenceFile = new ElectronicFenceFile();
        fenceFile.setIsDel(DeleteStatus.DELETED.getCode());
        fenceFile.setFenceCode(fenceCode);
        electronicFenceFileMapper.update(fenceFile,Wrappers.lambdaQuery(ElectronicFenceFile.class)
                .eq(ElectronicFenceFile::getFenceCode, fenceCode));
        return R.success();
    }

    @Override
    public boolean insertAndUpdate(String fenceCode, List<AddElectronicFenceFileDto> fenceFileList,List<Double> outList, LoginUser loginUser) {
        boolean bCheckSp = false;
        log.debug("批量保存和更新围栏文件数据,fenceCode:{},fenceFileList:{},loginUser:{}", fenceCode, JSON.toJSONString(fenceFileList), JSON.toJSONString(loginUser));


        List<ElectronicFenceFile> list = electronicFenceFileMapper.selectList(Wrappers.lambdaQuery(ElectronicFenceFile.class)
                .eq(ElectronicFenceFile::getFenceCode, fenceCode)
                .orderByAsc(ElectronicFenceFile::getId));
        Map<Long, ElectronicFenceFile> map = list.stream().collect(Collectors.toMap(ElectronicFenceFile::getId, t -> t, (t1, t2) -> t1));
        //需要删除的数据
        Set<Long> deleteIdSet = new HashSet<>(map.keySet());
        if(fenceFileList !=null && !fenceFileList.isEmpty()) {
            Set<Long> idSet = fenceFileList.stream().map(AddElectronicFenceFileDto::getId).filter(Objects::nonNull).collect(Collectors.toSet());
            deleteIdSet.removeAll(idSet);
        }
        //需要新增的数据
        List<ElectronicFenceFile> addList = new ArrayList<>();
        //需要更新的数据
        List<ElectronicFenceFile> updateList = new ArrayList<>();
        if (fenceFileList !=null && !fenceFileList.isEmpty()) {
            fenceFileList.forEach(addElectronicFenceFileDto -> {
                if (addElectronicFenceFileDto.getId() == null || !map.containsKey(addElectronicFenceFileDto.getId())) {
                    ElectronicFenceFile addElectronicFenceFile = new ElectronicFenceFile();
                    BeanUtils.copyProperties(addElectronicFenceFileDto, addElectronicFenceFile);
                    List<List<CaPoint>> geolists = GeoHelper.parseFenceData(addElectronicFenceFileDto.getFenceAreaPoint(),addElectronicFenceFileDto.getFenceFileAddr());
                    if(!geolists.isEmpty())
                    {
                        List<CaPoint> fristPoints = geolists.get(0);
                        //围栏面积
                        double fenceArea1 = ConvexHull.planarPolygonAreaMeters(fristPoints);
                        addElectronicFenceFile.setFenceArea(fenceArea1);
                        if(CheckFenceDataList(fristPoints,fenceArea1))
                        {
                            addElectronicFenceFile.setBApprove(1);
                        }
                        else
                        {
                            addElectronicFenceFile.setBApprove(0);
                        }
                        //围栏长度
                        double fenceLength = ConvexHull.longestDistance(fristPoints);
                        addElectronicFenceFile.setFenceLength(fenceLength);
                        addElectronicFenceFile.setFenceAreaPoint(JSON.toJSONString(fristPoints));
                        addElectronicFenceFile.setFenceFileType(702);
                        addElectronicFenceFile.setFenceCode(fenceCode);
                        addElectronicFenceFile.setCreatorId(loginUser.getUserId());
                        addElectronicFenceFile.setCreator(loginUser.getUsername());
                        addElectronicFenceFile.setCreateTime(LocalDateTime.now());
                        addList.add(addElectronicFenceFile);
                    }
                } else {
                    ElectronicFenceFile updateElectronicFenceFile = new ElectronicFenceFile();
                    BeanUtils.copyProperties(addElectronicFenceFileDto, updateElectronicFenceFile);
                    List<List<CaPoint>> geolists = GeoHelper.parseFenceData(addElectronicFenceFileDto.getFenceAreaPoint(),addElectronicFenceFileDto.getFenceFileAddr());
                    if(!geolists.isEmpty())
                    {
                        List<CaPoint> fristPoints = geolists.get(0);
                        //围栏面积
                        double fenceArea1 = ConvexHull.planarPolygonAreaMeters(fristPoints);
                        updateElectronicFenceFile.setFenceArea(fenceArea1);
                        if(CheckFenceDataList(fristPoints,fenceArea1))
                        {
                            updateElectronicFenceFile.setBApprove(1);
                        }
                        else
                        {
                            updateElectronicFenceFile.setBApprove(0);
                        }
                        //围栏长度
                        double fenceLength = ConvexHull.longestDistance(fristPoints);
                        updateElectronicFenceFile.setFenceLength(fenceLength);
                        updateElectronicFenceFile.setFenceAreaPoint(JSON.toJSONString(fristPoints));
                        updateElectronicFenceFile.setFenceFileType(702);
                        updateElectronicFenceFile.setUpdaterId(loginUser.getUserId());
                        updateElectronicFenceFile.setUpdater(loginUser.getUsername());
                        updateElectronicFenceFile.setUpdateTime(LocalDateTime.now());
                        updateList.add(updateElectronicFenceFile);
                    }
                }
            });
        }
        int successCount = 0;
        double fenceArea = 0.0, length = 0.0;
        for(ElectronicFenceFile item : addList)
        {
            fenceArea += item.getFenceArea();
            length += item.getFenceLength();
            if(1 == item.getBApprove())
            {
                successCount++;
            }
        }
        for(ElectronicFenceFile item : updateList)
        {
            fenceArea += item.getFenceArea();
            length += item.getFenceLength();
            if(1 == item.getBApprove())
            {
                successCount++;
            }
        }
        if(fenceArea >= 0.0000001)
            outList.add(fenceArea);
        if(length >= 0.0000001)
            outList.add(length);
        if(!updateList.isEmpty() && successCount >= updateList.size())
        {
            bCheckSp = true;
        }
        else if(!addList.isEmpty() && successCount >= addList.size())
        {
            bCheckSp = true;
        }
        //开始将三部分数据入库
        transactionTemplate.executeWithoutResult(status -> {
            if (CollectionUtils.isNotEmpty(deleteIdSet)) {
                electronicFenceFileMapper.deleteBatchIds(deleteIdSet);
            }
            if (CollectionUtils.isNotEmpty(addList)) {
                this.saveBatch(addList);
            }
            if (CollectionUtils.isNotEmpty(updateList)) {
                updateList.forEach(updateElectronicFenceFile -> {
                    electronicFenceFileMapper.updateById(updateElectronicFenceFile);
                });
            }
        });
        return bCheckSp;
    }

    /**
     * 构建电子围栏文件表查询参数
     *
     * @param electronicFenceFileDto
     * @return
     */
    private LambdaQueryWrapper<ElectronicFenceFile> getQW(ElectronicFenceFileDto electronicFenceFileDto) {
        if (electronicFenceFileDto == null) {
            electronicFenceFileDto = new ElectronicFenceFileDto();
        }
        LambdaQueryWrapper<ElectronicFenceFile> lambdaQueryWrapper = Wrappers.lambdaQuery(ElectronicFenceFile.class)
                .eq(electronicFenceFileDto.getId() != null, ElectronicFenceFile::getId, electronicFenceFileDto.getId())
                .eq( ElectronicFenceFile::getIsDel, DeleteStatus.ACTIVE.getCode())
                .like(StringUtils.isNotBlank(electronicFenceFileDto.getFenceCode()), ElectronicFenceFile::getFenceCode, electronicFenceFileDto.getFenceCode())
                .orderByDesc(ElectronicFenceFile::getId);
        return lambdaQueryWrapper;
    }


    private boolean CheckFenceData(ElectronicFenceFile fencefile)
    {
        boolean bCheck = true;
        do
        {
            List<List<CaPoint>> geolists = GeoHelper.parseFenceData(fencefile.getFenceAreaPoint(),"");
            if(geolists.isEmpty()) break;
            List<CaPoint> inPoints = geolists.get(0);
            if(inPoints.isEmpty()) break;
            //政府下发的公共围栏
            List<ElectronicFence> fencelist = electronicFenceMapper.selectList(Wrappers.lambdaQuery(ElectronicFence.class)
            .eq(ElectronicFence::getFenceType, 101));
            if(fencelist.isEmpty()) break;
            List<List<CaPoint>> empPoints = new ArrayList<>();
            for(ElectronicFence item : fencelist)
            {
                List<ElectronicFenceFile> list = electronicFenceFileMapper.selectList(Wrappers.lambdaQuery(ElectronicFenceFile.class)
                .in(ElectronicFenceFile::getFenceCode, item.getFenceCode()));
                if(list.isEmpty()) continue;
                for(ElectronicFenceFile item1 : list){
                    List<List<CaPoint>> geolists1 = GeoHelper.parseFenceData(item1.getFenceAreaPoint(),"");
                    if(geolists1.isEmpty()) continue;
                    empPoints.add(geolists1.get(0));
                }
            }
            if(empPoints.isEmpty()) break;
            Polygon polygon1 = ConvexHull.CreatePolygon(inPoints);
            for(List<CaPoint> item : empPoints)
            {
                Polygon polygon2 = ConvexHull.CreatePolygon(item);
                double mEare = ConvexHull.getInterArea(polygon2, polygon1);
                if( mEare >= 0.0)
                {
                    bCheck = true; break;
                }
            }
        }while(false);
        return bCheck;
    }

    private boolean CheckFenceDataList(List<CaPoint> inPoints,double meare)
    {
        boolean flag = false;
        do
        {
            if(inPoints.isEmpty()) break;
            //政府下发的公共围栏
            List<ElectronicFence> fencelist = electronicFenceMapper.selectList(Wrappers.lambdaQuery(ElectronicFence.class)
            .eq(ElectronicFence::getFenceType, 101));
            if(fencelist.isEmpty()) break;
            List<List<CaPoint>> empPoints = new ArrayList<>();
            for(ElectronicFence item : fencelist)
            {
                List<ElectronicFenceFile> list = electronicFenceFileMapper.selectList(Wrappers.lambdaQuery(ElectronicFenceFile.class)
                .in(ElectronicFenceFile::getFenceCode, item.getFenceCode()));
                if(list.isEmpty()) continue;
                for(ElectronicFenceFile item1 : list){
                    List<List<CaPoint>> geolists1 = GeoHelper.parseFenceData(item1.getFenceAreaPoint(),"");
                    if(geolists1.isEmpty()) continue;
                    empPoints.add(geolists1.get(0));
                }
            }
            if(empPoints.isEmpty()) break;
            Polygon polygon1 = ConvexHull.CreatePolygon(inPoints);
            for(List<CaPoint> item : empPoints)
            {
                Polygon polygon2 = ConvexHull.CreatePolygon(item);
                double tempeare = ConvexHull.planarPolygonAreaMeters(item);
                double mEare = ConvexHull.getInterArea(polygon2, polygon1);
                if( mEare >= tempeare / 2)
                {
                    flag = true; break;
                }
            }
        }while(false);
        return flag;
    }
    /**
     * 检查电子围栏是否在政府的公共围栏中
     * @param fenceData     围栏编码列表
     * @return
     */
    @Override
    public FenceGeoCheckVo checkFenceInGovGeo(FenceGeoCheckVo fenceData,LoginUser loginUser)
    {
        List<ElectronicFence> fencelist = electronicFenceMapper.selectList(Wrappers.lambdaQuery(ElectronicFence.class)
                .in(ElectronicFence::getFenceCode, fenceData.getFenceCode()));
        if(fencelist.isEmpty() || fencelist.size() > 1)
        {
            //没有找到或者找到多个都是错误的
            fenceData.setStatus(101);
        }
        else
        {
            //修改电子围栏的数据
            ElectronicFence feneitem = fencelist.get(0);
            AddElectronicFenceDto updateitem = new AddElectronicFenceDto();
            updateitem.setId(feneitem.getId());
            updateitem.setFenceCode(feneitem.getFenceCode());
            updateitem.setFenceType(feneitem.getFenceType());
            
            List<ElectronicFenceFile> list = electronicFenceFileMapper.selectList(Wrappers.lambdaQuery(ElectronicFenceFile.class)
                .eq(ElectronicFenceFile::getFenceCode, fenceData.getFenceCode())
                .orderByAsc(ElectronicFenceFile::getId));
            Integer status = 100; //需要检查
            String strStatus = "100"; //需要检查
            if(list.size() > 0)
            {
                //检查围栏数据是否在政府下发的围栏中
                for(ElectronicFenceFile item : list){
                    if(CheckFenceData(item))
                    {
                        status = 101; //没有在政府下发的围栏中需要审批
                        strStatus = "101";
                    }
                }
            }
            if(101 == status)
            {
                //在政府围栏中的无需审批 add hb 20250610
                feneitem.setFenceProcessStatus(ProcessStatus.BYSP.getCode());
            }
            fenceData.setStatus(status);
            updateitem.setFenceChkType(strStatus);
            BeanUtils.copyProperties(updateitem, feneitem);
            feneitem.setUsableFlag(YesOrNoStatus.YES.getCode());
            feneitem.setUpdater(loginUser.getUsername());
            feneitem.setUpdaterId(loginUser.getUserId());
            feneitem.setUpdateTime(LocalDateTime.now());
            electronicFenceMapper.updateById(feneitem);
            //政府端同步
            iElectronicFenceService.electronicFencePush(feneitem.getFenceCode().toString());
        }
        return fenceData;
    }
    
    @Override
    public FenceReportGovVo reportFenceDataToGov(List<FenceGeoCheckVo> fencelist,LoginUser loginUser)
    {
        FenceReportGovVo t = new FenceReportGovVo();
        log.debug("HB任务数据添加修改接口,addTaskInfoDto:{},loginUser:{}", "test ...","2222 ...");
        do
        {
            if(fencelist.size() <= 0) break;
            String cityCode = "", cityName = "";
            List<AddTaskFenceDto> addFenceList = new ArrayList<>();
            for(FenceGeoCheckVo item : fencelist)
            {
                List<ElectronicFence> templist = electronicFenceMapper.selectList(Wrappers.lambdaQuery(ElectronicFence.class)
                .in(ElectronicFence::getFenceCode, item.getFenceCode()));
                if(templist.isEmpty() || item.getStatus() != 100) continue;
                ElectronicFence curFence = templist.get(0);
                cityCode = curFence.getFenceCityCode();
                cityName = curFence.getFenceCityName();
                AddTaskFenceDto newFence = new AddTaskFenceDto();
                newFence.setFenceCode(curFence.getFenceCode());
                newFence.setFenceType(curFence.getFenceType());
                addFenceList.add(newFence);
            }
            if(addFenceList.isEmpty()) break;
            //新增任务表数据
            Long taskId = taskInfoMapper.getNewId();
            String taskCode = "CABB_Task_"+taskId;
            TaskInfo addTaskInfo = new TaskInfo();
            addTaskInfo.setId(taskId);
            addTaskInfo.setTaskCode(taskCode);
            addTaskInfo.setTaskName(taskCode);
            
            addTaskInfo.setTaskGouname("采集任务"); //
            addTaskInfo.setTaskGroupId(401);
            addTaskInfo.setTaskCycle(500); //任务周期1天 500:对应1天
            addTaskInfo.setTaskDesc("电子围栏全部在公共围栏内，进行政府备案。");

            addTaskInfo.setStatus(TaskStatusEnum.APPROVAL.getStatus());
            addTaskInfo.setTaskProcessStatus(null);
            addTaskInfo.setCreatorId(loginUser.getUserId());
            addTaskInfo.setCreator(loginUser.getUsername());
            addTaskInfo.setCreateTime(LocalDateTime.now());
            addTaskInfo.setCityCode(cityCode);
            addTaskInfo.setCityName(cityName);
            addTaskInfo.setDeleteFlag(YesOrNoStatus.YES.getCode());
            transactionTemplate.executeWithoutResult(status -> {
                taskInfoMapper.insert(addTaskInfo);
                // iTaskFenceService.insertAndUpdate(taskId, addTaskInfoDto.getTaskFenceList(), loginUser);
                // iTaskSonService.insertAndUpdate(taskId, addTaskInfoDto.getTaskSonList(), loginUser);
                // iTaskFileService.insertAndUpdate(taskId, addTaskInfoDto.getTaskFileList(), loginUser);
            });
        }while(false);
        return t;
    }
}




