package io.boot.fast.services.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import io.boot.fast.dao.domain.entity.BaseArea;
import io.boot.fast.dao.mapper.BaseAreaMapper;
import io.boot.fast.dao.repository.BaseAreaRepository;
import io.boot.fast.services.domain.vo.basearea.AreaTree;
import io.boot.fast.services.domain.vo.basearea.AreaVo;
import io.boot.fast.services.service.IBaseAreaService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author qq
 */
@Service
@RequiredArgsConstructor
public class BaseAreaServiceImpl extends ServiceImpl<BaseAreaMapper, BaseArea> implements IBaseAreaService {

    @Resource
    private BaseAreaMapper baseAreaMapper;

    @Resource
    private BaseAreaRepository baseAreaRepository;

    @Override
    public List<AreaTree> getAreaTree() {
        List<BaseArea> list = super.list();
        if (CollectionUtils.isEmpty(list)) {
            return Collections.emptyList();
        }
        Map<String, AreaTree> treeMap = list.stream().collect(Collectors.toMap(BaseArea::getAreaCode, x -> new AreaTree(x.getAreaCode(), x.getAreaName(), x.getParentCode(), new ArrayList<>())));
        List<AreaTree> roots = new ArrayList<>();
        for (BaseArea area : list) {
            String code = area.getAreaCode();
            String parentCode = area.getParentCode();
            if (code.equals(parentCode)) {
                continue;
            }
            if (!StringUtils.hasText(parentCode) || "0".equals(parentCode)) {
                roots.add(treeMap.get(code));
            } else {
                AreaTree parent = treeMap.get(parentCode);
                if (Objects.nonNull(parent)) {
                    parent.getChildren().add(treeMap.get(code));
                }
            }
        }
        return roots;
    }

    @Override
    public List<AreaVo> getAreaList(String parentCode) {
        if (!StringUtils.hasText(parentCode)) {
            parentCode = "0";
        }
        List<BaseArea> baseAreas = baseAreaMapper.selectList(Wrappers.<BaseArea>lambdaQuery().eq(BaseArea::getParentCode, parentCode));
        if (CollectionUtils.isEmpty(baseAreas)) {
            return Collections.emptyList();
        }
        return baseAreas.stream().map(x -> new AreaVo(x.getAreaCode(), x.getAreaName())).collect(Collectors.toList());
    }

    @Override
    public BaseArea getByAreaCode(String areaCode) {
        List<BaseArea> list = baseAreaMapper.selectList(Wrappers.<BaseArea>lambdaQuery().eq(BaseArea::getAreaCode, areaCode));
        if (CollectionUtils.isEmpty(list)) {
            return null;
        }
        return list.get(0);
    }

    @Override
    public List<BaseArea> getAllByAreaCode(String areaCode) {
        return baseAreaMapper.selectList(Wrappers.<BaseArea>lambdaQuery().like(BaseArea::getRootPath, areaCode));
    }

    @Override
    public List<BaseArea> getControlAllAreaCode()
    {
        return baseAreaMapper.selectList(Wrappers.<BaseArea>lambdaQuery().eq(BaseArea::getLevel, 1));
    }

    @Override
    public BaseArea getAreaDataByCode(String fenceCityCode) {
        return  baseAreaMapper.selectOne(Wrappers.<BaseArea>lambdaQuery().eq(BaseArea::getAreaCode, fenceCityCode));
    }

}
