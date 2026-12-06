package com.shy.db.service;

import com.shy.common.dto.MemberFormInfo;
import com.shy.common.dto.UserIdentityDto;
import com.shy.db.entity.XhyMember;
import com.shy.db.entity.XhyUser;

import java.util.List;

/**
 * 会员详情组装时的身份列表扩展点；默认由 {@link com.shy.db.service.support.MemberIdentitySupport} 实现。
 */
@FunctionalInterface
public interface MemberFormInfoComposeHandler {

    List<UserIdentityDto> resolveIdentities(XhyMember member, XhyUser user);
}
