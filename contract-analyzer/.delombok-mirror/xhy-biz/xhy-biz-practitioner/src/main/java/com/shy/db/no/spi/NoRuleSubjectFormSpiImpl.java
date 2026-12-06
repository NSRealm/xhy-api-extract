package com.shy.db.no.spi;

import com.shy.common.enums.NoTypeEnum;
import com.shy.common.util.AssertUtils;
import com.shy.db.entity.ZpCert;
import com.shy.db.service.CertService;
import com.shy.db.service.PractitionerService;
import com.shy.db.spi.no.NoRuleSubjectFormSpi;
import com.shy.db.vo.ActorTypeVo;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Objects;

@Service
public class NoRuleSubjectFormSpiImpl implements NoRuleSubjectFormSpi {

    @Resource
    private CertService certService;
    @Resource
    private PractitionerService practitionerService;

    @Override
    public Long getSubjectFormId(Integer shId, Integer noRuleType, Long subjectId) {
        if (Objects.equals(noRuleType, NoTypeEnum.CERT_NO.getType())) {
            ZpCert cert = certService.getCertById(subjectId.intValue());
            AssertUtils.error(cert == null, "未找到证书模板！");
            return cert.getFormId();
        }
        if (Objects.equals(noRuleType, NoTypeEnum.PRACTITIONER_REGISTRATION.getType())) {
            ActorTypeVo typeInfo = practitionerService.getTypeInfo(subjectId);
            AssertUtils.error(typeInfo == null, "未找到从业类型！");
            return typeInfo.getRegistrationFormId();
        }
        return null;
    }
}
