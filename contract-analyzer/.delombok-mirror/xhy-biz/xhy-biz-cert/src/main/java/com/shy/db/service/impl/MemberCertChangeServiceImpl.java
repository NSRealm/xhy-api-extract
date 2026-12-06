package com.shy.db.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.exceptions.ValidateException;
import com.shy.common.bo.FormAnswerItem;
import com.shy.common.bo.FormFieldBo;
import com.shy.common.enums.SystemMessageTypeEnum;
import com.shy.common.exception.NoAuthorityException;
import com.shy.common.event.MemberCertWxNotifyEvent;
import com.shy.common.event.MemberCertAuditPointEvent;
import com.shy.common.process.dto.ProcessAuditDto;
import com.shy.common.util.CommonUtil;
import com.shy.common.vo.CertAnswerVo;
import com.shy.db.dao.XhyMemberCertChangeMapper;
import com.shy.db.dao.ZpCertMapper;
import com.shy.db.dao.ZpMemberCertMapper;
import com.shy.db.dto.MemberCertDto;
import com.shy.db.entity.*;
import com.shy.db.process.pipeline.ProcessApplicationService;
import com.shy.db.service.CertAuditService;
import com.shy.db.service.FormService;
import com.shy.db.service.MemberCertChangeService;
import com.shy.db.service.MemberCertService;
import com.shy.db.service.support.MemberCertChangeWriteSupport;
import com.shy.db.spi.cert.CertClassHourBindSpi;
import com.shy.db.spi.cert.CertClassHourRecordBo;
import com.shy.db.spi.chamber.ChamberConfigReadSpi;
import com.shy.db.vo.CertAuditVo;
import org.springframework.beans.BeanUtils;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

import static com.shy.common.enums.StaticFieldPool.AWARD_TIME;

@Service
public class MemberCertChangeServiceImpl implements MemberCertChangeService {

    @Resource
    private ZpCertMapper certMapper;
    @Resource
    private ZpMemberCertMapper memberCertMapper;
    @Resource
    private XhyMemberCertChangeMapper memberCertChangeMapper;
    @Resource
    private CertAuditService certAuditService;
    @Resource
    private FormService formService;
    @Resource
    private MemberCertChangeWriteSupport memberCertChangeWriteSupport;
    // 仍保留 MemberCertService 注入（applyAuditChange 一处在用）；#4049 环1 断环后不再需要 @Lazy：
    // 变更记录的写已改走 MemberCertChangeWriteSupport，MemberCertLifecycleSupport 不再反向依赖本类
    @Resource
    private MemberCertService memberCertService;
    @Resource
    private ProcessApplicationService processApplicationService;
    @Resource
    private ApplicationContext applicationContext;
    @Resource
    private CertClassHourBindSpi certClassHourBindSpi;
    @Resource
    private ChamberConfigReadSpi chamberConfigReadSpi;

    @Override
    public List<CertAuditVo> getApplySubject(Integer shId, List<Long> subjectIds) {
        return certMapper.getApplySubject(shId, subjectIds);
    }

    @Override
    public List<Long> searchApplySubject(Integer shId, String applySubject) {
        if (shId == null || CommonUtil.isBlank(applySubject)) {
            return Collections.emptyList();
        }
        return memberCertChangeMapper.searchProcessIdsByApplySubject(shId, applySubject);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long addMemberCertChangeRecord(Integer shId, Integer operateType, MemberCertDto certDto) {
        // 写实现整段搬到 MemberCertChangeWriteSupport（#4049 环1），此处保留签名转发；@Transactional 保留，
        // 外部调用方（含 MemberCertLifecycleSupport）的事务口径不变
        return memberCertChangeWriteSupport.addMemberCertChangeRecord(shId, operateType, certDto);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateMemberCertChangeAuditResult(Long changeId, MemberCertDto certDto) {
        // 同上：写实现已搬到 MemberCertChangeWriteSupport（#4049 环1）
        memberCertChangeWriteSupport.updateMemberCertChangeAuditResult(changeId, certDto);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void certAudit(Long changeId, Integer auditStatus, String remark) {
        XhyMemberCertChange memberCertChange = memberCertChangeMapper.selectByPrimaryKey(changeId);
        if (memberCertChange == null) {
            throw new ValidateException("未找到审核记录");
        }
        ZpMemberCert memberCert = memberCertMapper.selectByPrimaryKey(memberCertChange.getMcId());

        if (memberCertChange.getOperateType() == 1) {
            memberCert.setAuditStatus(auditStatus);
            memberCert.setAwardStatus(auditStatus == 1 ? 1 : 0);
            if (auditStatus == 1) {
                setDefaultAwardTimeForNewAudit(memberCert);
                certClassHourBindSpi.confirmClassHours(memberCert.getId());
                applicationContext.publishEvent(new MemberCertAuditPointEvent(
                        memberCert.getShId(), memberCert.getUploadUser(), memberCert.getCertId().longValue()));
            } else if (auditStatus == -1) {
                certClassHourBindSpi.releaseClassHours(memberCert.getShId(), memberCert.getId());
            }
        } else if (memberCertChange.getOperateType() == 2) {
            memberCert.setAuditStatus(1);
            if (auditStatus == 1) {
                memberCertService.applyAuditChange(memberCert, memberCertChange);
            }
        }
        memberCert.setUpdateTime(new Date());
        memberCertMapper.updateByPrimaryKey(memberCert);

        sendMessage(auditStatus, remark, memberCert);
    }

    @Override
    public ZpMemberCert getMemberCertByChangeId(Long changeId) {
        XhyMemberCertChange memberCertChange = memberCertChangeMapper.selectByPrimaryKey(changeId);
        return memberCertChange == null ? null : memberCertMapper.selectByPrimaryKey(memberCertChange.getMcId());
    }

    @Override
    public void sendMessage(Integer auditStatus, String remark, ZpMemberCert memberCert) {
        if (memberCert != null && memberCert.getUserId() != null && memberCert.getUserId() != 0) {
            SystemMessageTypeEnum messageType = Objects.equals(auditStatus, 1)
                    ? SystemMessageTypeEnum.MEMBER_CERT_AUDIT_PASS
                    : SystemMessageTypeEnum.MEMBER_CERT_AUDIT_REJECT;
            applicationContext.publishEvent(new MemberCertWxNotifyEvent(
                    memberCert.getShId(), memberCert.getUserId(), memberCert.getId(),
                    messageType, remark));
        }
    }

    /**
     * 新增证书审核通过时，若发证日期为空则默认回填当天，并同步到证书表单答案。
     */
    private void setDefaultAwardTimeForNewAudit(ZpMemberCert memberCert) {
        if (memberCert.getAwardTime() != null) {
            return;
        }
        Date awardDate = DateUtil.beginOfDay(new Date());
        memberCert.setAwardTime(awardDate);
        syncAwardTimeAnswerIfBlank(memberCert, awardDate);
    }

    /**
     * 同步证书表单中的发证日期答案（仅在原答案为空时写入）。
     */
    private void syncAwardTimeAnswerIfBlank(ZpMemberCert memberCert, Date awardDate) {
        ZpCert cert = certMapper.selectByPrimaryKey(memberCert.getCertId());
        if (cert == null || cert.getFormId() == null) {
            return;
        }
        XhyFormAnswer formAnswer = formService.getAnsByRecordIdLimitOne(
                memberCert.getShId(), cert.getFormId(), memberCert.getId());
        if (formAnswer == null || formAnswer.getAnswers() == null) {
            return;
        }
        FormFieldBo awardTimeField = formAnswer.getAnswers().stream()
                .filter(field -> AWARD_TIME.getFieldProperty().equals(field.getFieldProperty()))
                .findFirst()
                .orElse(null);
        if (awardTimeField == null) {
            XhyFormField formField = formService.getFieldByProperty(
                    memberCert.getShId(), cert.getFormId(), AWARD_TIME.getFieldProperty());
            if (formField == null) {
                return;
            }
            awardTimeField = formField.trans2Bo();
            formAnswer.getAnswers().add(awardTimeField);
        }
        boolean hasAnswer = CommonUtil.isNotBlank(awardTimeField.getAnswer())
                || (awardTimeField.getAnswerItems() != null
                && !awardTimeField.getAnswerItems().isEmpty()
                && CommonUtil.isNotBlank(awardTimeField.getAnswerItems().get(0).getAnswer()));
        if (hasAnswer) {
            return;
        }
        String awardDateText = DateUtil.formatDate(awardDate);
        awardTimeField.setAnswerItems(Collections.singletonList(new FormAnswerItem(awardDateText)));
        formService.saveAnswers(formAnswer, false);
    }

    @Override
    public Map<String, Object> getAuditDetail(Long changeId, Integer shId) {
        XhyMemberCertChange memberCertChange = memberCertChangeMapper.selectByPrimaryKey(changeId);
        if (memberCertChange == null) {
            throw new ValidateException("审核记录不存在");
        }
        ZpMemberCert memberCert = memberCertMapper.selectByPrimaryKey(memberCertChange.getMcId());
        // 变更记录与会员证书都必须属于当前登录协会，防止换 changeId 读其它协会的审核内容
        if (memberCert == null || !shId.equals(memberCert.getShId())) {
            throw new NoAuthorityException();
        }
        Map<String, Object> map = new HashMap<>(4);
        if (memberCertChange.getOperateType() == 2) {
            map.put("beforePermit", getAuditPermitsWithResult(memberCertChange.getOriginResultId()));
            map.put("afterPermit", getAuditPermitsWithResult(memberCertChange.getAuditResultId()));
        } else {
            map.put("afterPermit", getAuditPermitsWithResult(memberCertChange.getAuditResultId()));
        }
        ZpCert cert = certMapper.selectByPrimaryKey(memberCert.getCertId());
        if (cert == null) {
            throw new ValidateException("证书模板不存在");
        }
        XhyCertAudit certAudit = certAuditService.getByCertId(memberCert.getShId(), cert.getId(),
                memberCertChange.getOperateType() == 1 ? 1 : 2);
        if (certAudit != null) {
            map.put("certAudit", certAudit);
            map.put("operateType", memberCertChange.getOperateType());
            map.put("recordId", memberCertChange.getId());
        }
        List<CertClassHourRecordBo> classHourRecords = certClassHourBindSpi.getClassHourRecordsByMcId(memberCert.getShId(), memberCert.getId());
        if (CollUtil.isNotEmpty(classHourRecords)) {
            map.put("classHourRecords", classHourRecords);
        }
        return map;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void releaseClassHoursForChange(Long changeId) {
        if (changeId == null) {
            return;
        }
        XhyMemberCertChange memberCertChange = memberCertChangeMapper.selectByPrimaryKey(changeId);
        if (memberCertChange == null || memberCertChange.getOperateType() == null
                || memberCertChange.getOperateType() != 1 || memberCertChange.getMcId() == null) {
            return;
        }
        ZpMemberCert memberCert = memberCertMapper.selectByPrimaryKey(memberCertChange.getMcId());
        if (memberCert == null || Integer.valueOf(1).equals(memberCert.getAuditStatus())) {
            return;
        }
        certClassHourBindSpi.releaseClassHours(memberCert.getShId(), memberCertChange.getMcId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancelClassHourApply(Long changeId) {
        if (changeId == null) {
            return;
        }
        XhyMemberCertChange memberCertChange = memberCertChangeMapper.selectByPrimaryKey(changeId);
        if (memberCertChange == null || memberCertChange.getOperateType() == null
                || memberCertChange.getOperateType() != 1 || memberCertChange.getMcId() == null) {
            return;
        }
        ZpMemberCert memberCert = memberCertMapper.selectByPrimaryKey(memberCertChange.getMcId());
        if (memberCert == null || memberCert.getDeleted()) {
            return;
        }
        if (!Integer.valueOf(1).equals(memberCert.getAuditStatus())) {
            certClassHourBindSpi.releaseClassHours(memberCert.getShId(), memberCertChange.getMcId());
        }
        if (Integer.valueOf(0).equals(memberCert.getAuditStatus())) {
            memberCert.setAuditStatus(-1);
            memberCert.setAwardStatus(0);
            memberCert.setUpdateTime(new Date());
            memberCertMapper.updateByPrimaryKeySelective(memberCert);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void batchAudit(List<Long> changeIds, Integer auditStatus, String rejectReason, Long userId) {
        for (Long changeId : changeIds) {
            XhyMemberCertChange memberCertChange = memberCertChangeMapper.selectByPrimaryKey(changeId);
            processApplicationService.audit(new ProcessAuditDto(memberCertChange.getProcessId(), userId, auditStatus, rejectReason));
        }
    }

    private List<FormFieldBo> getAuditPermitsWithResult(Long resultId) {
        XhyCertChangeResult certChangeResult = memberCertChangeWriteSupport.getResultsByMccId(resultId);
        List<Long> fieldIds = certChangeResult.getResult().stream().map(CertAnswerVo::getPermitId).collect(Collectors.toList());
        Map<Long, XhyFormField> fieldMap = formService.getFieldByIds(fieldIds);
        return certChangeResult.getResult().stream().filter(e -> fieldMap.containsKey(e.getPermitId())).map(e -> {
            XhyFormField field = fieldMap.get(e.getPermitId());
            FormFieldBo fieldBo = new FormFieldBo();
            BeanUtils.copyProperties(field, fieldBo);
            List<FormAnswerItem> answerItems = e.getAnswerItems();
            if (CollUtil.isEmpty(answerItems) && isImageField(field.getParamType())) {
                answerItems = Arrays.stream(Optional.ofNullable(e.getAnswer()).orElse("").split(","))
                        .filter(CommonUtil::isNotBlank)
                        .map(FormAnswerItem::new)
                        .collect(Collectors.toList());
            }
            fieldBo.setAnswerItems(CollUtil.isNotEmpty(answerItems)
                    ? answerItems : Collections.singletonList(new FormAnswerItem(e.getAnswer())));
            return fieldBo;
        }).sorted(Comparator.comparing(FormFieldBo::getSortOrder)).collect(Collectors.toList());
    }

    // r41531（修复证书审核多图片展示）新增：图片类字段把逗号串答案拆成多个答案项
    private boolean isImageField(String paramType) {
        return Arrays.asList("imgUpload", "multiUpload", "handSign").contains(paramType);
    }
}
