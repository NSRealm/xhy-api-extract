package com.shy.db.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateField;
import cn.hutool.core.date.DateUtil;
import com.shy.common.bo.FormAnswerItem;
import com.shy.common.bo.FormFieldBo;
import com.shy.common.client.DeclareClient;
import com.shy.common.dto.DeclareCertFillDto;
import com.shy.common.event.MemberCertCreateEvent;
import com.shy.common.event.MemberCertDeleteEvent;
import com.shy.common.util.AssertUtils;
import com.shy.common.util.CommonUtil;
import com.shy.common.util.FormAnswerUtils;
import com.shy.db.dto.CertWithFields;
import com.shy.db.entity.XhyCompany;
import com.shy.db.entity.XhyUser;
import com.shy.db.service.CertTemplateService;
import com.shy.db.service.CompanyService;
import com.shy.db.service.DeclareService;
import com.shy.db.service.MemberService;
import com.shy.db.service.MemberUserService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;
import javax.annotation.Resource;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;
import static com.shy.common.enums.StaticFieldPool.AWARD_TIME;
import static com.shy.common.enums.StaticFieldPool.CERT_NO;
import static com.shy.common.enums.StaticFieldPool.EXPIRE_TIME;

@Service
public class DeclareServiceImpl implements DeclareService {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(DeclareServiceImpl.class);
    @Resource
    private DeclareClient declareClient;
    @Resource
    private CertTemplateService certTemplateService;
    @Resource
    private MemberService memberService;
    @Resource
    private MemberUserService memberUserService;
    @Resource
    private CompanyService companyService;

    @Override
    public Map<String, String> getTitleMapByIds(List<? extends Number> ids, Integer shId) {
        if (CommonUtil.collectionIsNotNull(ids) && shId != null) {
            Map<Long, String> resultMap = null;
            try {
                resultMap = declareClient.getApplySubject(shId, ids.stream().map(e -> Long.parseLong(e.toString())).collect(Collectors.toList()));
            } catch (Exception e) {
                log.error(e.getMessage());
            }
            return resultMap == null ? Collections.emptyMap() : resultMap.entrySet().stream().collect(Collectors.toMap(entry -> String.valueOf(entry.getKey()), Map.Entry::getValue));
        }
        return Collections.emptyMap();
    }

    @Override
    public List<Integer> getSupportedOrderTypes() {
        return Collections.singletonList(12);
    }

    /**
     * 项目申报发证：getPermitList + 会员答案 + 申报特殊字段 + 提交人所属
     */
    @Override
    public CertWithFields permitListWithDeclareInfo(Integer shId, Integer certId, Long declareRecordId) {
        AssertUtils.error(shId == null || certId == null || declareRecordId == null, "参数不完整！");
        DeclareCertFillDto fill = declareClient.getCertFillInfo(declareRecordId);
        AssertUtils.error(fill == null, "未找到申报记录！");
        CertWithFields dto;
        if (fill.getMemberId() != null && fill.getMemberId() > 0) {
            // 仅复用会员表单答案；发证/到期时间按普通证书逻辑，不用入会时间、已缴费至
            dto = memberService.permitListWithMemberInfo(shId, certId, fill.getMemberId(), null);
        } else {
            dto = certTemplateService.getPermitList(certId, shId, false);
        }
        applyBusinessCertTimeDefaults(dto);
        applyDeclareCertNo(dto, fill.getRecordNo());
        Map<String, String> declareAnswers = buildDeclareAnswerMap(fill);
        if (CollUtil.isNotEmpty(dto.getFields()) && !declareAnswers.isEmpty()) {
            dto.getFields().forEach(field -> {
                String prop = field.getFieldProperty();
                if (StringUtils.isBlank(prop)) {
                    return;
                }
                String answer = declareAnswers.get(prop);
                if (StringUtils.isBlank(answer)) {
                    return;
                }
                List<FormAnswerItem> items = Collections.singletonList(new FormAnswerItem(answer));
                field.setAnswerItems(items);
                field.setDefaultValue(FormAnswerUtils.getAnswer(items));
            });
        }
        // 所属：个人证=提交人；单位证=提交人在用户表上的单位（取不到则置空）
        dto.setUsername(fill.getSubmitUsername());
        dto.setMobile(fill.getSubmitMobile());
        dto.setMemberId(fill.getMemberId());
        dto.setUserId(fill.getUserId());
        if (Objects.equals(dto.getCertType(), 1)) {
            fillCompanyCertOwnerFromUser(dto, fill.getUserId());
        } else {
            dto.setCompanyId(fill.getCompanyId());
            dto.setCertOwn(buildPersonalCertOwn(fill));
        }
        return dto;
    }

    /**
     * 申报发证证书编号：有项目编号则带入；没有则清空会员编号预填，保存时再按证书规则生成
     */
    private void applyDeclareCertNo(CertWithFields dto, String recordNo) {
        if (dto == null || CollUtil.isEmpty(dto.getFields())) {
            return;
        }
        FormFieldBo certNoField = dto.getFields().stream().filter(f -> CERT_NO.getFieldProperty().equals(f.getFieldProperty())).findFirst().orElse(null);
        if (certNoField == null) {
            return;
        }
        if (StringUtils.isNotBlank(recordNo)) {
            List<FormAnswerItem> items = Collections.singletonList(new FormAnswerItem(recordNo));
            certNoField.setAnswerItems(items);
            certNoField.setDefaultValue(FormAnswerUtils.getAnswer(items));
        } else {
            // 清空会员证映射带入的会员编号，保存时由 genCertNo 按证书规则生成
            certNoField.setAnswerItems(null);
        }
    }

    /**
     * 申报发证非会员证：发证日期=字段默认值或当天；到期时间=字段默认值，否则按证书有效期从发证日换算
     */
    private void applyBusinessCertTimeDefaults(CertWithFields dto) {
        if (dto == null || CollUtil.isEmpty(dto.getFields())) {
            return;
        }
        FormFieldBo awardField = null;
        FormFieldBo expireField = null;
        for (FormFieldBo field : dto.getFields()) {
            if (AWARD_TIME.getFieldProperty().equals(field.getFieldProperty())) {
                awardField = field;
            } else if (EXPIRE_TIME.getFieldProperty().equals(field.getFieldProperty())) {
                expireField = field;
            }
        }
        String awardDateStr = null;
        if (awardField != null) {
            awardDateStr = StringUtils.isNotBlank(awardField.getDefaultValue()) ? awardField.getDefaultValue() : DateUtil.format(new Date(), "yyyy-MM-dd");
            List<FormAnswerItem> items = Collections.singletonList(new FormAnswerItem(awardDateStr));
            awardField.setAnswerItems(items);
            awardField.setDefaultValue(FormAnswerUtils.getAnswer(items));
        }
        if (expireField == null) {
            return;
        }
        String expireDateStr = null;
        if (StringUtils.isNotBlank(expireField.getDefaultValue())) {
            expireDateStr = expireField.getDefaultValue();
        } else if (dto.getValidPeriod() != null && dto.getValidPeriod() > 0 && StringUtils.isNotBlank(awardDateStr)) {
            Date awardDate = DateUtil.parseDate(awardDateStr);
            expireDateStr = DateUtil.formatDate(DateUtil.offset(DateUtil.beginOfDay(awardDate), DateField.DAY_OF_YEAR, dto.getValidPeriod()));
        }
        if (StringUtils.isNotBlank(expireDateStr)) {
            List<FormAnswerItem> items = Collections.singletonList(new FormAnswerItem(expireDateStr));
            expireField.setAnswerItems(items);
            expireField.setDefaultValue(FormAnswerUtils.getAnswer(items));
        } else {
            // 清掉会员证映射带入的已缴费至
            expireField.setAnswerItems(null);
        }
    }

    /**
     * 单位证书所属：取提交人 userId 在用户表中的 companyId，再查单位名称；取不到则置空
     */
    private void fillCompanyCertOwnerFromUser(CertWithFields dto, Long userId) {
        dto.setCompanyId(null);
        dto.setCertOwn("");
        if (userId == null || userId <= 0) {
            return;
        }
        Map<Long, XhyUser> userMap = memberUserService.getByIds(Collections.singletonList(userId));
        XhyUser user = userMap.get(userId);
        if (user == null || user.getCompanyId() == null || user.getCompanyId() <= 0) {
            return;
        }
        Map<Long, XhyCompany> companyMap = companyService.getByIds(Collections.singletonList(user.getCompanyId()));
        XhyCompany company = companyMap.get(user.getCompanyId());
        if (company == null || StringUtils.isBlank(company.getCompanyName())) {
            return;
        }
        dto.setCompanyId(company.getId());
        dto.setCertOwn(company.getCompanyName());
    }

    private Map<String, String> buildDeclareAnswerMap(DeclareCertFillDto fill) {
        Map<String, String> map = new HashMap<>(8);
        boolean isProject = Objects.equals(fill.getDeclarationSubject(), 3);
        String projectNameVal = isProject ? StringUtils.defaultString(fill.getProjectName()) : StringUtils.defaultIfBlank(fill.getDeclarer(), fill.getProjectName());
        putIfNotBlank(map, "projectName", projectNameVal);
        putIfNotBlank(map, "declareResult", fill.getDeclareResult());
        if (isProject) {
            putIfNotBlank(map, "finishCompany", fill.getFinishCompany());
            putIfNotBlank(map, "finishUsers", fill.getFinishUsers());
        }
        return map;
    }

    private void putIfNotBlank(Map<String, String> map, String key, String value) {
        if (StringUtils.isNotBlank(value)) {
            map.put(key, value);
        }
    }

    /**
     * 个人证书所属展示：姓名(手机)
     */
    private String buildPersonalCertOwn(DeclareCertFillDto fill) {
        String username = fill.getSubmitUsername();
        if (StringUtils.isBlank(username)) {
            return "";
        }
        String mobile = fill.getSubmitMobile();
        return StringUtils.isNotBlank(mobile) ? username + "(" + mobile + ")" : username;
    }

    /**
     * 项目申报发证成功后回写申报记录 mcId
     */
    @EventListener(MemberCertCreateEvent.class)
    public void bindDeclareRecordMcId(MemberCertCreateEvent event) {
        Long declareRecordId = event.getDeclareRecordId();
        if (declareRecordId == null || declareRecordId == 0) {
            return;
        }
        try {
            declareClient.bindRecordMcId(event.getShId(), declareRecordId, event.getMemberCertId());
        } catch (Exception e) {
            log.error("申报记录绑定证书失败, recordId={}, mcId={}", declareRecordId, event.getMemberCertId(), e);
        }
    }

    /**
     * 证书删除后清空申报记录上的 mcId
     */
    @EventListener(MemberCertDeleteEvent.class)
    public void clearDeclareRecordMcId(MemberCertDeleteEvent event) {
        if (event.getShId() == null || CollUtil.isEmpty(event.getMcIds())) {
            return;
        }
        try {
            declareClient.clearRecordMcId(event.getShId(), event.getMcIds());
        } catch (Exception e) {
            log.error("清空申报记录证书绑定失败, mcIds={}", event.getMcIds(), e);
        }
    }
}
