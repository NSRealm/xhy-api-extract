package com.shy.db.handler.listColumn;

import com.shy.common.bo.FormFieldBo;
import com.shy.common.enums.ListColumnTypeEnum;
import com.shy.db.entity.XhySignUpInfo;
import com.shy.db.service.SignUpInfoService;
import com.shy.db.spi.handler.ListColumnFormHandler;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;
import java.util.Objects;

import static com.shy.common.enums.ListColumnTypeEnum.EXAM_RESULT;

/**
 * 成绩列表动态表头：表单字段来源与报名列表一致（报名表单），
 * 通过 subType（即 {@link com.shy.db.enums.SignUpTypeEnum} 报名类型）定位报名表单。
 */
@Component
public class ExamResultListColumnFormHandler implements ListColumnFormHandler {

    @Autowired
    private SignUpInfoService signUpInfoService;

    @Override
    public List<FormFieldBo> getColumnFormFields(Integer shId, Long subjectId, Integer subType) {
        return null;
    }

    @Override
    public List<Long> getColumnFormIds(Integer shId, Long subjectId, Integer subType) {
        // subType 即报名类型（SignUpTypeEnum）：考试3 / 培训2 / 继续教育5
        XhySignUpInfo signUpInfo = signUpInfoService.getSignUpInfoBySubjectIdAndType(subjectId, subType);
        if (signUpInfo == null || !Objects.equals(shId, signUpInfo.getShId())) {
            return Collections.emptyList();
        }
        return Collections.singletonList(signUpInfo.getFormId());
    }

    @Override
    public List<ListColumnTypeEnum> getListType() {
        return Collections.singletonList(EXAM_RESULT);
    }
}
