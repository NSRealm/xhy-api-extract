package com.shy.db.spi.member;

import com.shy.common.bo.FormPageBo;

import java.util.List;
import java.util.Map;

/**
 * 任职申请流程 SPI，避免 member 域依赖 xhy-db 流程编排实现。
 */
public interface MemberOfferApplySpi {

    List<FormPageBo> getApplyPageFields(Integer shId, Long applyId, boolean showAllPage);

    Map<String, Object> getApplyAnswers(Integer shId, Long applyId);

    void saveApplyDocTemplate(Integer shId, String docTemplate);

    String getApplyDocTemplate(Integer shId);

    String genApplyDoc(Integer shId, List<FormPageBo> formPages, String applySubject);
}
