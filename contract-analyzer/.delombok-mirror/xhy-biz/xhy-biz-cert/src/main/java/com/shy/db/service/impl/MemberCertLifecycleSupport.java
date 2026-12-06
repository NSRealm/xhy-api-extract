package com.shy.db.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateField;
import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.exceptions.ValidateException;
import com.shy.common.bo.FormAnswerItem;
import com.shy.common.bo.FormFieldBo;
import com.shy.common.bo.GlobalConfigBo;
import com.shy.common.bo.UserBo;
import com.shy.common.enums.Constants;
import com.shy.common.enums.SystemMessageTypeEnum;
import com.shy.common.event.MemberCertOfferBindEvent;
import com.shy.common.event.MemberCertWxNotifyEvent;
import com.shy.common.process.dto.ProcessAuditDto;
import com.shy.common.process.dto.StartProcessRequest;
import com.shy.common.process.enums.ProcessTypeEnum;
import com.shy.common.util.AssertUtils;
import com.shy.common.util.CommonUtil;
import com.shy.common.util.RedisUtil;
import com.shy.common.util.ReflectUtils;
import com.shy.common.util.SequenceUtils;
import com.shy.common.util.TencentGeoUtil;
import com.shy.common.vo.CertAnswerVo;
import com.shy.common.event.MemberCertCreateEvent;
import com.shy.db.dao.XhyCertChangeResultMapper;
import com.shy.db.dao.XhyMemberCertChangeMapper;
import com.shy.db.dao.ZpCertMapper;
import com.shy.db.dao.ZpMemberCertAttachMapper;
import com.shy.db.dao.ZpMemberCertMapper;
import com.shy.db.dto.MemberCertDto;
import com.shy.db.entity.XhyCertAudit;
import com.shy.db.entity.XhyCertChangeResult;
import com.shy.db.entity.XhyFormAnswer;
import com.shy.db.entity.XhyFormField;
import com.shy.db.entity.XhyMemberCertChange;
import com.shy.db.entity.XhyProcess;
import com.shy.db.entity.ZpCert;
import com.shy.db.entity.ZpMemberCert;
import com.shy.db.entity.ZpMemberCertAttach;
import com.shy.db.process.pipeline.ProcessApplicationService;
import com.shy.db.service.CertAuditService;
import com.shy.db.service.FormService;
import com.shy.db.service.UserService;
import com.shy.db.service.support.MemberCertChangeWriteSupport;
import com.shy.db.service.support.MemberCertFormFieldSupport;
import com.shy.db.entity.XhyUser;
import com.shy.db.spi.cert.CertClassHourApplyBo;
import com.shy.db.spi.cert.CertNoGenerateSpi;
import com.shy.db.spi.cert.CertClassHourBindSpi;
import com.shy.db.spi.chamber.ChamberConfigReadSpi;
import com.shy.db.util.ZPExample;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import tk.mybatis.mapper.entity.Example;
import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import static com.shy.common.enums.StaticFieldPool.CERT_IMG;
import static com.shy.common.enums.StaticFieldPool.CERT_LEVEL;
import static com.shy.common.enums.StaticFieldPool.CERT_NO;

/**
 * 会员证书创建/更新及表单字段映射、审核回填。
 */
@Component
public class MemberCertLifecycleSupport {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(MemberCertLifecycleSupport.class);
    private static final String TOTAL_CLASS_HOURS_PROPERTY = "totalClassHours";
    /**
     * 证书「学时年度」字段 property，与 xhy_static_form_field 配置一致
     */
    private static final String CLASS_HOUR_YEAR_PROPERTY = "classHourYear";
    /**
     * 证书「学时类型」字段 property，与 xhy_static_form_field 配置一致
     */
    private static final String CLASS_HOUR_TYPE_PROPERTY = "classHourType";
    @Resource
    private ZpCertMapper certMapper;
    @Resource
    private ZpMemberCertMapper memberCertMapper;
    @Resource
    private ZpMemberCertAttachMapper memberCertAttachMapper;
    @Resource
    private XhyMemberCertChangeMapper memberCertChangeMapper;
    // 变更记录的写改走 mapper-only 写支撑（#4049 环1）：原直接注入 MemberCertChangeService，
    // 而该服务反向依赖 MemberCertService（其转发又回到本类），三者互注成环
    @Resource
    private MemberCertChangeWriteSupport memberCertChangeWriteSupport;
    // 证书字段解析（answers → FormFieldBo）改走独立只读支撑，避免与写支撑互相注入
    @Resource
    private MemberCertFormFieldSupport memberCertFormFieldSupport;
    @Resource
    private XhyCertChangeResultMapper certChangeResultMapper;
    @Resource
    private FormService formService;
    @Resource
    private CertAuditService certAuditService;
    @Resource
    private CertNoGenerateSpi certNoGenerateSpi;
    @Resource
    private CertClassHourBindSpi certClassHourBindSpi;
    @Resource
    private UserService userService;
    @Resource
    private ChamberConfigReadSpi chamberConfigReadSpi;
    @Resource
    private ApplicationContext applicationContext;
    @Resource
    private ProcessApplicationService processApplicationService;
    @Resource
    private RedisUtil redisUtil;

    @Transactional(rollbackFor = Exception.class)
    public ZpMemberCert createMemberCert(MemberCertDto certDto, boolean operateByAdmin) {
        ZpCert cert = getCertByIdAndShId(certDto.getCertId(), certDto.getShId());
        if (cert == null) {
            throw new ValidateException("未找到证书信息！");
        }
        XhyCertAudit certAudit = certAuditService.getByCertId(certDto.getShId(), certDto.getCertId(), 1);
        //小程序（mms）端上传的证书需要审核
        if (!operateByAdmin) {
            if (certAudit == null) {
                throw new ValidateException("该证书不允许会员上传！");
            }
            if (certDto.getChangeId() != null && certDto.getMemberCertId() != null) {
                return resubmitMemberCert(certDto, cert, certAudit);
            }
            // 与 isOnlyOne 无关：同一申请人同一证书仅允许一条申请中记录
            checkPendingCertApply(certDto);
        }
        Date now = new Date();
        ZpMemberCert memberCert = new ZpMemberCert();
        memberCert.setShId(certDto.getShId());
        memberCert.setUserId(certDto.getUserId());
        memberCert.setCreateTime(now);
        memberCert.setCertId(certDto.getCertId());
        memberCert.setMultPageIds(certDto.getMultPageIds());
        memberCert.setUploadUser(certDto.getUploadUser());
        memberCert.setAwardStatus(certDto.getAwardStatus());
        memberCert.setUpdateTime(now);
        //关联单位
        if (cert.getType() == 1 && certDto.getUserId() != null && (certDto.getCompanyId() == null || certDto.getCompanyId() == 0)) {
            UserBo user = toUserBo(userService.getById(certDto.getUserId()));
            if (user != null) {
                certDto.setCompanyId(user.getCompanyId());
            }
        }
        memberCert.setCompanyId(certDto.getCompanyId());
        //待审核
        memberCert.setAuditStatus(certAudit != null && !operateByAdmin ? 0 : 1);
        if (certDto.getMemberCertId() == null) {
            long id = SequenceUtils.getLongSequence();
            memberCert.setId(id);
        } else {
            memberCert.setId(certDto.getMemberCertId());
            memberCert.setQrCode(certDto.getQrCode());
        }
        certDto.setMemberCertId(memberCert.getId());
        // 学时证书：先校验所选学时（继续教育 + 同一年度非空），校验通过再占用，顺序不能反
        if (!operateByAdmin) {
            requireClassHourIdsForDefaultCert(certDto);
        }
        CertClassHourApplyBo classHourApply = resolveClassHourApply(certDto, memberCert);
        //证书字段映射
        List<FormFieldBo> formFieldBos = resolveFormFields(certDto);
        appendClassHourFieldsIfPresent(certDto, cert, formFieldBos, classHourApply);
        applyMemberCertFormFields(formFieldBos, memberCert, now);
        checkMemberCertOnlyOne(memberCert, cert);
        insertMemberCert(memberCert, cert);
        bindClassHoursIfPresent(certDto, memberCert, classHourApply);
        if (memberCert.getUserId() != null && memberCert.getUserId() != 0 && certDto.isNoticeReceiver()) {
            applicationContext.publishEvent(new MemberCertWxNotifyEvent(memberCert.getShId(), memberCert.getUserId(), memberCert.getId(), SystemMessageTypeEnum.MEMBER_CERT_NOTICE, null));
        }
        certDto.setMemberCertId(memberCert.getId());
        certDto.setBindDefaultMemberCert(isMemberCert(cert, certDto.getShId()) && certDto.getMemberId() != null && certDto.getMemberId() != 0);
        applicationContext.publishEvent(new MemberCertCreateEvent(certDto.getShId(), certDto.getMemberCertId(), certDto.getMemberId(), certDto.getSignUserId(), certDto.getExpertId(), certDto.getAgendaUserId(), certDto.getDeclareRecordId(), certDto.isBindDefaultMemberCert()));
        publishOfferBindIfPresent(certDto, memberCert.getId());
        if (!operateByAdmin) {
            startProcess(certDto, certAudit);
        }
        redisUtil.batchDel(Constants.MC_COUNT + certDto.getShId() + ":*");
        return memberCert;
    }

    private ZpMemberCert resubmitMemberCert(MemberCertDto certDto, ZpCert cert, XhyCertAudit certAudit) {
        XhyMemberCertChange certChange = memberCertChangeMapper.selectByPrimaryKeyWithTenant(certDto.getChangeId(), certDto.getShId());
        if (certChange == null || certChange.getDeleted() || !certDto.getMemberCertId().equals(certChange.getMcId())) {
            throw new ValidateException("未找到可重提的申请记录！");
        }
        ZpMemberCert memberCert = memberCertMapper.selectByPrimaryKeyWithTenant(certDto.getMemberCertId(), certDto.getShId());
        if (memberCert == null || memberCert.getDeleted() || !certDto.getCertId().equals(memberCert.getCertId())) {
            throw new ValidateException("未找到可重提的证书记录！");
        }
        if (certChange.getProcessId() == null) {
            throw new ValidateException("当前申请记录不支持重提，请重新发起申请！");
        }
        if (certDto.getUserId() == null) {
            certDto.setUserId(memberCert.getUserId());
        }
        Date now = new Date();
        // 重提同样先校验本次勾选的学时，驳回时已释放占用，按当次勾选重新判定年度
        requireClassHourIdsForDefaultCert(certDto);
        CertClassHourApplyBo classHourApply = resolveClassHourApply(certDto, memberCert);
        List<FormFieldBo> formFieldBos = resolveFormFields(certDto);
        appendClassHourFieldsIfPresent(certDto, cert, formFieldBos, classHourApply);
        applyMemberCertFormFields(formFieldBos, memberCert, now);
        checkMemberCertOnlyOne(memberCert, cert);
        memberCert.setAuditStatus(0);
        memberCert.setUpdateTime(now);
        memberCertMapper.updateByPrimaryKey(memberCert);
        if (isDefaultClassHourCert(certDto)) {
            certClassHourBindSpi.releaseClassHours(memberCert.getShId(), memberCert.getId());
            bindClassHoursIfPresent(certDto, memberCert, classHourApply);
        }
        certDto.setUploadUser(certDto.getUploadUser() == null ? memberCert.getUploadUser() : certDto.getUploadUser());
        startProcess(certDto, certAudit);
        redisUtil.batchDel(Constants.MC_COUNT + certDto.getShId() + ":*");
        return memberCert;
    }

    @Transactional(rollbackFor = Exception.class)
    public Long updateMemberCert(MemberCertDto certDto, Boolean operateByAdmin, Long userId) {
        ZpCert cert = getCertByIdAndShId(certDto.getCertId(), certDto.getShId());
        if (cert == null) {
            throw new ValidateException("未找到证书信息！");
        }
        ZpMemberCert memberCert = memberCertMapper.selectByPrimaryKeyWithTenant(certDto.getMemberCertId(), certDto.getShId());
        if (memberCert == null || Boolean.TRUE.equals(memberCert.getDeleted()) || !memberCert.getCertId().equals(certDto.getCertId())) {
            throw new ValidateException("未找到可修改的证书记录！");
        }
        XhyCertAudit certAudit;
        if (certDto.getChangeId() != null) {
            XhyMemberCertChange certChange = memberCertChangeMapper.selectByPrimaryKeyWithTenant(certDto.getChangeId(), certDto.getShId());
            if (certChange == null || Boolean.TRUE.equals(certChange.getDeleted()) || !memberCert.getId().equals(certChange.getMcId())) {
                throw new ValidateException("未找到可修改的申请记录！");
            }
            certAudit = certAuditService.getByCertId(certDto.getShId(), certDto.getCertId(), certChange.getOperateType());
        } else {
            certAudit = certAuditService.getByCertId(certDto.getShId(), certDto.getCertId(), 2);
        }
        //小程序（mms）端上传的证书需要审核
        if (!operateByAdmin && certAudit == null) {
            throw new ValidateException("证书暂不支持修改！");
        }
        //微信小程序未传userId，导致接收人丢失，后端填充
        if (certDto.getUserId() == null) {
            certDto.setUserId(memberCert.getUserId());
        }
        if (!operateByAdmin) {
            //证书设置为待审核
            memberCert.setAuditStatus(0);
            memberCertMapper.updateByPrimaryKeySelective(memberCert);
            //已颁发的编辑，启动流程
            if (memberCert.getAwardStatus() == 1) {
                certDto.setUploadUser(userId);
                startProcess(certDto, certAudit);
            }
            return memberCert.getId();
        }
        Date now = new Date();
        //字段映射
        List<FormFieldBo> formFieldBos = resolveFormFields(certDto);
        applyMemberCertFormFields(formFieldBos, memberCert, now);
        //校验证书唯一性
        checkMemberCertOnlyOne(memberCert, cert);
        memberCert.setUpdateTime(now);
        memberCert.setUserId(certDto.getUserId());
        memberCert.setCompanyId(certDto.getCompanyId());
        if (certDto.getAwardStatus() != null) {
            memberCert.setAwardStatus(certDto.getAwardStatus());
        }
        memberCert.setMultPageIds(certDto.getMultPageIds());
        //如果修改后的数据证书编号已存在,进行逻辑删除
        if (StringUtils.isNotBlank(memberCert.getCertNo())) {
            ZpMemberCert exist = getMemberCertByCertNo(certDto.getShId(), memberCert.getCertNo(), memberCert.getId(), cert.getId());
            //排除数据库中查到的数据是自身的问题
            if (exist != null) {
                //没开唯一性判断，证书编号唯一
                if (!cert.getIsOnlyOne()) {
                    throw new ValidateException("保存失败，证书编号已存在！");
                }
            }
        }
        try {
            // 处理certImg要设置为空的情况
            formFieldBos.stream().filter(e -> CERT_IMG.getFieldProperty().equals(e.getFieldProperty())).findFirst().ifPresent(imgCert -> {
                memberCert.setCertImg(imgCert.getAnswer());
                memberCert.setCertPdf("");
            });
        } catch (Exception e) {
            log.error(e.getMessage(), e);
        }
        memberCertMapper.updateByPrimaryKey(memberCert);
        publishOfferBindIfPresent(certDto, memberCert.getId());
        if (memberCert.getUserId() != null && memberCert.getUserId() != 0 && certDto.isNoticeReceiver()) {
            applicationContext.publishEvent(new MemberCertWxNotifyEvent(certDto.getShId(), memberCert.getUserId(), memberCert.getId(), SystemMessageTypeEnum.MEMBER_CERT_NOTICE, null));
        }
        return memberCert.getId();
    }

    public List<FormFieldBo> resolveFormFields(MemberCertDto certDto) {
        // 实现在 MemberCertFormFieldSupport（#4049 环1），此处保留签名转发
        return memberCertFormFieldSupport.resolveFormFields(certDto);
    }

    public void applyMemberCertFormFields(List<FormFieldBo> results, ZpMemberCert memberCert, Date now) {
        if (results.isEmpty()) {
            throw new ValidateException("证书字段信息不能为空！");
        }
        fieldMapping(memberCert, results);
        FormFieldBo fieldBo = results.get(0);
        //如果没有证书编号，则根据规则生成一个
        if (StringUtils.isBlank(memberCert.getCertNo())) {
            String no = certNoGenerateSpi.genCertNo(memberCert.getShId(), results, memberCert.getCertId());
            memberCert.setCertNo(no);
        }
        //填充表单答案的证书编号
        if (StringUtils.isNotBlank(memberCert.getCertNo())) {
            FormFieldBo certNoField = results.stream().filter(e -> CERT_NO.getFieldProperty().equals(e.getFieldProperty())).findAny().orElse(null);
            //如果没有证书编号字段，需要去数据库查
            if (certNoField == null) {
                XhyFormField formField = formService.getFieldByProperty(memberCert.getShId(), fieldBo.getFormId(), CERT_NO.getFieldProperty());
                if (formField != null) {
                    certNoField = formField.trans2Bo();
                    certNoField.setAnswerItems(Collections.singletonList(new FormAnswerItem(memberCert.getCertNo())));
                    results.add(certNoField);
                }
            } else {
                certNoField.setAnswerItems(Collections.singletonList(new FormAnswerItem(memberCert.getCertNo())));
            }
        }
        XhyFormAnswer formAnswer = new XhyFormAnswer();
        formAnswer.setAnswers(results);
        formAnswer.setShId(memberCert.getShId());
        formAnswer.setRecordId(memberCert.getId());
        formAnswer.setCreateTime(now);
        formAnswer.setUpdateTime(now);
        formAnswer.setFormId(fieldBo.getFormId());
        formAnswer.setId(SequenceUtils.getLongSequence());
        formService.saveAnswers(formAnswer, false);
        //证书接收人实际为mc表的userId，因为通知需要发给userId对应的那个人，而且接收人需要登录到小程序能在我的证书看见那个证书
        // 优化证书所属逻辑： 现在前端证书所属 为下拉选择框 从下拉可选项中选择的 参数certDto 会携带 userId 携带了 userId 则可设置证书所属
        Long uploadUser = memberCert.getUploadUser();
        Long userId = memberCert.getUserId();
        // console 的 uploadUser 是 0L , mms 和微信小程序 有 uploadUser 可理解为操作人
        if (uploadUser != null && uploadUser != 0L) {
            // 有uploadUser 则是mms和小程序用户自己操作 处理 mms 上传和会员自己上传的情况 操作人就是证书所属
            memberCert.setUserId(uploadUser);
            memberCert.setCompanyId(memberCert.getCompanyId());
        } else if (userId != null && userId != 0L) {
            // 不然就看有没有携带userId 携带了userId 就设置证书所属
            memberCert.setUserId(userId);
            memberCert.setCompanyId(memberCert.getCompanyId());
        } else {
            // 既不是 mms 和小程序用户自己操作， 也没带userId 的情况
            // 就是 console 证书所属为空
            memberCert.setUserId(0L);
            memberCert.setCompanyId(memberCert.getCompanyId());
        }
    }

    public void applyAuditChange(ZpMemberCert memberCert, XhyMemberCertChange memberCertChange) throws IllegalAccessException {
        ZpCert cert = certMapper.selectByPrimaryKey(memberCert.getCertId());
        //更新result
        XhyFormAnswer formAnswer = formService.getAnsByRecordIdLimitOne(memberCert.getShId(), cert.getFormId(), memberCert.getId());
        XhyCertChangeResult mccResult = getResultsByMccId(memberCertChange.getAuditResultId());
        Map<Long, String> fieldTypeMap = formAnswer.getAnswers().stream().collect(Collectors.toMap(FormFieldBo::getId, FormFieldBo::getParamType, (left, right) -> left));
        Map<Long, List<FormAnswerItem>> changResultMap = mccResult.getResult().stream().collect(Collectors.toMap(CertAnswerVo::getPermitId, e -> getChangeAnswerItems(e, fieldTypeMap.get(e.getPermitId()))));
        formAnswer.getAnswers().forEach(e -> {
            if (changResultMap.containsKey(e.getId())) {
                e.setAnswerItems(changResultMap.get(e.getId()));
            }
        });
        formService.saveAnswers(formAnswer, false);
        //映射获取证书属性
        fieldMapping(memberCert, formAnswer.getAnswers());
    }

    // r41531（修复证书审核多图片展示）新增：审核快照答案项优先取 vo 里的完整 items，图片类字段回退到逗号串拆分
    private List<FormAnswerItem> getChangeAnswerItems(CertAnswerVo answer, String paramType) {
        if (CollUtil.isNotEmpty(answer.getAnswerItems())) {
            return answer.getAnswerItems();
        }
        if (Arrays.asList("imgUpload", "multiUpload", "handSign").contains(paramType)) {
            return Arrays.stream(Optional.ofNullable(answer.getAnswer()).orElse("").split(",")).filter(CommonUtil::isNotBlank).map(FormAnswerItem::new).collect(Collectors.toList());
        }
        return Collections.singletonList(new FormAnswerItem(answer.getAnswer(), answer.getLevelId() == null ? null : answer.getLevelId().toString()));
    }

    private void startProcess(MemberCertDto certDto, XhyCertAudit certAudit) {
        if (certAudit != null) {
            Long changeId = certDto.getChangeId();
            if (changeId == null) {
                //启动流程
                changeId = memberCertChangeWriteSupport.addMemberCertChangeRecord(certAudit.getShId(), certAudit.getType(), certDto);
                certDto.setChangeId(changeId);
            } else {
                // 驳回重提：同步覆盖待审核快照，否则 auditDetail 仍读首次提交内容
                memberCertChangeWriteSupport.updateMemberCertChangeAuditResult(changeId, certDto);
            }
            if (CollUtil.isNotEmpty(certDto.getFormAnswers())) {
                XhyFormAnswer formAnswers = getFormAnswers(certDto, certAudit);
                formService.saveAnswers(formAnswers, false);
            }
            XhyMemberCertChange change = memberCertChangeMapper.selectByPrimaryKey(changeId);
            if (change.getProcessId() == null) {
                XhyProcess process = processApplicationService.start(StartProcessRequest.builder().shId(certDto.getShId()).subjectId(changeId).processType(ProcessTypeEnum.CERT_AUDIT.getType()).processTemplateId(certAudit.getProcessTemplateId()).applyUserId(certDto.getUploadUser()).build());
                change.setProcessId(process.getId());
                memberCertChangeMapper.updateByPrimaryKeySelective(change);
            } else {
                processApplicationService.audit(new ProcessAuditDto(change.getProcessId(), certDto.getUploadUser(), 1, "内容修改，重新提交"));
            }
        }
    }

    private XhyFormAnswer getFormAnswers(MemberCertDto certDto, XhyCertAudit certAudit) {
        XhyFormAnswer formAnswers = new XhyFormAnswer();
        formAnswers.setId(SequenceUtils.getLongSequence());
        formAnswers.setAnswers(certDto.getFormAnswers());
        formAnswers.setUserId(certDto.getUserId());
        formAnswers.setRecordId(certDto.getChangeId());
        formAnswers.setFormId(certAudit.getFormId());
        formAnswers.setShId(certDto.getShId());
        formAnswers.setCreateTime(new Date());
        formAnswers.setUpdateTime(new Date());
        return formAnswers;
    }

    private boolean isMemberCert(ZpCert cert, Integer shId) {
        GlobalConfigBo chamberSetting = chamberConfigReadSpi.getGlobalConfig(shId);
        return cert.getId().equals(chamberSetting.getDefaultCompanyCert()) || cert.getId().equals(chamberSetting.getDefaultPersonalCert());
    }

    private void publishOfferBindIfPresent(MemberCertDto certDto, Long mcId) {
        if (certDto.getOfferId() != null && certDto.getOfferId() > 0) {
            applicationContext.publishEvent(new MemberCertOfferBindEvent(certDto.getShId(), certDto.getOfferId(), mcId));
        }
    }

    private boolean isDefaultClassHourCert(MemberCertDto certDto) {
        GlobalConfigBo config = chamberConfigReadSpi.getGlobalConfig(certDto.getShId());
        Integer defaultClassHourCert = config == null ? null : config.getDefaultClassHourCert();
        return defaultClassHourCert != null && defaultClassHourCert.equals(certDto.getCertId());
    }

    private void requireClassHourIdsForDefaultCert(MemberCertDto certDto) {
        if (!isDefaultClassHourCert(certDto)) {
            return;
        }
        AssertUtils.error(CollUtil.isEmpty(certDto.getClassHourIds()), "请选择学时记录");
    }

    private void bindClassHoursIfPresent(MemberCertDto certDto, ZpMemberCert memberCert, CertClassHourApplyBo classHourApply) {
        if (CollUtil.isEmpty(certDto.getClassHourIds())) {
            return;
        }
        AssertUtils.error(!isDefaultClassHourCert(certDto), "当前证书不支持绑定学时记录");
        AssertUtils.error(classHourApply == null, "请选择学时记录");
        Long userId = resolveClassHourUserId(certDto, memberCert);
        AssertUtils.error(userId == null || userId == 0L, "请选择证书所属用户");
        // 占用条件带学时类型/年度，防止校验通过后学时被改导致证书口径错乱
        certClassHourBindSpi.bindClassHours(certDto.getShId(), userId, memberCert.getId(), certDto.getClassHourIds(), classHourApply.getClassHourType(), classHourApply.getClassHourYear());
    }

    /**
     * 学时证书申请：一次查询解析所选学时并校验（仅继续教育、年度非空且唯一）。
     * 非学时证书或未选学时时返回 null；校验失败直接抛业务异常，调用方保证在占用之前执行。
     */
    private CertClassHourApplyBo resolveClassHourApply(MemberCertDto certDto, ZpMemberCert memberCert) {
        if (CollUtil.isEmpty(certDto.getClassHourIds())) {
            return null;
        }
        AssertUtils.error(!isDefaultClassHourCert(certDto), "当前证书不支持绑定学时记录");
        Long userId = resolveClassHourUserId(certDto, memberCert);
        AssertUtils.error(userId == null || userId == 0L, "请选择证书所属用户");
        return certClassHourBindSpi.resolveApplyClassHours(certDto.getShId(), userId, certDto.getClassHourIds(), memberCert == null ? null : memberCert.getId());
    }

    /**
     * 证书表单含学时字段时按本次申请结果写入：累计学时、学时年度、学时类型（需在证书设置中添加字段）。
     * 模板字段一次取全，三个学时字段共用，避免每个字段各查一次库。
     */
    private void appendClassHourFieldsIfPresent(MemberCertDto certDto, ZpCert cert, List<FormFieldBo> results, CertClassHourApplyBo classHourApply) {
        if (classHourApply == null || cert == null || cert.getFormId() == null) {
            return;
        }
        // 一次取全量模板字段（不过滤 on_show，与原有 getFieldByProperty 口径一致），三个学时字段共用
        List<XhyFormField> formFields = formService.getFields(certDto.getShId(), cert.getFormId(), false);
        if (CollUtil.isEmpty(formFields)) {
            return;
        }
        Map<String, XhyFormField> fieldMap = formFields.stream().filter(field -> StringUtils.isNotBlank(field.getFieldProperty())).collect(Collectors.toMap(XhyFormField::getFieldProperty, field -> field, (a, b) -> a));
        if (classHourApply.getTotalClassHours() != null && classHourApply.getTotalClassHours().compareTo(BigDecimal.ZERO) > 0) {
            String total = classHourApply.getTotalClassHours().stripTrailingZeros().toPlainString();
            appendCertFieldIfPresent(results, fieldMap.get(TOTAL_CLASS_HOURS_PROPERTY), total);
        }
        if (classHourApply.getClassHourYear() != null) {
            appendCertFieldIfPresent(results, fieldMap.get(CLASS_HOUR_YEAR_PROPERTY), String.valueOf(classHourApply.getClassHourYear()));
        }
        if (StringUtils.isNotBlank(classHourApply.getClassHourTypeName())) {
            appendCertFieldIfPresent(results, fieldMap.get(CLASS_HOUR_TYPE_PROPERTY), classHourApply.getClassHourTypeName());
        }
    }

    /**
     * 证书表单存在指定字段时写入答案；formField 为空说明协会没在证书设置里加该字段，跳过。
     */
    private void appendCertFieldIfPresent(List<FormFieldBo> results, XhyFormField formField, String answer) {
        if (formField == null) {
            return;
        }
        String fieldProperty = formField.getFieldProperty();
        FormFieldBo existing = results.stream().filter(e -> fieldProperty.equals(e.getFieldProperty())).findAny().orElse(null);
        if (existing != null) {
            existing.setAnswerItems(Collections.singletonList(new FormAnswerItem(answer)));
            return;
        }
        FormFieldBo fieldBo = formField.trans2Bo();
        fieldBo.setAnswerItems(Collections.singletonList(new FormAnswerItem(answer)));
        results.add(fieldBo);
    }

    private Long resolveClassHourUserId(MemberCertDto certDto, ZpMemberCert memberCert) {
        // 与 applyMemberCertFormFields 的证书所属取值保持一致：操作人(uploadUser)优先，其次显式 userId
        Long userId = certDto.getUploadUser();
        if (userId == null || userId == 0L) {
            userId = certDto.getUserId();
        }
        if ((userId == null || userId == 0L) && memberCert != null) {
            userId = memberCert.getUserId();
        }
        return userId;
    }

    private void fieldMapping(ZpMemberCert memberCert, List<FormFieldBo> fieldBos) {
        Map<String, String> fieldMap = fieldBos.stream().filter(e -> StringUtils.isNotBlank(e.getFieldProperty())).collect(Collectors.toMap(FormFieldBo::getFieldProperty, FormFieldBo::getAnswer, (a, b) -> a));
        ReflectUtils.setProps(fieldMap, memberCert);
        FormFieldBo levelPermit = fieldBos.stream().filter(e -> CERT_LEVEL.getFieldProperty().equals(e.getFieldProperty())).findAny().orElse(null);
        //映射证书等级值
        if (levelPermit != null) {
            levelPermit.getOption().stream().filter(e -> e.getV() != null).filter(e -> e.getT().equals(levelPermit.getAnswer())).findAny().ifPresent(e -> memberCert.setCertLevel(e.getV().intValue()));
        }
        //记录经纬度
        addOrUpdateMemberCertAttach(memberCert);
        //没有指定过期时间 设置默认过期时间
        if (memberCert.getExpireTime() == null) {
            FormFieldBo expireTimeField = setDefaultValidPeriod(memberCert);
            if (expireTimeField != null) {
                fieldBos.add(expireTimeField);
            }
        }
    }

    private FormFieldBo setDefaultValidPeriod(ZpMemberCert memberCert) {
        ZpCert cert = certMapper.selectByPrimaryKey(memberCert.getCertId());
        //证书模板存在默认有效期限
        if (cert == null || cert.getValidPeriod() == null) {
            return null;
        }
        DateTime expireTime = DateUtil.offset(DateUtil.beginOfDay(new Date()), DateField.DAY_OF_YEAR, cert.getValidPeriod());
        memberCert.setExpireTime(expireTime);
        //添加表单信息
        if (expireTime != null) {
            XhyFormField field = formService.getFieldByProperty(cert.getShId(), cert.getFormId(), "expireTime");
            FormFieldBo fieldBo = field.trans2Bo();
            fieldBo.setAnswerItems(Collections.singletonList(new FormAnswerItem(DateUtil.formatDate(expireTime))));
            return fieldBo;
        }
        return null;
    }

    public void addOrUpdateMemberCertAttach(ZpMemberCert memberCert) {
        if (StringUtils.isBlank(memberCert.getWorkPlace())) {
            return;
        }
        ZpMemberCertAttach exist = memberCertAttachMapper.selectByPrimaryKey(memberCert.getId());
        String[] geoInfo = TencentGeoUtil.getGeoCodeByAddress(memberCert.getWorkPlace());
        if (exist != null) {
            exist.setLongitude(geoInfo[0]);
            exist.setLatitude(geoInfo[1]);
            exist.setRegionCode(geoInfo[2]);
            exist.setUpdateTime(new Date());
            memberCertAttachMapper.updateByPrimaryKeySelective(exist);
        } else {
            exist = new ZpMemberCertAttach();
            exist.setId(memberCert.getId());
            exist.setLongitude(geoInfo[0]);
            exist.setShId(memberCert.getShId());
            exist.setLatitude(geoInfo[1]);
            exist.setRegionCode(geoInfo[2]);
            exist.setCreateTime(new Date());
            exist.setUpdateTime(new Date());
            exist.setShId(memberCert.getShId());
            memberCertAttachMapper.insertSelective(exist);
        }
    }

    private void checkMemberCertOnlyOne(ZpMemberCert memberCert, ZpCert cert) {
        if (!cert.getIsOnlyOne()) {
            return;
        }
        //企业证书 单位名称唯一
        if (cert.getType() == 1) {
            String companyName = memberCert.getCompanyName();
            if (StringUtils.isBlank(companyName)) {
                throw new ValidateException("单位名称必填！");
            }
            ZpMemberCert exist = getMemberCertByCompanyName(cert.getId(), memberCert.getCompanyName(), memberCert.getId());
            if (exist != null) {
                log.error("======证书单位名称冲突，id：{}", exist.getId());
                throw new ValidateException("证书单位名称已存在！");
            }
        } else {
            String idCard = memberCert.getIdCard();
            if (StringUtils.isBlank(idCard)) {
                throw new ValidateException("身份证号码必填！");
            }
            ZpMemberCert exist = getMemberCertByIdCard(cert.getId(), idCard, memberCert.getId());
            if (exist != null) {
                log.error("======证书身份证号码冲突，id：{}", exist.getId());
                throw new ValidateException("证书身份证号码已存在！");
            }
        }
    }

    /**
     * 新申请校验：同一申请人同一证书只能有一条申请中记录（与 isOnlyOne 主体唯一性无关）。
     */
    private void checkPendingCertApply(MemberCertDto certDto) {
        Long uploadUser = certDto.getUploadUser();
        if (uploadUser == null || uploadUser == 0L) {
            return;
        }
        ZPExample example = new ZPExample(ZpMemberCert.class);
        example.or().andEqualTo("shId", certDto.getShId()).andEqualTo("certId", certDto.getCertId()).andEqualTo("uploadUser", uploadUser).andEqualTo("auditStatus", 0).andEqualTo("deleted", 0);
        ZpMemberCert exist = memberCertMapper.selectByExampleLimitOne(example);
        if (exist != null) {
            throw new ValidateException("该证书已有进行中的申请，请勿重复申请！");
        }
    }

    private ZpMemberCert getMemberCertByIdCard(Integer certId, String idCard, Long memberCertId) {
        ZPExample example = new ZPExample(ZpMemberCert.class);
        Example.Criteria criteria = example.or().andEqualTo("certId", certId).andEqualTo("idCard", idCard).andEqualTo("auditStatus", 1).andEqualTo("deleted", 0);
        if (memberCertId != null) {
            criteria.andNotEqualTo("id", memberCertId);
        }
        return memberCertMapper.selectByExampleLimitOne(example);
    }

    private ZpMemberCert getMemberCertByCompanyName(Integer certId, String companyName, Long memberCertId) {
        ZPExample example = new ZPExample(ZpMemberCert.class);
        Example.Criteria criteria = example.or().andEqualTo("certId", certId).andEqualTo("companyName", companyName).andEqualTo("auditStatus", 1).andEqualTo("deleted", 0);
        if (memberCertId != null) {
            criteria.andNotEqualTo("id", memberCertId);
        }
        return memberCertMapper.selectByExampleLimitOne(example);
    }

    private void insertMemberCert(ZpMemberCert memberCert, ZpCert cert) {
        Integer shId = memberCert.getShId();
        String certNo = memberCert.getCertNo();
        if (CommonUtil.isNotBlank(certNo)) {
            ZpMemberCert exist = getMemberCertByCertNo(shId, certNo, null, cert.getId());
            //如果证书编号存在，则覆盖
            if (!cert.getIsOnlyOne() && exist != null) {
                throw new ValidateException("保存失败，证书编号已存在！");
            }
        }
        memberCertMapper.insertSelective(memberCert);
    }

    private ZpMemberCert getMemberCertByCertNo(Integer shId, String certNo, Long mcId, Integer certId) {
        ZPExample example = new ZPExample(ZpMemberCert.class);
        Example.Criteria criteria = example.or().andEqualTo("shId", shId).andEqualTo("certNo", certNo).andEqualTo("certId", certId).andEqualTo("auditStatus", 1).andEqualTo("deleted", 0);
        if (mcId != null) {
            criteria.andNotEqualTo("id", mcId);
        }
        return memberCertMapper.selectByExampleLimitOne(example);
    }

    private XhyCertChangeResult getResultsByMccId(Long mccId) {
        ZPExample example = new ZPExample(XhyCertChangeResult.class);
        example.or().andEqualTo("certChangeId", mccId).andEqualTo("deleted", 0);
        return certChangeResultMapper.selectByExampleLimitOne(example);
    }

    private ZpCert getCertByIdAndShId(Integer certId, Integer shId) {
        if (certId == null || shId == null) {
            return null;
        }
        return certMapper.selectByPrimaryKeyWithTenant(certId, shId);
    }

    private UserBo toUserBo(XhyUser user) {
        if (user == null) {
            return null;
        }
        UserBo bo = new UserBo();
        BeanUtils.copyProperties(user, bo);
        return bo;
    }
}
