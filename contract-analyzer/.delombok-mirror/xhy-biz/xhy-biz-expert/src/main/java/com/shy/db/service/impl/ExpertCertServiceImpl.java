package com.shy.db.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateUtil;
import com.shy.common.bo.FormAnswerItem;
import com.shy.common.bo.FormFieldBo;
import com.shy.common.enums.StaticFieldPool;
import com.shy.db.bo.BatchCreateCertBo;
import com.shy.db.bo.BatchCreateCertResultBo;
import com.shy.db.bo.MemberDefaultCertBo;
import com.shy.db.dao.ZpExpertInfoMapper;
import com.shy.db.dto.CertWithFields;
import com.shy.db.entity.XhyFormAnswer;
import com.shy.db.entity.XhyGlobalFormConfig;
import com.shy.db.entity.XhyUser;
import com.shy.db.entity.ZpExpertInfo;
import com.shy.db.service.*;
import com.shy.common.util.AssertUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static com.shy.common.enums.StaticFieldPool.AWARD_TIME;

@Service
public class ExpertCertServiceImpl implements ExpertCertService {

    @Autowired
    private ZpExpertInfoMapper expertInfoMapper;
    @Autowired
    private UserService userService;
    @Autowired
    private FormService formService;
    @Autowired
    private CertService certService;
    @Autowired
    private MemberCertService memberCertService;
    @Autowired
    private CertTemplateService certTemplateService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public BatchCreateCertResultBo batchCreateCert(Integer shId) {
        BatchCreateCertResultBo result = memberCertService.batchCreateMemberCert(shId, false, true);
        List<BatchCreateCertBo> noMcExpert = result.getRecords();
        certService.batchGenQrCode(shId, noMcExpert);
        List<ZpExpertInfo> infoList = noMcExpert.stream().filter(e -> e.getMcId() != null).map(e -> {
            ZpExpertInfo expertInfo = new ZpExpertInfo();
            expertInfo.setId(e.getSubjectId());
            expertInfo.setMcId(e.getMcId());
            return expertInfo;
        }).collect(Collectors.toList());
        if (!infoList.isEmpty()) {
            expertInfoMapper.batchUpdateSelective(infoList);
        }
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void genExpertCert(Integer shId, Long expertId) {
        MemberDefaultCertBo defaultCert = memberCertService.getMemberDefaultCerts(shId);
        if (defaultCert.getDefaultExpertCert() == null) {
            return;
        }
        ZpExpertInfo expertInfo = expertInfoMapper.selectByPrimaryKey(expertId);
        AssertUtils.error(expertInfo == null, "未找到专家信息！");

        CertWithFields dto = certTemplateService.getPermitList(defaultCert.getDefaultExpertCert(), false);
        expertCertFieldMapping(dto, expertInfo);
        Long mcId = memberCertService.generateExpertCert(dto, shId, expertInfo.getUserId(), expertInfo.getExpertNo());

        expertInfo.setMcId(mcId);
        expertInfoMapper.updateByPrimaryKeySelective(expertInfo);
    }

    private void expertCertFieldMapping(CertWithFields dto, ZpExpertInfo expertInfo) {
        XhyUser user = userService.getById(expertInfo.getUserId());
        AssertUtils.error(user == null, "未找到专家个人信息！");
        XhyGlobalFormConfig formConfig = formService.getGlobalFormConfig(expertInfo.getShId());
        XhyFormAnswer answer = formService.getAnsByRecordIdLimitOne(expertInfo.getShId(), formConfig.getUserPool(), user.getId());
        Map<String, List<FormAnswerItem>> ansMap = answer.getAnswers().stream().collect(Collectors.toMap(FormFieldBo::getAnswerMapKey, FormFieldBo::getAnswerItems));
        dto.getFields().forEach(e -> {
            String defaultValue = e.getDefaultValue();
            List<FormAnswerItem> answerItems = ansMap.get(e.getAnswerMapKey());
            e.setAnswerItems(answerItems);
            if (CollUtil.isEmpty(e.getAnswerItems()) && StringUtils.isNotBlank(defaultValue)) {
                e.setAnswerItems(Collections.singletonList(new FormAnswerItem(defaultValue)));
            }
            if (StaticFieldPool.CERT_NO.getFieldProperty().equals(e.getFieldProperty()) && StringUtils.isNotBlank(expertInfo.getExpertNo())) {
                e.setAnswerItems(Collections.singletonList(new FormAnswerItem(expertInfo.getExpertNo())));
            }
            if (AWARD_TIME.getFieldProperty().equals(e.getFieldProperty())) {
                // 专家证无主体起始时间：走统一口径（模板默认值 → 发证当天），与专家证批量生成保持一致
                Date awardDate = certTemplateService.resolveAwardDate(dto.getFields(), null, new Date());
                e.setAnswerItems(Collections.singletonList(new FormAnswerItem(DateUtil.format(awardDate, "yyyy-MM-dd"))));
            }
        });
    }
}
