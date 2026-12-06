package com.shy.common.util;

import com.shy.common.process.ProcessNodeBo;
import com.shy.common.process.enums.ProcessNodeTypeEnum;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * @author lxl
 * @Description 流程节点工具
 * @createTime 2026年06月25日 09:27:00
 */
public class ProcessNodeUtils {

    /**
     * 根据流转链找到上一个专家评审节点
     * <p>
     * 通过 passId 反向追溯流转链：从当前节点出发，沿 passId 反向查找最近的
     * {@link ProcessNodeTypeEnum#EXPERT_COMMENT} 节点。
     * 若当前节点不是 {@link ProcessNodeTypeEnum#EXPERT_SIGN}，则直接返回当前节点。
     *
     * @param nodes     所有流程节点
     * @param curNodeId 当前节点ID
     * @return 上一个专家评审节点；未找到或当前节点为空时返回 null
     */
    public static ProcessNodeBo getLastCommentNode(List<ProcessNodeBo> nodes, Long curNodeId) {
        if (curNodeId == null || nodes == null || nodes.isEmpty()) {
            return null;
        }

        // 2. 构建 ID -> Node 映射
        Map<Long, ProcessNodeBo> nodeMap = nodes.stream()
                .filter(e -> e.getId() != null)
                .collect(Collectors.toMap(ProcessNodeBo::getId, e -> e, (a, b) -> a));

        ProcessNodeBo curNode = nodeMap.get(curNodeId);
        if (curNode == null) {
            return null;
        }

        // 3. 非会审节点直接返回当前节点
        if (!Objects.equals(ProcessNodeTypeEnum.EXPERT_SIGN.getCode(), curNode.getType())) {
            return curNode;
        }

        // 4. 构建反向链：nodeId -> 通过 passId 指向它的节点列表
        Map<Long, List<ProcessNodeBo>> reversePassMap = new HashMap<>();
        for (ProcessNodeBo node : nodes) {
            if (node.getPassId() != null) {
                reversePassMap.computeIfAbsent(node.getPassId(), k -> new ArrayList<>()).add(node);
            }
        }

        // 5. 沿反向链回溯，找最近的 EXPERT_COMMENT
        Set<Long> visited = new HashSet<>();
        return walkBackToComment(curNodeId, reversePassMap, visited);
    }

    /**
     * 沿 passId 反向链递归回溯，查找最近的专家评审节点
     */
    private static ProcessNodeBo walkBackToComment(Long nodeId,
                                                    Map<Long, List<ProcessNodeBo>> reversePassMap,
                                                   Set<Long> visited) {
        if (nodeId == null || !visited.add(nodeId)) {
            return null;
        }

        List<ProcessNodeBo> prevNodes = reversePassMap.get(nodeId);
        if (prevNodes == null || prevNodes.isEmpty()) {
            return null;
        }

        // 优先返回直接前驱中的 EXPERT_COMMENT
        for (ProcessNodeBo prev : prevNodes) {
            if (Objects.equals(ProcessNodeTypeEnum.EXPERT_COMMENT.getCode(), prev.getType())) {
                return prev;
            }
        }

        // 继续向上回溯
        for (ProcessNodeBo prev : prevNodes) {
            ProcessNodeBo result = walkBackToComment(prev.getId(), reversePassMap, visited);
            if (result != null) {
                return result;
            }
        }

        return null;
    }

}
