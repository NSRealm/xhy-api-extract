package com.shy.db.dao;

import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.entity.XhySignUpFee;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @author jwb
 */
@Mapper
public interface XhySignUpFeeMapper extends CustomerMapper<XhySignUpFee> {
    List<XhySignUpFee> getFeeByIdsWithTypeInfo(@Param("feeIds") List<Long> feeIds);

    List<XhySignUpFee> getFeeBySuIdWithTypeInfo(@Param("shId") Integer shId, @Param("suId") Long suId);

    List<XhySignUpFee> getOnlineFeeBySuIdWithTypeInfo(@Param("shId") Integer shId, @Param("suId") Long suId);

    List<XhySignUpFee> getFeeBySuIdForUpdate(@Param("shId") Integer shId, @Param("suId") Long suId);
}
