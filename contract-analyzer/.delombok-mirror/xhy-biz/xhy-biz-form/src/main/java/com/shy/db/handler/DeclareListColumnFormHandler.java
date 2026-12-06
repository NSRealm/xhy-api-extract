package com.shy.db.handler;

import com.shy.common.bo.FormFieldBo;
import com.shy.common.client.DeclareClient;
import com.shy.common.enums.ListColumnTypeEnum;
import com.shy.db.spi.handler.ListColumnFormHandler;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;

import static com.shy.common.enums.ListColumnTypeEnum.DECLARE;
import static com.shy.common.enums.ListColumnTypeEnum.DECLARE_MMS;
import static com.shy.common.enums.ListColumnTypeEnum.EXPERT_SCORE;
import static com.shy.common.enums.ListColumnTypeEnum.EXPERT_SCORE_MMS;

/**
 * @author lxl
 * @Description
 * @createTime 2026年05月12日 15:53:00
 */
@Component
public class DeclareListColumnFormHandler implements ListColumnFormHandler {

    @Autowired
    private DeclareClient declareClient;

    @Override
    public List<FormFieldBo> getColumnFormFields(Integer shId, Long subjectId, Integer subType) {
        return null;
    }

    @Override
    public List<Long> getColumnFormIds(Integer shId, Long subjectId, Integer subType) {
        // 跨服务显式传递协会，申报服务据此校验项目归属，避免仅凭项目 ID 读取其他租户表单。
        Long formId = declareClient.getDeclareFormId(shId, subjectId);
        return Collections.singletonList(formId);
    }

    @Override
    public List<ListColumnTypeEnum> getListType() {
        return java.util.Arrays.asList(DECLARE, DECLARE_MMS, EXPERT_SCORE, EXPERT_SCORE_MMS);
    }
}
