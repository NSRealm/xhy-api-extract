package com.shy.db.service;

import com.shy.common.event.MemberCertBatchBindEvent;
import com.shy.common.event.MemberCertCreateEvent;
import com.shy.common.event.MemberCertDeleteEvent;
import com.shy.common.event.MemberCertMcRelinkEvent;
import com.shy.db.entity.ZpMemberCert;
import com.shy.db.enums.MemberTypeEnum;

import java.util.List;

/**
 * 会员证书 mcId 与 cert 域事件同步。
 */
public interface MemberMcIdSyncService {

    void clearMcIdOnCertDelete(MemberCertDeleteEvent event);

    void onMemberCertMcRelink(MemberCertMcRelinkEvent event);

    void onMemberCertBatchBind(MemberCertBatchBindEvent event);

    void bindDefaultMemberMcId(MemberCertCreateEvent event);

    void updateMcId(Integer shId, List<ZpMemberCert> mcs, MemberTypeEnum memberTypeEnum);
}
