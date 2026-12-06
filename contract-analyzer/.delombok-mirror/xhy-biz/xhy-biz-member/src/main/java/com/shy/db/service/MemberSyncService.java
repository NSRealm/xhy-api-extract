package com.shy.db.service;

import com.shy.common.event.MemberModifyEvent;
import com.shy.common.vo.MemberListItem;
import com.shy.db.entity.XhyMember;

import java.util.List;

/**
 * 会员 ES 同步状态与区域码等 member 域异步副作用
 */
public interface MemberSyncService {

    void onMemberModify(MemberModifyEvent event);

    void batchGenerateMemberRegion(Integer shId, List<XhyMember> members);

    void batchGenerateMemberRegion(Integer shId);

    List<MemberListItem> findNeedSyncEs(Integer shId, Integer memberType);

    void markEsSynced(Integer shId, List<Long> memberIds);
}
