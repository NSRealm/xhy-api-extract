package com.shy.db.spi.offer;

import com.shy.common.bo.MemberOfferBo;

import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * 任职只读 SPI。
 */
public interface MemberOfferReadSpi {

    List<MemberOfferBo> getByIds(Integer shId, List<Long> offerIds);

    /**
     * 用户在任任职里按 roleCode 升序、同级 sortOrder 升序、jobId 升序取最高职务的展示名；
     * roleCode 为空的任职排最后，对外显示名称优先。无在任任职的 userId 不出现在结果里。
     */
    default Map<Long, String> getHighestOfferJobNameByUserIds(Integer shId, List<Long> userIds) {
        return Collections.emptyMap();
    }

    /**
     * 任职职务下拉（流程节点「分支机构 - 任职」配置用）。
     * 只返回可在役的职务（未禁用、未删除），按 sortOrder 排序。
     *
     * @param branchType 机构类型档位：1=总会/理事会、2=专委会；null 表示不按档位过滤。
     *                   任职职务全库只有一套（{@code branch_id} 恒为 0），靠该字段分档。
     */
    default List<OfferJobBo> listOfferJobs(Integer shId, Integer branchType) {
        return Collections.emptyList();
    }

    /**
     * 某机构某职务的<b>在任</b>任职人 userId 列表（流程节点进入时解析审批候选人）。
     * 在任 = 任职状态正常、未删除、未过任职结束时间。
     *
     * @param branchId 机构 id；0 表示总会/理事会档（该档职务的任职记录 branch_id 也是 0）
     */
    default List<Long> getOfferUserIdsByBranchAndJob(Integer shId, Integer branchId, Long jobId) {
        return Collections.emptyList();
    }

    /**
     * 当前用户全部<b>在任</b>任职的「机构 + 职务」组合（流程待办匹配用）。
     * 只返回在役的任职；机构 id 含 0（总会/理事会档），用于匹配「理事会任职」节点的待办。
     */
    default List<OfferBranchJobBo> listActiveOfferBranchJobsByUserId(Integer shId, Long userId) {
        return Collections.emptyList();
    }
}
