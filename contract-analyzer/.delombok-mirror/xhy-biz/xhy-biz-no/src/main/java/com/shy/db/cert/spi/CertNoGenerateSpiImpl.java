package com.shy.db.cert.spi;

import com.shy.common.bo.FormFieldBo;
import com.shy.common.enums.NoTypeEnum;
import com.shy.db.bo.XhyNoGenerateBo;
import com.shy.db.service.XhyNoService;
import com.shy.db.spi.cert.CertNoGenerateSpi;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

@Service
public class CertNoGenerateSpiImpl implements CertNoGenerateSpi {

    @Resource
    private XhyNoService xhyNoService;

    @Override
    public CertNoBatchHandle openBatch(Integer shId, Integer certId) {
        XhyNoGenerateBo noBo = new XhyNoGenerateBo();
        noBo.setShId(shId);
        noBo.setAllFragments(xhyNoService.getNoRuleList(shId, NoTypeEnum.CERT_NO.getType(), certId.longValue()));
        noBo.setUpdateIncr(false);
        return new CertNoBatchHandleImpl(noBo);
    }

    @Override
    public String genCertNo(Integer shId, List<FormFieldBo> results, Integer certId) {
        return xhyNoService.genCertNo(shId, results, certId.longValue());
    }

    private class CertNoBatchHandleImpl implements CertNoBatchHandle {

        private final XhyNoGenerateBo noBo;
        private int inc;

        private CertNoBatchHandleImpl(XhyNoGenerateBo noBo) {
            this.noBo = noBo;
        }

        @Override
        public String nextNo(List<FormFieldBo> formAnswers) {
            noBo.setInc(++inc);
            noBo.setFormAnswers(formAnswers);
            return xhyNoService.genNo(noBo);
        }

        @Override
        public void commit() {
            xhyNoService.updateNoRuleCurValue(noBo);
        }
    }
}
