package com.shy.db.service;

import com.shy.db.entity.XhyFormField;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.Map;

/**
 * @author lxl
 * @Description 技术支持工具
 * @createTime 2025年05月12日 10:00:00
 */
public interface SupportToolService {

    void importExpertFormAnswerJson(Integer shId, Map<String, Object> formAnswerJson);

    List<String> uploadAttach(Integer shId, Long fieldId, InputStream inputStream, Long userId) throws IOException;
    
    List<String> uploadCertAttach(Integer shId, Long fieldId, InputStream inputStream, Integer certId, Long userId, String importFormat) throws IOException;

    List<XhyFormField> attachFields(Integer shId, Integer subjectType);

    List<XhyFormField> attachFields(Integer shId, Long formId);

    List<String> checkMobileRepeat(Integer shId);

    void fixPayStatus(Integer payId, String outTradNo, Long userId);

    void transBranchMemberJob2Chamber(Integer shId, Integer branchId);

    String transBranchMemberJob2Offer(Integer shId, Integer branchId, Integer memberType, Boolean keepBranchAsManager, Integer sourceType);

    void copyChamberData(Integer sourceShId, Integer destShId, Integer bit);
}
