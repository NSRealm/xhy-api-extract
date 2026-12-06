package com.shy.db.dao;

import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.entity.ZpMemberCommittee;
import com.shy.db.vo.CommitteeMemberVo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface ZpMemberCommitteeMapper extends CustomerMapper<ZpMemberCommittee> {

    List<CommitteeMemberVo> getCommitteeMembers(@Param("shId") Integer shId, @Param("branchId") Integer branchId,
                                                @Param("memberType") Integer memberType);
}
