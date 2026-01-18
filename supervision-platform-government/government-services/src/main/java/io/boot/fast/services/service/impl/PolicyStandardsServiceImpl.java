package io.boot.fast.services.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import io.boot.fast.api.government.model.req.PolicyStandardsReq;
import io.boot.fast.api.government.model.res.PolicyStandardsRes;
import io.boot.fast.common.domain.R;
import io.boot.fast.common.domain.page.PageResult;
import io.boot.fast.common.enums.DeleteStatus;
import io.boot.fast.common.utils.StringUtils;
import io.boot.fast.common.utils.bean.BeanUtils;
import io.boot.fast.dao.domain.dto.PolicyStandardsDto;
import io.boot.fast.dao.domain.entity.PolicyStandards;
import io.boot.fast.dao.mapper.PolicyStandardsMapper;
import io.boot.fast.services.domain.model.LoginUser;
import io.boot.fast.services.service.IPolicyStandardsService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
public class PolicyStandardsServiceImpl extends ServiceImpl<PolicyStandardsMapper, PolicyStandards> implements IPolicyStandardsService{
    @Autowired
    private PolicyStandardsMapper policyStandardsMapper;

    @Override
    public List<PolicyStandards> selectList(PolicyStandardsDto standardsDto)
    {
        List<PolicyStandards> reslist = policyStandardsMapper.selectList(getQW(standardsDto));
        return reslist;
    }

    @Override
    public R<PageResult<PolicyStandardsRes>> selectListRes(PolicyStandardsReq req)
    {
        PolicyStandardsDto dto = new PolicyStandardsDto();
        BeanUtils.copyProperties(req,dto);
        List<PolicyStandards> reslist = policyStandardsMapper.selectList(getQW(dto));
        PageResult<PolicyStandardsRes> result = PageResult.of(reslist, obj -> {
            PolicyStandardsRes res = new PolicyStandardsRes();
            BeanUtil.copyProperties(obj, res);
            return res;
        });
        return R.success(result);
    }

    @Override
    public PolicyStandardsRes detailsById(Long id,LoginUser currentUser)
    {
        PolicyStandards item = policyStandardsMapper.selectById(id);
        PolicyStandardsRes res = new PolicyStandardsRes();
        BeanUtils.copyProperties(item, res);
        return res;
    }

    @Override
    public  R<Boolean> updateStatus(Long id)
    {
        if(null == id) return null;
        PolicyStandards resitem = policyStandardsMapper.selectById(id);
        if(null == resitem)
        {
            return R.error("数据不存在");
        }
        // 更新 发布状态
        resitem.setStatus(1);
        resitem.setPublishTime(new Date());
        policyStandardsMapper.updateById(resitem);
        return R.success(true);
    }

    @Override
    public R<Void> deleteByIds(Long[] ids)
    {
        if (ids == null || ids.length == 0) {
            return R.error("删除的id列表不能为空");
        }
        // 2. 批量更新主表状态
        List<PolicyStandards> standardsList = Arrays.stream(ids)
                .map(id -> {
                    PolicyStandards standards = new PolicyStandards();
                    standards.setId(id);
                    standards.setIsDel(DeleteStatus.DELETED.getCode());
                    return standards;
                })
                .collect(Collectors.toList());

        if (!this.updateBatchById(standardsList)) {
            return R.error("删除失败");
        }
        return R.success();
    }

    @Override
    public R<PolicyStandards> insert(PolicyStandards policyStandards)
    {
        int insert = policyStandardsMapper.insert(policyStandards);
        if (insert > 0) {
            return R.success();
        } else {
            return R.error("新增失败");
        }
    }

    @Override
    public R<PolicyStandards> update(PolicyStandards standards) {
        if (standards == null || standards.getId() == null) {
            return R.error("参数不能为空");
        }
        PolicyStandards current = policyStandardsMapper.selectById(standards.getId());
        if (current == null) {
            return R.error("数据不存在");
        } else if (current.getStatus() == 1){
            return R.error("已发布不能修改");
        }
        int update = policyStandardsMapper.updateById(standards);
        if (update > 0) {
            return R.success();
        }
        return R.error("修改失败");
    }

    /**
     * 构建查询参数
     *
     * @param standardsDto
     * @return
     */
    private LambdaQueryWrapper<PolicyStandards> getQW(PolicyStandardsDto standardsDto) {
        if (standardsDto == null) {
            standardsDto = new PolicyStandardsDto();
        }
        LambdaQueryWrapper<PolicyStandards> lambdaQueryWrapper = Wrappers.lambdaQuery(PolicyStandards.class)
                .eq(standardsDto.getId() != null, PolicyStandards::getId, standardsDto.getId())
                .eq(PolicyStandards::getIsDel, DeleteStatus.ACTIVE.getCode())
                .like(StringUtils.isNotBlank(standardsDto.getTitle()), PolicyStandards::getTitle, standardsDto.getTitle())
                .eq(standardsDto.getStatus() != null, PolicyStandards::getStatus, standardsDto.getStatus())
                .gt(standardsDto.getCreateStartTime() != null, PolicyStandards::getCreateTime,standardsDto.getCreateStartTime())
                .lt(standardsDto.getCreateEndTime() != null, PolicyStandards::getCreateTime,standardsDto.getCreateEndTime())
                .gt(standardsDto.getPublishStartTime() != null, PolicyStandards::getPublishTime,standardsDto.getPublishStartTime())
                .lt(standardsDto.getPublishEndTime() != null, PolicyStandards::getPublishTime,standardsDto.getPublishEndTime()
                ).orderByDesc(PolicyStandards::getCreateTime,PolicyStandards::getPublishTime);
        return lambdaQueryWrapper;
    }
}
