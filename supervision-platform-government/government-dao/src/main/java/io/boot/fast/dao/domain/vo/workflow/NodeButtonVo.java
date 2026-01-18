package io.boot.fast.dao.domain.vo.workflow;

import io.boot.fast.common.enums.FlowProcessNodeActionEnum;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 节点按钮{@link FlowProcessNodeActionEnum}
 */
@Data
public class NodeButtonVo {
    /**
     * 操作类型
     */
    @ApiModelProperty("操作类型")
    private String action;
    /**
     * 操作描述
     */
    @ApiModelProperty("操作描述")
    private String msg;

    /**
     * 根据枚举获取节点按钮
     *
     * @param actionEnums
     * @return
     */
    public static List<NodeButtonVo> getNodeButtonVoList(FlowProcessNodeActionEnum... actionEnums) {
        if (actionEnums == null || actionEnums.length == 0) {
            return new ArrayList<>();
        }
        List<NodeButtonVo> collect = Arrays.asList(actionEnums).stream().map(a -> {
            NodeButtonVo nodeButtonVo = new NodeButtonVo();
            nodeButtonVo.setAction(a.getAction());
            nodeButtonVo.setMsg(a.getMsg());
            return nodeButtonVo;
        }).collect(Collectors.toList());
        return collect;
    }
}
