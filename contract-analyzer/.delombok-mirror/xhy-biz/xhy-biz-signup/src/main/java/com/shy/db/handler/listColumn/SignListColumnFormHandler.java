package com.shy.db.handler.listColumn;

import com.shy.common.bo.FormFieldBo;
import com.shy.common.enums.ListColumnTypeEnum;
import com.shy.db.spi.handler.ListColumnFormHandler;
import com.shy.db.entity.XhySignUpInfo;
import com.shy.db.service.SignUpInfoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;
import java.util.Objects;

import static com.shy.common.enums.ListColumnTypeEnum.SIGNUP;

/**
 * @author lxl
 * @Description
 * @createTime 2026年05月12日 15:53:00
 */
@Component
public class SignListColumnFormHandler implements ListColumnFormHandler {

    @Autowired
    private SignUpInfoService signUpInfoService;

    @Override
    public List<FormFieldBo> getColumnFormFields(Integer shId, Long subjectId, Integer subType) {
        return null;
    }

    @Override
    public List<Long> getColumnFormIds(Integer shId, Long subjectId, Integer subType) {
        XhySignUpInfo signUpInfo = signUpInfoService.getSignUpInfoBySubjectIdAndShId(shId, subjectId);
        return Collections.singletonList(signUpInfo.getFormId());
    }

    @Override
    public List<Long> getColumnFormIds(Integer shId, Long subjectId, Integer subType, Integer signUpType) {
        if (signUpType == null) {
            return getColumnFormIds(shId, subjectId, subType);
        }
        XhySignUpInfo signUpInfo = signUpInfoService.getSignUpInfoBySubjectIdAndType(subjectId, signUpType);
        if (!Objects.equals(shId, signUpInfo.getShId())) {
            return Collections.emptyList();
        }
        return Collections.singletonList(signUpInfo.getFormId());
    }

    @Override
    public List<ListColumnTypeEnum> getListType() {
        return Collections.singletonList(SIGNUP);
    }
}
