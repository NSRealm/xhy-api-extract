package com.shy.db.dao;

import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.entity.xhyOaApply;
import com.shy.db.spi.offer.OfferBranchJobBo;
import com.shy.db.vo.XhyOaApplyVo;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface xhyOaApplyMapper extends CustomerMapper<xhyOaApply> {

    List<XhyOaApplyVo> getMyApply(@Param("shId") Integer shId, @Param("userId") Long userId, @Param("templateId") Long templateId);

    /**
     * 我的 OA 待办。
     *
     * @param adminBranch         当前用户的分会身份（命中「分会管理员」节点）
     * @param offerBranchJobPairs 当前用户「在任任职的(分会,职务)」组合（命中「分支机构任职」节点），可为 null
     */
    List<XhyOaApplyVo> getMyTodo(@Param("shId") Integer shId, @Param("operateUsers") List<Long> operateUsers,
                                 @Param("adminBranch") Integer adminBranch,
                                 @Param("offerBranchJobPairs") List<OfferBranchJobBo> offerBranchJobPairs);

    /**
     * OA 申请列表（管理端）。
     *
     * @param branchId 分会筛选，null 表示不限（分会管理员身份由服务端强制传本分会）
     */
    List<XhyOaApplyVo> getApplyList(@Param("shId") Integer shId, @Param("applyTemplateId") Long applyTemplateId,
                                    @Param("branchId") Integer branchId);

    XhyOaApplyVo getApplyDetail(@Param("shId") Integer shId, @Param("id") Long id);

    int countMyTodo(@Param("shId") Integer shId, @Param("operateUsers") List<Long> operateUsers,
                    @Param("adminBranch") Integer adminBranch,
                    @Param("offerBranchJobPairs") List<OfferBranchJobBo> offerBranchJobPairs);

    List<Long> searchProcessIdsByApplySubject(@Param("shId") Integer shId, @Param("applySubject") String applySubject);
}
