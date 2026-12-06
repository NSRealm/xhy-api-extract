package com.shy.db.handler;

import com.shy.common.bo.FormFieldBo;
import com.shy.common.enums.ListColumnTypeEnum;
import com.shy.db.spi.handler.ListColumnFormHandler;
import com.shy.db.entity.XhyGlobalFormConfig;
import com.shy.db.service.FormService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;

import static com.shy.common.enums.ListColumnTypeEnum.MEMBER_OFFER;

/**
 * @author lxl
 * @Description
 * @createTime 2026年05月12日 15:53:00
 */
@Component
public class MemberOfferListColumnFormHandler implements ListColumnFormHandler {

    @Autowired
    private FormService formService;

    @Override
    public List<FormFieldBo> getColumnFormFields(Integer shId, Long subjectId, Integer subType) {
        return null;
    }

    @Override
    public List<Long> getColumnFormIds(Integer shId, Long subjectId, Integer subType) {
        XhyGlobalFormConfig formConfig = formService.getGlobalFormConfig(shId);
        return Collections.singletonList(formConfig.getOfferForm());
    }

    @Override
    public List<ListColumnTypeEnum> getListType() {
        return Collections.singletonList(MEMBER_OFFER);
    }
}
