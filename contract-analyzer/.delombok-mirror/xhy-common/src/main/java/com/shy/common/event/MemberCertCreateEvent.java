package com.shy.common.event;

import org.springframework.context.ApplicationEvent;

/**
 * 会员证书创建完成事件（与 {@link MemberCertDeleteEvent} 同置于 common，供多模块监听）。
 */
public class MemberCertCreateEvent extends ApplicationEvent {
    private final Integer shId;
    private final Long memberCertId;
    private final Long memberId;
    private final Long signUserId;
    private final Long expertId;
    private final Long agendaUserId;
    private final Long declareRecordId;
    private final boolean bindDefaultMemberCert;

    public MemberCertCreateEvent(Integer shId, Long memberCertId, Long memberId, Long signUserId, Long expertId, Long agendaUserId, boolean bindDefaultMemberCert) {
        this(shId, memberCertId, memberId, signUserId, expertId, agendaUserId, null, bindDefaultMemberCert);
    }

    public MemberCertCreateEvent(Integer shId, Long memberCertId, Long memberId, Long signUserId, Long expertId, Long agendaUserId, Long declareRecordId, boolean bindDefaultMemberCert) {
        super(memberCertId);
        this.shId = shId;
        this.memberCertId = memberCertId;
        this.memberId = memberId;
        this.signUserId = signUserId;
        this.expertId = expertId;
        this.agendaUserId = agendaUserId;
        this.declareRecordId = declareRecordId;
        this.bindDefaultMemberCert = bindDefaultMemberCert;
    }

    public Integer getShId() {
        return this.shId;
    }

    public Long getMemberCertId() {
        return this.memberCertId;
    }

    public Long getMemberId() {
        return this.memberId;
    }

    public Long getSignUserId() {
        return this.signUserId;
    }

    public Long getExpertId() {
        return this.expertId;
    }

    public Long getAgendaUserId() {
        return this.agendaUserId;
    }

    public Long getDeclareRecordId() {
        return this.declareRecordId;
    }

    public boolean isBindDefaultMemberCert() {
        return this.bindDefaultMemberCert;
    }
}
