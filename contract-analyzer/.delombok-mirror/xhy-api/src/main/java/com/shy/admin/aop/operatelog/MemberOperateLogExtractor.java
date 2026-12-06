package com.shy.admin.aop.operatelog;

import com.shy.common.dto.MemberFullInfoDto;
import com.shy.common.enums.AdminOperateEnum;
import com.shy.db.entity.TkUserDepart;
import com.shy.db.entity.XhyMember;
import com.shy.db.entity.XhyMemberOffer;
import com.shy.db.entity.XhyUser;
import com.shy.db.service.MemberOfferService;
import com.shy.db.service.MemberService;
import com.shy.db.service.UserService;
import com.shy.common.interceptor.OperateLog.AbstractOperateLogContentExtractor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 会员相关操作日志内容提取
 */
@Component
@Order(100)
public class MemberOperateLogExtractor extends AbstractOperateLogContentExtractor<Object> {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(MemberOperateLogExtractor.class);
    private static final Set<AdminOperateEnum> SUPPORTED = Collections.unmodifiableSet(new HashSet<>(Arrays.asList(AdminOperateEnum.ADD_MEMBER, AdminOperateEnum.DELETE_MEMBER, AdminOperateEnum.DELETE_PERSON, AdminOperateEnum.DEPART_MEMBER, AdminOperateEnum.BATCH_DEPART_MEMBER)));
    @Autowired
    private UserService userService;
    @Autowired
    private MemberOfferService memberOfferService;
    @Autowired
    private MemberService memberService;

    @Override
    public Set<AdminOperateEnum> supportedOperates() {
        return SUPPORTED;
    }

    @Override
    protected String doExtract(AdminOperateEnum operate, Object param) {
        if (param instanceof MemberFullInfoDto) return ((MemberFullInfoDto) param).getUser().getUsername();
        if (param instanceof Long) {
            Long id = (Long) param;
            XhyUser user = userService.getById(id);
            if (user != null) {
                return user.getUsername();
            }
            XhyMember member = memberService.getMemberById(id);
            if (member != null) {
                user = userService.getById(member.getUserId());
                if (user == null) {
                    log.error("======会员变更未找到代表人信息，memberId:{}", id);
                    return id.toString();
                }
                return user.getUsername();
            }
            XhyMemberOffer offer = memberOfferService.getById(id);
            if (offer != null) {
                user = userService.getById(offer.getUserId());
                if (user == null) {
                    log.error("======任职变更未找到人员信息，offerId:{}", id);
                    return id.toString();
                }
                return user.getUsername();
            }
            return "";
        }
        if (param instanceof TkUserDepart) {
            XhyMember member = memberService.getMemberById(((TkUserDepart) param).getMemberId());
            XhyUser user = userService.getById(member.getUserId());
            return user != null ? user.getUsername() : "";
        }
        if (param instanceof List) {
            @SuppressWarnings("unchecked")
            List<TkUserDepart> list = (List<TkUserDepart>) param;
            if (!list.isEmpty()) {
                XhyMember member = memberService.getMemberById(list.get(0).getMemberId());
                XhyUser user = userService.getById(member.getId());
                return user != null ? user.getUsername() : "";
            }
        }
        if (param instanceof Long[]) {
            Long[] memberIds = (Long[]) param;
            if (memberIds.length > 0) {
                List<XhyMember> memberList = memberService.getByIds(Arrays.asList(memberIds));
                return memberList.stream().map(XhyMember::getJobName).collect(Collectors.joining(","));
            }
        }
        return "";
    }
}
