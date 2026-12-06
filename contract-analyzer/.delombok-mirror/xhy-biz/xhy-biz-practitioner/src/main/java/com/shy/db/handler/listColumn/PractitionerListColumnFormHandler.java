package com.shy.db.handler.listColumn;

import com.shy.common.bo.FormFieldBo;
import com.shy.common.enums.ListColumnTypeEnum;
import com.shy.db.spi.handler.ListColumnFormHandler;
import com.shy.db.service.PractitionerService;
import com.shy.db.vo.ActorTypeVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static com.shy.common.enums.ListColumnTypeEnum.PRACTITIONER;

/**
 * @author lxl
 * @Description
 * @createTime 2026年05月12日 15:53:00
 */
@Component
public class PractitionerListColumnFormHandler implements ListColumnFormHandler {

    @Autowired
    private PractitionerService practitionerService;

    @Override
    public List<FormFieldBo> getColumnFormFields(Integer shId, Long subjectId, Integer subType) {
        return null;
    }

    @Override
    public List<Long> getColumnFormIds(Integer shId, Long subjectId, Integer subType) {
        ActorTypeVo practitionerType = practitionerService.getTypeInfo(subjectId);
        List<Long> formIds = new ArrayList<>();
        formIds.add(practitionerType.getFormId());
        // 登记表单只在「当前要登记」时才放进列表字段来源
        //（registrationActive = 配置行存在且未软删；旧 registration_enable 已不存在）
        if (Boolean.TRUE.equals(practitionerType.getRegistrationActive())) {
            formIds.add(practitionerType.getRegistrationFormId());
        }
        return formIds;
    }

    @Override
    public List<ListColumnTypeEnum> getListType() {
        return Collections.singletonList(PRACTITIONER);
    }
}
