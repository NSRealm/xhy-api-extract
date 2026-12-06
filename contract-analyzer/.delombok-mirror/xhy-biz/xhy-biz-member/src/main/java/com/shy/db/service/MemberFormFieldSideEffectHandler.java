package com.shy.db.service;

import com.shy.common.dto.SingleFieldAnswer;
import com.shy.db.entity.XhyFormField;

/**
 * 会员单字段保存前的业务副作用（职务、编号、手机号等），member 域默认实现见 {@link com.shy.db.service.impl.MemberFormFieldSideEffectHandlerImpl}。
 */
public interface MemberFormFieldSideEffectHandler {

    void onBeforeUpdateSingleField(SingleFieldAnswer fieldAnswer, XhyFormField formField, boolean isUserEdit);
}
