package com.shy.db.service;

import com.shy.common.util.SequenceUtils;
import com.shy.db.entity.XhySignUpInfo;

import java.util.Date;

/**
 * 报名配置组装工具：上游域（exhibition/training/examination）保存时初始化新建 {@link XhySignUpInfo} 的公共字段。
 * <p>
 * 供各上游域复用的静态方法，避免「新建报名配置」逻辑在多个上游服务中重复。
 */
public final class SignUpInfoAssembler {

    private SignUpInfoAssembler() {
    }

    /**
     * 填充新建报名配置的公共字段（id/shId/subjectId/title/certId/创建更新时间），返回原对象便于链式后续 set。
     */
    public static XhySignUpInfo assemble(XhySignUpInfo signUpInfo, Integer shId, Long subjectId, String title, Integer certId) {
        signUpInfo.setId(SequenceUtils.getLongSequence());
        signUpInfo.setShId(shId);
        signUpInfo.setSubjectId(subjectId);
        signUpInfo.setTitle(title);
        signUpInfo.setCertId(certId);
        signUpInfo.setCreateTime(new Date());
        signUpInfo.setUpdateTime(new Date());
        return signUpInfo;
    }
}
