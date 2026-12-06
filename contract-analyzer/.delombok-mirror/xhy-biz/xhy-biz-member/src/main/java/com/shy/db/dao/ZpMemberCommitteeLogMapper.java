package com.shy.db.dao;

import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.entity.ZpMemberCommitteeLog;
import com.shy.db.vo.CommitteeFollowLogVo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 专委会关注 / 取关记录（bug 8166）。
 *
 * @author chengzhihui
 * @date 2026/10/26
 */
@Mapper
public interface ZpMemberCommitteeLogMapper extends CustomerMapper<ZpMemberCommitteeLog> {

    /**
     * 关注记录列表；{@code branchId}/{@code opType} 为空时不过滤。
     */
    List<CommitteeFollowLogVo> getCommitteeFollowLogs(@Param("shId") Integer shId,
                                                      @Param("branchId") Integer branchId,
                                                      @Param("opType") Integer opType);
}
