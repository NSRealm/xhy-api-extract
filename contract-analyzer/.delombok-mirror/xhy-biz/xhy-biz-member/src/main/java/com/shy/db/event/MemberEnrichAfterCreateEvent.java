package com.shy.db.event;

import com.shy.common.dto.MemberFullInfoDto;
import com.shy.common.dto.bizForm.CompanyFormDto;
import com.shy.common.dto.bizForm.MemberFormDto;
import com.shy.common.dto.bizForm.UserFormDto;
import com.shy.db.entity.XhyMember;

/**
 * 会员创建后富数据补齐事件（member 域内部事件）—— 会员插入事务提交后，
 * 由 {@code MemberEnrichAfterCreateListener} 的 {@code @Async + AFTER_COMMIT} 监听方法**按序**补齐：
 * 会员编号 → 会员证（certNo 取会员编号，故顺序固定）→ 排序号 → 标签/委员会/联系人、发布事件、清缓存。
 * <p>
 * 刻意**不实现** {@code InvokeAsync}：{@code EventConfig} 会把实现该接口的事件在「发布时」就丢线程池（即事务提交前），
 * 而富数据补齐必须等会员插入事务提交后执行。改为异步线程执行还顺带消除"afterCommit 阶段事务资源仍绑定"的写库隐患。
 */
public class MemberEnrichAfterCreateEvent {
    /**
     * 商会 ID
     */
    private final Integer shId;
    /**
     * 新建会员 ID
     */
    private final Long memberId;
    /**
     * 会员实体（取 tagIds / memberType / joinTime）
     */
    private final XhyMember member;
    /**
     * 会员表单（取 committees / memberNo）
     */
    private final MemberFormDto memberFormDto;
    /**
     * 会员完整信息（取 contactUserList）
     */
    private final MemberFullInfoDto memberFullInfoDto;
    /**
     * 主账号表单（取 userId）
     */
    private final UserFormDto user;
    /**
     * 单位表单（联系人补齐用）
     */
    private final CompanyFormDto company;
    /**
     * 操作人展示名：由**发布事件的请求线程**取好（异步监听器里拿不到请求上下文，
     * {@code TokenUtils.getPrincipal()} 会抛异常、只能记「系统」）。
     */
    private final String opUser;

    public MemberEnrichAfterCreateEvent(Integer shId, Long memberId, XhyMember member, MemberFormDto memberFormDto, MemberFullInfoDto memberFullInfoDto, UserFormDto user, CompanyFormDto company, String opUser) {
        this.shId = shId;
        this.memberId = memberId;
        this.member = member;
        this.memberFormDto = memberFormDto;
        this.memberFullInfoDto = memberFullInfoDto;
        this.user = user;
        this.company = company;
        this.opUser = opUser;
    }

    /**
     * 商会 ID
     */
    public Integer getShId() {
        return this.shId;
    }

    /**
     * 新建会员 ID
     */
    public Long getMemberId() {
        return this.memberId;
    }

    /**
     * 会员实体（取 tagIds / memberType / joinTime）
     */
    public XhyMember getMember() {
        return this.member;
    }

    /**
     * 会员表单（取 committees / memberNo）
     */
    public MemberFormDto getMemberFormDto() {
        return this.memberFormDto;
    }

    /**
     * 会员完整信息（取 contactUserList）
     */
    public MemberFullInfoDto getMemberFullInfoDto() {
        return this.memberFullInfoDto;
    }

    /**
     * 主账号表单（取 userId）
     */
    public UserFormDto getUser() {
        return this.user;
    }

    /**
     * 单位表单（联系人补齐用）
     */
    public CompanyFormDto getCompany() {
        return this.company;
    }

    /**
     * 操作人展示名：由**发布事件的请求线程**取好（异步监听器里拿不到请求上下文，
     * {@code TokenUtils.getPrincipal()} 会抛异常、只能记「系统」）。
     */
    public String getOpUser() {
        return this.opUser;
    }
}
