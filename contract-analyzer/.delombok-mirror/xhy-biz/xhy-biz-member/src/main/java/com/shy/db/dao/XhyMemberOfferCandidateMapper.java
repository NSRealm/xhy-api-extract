package com.shy.db.dao;

import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.dto.BranchCountDto;
import com.shy.db.entity.XhyMemberOfferCandidate;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface XhyMemberOfferCandidateMapper extends CustomerMapper<XhyMemberOfferCandidate> {

    /**
     * 按分支机构统计待候选人数
     */
    List<BranchCountDto> countPendingByBranchIds(@Param("shId") Integer shId,
                                                 @Param("branchIds") List<Integer> branchIds);
}
