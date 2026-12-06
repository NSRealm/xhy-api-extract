package com.shy.db.dao;

import com.shy.common.bo.GuideBo;
import com.shy.common.vo.SearchResultVO;
import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.entity.TKJob;
import com.shy.db.entity.TkMemberGuide;
import com.shy.db.entity.ZpRole;
import com.shy.db.vo.WxMemberGuide;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @author jwb
 */
@Mapper
public interface TkMemberGuideMapper extends CustomerMapper<TkMemberGuide> {

    Integer getMaxSort(@Param("shId") Integer shId);

    int updateDeleteSort(@Param("shId") Integer shId, @Param("orderSort") Integer orderSort, @Param("branchId") Integer branchId);

    void updateSortForAdd(@Param("shId") Integer shId, @Param("orderSort") Integer orderSort, @Param("branchId") Integer branchId);

    void updateSort(@Param("shId") Integer shId, @Param("orderSort") Integer orderSort, @Param("incrNum") Integer incrNum, @Param("branchId") Integer branchId);

    List<GuideBo> selectListByJobId(@Param("shId") Integer shId, @Param("jobId") Integer jobId);

    int getMaxSortByJob(@Param("shId") Integer shId, @Param("jobSort") Integer jobSort, @Param("branchId") Integer branchId);

    List<WxMemberGuide> getListByJobIds(@Param("shId") Integer shId, @Param("jobIds") List<Integer> jobIds);

    List<WxMemberGuide> getWithBranchV2(@Param("shId") Integer shId, @Param("jobIds") List<Integer> jobIds,
                                        @Param("branchId") Integer branchId, @Param("online") Integer online,
                                        @Param("username") String username);

    Integer getIdByMemberId(@Param("memberId") Long memberId);

    List<WxMemberGuide> getMemberGuidesByJobId(@Param("shId") Integer shId, @Param("jobId") Integer jobId,
                                               @Param("branchId") Integer branchId, @Param("memberType") Integer memberType);

    List<SearchResultVO> searchTitle(@Param("shId") Integer shId, @Param("keyword") String keyword);

    List<ZpRole> getDataRoles(@Param("shId") Integer shId, @Param("branchId") Integer branchId);

    List<TKJob> getDataJobs(@Param("shId") Integer shId, @Param("branchId") Integer branchId);
}
