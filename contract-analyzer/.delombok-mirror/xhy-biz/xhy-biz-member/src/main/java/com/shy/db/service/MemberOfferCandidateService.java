package com.shy.db.service;

import com.shy.db.dto.OfferCandidateAddDto;
import com.shy.db.dto.OfferCandidateBatchDto;
import com.shy.db.entity.XhyMemberApply;
import com.shy.db.entity.XhyMemberOfferCandidate;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

/**
 * 任职候选名册
 */
public interface MemberOfferCandidateService {

    Map<String, Object> pageList(Integer shId, Integer branchId, Integer candidateStatus,
                                 String keyword, Integer page, Integer size);

    Long addManual(OfferCandidateAddDto dto);

    /**
     * 任职申请完成后写入候选；职务开启「无需选举」时直接转正，不写入候选人。
     * 已存在同一申请记录则返回已有 id。
     */
    Long addFromApply(XhyMemberApply apply);

    void delete(Integer shId, Long id);

    /**
     * 批量淘汰待候选。换届中允许。
     */
    void batchDelete(OfferCandidateBatchDto dto);

    /**
     * 平时转正。换届中禁止调用。
     */
    Long promote(Integer shId, Long id);

    /**
     * 批量转正待候选。换届中禁止调用。
     */
    void batchPromote(OfferCandidateBatchDto dto);

    void importCandidates(Integer shId, Integer branchId, MultipartFile file);

    /**
     * 把本届正式任职（在任）带入候选，已有待候选的人跳过。
     * @return imported 新增条数，skipped 已存在跳过条数
     */
    Map<String, Integer> importFromCurrentOffers(Integer shId, Integer branchId);

    List<Long> listPendingIds(Integer shId, Integer branchId);

    /**
     * 查询某机构全部待候选（按排序号），供发起投票评选使用。
     */
    List<XhyMemberOfferCandidate> listPending(Integer shId, Integer branchId);

    /**
     * 按分支机构统计待候选人数
     */
    Map<Integer, Integer> countPendingByBranchIds(Integer shId, List<Integer> branchIds);

    /**
     * 一键换届：将候选中记录全部转正，返回新建任职 id。
     */
    void promoteAllPending(Integer shId, Integer branchId);
}
