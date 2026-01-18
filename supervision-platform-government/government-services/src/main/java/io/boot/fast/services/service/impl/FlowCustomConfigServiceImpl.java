package io.boot.fast.services.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import io.boot.fast.api.government.model.req.CompanyFlowConfigSubmitReq;
import io.boot.fast.api.government.model.res.FlowConfigAppRes;
import io.boot.fast.api.government.model.res.FlowConfigApproverRes;
import io.boot.fast.api.government.model.res.FlowConfigNodeRes;
import io.boot.fast.api.government.model.res.FlowCustomConfigRes;
import io.boot.fast.common.domain.R;
import io.boot.fast.common.domain.page.PageResult;
import io.boot.fast.common.enums.AppTypeEnum;
import io.boot.fast.dao.domain.dto.FlowConfigAppDTO;
import io.boot.fast.dao.domain.dto.FlowConfigApproverDTO;
import io.boot.fast.dao.domain.dto.FlowConfigNodeDTO;
import io.boot.fast.dao.domain.dto.FlowCustomConfigDTO;
import io.boot.fast.dao.domain.entity.*;
import io.boot.fast.dao.domain.vo.FlowConfigAppVO;
import io.boot.fast.dao.domain.vo.FlowConfigCompanyVO;
import io.boot.fast.dao.domain.vo.FlowConfigNodeVO;
import io.boot.fast.dao.domain.vo.FlowCustomConfigVO;
import io.boot.fast.dao.mapper.FlowConfigApproverMapper;
import io.boot.fast.dao.mapper.FlowConfigNodeMapper;
import io.boot.fast.dao.mapper.FlowCustomConfigMapper;
import io.boot.fast.dao.mapper.FlowTypeMapper;
import io.boot.fast.services.domain.model.LoginUser;
import io.boot.fast.services.service.IFlowConfigAppService;
import io.boot.fast.services.service.IFlowCustomConfigService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import javax.transaction.Transactional;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
public class FlowCustomConfigServiceImpl extends ServiceImpl<FlowCustomConfigMapper, FlowCustomConfig> implements IFlowCustomConfigService {
    @Autowired
    private FlowCustomConfigMapper flowCustomConfigMapper;

    @Autowired
    private IFlowConfigAppService flowConfigAppService;

    @Autowired
    private FlowConfigNodeMapper flowConfigNodeMapper;

    @Autowired
    private FlowTypeMapper flowTypeMapper;

    @Autowired
    private FlowConfigApproverMapper flowConfigApproverMapper;

    @Override
    @Transactional
    public R<Long> saveFlowConfig(FlowCustomConfigDTO flowConfigDTO, LoginUser loginUser) {
        try {
            // 验证流程类型是否存在
            FlowType flowType = flowTypeMapper.selectById(flowConfigDTO.getFlowTypeId());
            if (flowType == null) {
                return R.error("流程类型不存在");
            }

            if (flowType.getStatus() != 1) {
                return R.error("流程类型未启用");
            }

            // 保存流程配置
            FlowCustomConfig flowConfig = new FlowCustomConfig();
            BeanUtils.copyProperties(flowConfigDTO, flowConfig);
            flowConfig.setFlowTypeName(flowType.getFlowTypeName());
            flowConfig.setFlowTypeCode(flowType.getFlowTypeCode());
            flowConfig.setCreateTime(LocalDateTime.now());
            //默认0
            flowConfig.setStatus(0);
            flowConfig.setCreator(loginUser.getUsername());
            flowConfig.setCreatorId(loginUser.getUserId());

            boolean saveResult = this.save(flowConfig);
            if (!saveResult) {
                return R.error("保存流程配置失败");
            }

            Long flowConfigId = flowConfig.getId();

            // 保存应用端配置
            if (!CollectionUtils.isEmpty(flowConfigDTO.getAppList())) {
                saveFlowConfigApps(flowConfigId, flowConfigDTO.getAppList(), loginUser);
            }

            log.info("保存流程配置成功，流程配置ID：{}", flowConfigId);
            return R.success(flowConfigId);

        } catch (Exception e) {
            log.error("保存流程配置失败", e);
            return R.error("保存流程配置失败");
        }
    }

    private void saveFlowConfigApps(Long flowConfigId, List<FlowConfigAppDTO> appDTOList, LoginUser loginUser) {
        for (FlowConfigAppDTO appDTO : appDTOList) {
            // 保存应用端配置
            FlowConfigApp app = new FlowConfigApp();
            BeanUtils.copyProperties(appDTO, app);
            app.setFlowConfigId(flowConfigId);
            app.setTypeName(AppTypeEnum.valueOf(appDTO.getTypeCode()).getText());
            app.setCreateTime(LocalDateTime.now());
            app.setCreator(loginUser.getUsername());
            app.setCreatorId(loginUser.getUserId());
            if (!CollectionUtils.isEmpty(appDTO.getNodeList())) {
                app.setConfigured(1);
            } else {
                app.setConfigured(0);
            }
            flowConfigAppService.save(app);
            Long flowConfigAppId = app.getId();

            // 保存节点配置
            if (!CollectionUtils.isEmpty(appDTO.getNodeList())) {
                saveFlowConfigNodes(flowConfigId, flowConfigAppId, appDTO.getNodeList(), loginUser);
            }
        }
    }

    private void saveFlowConfigNodes(Long flowConfigId, Long flowConfigAppId, List<FlowConfigNodeDTO> nodeDTOList, LoginUser loginUser) {
        for (FlowConfigNodeDTO nodeDTO : nodeDTOList) {
            FlowConfigNode node = new FlowConfigNode();
            BeanUtils.copyProperties(nodeDTO, node);
            node.setFlowConfigId(flowConfigId);
            node.setFlowConfigAppId(flowConfigAppId);
            node.setAppTypeName(AppTypeEnum.valueOf(nodeDTO.getAppTypeCode()).getText());
            node.setCreateTime(LocalDateTime.now());
            node.setCreator(loginUser.getUsername());
            node.setCreatorId(loginUser.getUserId());

            flowConfigNodeMapper.insert(node);
            Long nodeId = node.getId();

            // 保存审批人配置
            if (!CollectionUtils.isEmpty(nodeDTO.getApproverList())) {
                saveFlowConfigApprovers(nodeId, nodeDTO.getApproverList(), loginUser);
            }
        }
    }

    private void saveFlowConfigApprovers(Long nodeId, List<FlowConfigApproverDTO> approverDTOList, LoginUser loginUser) {
        for (FlowConfigApproverDTO approverDTO : approverDTOList) {
            FlowConfigApprover approver = new FlowConfigApprover();
            BeanUtils.copyProperties(approverDTO, approver);
            approver.setNodeId(nodeId);
            approver.setCreateTime(LocalDateTime.now());
            approver.setCreator(loginUser.getUsername());
            approver.setCreatorId(loginUser.getUserId());

            flowConfigApproverMapper.insert(approver);
        }
    }


    private void deleteFlowConfigRelations(Long flowConfigId) {

        // 获取所有节点ID
        List<FlowConfigNode> nodeList = flowConfigNodeMapper.selectList(
                Wrappers.<FlowConfigNode>lambdaQuery()
                        .eq(FlowConfigNode::getFlowConfigId, flowConfigId)
        );

        // 删除所有审批人
        for (FlowConfigNode node : nodeList) {
            flowConfigApproverMapper.delete(
                    Wrappers.<FlowConfigApprover>lambdaQuery()
                            .eq(FlowConfigApprover::getNodeId, node.getId())
            );
        }

        // 删除所有节点
        flowConfigNodeMapper.delete(Wrappers.<FlowConfigNode>lambdaQuery().eq(FlowConfigNode::getFlowConfigId, flowConfigId)
        );

        // 删除所有应用端
        flowConfigAppService.remove(Wrappers.<FlowConfigApp>lambdaQuery()
                .eq(FlowConfigApp::getFlowConfigId, flowConfigId)
        );
    }


    @Override
    @Transactional
    public R<Void> updateFlowConfig(FlowCustomConfigDTO flowCustomConfigDTO, LoginUser loginUser) {
        try {
            if (flowCustomConfigDTO.getId() == null) {
                return R.error("流程配置ID不能为空");
            }

            FlowCustomConfig existingConfig = this.getById(flowCustomConfigDTO.getId());
            if (existingConfig == null) {
                return R.error("流程配置不存在");
            }

            // 验证流程类型
            if (Objects.nonNull(flowCustomConfigDTO.getFlowTypeId())) {
                FlowType flowType = flowTypeMapper.selectById(flowCustomConfigDTO.getFlowTypeId());
                if (flowType == null) {
                    return R.error("流程类型不存在");
                }
                if (flowType.getStatus() != 1) {
                    return R.error("流程类型未启用");
                }
            }

            // 更新流程配置
            FlowCustomConfig flowCustomConfig = new FlowCustomConfig();
            BeanUtils.copyProperties(flowCustomConfigDTO, flowCustomConfig);
            flowCustomConfig.setUpdateTime(LocalDateTime.now());
            flowCustomConfig.setUpdater(loginUser.getUsername());
            flowCustomConfig.setUpdaterId(loginUser.getUserId());

            boolean updateResult = this.updateById(flowCustomConfig);
            if (!updateResult) {
                return R.error("更新流程配置失败");
            }

            // 增量更新应用端和节点配置
            if (!CollectionUtils.isEmpty(flowCustomConfigDTO.getAppList())) {
                updateFlowConfigApps(flowCustomConfigDTO.getId(), flowCustomConfigDTO.getAppList(), loginUser);
            }
            // 更新政府端应用的配置状态
            updateGovAppConfiguredStatus(flowCustomConfigDTO.getId());

            log.info("更新流程配置成功，流程配置ID：{}", flowCustomConfigDTO.getId());
            return R.success();

        } catch (Exception e) {
            log.error("更新流程配置失败", e);
            return R.error("更新流程配置失败");
        }
    }

    /**
     * 更新政府端应用的配置状态
     */
    private void updateGovAppConfiguredStatus(Long flowConfigId) {
        // 获取所有政府端应用配置
        List<FlowConfigApp> govApps = flowConfigAppService.list(
                Wrappers.<FlowConfigApp>lambdaQuery()
                        .eq(FlowConfigApp::getFlowConfigId, flowConfigId)
                        .eq(FlowConfigApp::getTypeCode, "GOV") // 政府端类型码
        );

        for (FlowConfigApp govApp : govApps) {
            // 检查该政府端应用下是否有节点配置
            List<FlowConfigNode> nodeList = flowConfigNodeMapper.selectList(
                    Wrappers.<FlowConfigNode>lambdaQuery()
                            .eq(FlowConfigNode::getFlowConfigAppId, govApp.getId())
            );

            Integer configured = CollectionUtils.isEmpty(nodeList) ? 0 : 1;

            // 更新政府端应用的配置状态
            FlowConfigApp updateApp = new FlowConfigApp();
            updateApp.setId(govApp.getId());
            updateApp.setConfigured(configured);
            updateApp.setUpdateTime(LocalDateTime.now());

            flowConfigAppService.updateById(updateApp);

            log.info("更新政府端应用配置状态，应用配置ID：{}，配置状态：{}", govApp.getId(), configured);
        }
    }

    /**
     * 增量更新应用端配置
     */
    private void updateFlowConfigApps(Long flowConfigId, List<FlowConfigAppDTO> appDTOList, LoginUser loginUser) {
        // 获取原有的应用端配置
        List<FlowConfigApp> existingApps = flowConfigAppService.list(
                Wrappers.<FlowConfigApp>lambdaQuery()
                        .eq(FlowConfigApp::getFlowConfigId, flowConfigId)
        );

        // 构建原有应用的映射，便于查找
        Map<Long, FlowConfigApp> existingAppMap = existingApps.stream()
                .collect(Collectors.toMap(FlowConfigApp::getId, app -> app));

        // 处理每个应用端配置
        for (FlowConfigAppDTO appDTO : appDTOList) {
            if (appDTO.getId() != null && existingAppMap.containsKey(appDTO.getId())) {
                // 更新已有的应用端配置
                updateExistingFlowConfigApp(appDTO, loginUser);
            } else {
                // 新增应用端配置
                saveNewFlowConfigApp(flowConfigId, appDTO, loginUser);
            }
        }

        // 删除不再存在的应用端配置
        deleteRemovedFlowConfigApps(flowConfigId, appDTOList, existingAppMap);
    }

    /**
     * 更新已有的应用端配置
     */
    private void updateExistingFlowConfigApp(FlowConfigAppDTO appDTO, LoginUser loginUser) {
        FlowConfigApp app = new FlowConfigApp();
        BeanUtils.copyProperties(appDTO, app);
        app.setUpdateTime(LocalDateTime.now());
        app.setUpdater(loginUser.getUsername());
        app.setUpdaterId(loginUser.getUserId());
        // 根据nodeList设置configured字段
        if (!CollectionUtils.isEmpty(appDTO.getNodeList())) {
            app.setConfigured(1);
        } else {
            app.setConfigured(0);
        }

        flowConfigAppService.updateById(app);

        // 更新节点配置
        if (!CollectionUtils.isEmpty(appDTO.getNodeList())) {
            updateFlowConfigNodes(app.getId(), appDTO.getNodeList(), loginUser);
        }
    }

    /**
     * 新增应用端配置
     */
    private void saveNewFlowConfigApp(Long flowConfigId, FlowConfigAppDTO appDTO, LoginUser loginUser) {
        FlowConfigApp app = new FlowConfigApp();
        BeanUtils.copyProperties(appDTO, app);
        app.setFlowConfigId(flowConfigId);
        app.setTypeName(AppTypeEnum.valueOf(appDTO.getTypeCode()).getText());
        app.setCreateTime(LocalDateTime.now());
        app.setCreator(loginUser.getUsername());
        app.setCreatorId(loginUser.getUserId());

        if (!CollectionUtils.isEmpty(appDTO.getNodeList())) {
            app.setConfigured(1);
        } else {
            app.setConfigured(0);
        }
        flowConfigAppService.save(app);
        Long flowConfigAppId = app.getId();

        // 保存节点配置
        if (!CollectionUtils.isEmpty(appDTO.getNodeList())) {
            saveFlowConfigNodes(flowConfigId, flowConfigAppId, appDTO.getNodeList(), loginUser);
        }
    }

    /**
     * 删除不再存在的应用端配置
     */
    private void deleteRemovedFlowConfigApps(Long flowConfigId, List<FlowConfigAppDTO> newAppList,
                                             Map<Long, FlowConfigApp> existingAppMap) {
        // 获取新应用端配置的ID集合
        Set<Long> newAppIds = newAppList.stream()
                .map(FlowConfigAppDTO::getId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());

        // 找出需要删除的应用端配置
        List<Long> appsToDelete = existingAppMap.keySet().stream()
                .filter(id -> !newAppIds.contains(id))
                .collect(Collectors.toList());

        if (!CollectionUtils.isEmpty(appsToDelete)) {
            for (Long appId : appsToDelete) {
                // 删除应用端下的节点和审批人
                deleteAppNodesAndApprovers(appId);
                // 删除应用端配置
                flowConfigAppService.removeById(appId);
            }
            log.info("删除不再使用的应用端配置，ID：{}", appsToDelete);
        }
    }

    /**
     * 删除应用端下的所有节点和审批人
     */
    private void deleteAppNodesAndApprovers(Long appId) {
        // 获取应用端下的所有节点
        List<FlowConfigNode> nodes = flowConfigNodeMapper.selectList(
                Wrappers.<FlowConfigNode>lambdaQuery()
                        .eq(FlowConfigNode::getFlowConfigAppId, appId)
        );

        // 删除所有审批人
        for (FlowConfigNode node : nodes) {
            flowConfigApproverMapper.delete(
                    Wrappers.<FlowConfigApprover>lambdaQuery()
                            .eq(FlowConfigApprover::getNodeId, node.getId())
            );
        }

        // 删除所有节点
        flowConfigNodeMapper.delete(
                Wrappers.<FlowConfigNode>lambdaQuery()
                        .eq(FlowConfigNode::getFlowConfigAppId, appId)
        );
    }

    /**
     * 增量更新节点配置
     */
    private void updateFlowConfigNodes(Long flowConfigAppId, List<FlowConfigNodeDTO> nodeDTOList, LoginUser loginUser) {
        // 获取原有的节点配置
        List<FlowConfigNode> existingNodes = flowConfigNodeMapper.selectList(
                Wrappers.<FlowConfigNode>lambdaQuery()
                        .eq(FlowConfigNode::getFlowConfigAppId, flowConfigAppId)
        );

        // 构建原有节点的映射
        Map<Long, FlowConfigNode> existingNodeMap = existingNodes.stream()
                .collect(Collectors.toMap(FlowConfigNode::getId, node -> node));

        // 处理每个节点配置
        for (FlowConfigNodeDTO nodeDTO : nodeDTOList) {
            if (nodeDTO.getId() != null && existingNodeMap.containsKey(nodeDTO.getId())) {
                // 更新已有的节点配置
                updateExistingFlowConfigNode(nodeDTO, loginUser);
            } else {
                // 新增节点配置
                saveNewFlowConfigNode(flowConfigAppId, nodeDTO, loginUser);
            }
        }

        // 删除不再存在的节点配置
        deleteRemovedFlowConfigNodes(flowConfigAppId, nodeDTOList, existingNodeMap);
    }

    /**
     * 更新已有的节点配置
     */
    private void updateExistingFlowConfigNode(FlowConfigNodeDTO nodeDTO, LoginUser loginUser) {
        FlowConfigNode node = new FlowConfigNode();
        BeanUtils.copyProperties(nodeDTO, node);
        node.setUpdateTime(LocalDateTime.now());
        node.setUpdater(loginUser.getUsername());
        node.setUpdaterId(loginUser.getUserId());

        flowConfigNodeMapper.updateById(node);

        // 更新审批人配置
        if (!CollectionUtils.isEmpty(nodeDTO.getApproverList())) {
            updateFlowConfigApprovers(node.getId(), nodeDTO.getApproverList(), loginUser);
        }
    }

    /**
     * 新增节点配置
     */
    private void saveNewFlowConfigNode(Long flowConfigAppId, FlowConfigNodeDTO nodeDTO, LoginUser loginUser) {
        FlowConfigNode node = new FlowConfigNode();
        BeanUtils.copyProperties(nodeDTO, node);
        node.setFlowConfigAppId(flowConfigAppId);
        node.setAppTypeName(AppTypeEnum.valueOf(nodeDTO.getAppTypeCode()).getText());
        node.setCreateTime(LocalDateTime.now());
        node.setCreator(loginUser.getUsername());
        node.setCreatorId(loginUser.getUserId());

        flowConfigNodeMapper.insert(node);
        Long nodeId = node.getId();

        // 保存审批人配置
        if (!CollectionUtils.isEmpty(nodeDTO.getApproverList())) {
            saveFlowConfigApprovers(nodeId, nodeDTO.getApproverList(), loginUser);
        }
    }

    /**
     * 删除不再存在的节点配置
     */
    private void deleteRemovedFlowConfigNodes(Long flowConfigAppId, List<FlowConfigNodeDTO> newNodeList,
                                              Map<Long, FlowConfigNode> existingNodeMap) {
        // 获取新节点配置的ID集合
        Set<Long> newNodeIds = newNodeList.stream()
                .map(FlowConfigNodeDTO::getId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());

        // 找出需要删除的节点配置
        List<Long> nodesToDelete = existingNodeMap.keySet().stream()
                .filter(id -> !newNodeIds.contains(id))
                .collect(Collectors.toList());

        if (!CollectionUtils.isEmpty(nodesToDelete)) {
            for (Long nodeId : nodesToDelete) {
                // 删除节点下的审批人
                flowConfigApproverMapper.delete(
                        Wrappers.<FlowConfigApprover>lambdaQuery()
                                .eq(FlowConfigApprover::getNodeId, nodeId)
                );
                // 删除节点配置
                flowConfigNodeMapper.deleteById(nodeId);
            }
            log.info("删除不再使用的节点配置，ID：{}", nodesToDelete);
        }
    }

    /**
     * 增量更新审批人配置
     */
    private void updateFlowConfigApprovers(Long nodeId, List<FlowConfigApproverDTO> approverDTOList, LoginUser loginUser) {
        // 获取原有的审批人配置
        List<FlowConfigApprover> existingApprovers = flowConfigApproverMapper.selectList(
                Wrappers.<FlowConfigApprover>lambdaQuery()
                        .eq(FlowConfigApprover::getNodeId, nodeId)
        );

        // 构建原有审批人的映射
        Map<Long, FlowConfigApprover> existingApproverMap = existingApprovers.stream()
                .collect(Collectors.toMap(FlowConfigApprover::getId, approver -> approver));

        // 处理每个审批人配置
        for (FlowConfigApproverDTO approverDTO : approverDTOList) {
            if (approverDTO.getId() != null && existingApproverMap.containsKey(approverDTO.getId())) {
                // 更新已有的审批人配置
                FlowConfigApprover approver = new FlowConfigApprover();
                BeanUtils.copyProperties(approverDTO, approver);
                approver.setUpdateTime(LocalDateTime.now());
                approver.setUpdater(loginUser.getUsername());
                approver.setUpdaterId(loginUser.getUserId());

                flowConfigApproverMapper.updateById(approver);
            } else {
                // 新增审批人配置
                FlowConfigApprover approver = new FlowConfigApprover();
                BeanUtils.copyProperties(approverDTO, approver);
                approver.setNodeId(nodeId);
                approver.setCreateTime(LocalDateTime.now());
                approver.setCreator(loginUser.getUsername());
                approver.setCreatorId(loginUser.getUserId());

                flowConfigApproverMapper.insert(approver);
            }
        }

        // 删除不再存在的审批人配置
        deleteRemovedFlowConfigApprovers(nodeId, approverDTOList, existingApproverMap);
    }

    /**
     * 删除不再存在的审批人配置
     */
    private void deleteRemovedFlowConfigApprovers(Long nodeId, List<FlowConfigApproverDTO> newApproverList,
                                                  Map<Long, FlowConfigApprover> existingApproverMap) {
        // 获取新审批人配置的ID集合
        Set<Long> newApproverIds = newApproverList.stream()
                .map(FlowConfigApproverDTO::getId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());

        // 找出需要删除的审批人配置
        List<Long> approversToDelete = existingApproverMap.keySet().stream()
                .filter(id -> !newApproverIds.contains(id))
                .collect(Collectors.toList());

        if (!CollectionUtils.isEmpty(approversToDelete)) {
            flowConfigApproverMapper.deleteBatchIds(approversToDelete);
            log.info("删除不再使用的审批人配置，ID：{}", approversToDelete);
        }
    }


    @Override
    public R<Void> deleteFlowConfig(Long id) {
        try {
            FlowCustomConfig flowCustomConfig = this.getById(id);
            if (flowCustomConfig == null) {
                return R.error("流程配置不存在");
            }

            // 删除流程配置
            boolean deleteResult = this.removeById(id);
            if (!deleteResult) {
                return R.error("删除流程配置失败");
            }

            // 删除关联的应用端和节点配置
            deleteFlowConfigRelations(id);

            log.info("删除流程配置成功，流程配置ID·：{}", id);
            return R.success();

        } catch (Exception e) {
            log.error("删除流程配置失败", e);
            return R.error("删除流程配置失败");
        }
    }

    @Override
    public R<FlowCustomConfigVO> getFlowConfigDetail(Long id) {
        FlowCustomConfig flowConfig = this.getById(id);
        if (flowConfig == null) {
            return R.error("流程配置不存在");
        }

        FlowCustomConfigVO flowConfigVO = new FlowCustomConfigVO();
        BeanUtils.copyProperties(flowConfig, flowConfigVO);

        // 获取流程类型状态
        FlowType flowType = flowTypeMapper.selectById(flowConfig.getFlowTypeId());
        if (flowType != null) {
            flowConfigVO.setFlowTypeStatus(flowType.getStatus());
        }

        // 获取应用端列表
        List<FlowConfigApp> appList = flowConfigAppService.list(
                Wrappers.<FlowConfigApp>lambdaQuery()
                        .eq(FlowConfigApp::getFlowConfigId, id)
                        .orderByAsc(FlowConfigApp::getSort)
        );

        List<FlowConfigAppVO> appVOList = appList.stream().map(app -> {
            FlowConfigAppVO appVO = new FlowConfigAppVO();
            BeanUtils.copyProperties(app, appVO);

            // 获取节点列表
            List<FlowConfigNode> nodeList = flowConfigNodeMapper.selectList(
                    Wrappers.<FlowConfigNode>lambdaQuery()
                            .eq(FlowConfigNode::getFlowConfigAppId, app.getId())
                            .orderByAsc(FlowConfigNode::getSort)
            );

            List<FlowConfigNodeVO> nodeVOList = nodeList.stream().map(node -> {
                FlowConfigNodeVO nodeVO = new FlowConfigNodeVO();
                BeanUtils.copyProperties(node, nodeVO);

                // 设置退回节点描述
                if (node.getIsReturnNode() != null) {
                    nodeVO.setIsReturnNodeDesc(node.getIsReturnNode() == 1 ? "是" : "否");
                }

                // 获取审批人列表
                List<FlowConfigApprover> approverList = flowConfigApproverMapper.selectList(
                        Wrappers.<FlowConfigApprover>lambdaQuery()
                                .eq(FlowConfigApprover::getNodeId, node.getId())
                                .orderByAsc(FlowConfigApprover::getApproverOrder)
                );
                nodeVO.setApproverList(approverList);

                return nodeVO;
            }).collect(Collectors.toList());
            if (Objects.equals(AppTypeEnum.GOV.getCode(), app.getTypeCode())) {
                List<FlowConfigCompanyVO> companyList = new ArrayList<>();
                FlowConfigCompanyVO flowConfigCompanyVO = new FlowConfigCompanyVO();
                flowConfigCompanyVO.setCompanyId(0L);
                flowConfigCompanyVO.setCompanyName("政府");
                flowConfigCompanyVO.setNodeList(nodeVOList);
                companyList.add(flowConfigCompanyVO);
                appVO.setCompanyList(companyList);
            } else {
                appVO.setCompanyList(convertToCompanyList(nodeVOList));
            }

            return appVO;
        }).collect(Collectors.toList());

        flowConfigVO.setAppList(appVOList);

        return R.success(flowConfigVO);
    }

    public List<FlowConfigCompanyVO> convertToCompanyList(List<FlowConfigNodeVO> nodeVOList) {
        if (nodeVOList == null || nodeVOList.isEmpty()) {
            return Collections.emptyList();
        }

        Map<Long, List<FlowConfigNodeVO>> groupedByCompany = nodeVOList.stream()
                .filter(Objects::nonNull)
                .filter(node -> node.getCompanyId() != null)
                .collect(Collectors.groupingBy(FlowConfigNodeVO::getCompanyId));

        return groupedByCompany.entrySet().stream().map(entry -> {
            Long companyId = entry.getKey();
            List<FlowConfigNodeVO> nodes = entry.getValue();
            FlowConfigNodeVO firstNode = nodes.get(0);
            FlowConfigCompanyVO companyVO = new FlowConfigCompanyVO();
            companyVO.setCompanyId(companyId);
            companyVO.setCompanyName(firstNode.getCompanyName());
            companyVO.setNodeList(nodes);
            return companyVO;
        }).collect(Collectors.toList());
    }

    @Override
    public R<PageResult<FlowCustomConfigVO>> getFlowConfigPage(FlowCustomConfig flowCustomConfig) {
        List<FlowCustomConfig> configList = flowCustomConfigMapper.selectList(
                Wrappers.<FlowCustomConfig>lambdaQuery()
                        .like(StringUtils.hasText(flowCustomConfig.getFlowCustomConfigName()),
                                FlowCustomConfig::getFlowCustomConfigName, flowCustomConfig.getFlowCustomConfigName())
                        .like(StringUtils.hasText(flowCustomConfig.getFlowTypeName()),
                                FlowCustomConfig::getFlowTypeName, flowCustomConfig.getFlowTypeName())
                        .orderByDesc(FlowCustomConfig::getCreateTime)
        );

        return R.success(PageResult.of(configList, config -> {
            FlowCustomConfigVO vo = new FlowCustomConfigVO();
            BeanUtils.copyProperties(config, vo);

            // 获取流程类型状态
            FlowType flowType = flowTypeMapper.selectById(config.getFlowTypeId());
            if (flowType != null) {
                vo.setFlowTypeStatus(flowType.getStatus());
            }

            // 计算所有应用是否都已配置
            vo.setAllConfigured(calculateAllAppConfigured(config.getId()));

            return vo;
        }));
    }

    /**
     * 计算所有应用是否都已配置节点（使用配置状态字段）
     */
    private Integer calculateAllAppConfigured(Long flowConfigId) {
        // 获取所有应用配置
        List<FlowConfigApp> appList = flowConfigAppService.list(
                Wrappers.<FlowConfigApp>lambdaQuery()
                        .eq(FlowConfigApp::getFlowConfigId, flowConfigId)
        );

        if (CollectionUtils.isEmpty(appList)) {
            return 0; // 没有应用配置，返回未配置
        }

        // 检查每个应用的配置状态
        boolean allConfigured = appList.stream()
                .allMatch(app -> app.getConfigured() != null && app.getConfigured() == 1);

        return allConfigured ? 1 : 0;
    }

    @Override
    public R<Void> enableFlowConfig(Long id, LoginUser loginUser) {
        try {
            FlowCustomConfig flowConfig = this.getById(id);
            if (flowConfig == null) {
                return R.error("流程配置不存在");
            }

            // 检查所有相关端是否都已配置
            boolean allConfigured = checkAllAppConfigured(id);
            if (!allConfigured) {
                return R.error("相关端配置未完成，无法启用");
            }

            // 更新状态为启用
            flowConfig.setStatus(2);
            flowConfig.setUpdateTime(LocalDateTime.now());
            flowConfig.setUpdater(loginUser.getUsername());
            flowConfig.setUpdaterId(loginUser.getUserId());

            this.updateById(flowConfig);

            log.info("启用流程配置成功，流程配置ID：{}", id);
            return R.success();

        } catch (Exception e) {
            log.error("启用流程配置失败", e);
            return R.error("启用流程配置失败");
        }
    }

    /**
     * 检查所有相关端是否都已配置
     */
    private boolean checkAllAppConfigured(Long flowConfigId) {
        // 获取所有应用端
        List<FlowConfigApp> appList = flowConfigAppService.list(
                Wrappers.<FlowConfigApp>lambdaQuery()
                        .eq(FlowConfigApp::getFlowConfigId, flowConfigId)
        );

        // 检查每个应用端是否都已配置
        for (FlowConfigApp app : appList) {
            if (app.getConfigured() == null || app.getConfigured() == 0) {
                return false;
            }
        }

        return true;
    }

    /**
     * 停用流程配置
     */
    public R<Void> disableFlowConfig(Long id, LoginUser loginUser) {
        try {
            FlowCustomConfig flowConfig = this.getById(id);
            if (flowConfig == null) {
                return R.error("流程配置不存在");
            }

            flowConfig.setStatus(3);
            flowConfig.setUpdateTime(LocalDateTime.now());
            flowConfig.setUpdater(loginUser.getUsername());
            flowConfig.setUpdaterId(loginUser.getUserId());

            this.updateById(flowConfig);

            log.info("停用流程配置成功，流程配置ID：{}", id);
            return R.success();

        } catch (Exception e) {
            log.error("停用流程配置失败", e);
            return R.error("停用流程配置失败");
        }
    }

    public R<Void> releaseFlowConfig(Long id, LoginUser loginUser) {
        try {
            FlowCustomConfig flowConfig = this.getById(id);
            if (flowConfig == null) {
                return R.error("流程配置不存在");
            }

            flowConfig.setStatus(1);
            flowConfig.setUpdateTime(LocalDateTime.now());
            flowConfig.setUpdater(loginUser.getUsername());
            flowConfig.setUpdaterId(loginUser.getUserId());

            this.updateById(flowConfig);

            log.info("发布流程配置成功，流程配置ID：{}", id);
            return R.success();

        } catch (Exception e) {
            log.error("发布流程配置失败", e);
            return R.error("发布流程配置失败");
        }
    }

    @Override
    public R<Void> submitCompanyFlowConfig(CompanyFlowConfigSubmitReq submitReq) {
        try {
            log.info("企业端提交流程配置，请求数据：{}，企业信息：{}", submitReq, submitReq.getCompanyId());

            // 1. 验证流程配置是否存在且未启用
            FlowCustomConfig flowConfig = this.getById(submitReq.getFlowConfigId());
            if (flowConfig == null) {
                return R.error("流程配置不存在");
            }

            if (flowConfig.getStatus() != 1) { // 只有未启用的流程才能配置
                return R.error("流程已启用，无法配置");
            }

            // 2. 验证应用配置列表
            if (CollectionUtils.isEmpty(submitReq.getAppResList())) {
                return R.error("应用配置列表不能为空");
            }

            // 3. 遍历每个应用配置进行处理
            for (FlowConfigAppRes appRes : submitReq.getAppResList()) {
                // 验证应用配置是否存在
                FlowConfigApp flowConfigApp = flowConfigAppService.getOne(
                        Wrappers.<FlowConfigApp>lambdaQuery()
                                .eq(FlowConfigApp::getId, appRes.getId())
                                .eq(FlowConfigApp::getFlowConfigId, submitReq.getFlowConfigId())
                );

                if (flowConfigApp == null) {
                    return R.error("应用配置不存在，应用配置ID：" + appRes.getId());
                }

                // 验证节点数据
                if (!CollectionUtils.isEmpty(appRes.getNodeList())) {
                    for (FlowConfigNodeRes nodeRes : appRes.getNodeList()) {
                        if (!StringUtils.hasText(nodeRes.getNodeName())) {
                            return R.error("节点名称不能为空");
                        }

                        if (nodeRes.getSort() == null) {
                            return R.error("节点顺序不能为空");
                        }

                        // 验证审批人数据
                        if (!CollectionUtils.isEmpty(nodeRes.getApproverList())) {
                            for (FlowConfigApproverRes approverRes : nodeRes.getApproverList()) {
                                if (approverRes.getApproverId() == null) {
                                    return R.error("审批人ID不能为空");
                                }
                                if (!StringUtils.hasText(approverRes.getApproverName())) {
                                    return R.error("审批人姓名不能为空");
                                }
                                if (approverRes.getApproverOrder() == null) {
                                    return R.error("审批人顺序不能为空");
                                }
                            }
                        }
                    }
                }

                // 4. 删除企业原有的节点配置（如果存在）
                deleteCompanyFlowNodes(submitReq.getFlowConfigId(), appRes.getId(), submitReq.getCompanyId());

                // 5. 保存企业补充的节点配置
                if (!CollectionUtils.isEmpty(appRes.getNodeList())) {
                    saveCompanyFlowNodes(appRes.getId(), appRes, submitReq);
                }

                // 6. 更新应用配置状态
                updateAppConfiguredStatus(submitReq.getFlowConfigId(), appRes.getId(), submitReq.getCompanyId());
            }

            log.info("企业端提交流程配置成功，流程配置ID：{}，企业ID：{}", submitReq.getFlowConfigId(), submitReq.getCompanyId());
            return R.success();

        } catch (Exception e) {
            log.error("企业端提交流程配置失败，流程配置ID：{}", submitReq.getFlowConfigId(), e);
            return R.error("提交流程配置失败：" + e.getMessage());
        }
    }

    /**
     * 删除企业原有的节点配置
     */
    private void deleteCompanyFlowNodes(Long flowConfigId, Long flowConfigAppId, Long companyId) {
        // 查询企业原有的节点
        List<FlowConfigNode> existingNodes = flowConfigNodeMapper.selectList(
                Wrappers.<FlowConfigNode>lambdaQuery()
                        .eq(FlowConfigNode::getFlowConfigId, flowConfigId)
                        .eq(FlowConfigNode::getFlowConfigAppId, flowConfigAppId)
                        .eq(FlowConfigNode::getCompanyId, companyId)
        );

        // 删除节点对应的审批人
        for (FlowConfigNode node : existingNodes) {
            flowConfigApproverMapper.delete(
                    Wrappers.<FlowConfigApprover>lambdaQuery()
                            .eq(FlowConfigApprover::getNodeId, node.getId())
            );
        }

        // 删除节点
        flowConfigNodeMapper.delete(
                Wrappers.<FlowConfigNode>lambdaQuery()
                        .eq(FlowConfigNode::getFlowConfigId, flowConfigId)
                        .eq(FlowConfigNode::getFlowConfigAppId, flowConfigAppId)
                        .eq(FlowConfigNode::getCompanyId, companyId)
        );

        log.info("删除企业原有节点配置完成，流程配置ID：{}，应用配置ID：{}，企业ID：{}",
                flowConfigId, flowConfigAppId, companyId);
    }

    /**
     * 保存企业补充的节点配置（使用 FlowConfigAppRes）
     */
    private void saveCompanyFlowNodes(Long flowConfigAppId, FlowConfigAppRes appRes, CompanyFlowConfigSubmitReq submitReq) {
        for (FlowConfigNodeRes nodeRes : appRes.getNodeList()) {
            // 保存节点
            FlowConfigNode node = new FlowConfigNode();
            BeanUtils.copyProperties(nodeRes, node);
            node.setFlowConfigId(submitReq.getFlowConfigId());
            node.setFlowConfigAppId(flowConfigAppId);
            node.setAppTypeCode(appRes.getTypeCode());
            node.setAppTypeName(getAppTypeName(appRes.getTypeCode()));
            node.setCompanyId(submitReq.getCompanyId());
            node.setCompanyName(submitReq.getCompanyName());
            node.setCompanyCode(submitReq.getCompanyCode());
            node.setCreateTime(LocalDateTime.now());
            node.setCreator(submitReq.getCreator());
            node.setCreatorId(submitReq.getCreatorId());

            // 设置退回节点值
            if (nodeRes.getIsReturnNode() == null) {
                node.setIsReturnNode(0); // 默认不是退回节点
            }

            flowConfigNodeMapper.insert(node);
            Long nodeId = node.getId();

            // 保存审批人配置
            if (!CollectionUtils.isEmpty(nodeRes.getApproverList())) {
                saveCompanyFlowApprovers(nodeId, nodeRes.getApproverList(), submitReq);
            }
        }
    }

    /**
     * 保存审批人配置（使用 FlowConfigApproverRes）
     */
    private void saveCompanyFlowApprovers(Long nodeId, List<FlowConfigApproverRes> approverResList, CompanyFlowConfigSubmitReq submitReq) {
        for (FlowConfigApproverRes approverRes : approverResList) {
            FlowConfigApprover approver = new FlowConfigApprover();
            BeanUtils.copyProperties(approverRes, approver);
            approver.setNodeId(nodeId);
            approver.setCreateTime(LocalDateTime.now());
            approver.setCreator(submitReq.getCreator());
            approver.setCreatorId(submitReq.getCreatorId());

            flowConfigApproverMapper.insert(approver);
        }
    }

    /**
     * 获取应用类型名称
     */
    private String getAppTypeName(String appTypeCode) {
        try {
            return AppTypeEnum.valueOf(appTypeCode).getText();
        } catch (Exception e) {
            log.warn("未知的应用类型编码：{}", appTypeCode);
            return appTypeCode;
        }
    }

    @Override
    public R<PageResult<FlowCustomConfigRes>> getFlowConfigList(String typeCode, Long companyId) {
        try {
            if (!StringUtils.hasText(typeCode)) {
                return R.error("应用类型编码不能为空");
            }

            // 使用自定义Mapper方法
            List<FlowCustomConfig> configList = flowCustomConfigMapper.selectByAppTypeCode(typeCode);

            // 转换为响应对象
            return R.success(PageResult.of(configList, config -> buildFlowCustomConfigRes(config, typeCode, companyId)));

        } catch (Exception e) {
            log.error("查询流程配置列表失败，typeCode: {}", typeCode, e);
            return R.error("查询流程配置列表失败");
        }
    }

    private FlowCustomConfigRes buildFlowCustomConfigRes(FlowCustomConfig config, String typeCode, Long companyId) {
        FlowCustomConfigRes configRes = new FlowCustomConfigRes();
        BeanUtils.copyProperties(config, configRes);

        // 设置应用端列表
        List<FlowConfigApp> appList = flowConfigAppService.list(
                Wrappers.<FlowConfigApp>lambdaQuery()
                        .eq(FlowConfigApp::getFlowConfigId, config.getId())
                        .eq(FlowConfigApp::getTypeCode, typeCode)
                        .orderByAsc(FlowConfigApp::getSort)
        );

        List<FlowConfigAppRes> appResList = appList.stream().map(app -> {
            FlowConfigAppRes appRes = new FlowConfigAppRes();
            BeanUtils.copyProperties(app, appRes);

            // 使用 flowConfigAppId 获取配置状态
            Integer configured = getAppConfiguredStatus(config.getId(), app.getId(), companyId);
            appRes.setConfigured(configured);

            // 设置节点列表
            List<FlowConfigNode> nodeList = flowConfigNodeMapper.selectList(
                    Wrappers.<FlowConfigNode>lambdaQuery()
                            .eq(FlowConfigNode::getFlowConfigAppId, app.getId())
                            .eq(FlowConfigNode::getCompanyId, companyId)
                            .orderByAsc(FlowConfigNode::getSort)
            );

            List<FlowConfigNodeRes> nodeResList = nodeList.stream().map(node -> {
                FlowConfigNodeRes nodeRes = new FlowConfigNodeRes();
                BeanUtils.copyProperties(node, nodeRes);

                // 设置退回节点描述
                if (node.getIsReturnNode() != null) {
                    nodeRes.setIsReturnNodeDesc(node.getIsReturnNode() == 1 ? "是" : "否");
                }

                // 设置审批人列表
                List<FlowConfigApprover> approverList = flowConfigApproverMapper.selectList(
                        Wrappers.<FlowConfigApprover>lambdaQuery()
                                .eq(FlowConfigApprover::getNodeId, node.getId())
                                .orderByAsc(FlowConfigApprover::getApproverOrder)
                );

                List<FlowConfigApproverRes> approverResList = approverList.stream().map(approver -> {
                    FlowConfigApproverRes approverRes = new FlowConfigApproverRes();
                    BeanUtils.copyProperties(approver, approverRes);
                    return approverRes;
                }).collect(Collectors.toList());

                nodeRes.setApproverList(approverResList);
                return nodeRes;
            }).collect(Collectors.toList());

            appRes.setNodeList(nodeResList);
            return appRes;
        }).collect(Collectors.toList());

        configRes.setAppList(appResList);

        // 计算汇总配置状态：要所有应用端都配置了才算已配置
        boolean allConfigured = appResList.stream()
                .allMatch(app -> app.getConfigured() != null && app.getConfigured() == 1);
        configRes.setAllConfigured(allConfigured ? 1 : 0);

        return configRes;
    }

    private Integer getAppConfiguredStatus(Long flowConfigId, Long flowConfigAppId, Long companyId) {
        List<FlowConfigNode> nodeList = flowConfigNodeMapper.selectList(
                Wrappers.<FlowConfigNode>lambdaQuery()
                        .eq(FlowConfigNode::getFlowConfigId, flowConfigId)
                        .eq(FlowConfigNode::getFlowConfigAppId, flowConfigAppId)
                        .eq(FlowConfigNode::getCompanyId, companyId)
        );
        return CollectionUtils.isEmpty(nodeList) ? 0 : 1;
    }

    /**
     * 更新应用配置状态
     */
    private void updateAppConfiguredStatus(Long flowConfigId, Long flowConfigAppId, Long companyId) {
        // 检查该应用配置下是否有节点配置
        List<FlowConfigNode> nodeList = flowConfigNodeMapper.selectList(
                Wrappers.<FlowConfigNode>lambdaQuery()
                        .eq(FlowConfigNode::getFlowConfigId, flowConfigId)
                        .eq(FlowConfigNode::getFlowConfigAppId, flowConfigAppId)
                        .eq(FlowConfigNode::getCompanyId, companyId)
        );

        Integer configured = CollectionUtils.isEmpty(nodeList) ? 0 : 1;

        // 更新应用配置状态
        FlowConfigApp app = new FlowConfigApp();
        app.setId(flowConfigAppId);
        app.setConfigured(configured);
        app.setUpdateTime(LocalDateTime.now());

        flowConfigAppService.updateById(app);

        log.info("更新应用配置状态，流程配置ID：{}，应用配置ID：{}，配置状态：{}",
                flowConfigId, flowConfigAppId, configured);
    }

}
