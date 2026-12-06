package com.shy.db.spi.member;

import com.shy.common.process.ProcessUserGroupBo;

import java.util.List;

/**
 * 会员服务窗口对接流程用户组只读 SPI，避免 member 域依赖 xhy-db 流程实现。
 */
public interface MemberProcessGroupReadSpi {

    List<ProcessUserGroupBo> groupDetailByIds(Integer shId, List<Long> groupIds);

    List<Long> findGroupUserSubjectIds(Integer shId, Long groupId);

    String getGroupName(Long groupId);
}
