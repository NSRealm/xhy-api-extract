package com.shy.db.handler.listColumn;

import com.shy.common.bo.FormFieldBo;
import com.shy.common.bo.PageFieldBo;
import com.shy.common.enums.ListColumnTypeEnum;
import com.shy.common.enums.SubjectEnum;
import com.shy.db.spi.handler.ListColumnFormHandler;
import com.shy.db.service.FormService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

import static com.shy.common.enums.ListColumnTypeEnum.*;

/**
 * @author lxl
 * @Description
 * @createTime 2026年05月12日 15:53:00
 */
@Component
public class MemberListColumnFormHandler implements ListColumnFormHandler {

    @Autowired
    private FormService formService;

    @Override
    public List<FormFieldBo> getColumnFormFields(Integer shId, Long subjectId, Integer subType) {
        List<PageFieldBo> memberFields = formService.getMemberPageFields(shId, subType);
        return memberFields.stream()
                .peek(this::setContactFieldPropToBlank)
                .flatMap(e -> e.getFields().stream())
                .sorted(Comparator.comparing(FormFieldBo::getFormId)
                        .thenComparing(FormFieldBo::getPageId)
                        .thenComparing(FormFieldBo::getSortOrder))
                .collect(Collectors.toList());
    }

    private void setContactFieldPropToBlank(PageFieldBo pageFieldBo) {
        if (Objects.equals(SubjectEnum.CONTACT_FIELD_FORM.getSubjectType(), pageFieldBo.getFlag())) {
            pageFieldBo.getFields().forEach(e -> e.setFieldProperty(""));
        }
    }

    @Override
    public List<Long> getColumnFormIds(Integer shId, Long subjectId, Integer subType) {
        return null;
    }

    @Override
    public List<ListColumnTypeEnum> getListType() {
        // 专委会关注列表（bug 8166）与会员列表共用同一份字段池（会员表单），
        // 但列配置独立存放（listType=20），互不影响。
        return Arrays.asList(MEMBER, PC_WEB_MEMBER, COMMITTEE_MEMBER);
    }
}
