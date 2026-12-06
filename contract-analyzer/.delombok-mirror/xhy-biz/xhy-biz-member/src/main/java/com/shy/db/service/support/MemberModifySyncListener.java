package com.shy.db.service.support;

import com.shy.common.event.MemberModifyEvent;
import com.shy.db.service.MemberSyncService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
public class MemberModifySyncListener {

    @Autowired
    private MemberSyncService memberSyncService;

    @EventListener(MemberModifyEvent.class)
    public void onMemberModify(MemberModifyEvent event) {
        memberSyncService.onMemberModify(event);
    }
}
