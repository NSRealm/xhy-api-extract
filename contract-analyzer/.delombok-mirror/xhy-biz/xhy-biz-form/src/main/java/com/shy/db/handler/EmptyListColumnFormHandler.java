package com.shy.db.handler;

import com.shy.common.bo.FormFieldBo;
import com.shy.common.enums.ListColumnTypeEnum;
import com.shy.db.spi.handler.ListColumnFormHandler;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static com.shy.common.enums.ListColumnTypeEnum.CERT_ALL;
import static com.shy.common.enums.ListColumnTypeEnum.OFFLINE_PAY;
import static com.shy.common.enums.ListColumnTypeEnum.SERVICE_ORDER;

/**
 * @author lxl
 * @Description
 * @createTime 2026年05月12日 15:53:00
 */
@Component
public class EmptyListColumnFormHandler implements ListColumnFormHandler {

    @Override
    public List<FormFieldBo> getColumnFormFields(Integer shId, Long subjectId, Integer subType) {
        return Collections.emptyList();
    }

    @Override
    public List<Long> getColumnFormIds(Integer shId, Long subjectId, Integer subType) {
        return null;
    }

    @Override
    public List<ListColumnTypeEnum> getListType() {
        return Arrays.asList(CERT_ALL, OFFLINE_PAY, SERVICE_ORDER);
    }
}
