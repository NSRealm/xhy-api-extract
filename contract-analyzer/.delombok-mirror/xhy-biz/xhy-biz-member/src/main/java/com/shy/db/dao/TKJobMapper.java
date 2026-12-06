package com.shy.db.dao;

import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.entity.TKJob;
import com.shy.db.vo.JobMemberList;
import com.shy.db.vo.ZpJobNameList;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface TKJobMapper extends CustomerMapper<TKJob> {

    void updateDownSort(@Param("shId") Integer shId, @Param("sort") Integer sortOrder,
                        @Param("branchId") Integer branchId, @Param("type") Integer type);

    List<JobMemberList> selectJobList(@Param("shId") Integer shId, @Param("branchId") Integer branchId,
                                      @Param("keyword") String keyword, @Param("memberType") Integer memberType,
                                      @Param("memberId") Long memberId);

    List<TKJob> getNeedPayJobs(@Param("shId") Integer shId, @Param("branchId") Integer branchId);

    void updateSortByDelete(@Param("shId") Integer shId, @Param("sortOrder") Integer sortOrder, @Param("branchId") Integer branchId, @Param("type") Integer type);

    List<ZpJobNameList> getJobListForCount(@Param("shId") Integer shId, @Param("branchId") Integer branchId);

    List<TKJob> getMemberGuideJobList(@Param("shId") Integer shId, @Param("branchId") Integer branchId);

    /**
     * 清空会员等级的可关注专委会数上限（置 NULL = 不限制）。{@code updateByPrimaryKeySelective} 会跳过 null，
     * 前端把上限留空（提交空串，后端归一成 null）时必须靠这条语句真正置 NULL；
     * 0 是「不允许关注」，不是清空，不要走这里。
     */
    void clearMaxCommitteeFollow(@Param("jobId") Integer jobId);
}
