package com.shy.db.dao;

import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.entity.XhySignUpFee;
import com.shy.db.entity.XhySignUpInfo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface XhySignUpInfoMapper extends CustomerMapper<XhySignUpInfo> {

    List<XhySignUpFee> getFeeBySubjectIds(@Param("subjectIds") List<Long> subjectIds, @Param("type") int type);

    void deleteRegistrationLimit(@Param("subjectId") Long subjectId, @Param("type") Integer type);

    void setNullField(@Param("signUpInfo") XhySignUpInfo signUpInfo);

    /**
     * 清空报名缴费时段：selective 更新不会把空值写回，清空必须显式置 NULL。
     * <p>
     * 条件带 sh_id / deleted：id 来自请求体，不能只按主键更新，避免跨租户误写。
     */
    void clearRegPayTime(@Param("id") Long id, @Param("shId") Integer shId);

    void updateSignUserExpireTime(@Param("suId") Long suId, @Param("validDays") Integer validDays);
}
