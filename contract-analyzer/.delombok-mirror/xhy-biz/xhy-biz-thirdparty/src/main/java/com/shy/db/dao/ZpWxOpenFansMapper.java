package com.shy.db.dao;

import com.shy.common.dto.TmpMsgUserInfo;
import com.shy.db.customMapper.CustomerMapper;
import com.shy.common.dto.XhyUserMpOpenId;
import com.shy.db.entity.ZpWxOpenFans;
import com.shy.db.vo.TmpMsgUser;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface ZpWxOpenFansMapper extends CustomerMapper<ZpWxOpenFans> {

    List<TmpMsgUser> getTmpMsgUsers(@Param("shId") Integer shId, @Param("userType") Integer userType, @Param("jobId") Integer jobId,
                                    @Param("expired") Boolean expired, @Param("jobIds") List<Integer> jobIds, @Param("appId") String appId);

    List<TmpMsgUserInfo> getMemberInfoByMpOpenId(@Param("openIds") List<String> openIds);

    List<XhyUserMpOpenId> getMpOpenIdByUserIds(@Param("shId") Integer shId, @Param("userIds") List<Long> userIds, @Param("appId") String appId);
}