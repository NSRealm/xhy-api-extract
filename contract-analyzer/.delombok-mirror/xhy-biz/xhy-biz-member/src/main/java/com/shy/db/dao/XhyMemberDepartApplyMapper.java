package com.shy.db.dao;

import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.entity.XhyMemberDepartApply;
import com.shy.db.vo.MemberDepartApplyVo;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface XhyMemberDepartApplyMapper extends CustomerMapper<XhyMemberDepartApply> {

    MemberDepartApplyVo detailVo(@Param("shId") Integer shId, @Param("id") Integer id);

    List<Long> searchProcessIdsByApplySubject(@Param("shId") Integer shId, @Param("applySubject") String applySubject);
}
