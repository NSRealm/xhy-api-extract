package com.shy.db.service.support;

import com.shy.common.event.MemberCertBatchBindEvent;
import com.shy.common.event.MemberCertCreateEvent;
import com.shy.common.event.MemberCertDeleteEvent;
import com.shy.common.event.MemberCertMcRelinkEvent;
import com.shy.db.service.MemberMcIdSyncService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
public class MemberCertSyncListener {

    @Autowired
    private MemberMcIdSyncService memberMcIdSyncService;

    @EventListener(MemberCertDeleteEvent.class)
    public void clearMcId(MemberCertDeleteEvent event) {
        memberMcIdSyncService.clearMcIdOnCertDelete(event);
    }

    @EventListener(MemberCertMcRelinkEvent.class)
    public void onMemberCertMcRelink(MemberCertMcRelinkEvent event) {
        memberMcIdSyncService.onMemberCertMcRelink(event);
    }

    @EventListener(MemberCertBatchBindEvent.class)
    public void onMemberCertBatchBind(MemberCertBatchBindEvent event) {
        memberMcIdSyncService.onMemberCertBatchBind(event);
    }

    @EventListener(MemberCertCreateEvent.class)
    public void bindDefaultMemberMcId(MemberCertCreateEvent event) {
        memberMcIdSyncService.bindDefaultMemberMcId(event);
    }
}
