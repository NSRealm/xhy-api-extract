package com.shy.db.handler.listColumn;

import com.shy.common.bo.FormFieldBo;
import com.shy.common.enums.ListColumnTypeEnum;
import com.shy.db.spi.handler.ListColumnFormHandler;
import com.shy.db.entity.ZpCert;
import com.shy.db.service.CertService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;

import static com.shy.common.enums.ListColumnTypeEnum.CERT;

/**
 * @author lxl
 * @Description
 * @createTime 2026年05月12日 15:53:00
 */
@Component
public class CertListColumnFormHandler implements ListColumnFormHandler {

    @Autowired
    private CertService certService;

    @Override
    public List<FormFieldBo> getColumnFormFields(Integer shId, Long subjectId, Integer subType) {
        return null;
    }

    @Override
    public List<Long> getColumnFormIds(Integer shId, Long subjectId, Integer subType) {
        ZpCert cert = certService.getCertById(subjectId.intValue());
        return Collections.singletonList(cert.getFormId());
    }

    @Override
    public List<ListColumnTypeEnum> getListType() {
        return Collections.singletonList(CERT);
    }
}
