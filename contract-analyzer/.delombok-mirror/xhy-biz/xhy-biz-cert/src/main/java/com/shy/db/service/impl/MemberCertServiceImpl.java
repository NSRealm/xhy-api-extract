package com.shy.db.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.core.exceptions.ValidateException;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.shy.common.bo.ChamberBo;
import com.shy.common.bo.UserBo;
import com.shy.common.bo.FormAnswerItem;
import com.shy.common.bo.FormFieldBo;
import com.shy.common.bo.GlobalConfigBo;
import com.shy.common.bo.LoginBo;
import com.shy.common.dto.CertLevelInfo;
import com.shy.common.dto.GlobalCertConfig;
import com.shy.common.dto.MemberFullInfoDto;
import com.shy.common.dto.bizForm.MemberFormDto;
import com.shy.common.enums.Constants;
import com.shy.common.enums.GenderEnum;
import com.shy.common.event.ExpertCertMcRelinkEvent;
import com.shy.common.event.MemberCertMcRelinkEvent;
import com.shy.common.entity.FormOption;
import com.shy.common.entity.RegionInfo;
import com.shy.common.event.MemberCertBatchBindEvent;
import com.shy.common.event.MemberCertLogicDeleteEvent;
import com.shy.common.exception.NeedLoginException;
import com.shy.common.exception.NoAuthorityException;
import com.shy.common.util.*;
import com.shy.db.bo.MemberCertMemberSyncBo;
import com.shy.db.dto.MemberCertDto;
import com.shy.db.entity.XhyMemberCertChange;
import com.shy.common.event.MemberCertBatchNoticeEvent;
import com.shy.common.event.MemberCertDeleteEvent;
import com.shy.common.event.MemberCertOfferBatchBindEvent;
import com.shy.common.vo.SearchFieldVo;
import com.shy.db.bo.BatchCreateCertBo;
import com.shy.db.bo.BatchCreateCertResultBo;
import com.shy.common.dto.BusinessCardConfigDto;
import com.shy.db.bo.EffectiveDefaultCertBo;
import com.shy.db.bo.MemberDefaultCertBo;
import com.shy.db.bo.UpdateMemberCertStatBo;
import com.shy.db.entity.XhyGlobalConfig;
import com.shy.db.dao.ZpCertMapper;
import com.shy.db.dao.ZpMemberCertAttachMapper;
import com.shy.db.dao.ZpMemberCertMapper;
import com.shy.db.dto.CertWithFields;
import com.shy.db.entity.XhyFormAnswer;
import com.shy.db.entity.XhyFormField;
import com.shy.db.entity.XhyGlobalFormConfig;
import com.shy.db.entity.ZpCert;
import com.shy.db.entity.ZpCertPage;
import com.shy.db.entity.ZpCertPageContent;
import com.shy.db.entity.ZpMemberCert;
import com.shy.db.entity.ZpMemberCertAttach;
import com.shy.db.enums.CertAutoGenTaskSourceEnum;
import com.shy.db.service.*;
import com.shy.db.service.UserService;
import com.shy.db.service.support.MemberCertImgWriteSupport;
import com.shy.db.entity.XhyUser;
import com.shy.db.spi.member.MemberUserSpi;
import com.shy.db.spi.cert.CertNoGenerateSpi;
import com.shy.db.spi.chamber.ChamberConfigReadSpi;
import com.shy.db.spi.chamber.ChamberReadSpi;
import com.shy.db.spi.login.LoginReadSpi;
import com.shy.db.spi.practitioner.PractitionerReadSpi;
import com.shy.db.util.ZPExample;
import com.shy.db.vo.DefaultCertVo;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.transaction.support.TransactionTemplate;
import tk.mybatis.mapper.entity.Example;
import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import static com.shy.common.enums.StaticFieldPool.*;
import static java.util.stream.Collectors.groupingBy;

@Service
public class MemberCertServiceImpl implements MemberCertService {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(MemberCertServiceImpl.class);
    /**
     * 从业机构类型名称字段 property（单位证书可选特殊字段）
     */
    private static final String PRACTITIONER_TYPE_NAME_FIELD = "practitionerTypeName";
    @Resource
    private ZpMemberCertMapper memberCertMapper;
    // 证书图片落库改走 mapper-only 写支撑：原 CertAutoGenServiceImpl 生成图后反向注入本服务，与本类
    // 反向依赖 CertAutoGenService 互注成环（#4049 环1）；本类的 saveCertImg 保留签名转发，写路径不变
    @Autowired
    private MemberCertImgWriteSupport memberCertImgWriteSupport;
    @Resource
    private ZpCertMapper certMapper;
    @Resource
    private ZpMemberCertAttachMapper memberCertAttachMapper;
    @Autowired
    private FormService formService;
    @Autowired
    private CertAuditService certAuditService;
    @Autowired
    private CertTemplateService certTemplateService;
    @Autowired
    private RegionService regionService;
    @Autowired
    private ApplicationContext applicationContext;
    @Autowired
    private CertAutoGenService certAutoGenService;
    @Autowired
    private TransactionTemplate transactionTemplate;
    @Resource
    private CertNoGenerateSpi certNoGenerateSpi;
    @Resource
    private ChamberReadSpi chamberReadSpi;
    @Resource
    private ChamberConfigReadSpi chamberConfigReadSpi;
    @Autowired
    private ChamberConfigService chamberConfigService;
    // 原为 @Lazy 断环：证书→登录 反向会经 积分→专家→从业→证书 绕回本服务；#4049 批4 把 LoginReadSpiImpl
    // 改薄成只依赖 LoginQuerySupport 后该环已断，本注入点不再需要 @Lazy（保持 eager 也不会闭环）
    @Resource
    private LoginReadSpi loginReadSpi;
    @Resource
    private PractitionerReadSpi practitionerReadSpi;
    @Resource
    private UserService userService;
    @Resource
    private MemberUserSpi memberUserSpi;
    @Resource
    private MemberCertLifecycleSupport memberCertLifecycleSupport;
    @Autowired
    private WxQrCodeUtil wxQrCodeUtil;
    @Autowired
    private RedisUtil redisUtil;

    @Override
    public ZpMemberCert getMemberCertByMcId(Long mcId) {
        return memberCertMapper.selectByPrimaryKey(mcId);
    }

    @Override
    public List<ZpMemberCert> getMemberCertsByIds(Integer shId, List<Long> mcIds, List<Long> hiddenMemberCert) {
        if (mcIds.isEmpty()) {
            return new ArrayList<>(0);
        }
        ZPExample example = new ZPExample(ZpMemberCert.class);
        Example.Criteria criteria = example.or().andIn("id", mcIds).andEqualTo("deleted", 0).andEqualTo("shId", shId).andEqualTo("awardStatus", 1).andEqualTo("invalid", 0).andEqualTo("online", 1).andEqualTo("auditStatus", 1);
        if (CollUtil.isNotEmpty(hiddenMemberCert)) {
            criteria.andNotIn("id", hiddenMemberCert);
        }
        return memberCertMapper.selectByExample(example);
    }

    @Override
    public List<ZpMemberCert> getMemberCertsByCertId(Integer shId, Integer certId) {
        if (certId == null) {
            return new ArrayList<>();
        }
        ZPExample example = new ZPExample(ZpMemberCert.class);
        example.and().andEqualTo("certId", certId).andEqualTo("shId", shId).andEqualTo("auditStatus", 1).andEqualTo("deleted", false);
        return memberCertMapper.selectByExample(example);
    }

    @Override
    public List<ZpMemberCert> getMemberCertsByUserId(Integer shId, Long userId, List<Integer> certIds, String certNo, String username) {
        ZPExample example = new ZPExample(ZpMemberCert.class);
        example.or().andEqualTo("shId", shId).andEqualTo("deleted", 0).andEqualTo("online", 1).andEqualTo("awardStatus", 1).andEqualTo("invalid", 0).andEqualTo("userId", userId).andIn("certId", certIds);
        if (StringUtils.isNotBlank(certNo)) {
            example.and().andLike("certNo", "%" + certNo + "%");
        }
        if (StringUtils.isNotBlank(username)) {
            example.and().andLike("username", "%" + username + "%");
        }
        example.setOrderByClause("award_time desc,id desc");
        return memberCertMapper.selectByExample(example);
    }

    @Override
    public List<ZpMemberCert> getPendingCertsByUserId(Integer shId, Long userId) {
        ZPExample example = new ZPExample(ZpMemberCert.class);
        // 申请中(0)/已退回(-1) 均未颁发(awardStatus=0)；已颁发证书的变更审核走 awardStatus=1 的列表，不在这里
        example.or().andEqualTo("shId", shId).andEqualTo("deleted", 0).andEqualTo("invalid", 0).andEqualTo("awardStatus", 0).andEqualTo("userId", userId).andIn("auditStatus", Arrays.asList(0, -1));
        example.setOrderByClause("create_time desc,id desc");
        return memberCertMapper.selectByExample(example);
    }

    @Override
    public List<ZpMemberCert> getMemberCertsByCompanyId(Integer shId, Long companyId, List<Integer> certIds) {
        ZPExample example = new ZPExample(ZpMemberCert.class);
        example.or().andEqualTo("shId", shId).andEqualTo("deleted", 0).andEqualTo("online", 1).andEqualTo("awardStatus", 1).andEqualTo("invalid", 0).andEqualTo("companyId", companyId).andIn("certId", certIds);
        example.setOrderByClause("award_time desc,id desc");
        return memberCertMapper.selectByExample(example);
    }

    @Override
    public List<ZpMemberCert> getMemberCardPersonalCert(Integer shId, Long userId) {
        List<ZpMemberCert> memberCerts = new ArrayList<>();
        XhyGlobalConfig globalConfig = chamberConfigService.getGlobalConfig(shId);
        if (globalConfig != null && globalConfig.getBusinessCardConfig() != null) {
            BusinessCardConfigDto businessCardConfig = globalConfig.getBusinessCardConfig();
            if (CollUtil.isNotEmpty(businessCardConfig.getpersonalRelativeCertList())) {
                memberCerts = getMemberCertsByUserId(shId, userId, businessCardConfig.getpersonalRelativeCertList(), null, null);
            }
        }
        return memberCerts;
    }

    @Override
    public List<ZpMemberCert> getMemberCardCompanyCert(Integer shId, Long companyId) {
        List<ZpMemberCert> memberCerts = new ArrayList<>();
        XhyGlobalConfig globalConfig = chamberConfigService.getGlobalConfig(shId);
        if (globalConfig != null && globalConfig.getBusinessCardConfig() != null) {
            BusinessCardConfigDto businessCardConfig = globalConfig.getBusinessCardConfig();
            if (CollUtil.isNotEmpty(businessCardConfig.getcompanyRelativeCertList())) {
                memberCerts = getMemberCertsByCompanyId(shId, companyId, businessCardConfig.getcompanyRelativeCertList());
            }
        }
        return memberCerts;
    }

    @Override
    public MemberDefaultCertBo getMemberDefaultCerts(Integer shId) {
        XhyGlobalConfig globalConfig = chamberConfigService.getGlobalConfig(shId);
        MemberDefaultCertBo bo = new MemberDefaultCertBo();
        if (globalConfig != null) {
            bo.setDefaultPersonalCert(globalConfig.getDefaultPersonalCert());
            bo.setDefaultCompanyCert(globalConfig.getDefaultCompanyCert());
            bo.setDefaultExpertCert(globalConfig.getDefaultExpertCert());
        }
        return bo;
    }

    @Override
    public DefaultCertVo getDefaultCert(Integer shId) {
        XhyGlobalConfig globalConfig = chamberConfigService.getGlobalConfig(shId);
        Integer defaultPersonalCert = globalConfig.getDefaultPersonalCert();
        Integer defaultCompanyCert = globalConfig.getDefaultCompanyCert();
        Integer defaultExpertCert = globalConfig.getDefaultExpertCert();
        Integer defaultOfferCert = globalConfig.getDefaultOfferCert();
        Integer defaultClassHourCert = globalConfig.getDefaultClassHourCert();
        DefaultCertVo defaultCertVo = new DefaultCertVo();
        defaultCertVo.setDefaultCompanyCert(defaultCompanyCert);
        defaultCertVo.setDefaultPersonalCert(defaultPersonalCert);
        defaultCertVo.setDefaultExpertCert(defaultExpertCert);
        defaultCertVo.setDefaultOfferCert(defaultOfferCert);
        defaultCertVo.setDefaultClassHourCert(defaultClassHourCert);
        if (defaultPersonalCert != null) {
            ZpCert personalCert = certTemplateService.getCertById(defaultPersonalCert);
            if (personalCert != null) {
                defaultCertVo.setDefaultPersonalCertName(personalCert.getCertName());
            }
        }
        if (defaultCompanyCert != null) {
            ZpCert companyCert = certTemplateService.getCertById(defaultCompanyCert);
            if (companyCert != null) {
                defaultCertVo.setDefaultCompanyCertName(companyCert.getCertName());
            }
        }
        if (defaultExpertCert != null) {
            ZpCert expertCert = certTemplateService.getCertById(defaultExpertCert);
            if (expertCert != null) {
                defaultCertVo.setDefaultExpertCertName(expertCert.getCertName());
            }
        }
        if (defaultOfferCert != null) {
            ZpCert offerCert = certTemplateService.getCertById(defaultOfferCert);
            if (offerCert != null) {
                defaultCertVo.setDefaultOfferCertName(offerCert.getCertName());
            }
        }
        if (defaultClassHourCert != null) {
            ZpCert classHourCert = certTemplateService.getCertById(defaultClassHourCert);
            if (classHourCert != null) {
                defaultCertVo.setDefaultClassHourCertName(classHourCert.getCertName());
            }
        }
        defaultCertVo.setOweFeeDisplay(globalConfig.getCertConfig() != null && globalConfig.getCertConfig().isOweFeeDisplay());
        defaultCertVo.setExpiredAutoOffline(globalConfig.getCertConfig() != null && globalConfig.getCertConfig().isExpiredAutoOffline());
        return defaultCertVo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateDefaultCert(DefaultCertVo defaultCertVo) {
        XhyGlobalConfig globalConfig = chamberConfigService.getGlobalConfig(defaultCertVo.getShId());
        if (!Objects.equals(defaultCertVo.getDefaultPersonalCert(), globalConfig.getDefaultPersonalCert())) {
            List<ZpMemberCert> personals = getMemberCertsByCertId(defaultCertVo.getShId(), defaultCertVo.getDefaultPersonalCert());
            List<MemberCertMcRelinkEvent.McLink> links = personals.stream().filter(e -> e.getUserId() != null && e.getUserId() > 0).map(e -> new MemberCertMcRelinkEvent.McLink(e.getUserId(), null, e.getId())).collect(Collectors.toList());
            applicationContext.publishEvent(new MemberCertMcRelinkEvent(defaultCertVo.getShId(), 1, links));
        }
        if (!Objects.equals(defaultCertVo.getDefaultOfferCert(), globalConfig.getDefaultOfferCert())) {
            List<ZpMemberCert> offers = getMemberCertsByCertId(defaultCertVo.getShId(), defaultCertVo.getDefaultOfferCert());
            List<MemberCertMcRelinkEvent.McLink> links = offers.stream().filter(e -> e.getUserId() != null && e.getUserId() > 0).map(e -> new MemberCertMcRelinkEvent.McLink(e.getUserId(), null, e.getId())).collect(Collectors.toList());
            applicationContext.publishEvent(new MemberCertMcRelinkEvent(defaultCertVo.getShId(), 4, links));
        }
        if (!Objects.equals(defaultCertVo.getDefaultCompanyCert(), globalConfig.getDefaultCompanyCert())) {
            List<ZpMemberCert> companyMcs = getMemberCertsByCertId(defaultCertVo.getShId(), defaultCertVo.getDefaultCompanyCert());
            List<MemberCertMcRelinkEvent.McLink> links = companyMcs.stream().filter(e -> e.getCompanyId() != null && e.getCompanyId() > 0).map(e -> new MemberCertMcRelinkEvent.McLink(null, e.getCompanyId(), e.getId())).collect(Collectors.toList());
            applicationContext.publishEvent(new MemberCertMcRelinkEvent(defaultCertVo.getShId(), 2, links));
        }
        if (!Objects.equals(defaultCertVo.getDefaultExpertCert(), globalConfig.getDefaultExpertCert())) {
            List<ZpMemberCert> expertMcs = getMemberCertsByCertId(defaultCertVo.getShId(), defaultCertVo.getDefaultExpertCert());
            List<ExpertCertMcRelinkEvent.McUserLink> links = expertMcs.stream().filter(e -> e.getUserId() != null && e.getUserId() > 0).map(e -> new ExpertCertMcRelinkEvent.McUserLink(e.getUserId(), e.getId())).collect(Collectors.toList());
            applicationContext.publishEvent(new ExpertCertMcRelinkEvent(defaultCertVo.getShId(), links));
        }
        globalConfig.setDefaultPersonalCert(defaultCertVo.getDefaultPersonalCert());
        globalConfig.setDefaultCompanyCert(defaultCertVo.getDefaultCompanyCert());
        globalConfig.setDefaultExpertCert(defaultCertVo.getDefaultExpertCert());
        globalConfig.setDefaultOfferCert(defaultCertVo.getDefaultOfferCert());
        globalConfig.setDefaultClassHourCert(defaultCertVo.getDefaultClassHourCert());
        GlobalCertConfig certConfig = new GlobalCertConfig();
        certConfig.setOweFeeDisplay(defaultCertVo.getOweFeeDisplay());
        certConfig.setExpiredAutoOffline(defaultCertVo.getExpiredAutoOffline());
        globalConfig.setCertConfig(certConfig);
        chamberConfigService.updateGlobalConfigWithNull(globalConfig);
    }

    @Override
    public Long autoGeneratedCert(Integer shId, MemberFullInfoDto memberFormInfo) {
        DefaultCertVo defaultCert = getDefaultCert(shId);
        MemberFormDto memberFormDto = memberFormInfo.getMember();
        Integer memberType = memberFormDto.getMemberType();
        ZpMemberCert memberCert = new ZpMemberCert();
        if (memberType == 1) {
            Integer defaultPersonalCert = memberFormInfo.getLinkId() == 0 ? defaultCert.getDefaultPersonalCert() : defaultCert.getDefaultOfferCert();
            if (defaultPersonalCert == null) {
                return null;
            }
            memberCert.setCertId(defaultPersonalCert);
        } else if (memberType == 2) {
            Integer defaultCompanyCert = defaultCert.getDefaultCompanyCert();
            if (defaultCompanyCert == null) {
                return null;
            }
            memberCert.setCertId(defaultCompanyCert);
        }
        List<FormFieldBo> results = mappingResults4AutoGeneratedCert(memberFormInfo, memberCert.getCertId());
        FormFieldBo requiredEmpty = results.stream().filter(e -> e.getRequired() && StringUtils.isBlank(e.getAnswer())).findAny().orElse(null);
        Date now = new Date();
        ChamberBo chamber = chamberReadSpi.getById(shId);
        AssertUtils.error(chamber == null, "协会数据错误！");
        memberCert.setShId(memberFormInfo.getShId());
        memberCert.setUserId(memberFormInfo.getUser().getUserId());
        memberCert.setCreateTime(now);
        memberCert.setCompanyId(memberFormInfo.getCompany().getCompanyId());
        memberCert.setCertNo(memberFormDto.getMemberNo());
        memberCert.setAwardStatus(requiredEmpty != null ? 0 : 1);
        memberCert.setUpdateTime(now);
        memberCert.setId(SequenceUtils.getLongSequence());
        memberCert.setQrCode(genQrCode(chamber, memberCert.getId()));
        transactionTemplate.executeWithoutResult(e -> {
            applyMemberCertFormFields(results, memberCert, now);
            memberCertMapper.insertSelective(memberCert);
            certAutoGenService.certAutoGenerateImg(memberFormInfo.getShId(), memberCert.getCertId(), Collections.singletonList(memberCert));
        });
        redisUtil.batchDel(Constants.MC_COUNT + memberCert.getShId() + ":*");
        return memberCert.getId();
    }

    private List<FormFieldBo> mappingResults4AutoGeneratedCert(MemberFullInfoDto memberFormInfo, Integer certId) {
        ZpCert cert = certMapper.selectByPrimaryKey(certId);
        List<XhyFormField> fieldList = formService.getFields(cert.getShId(), cert.getFormId(), false);
        ChamberBo chamber = chamberReadSpi.getById(memberFormInfo.getShId());
        AssertUtils.error(chamber == null, "协会数据错误！");
        Map<String, List<FormAnswerItem>> ansMap = Stream.of(memberFormInfo.getMember().getFormAnswers(), memberFormInfo.getCompany().getFormAnswers(), memberFormInfo.getUser().getFormAnswers()).filter(Objects::nonNull).flatMap(Collection::stream).collect(Collectors.toMap(FormFieldBo::getAnswerMapKey, FormFieldBo::getAnswerItems, FunctionUtils.mapMerge()));
        // 从业机构类型名称：仅单位会员自动发证时按 companyId 取该单位已审核从业机构类型名（英文逗号、去重）
        Long companyId = memberFormInfo.getCompany().getCompanyId();
        String practitionerTypeName = null;
        boolean companyMember = Objects.equals(memberFormInfo.getMember().getMemberType(), 2) && companyId != null;
        if (companyMember && fieldList.stream().anyMatch(e -> PRACTITIONER_TYPE_NAME_FIELD.equals(e.getFieldProperty()))) {
            practitionerTypeName = practitionerReadSpi.getCompanyApprovedPractitionerTypeNames(memberFormInfo.getShId(), Collections.singletonList(companyId)).get(companyId);
        }
        List<FormFieldBo> certPermitBoList = new ArrayList<>();
        // 发证日期取值与所有发证链路统一（模板默认值 → 会员入会时间 → 发证当天），循环外只算一次
        Date awardDate = certTemplateService.resolveAwardDate(fieldList.stream().map(XhyFormField::trans2Bo).collect(Collectors.toList()), memberFormInfo.getMember().getJoinTime(), new Date());
        for (XhyFormField formField : fieldList) {
            FormFieldBo fieldBo = new FormFieldBo();
            BeanUtils.copyProperties(formField, fieldBo);
            String fieldProperty = fieldBo.getFieldProperty();
            List<FormAnswerItem> answer = ansMap.get(fieldBo.getAnswerMapKey());
            if (answer == null && StringUtils.isNotBlank(fieldBo.getDefaultValue())) {
                answer = Collections.singletonList(new FormAnswerItem(fieldBo.getDefaultValue()));
            }
            if (AWARD_SOURCE.getFieldProperty().equals(fieldProperty)) {
                answer = Collections.singletonList(new FormAnswerItem(chamber.getName()));
            } else if (AWARD_TIME.getFieldProperty().equals(fieldProperty)) {
                answer = Collections.singletonList(new FormAnswerItem(DateUtil.format(awardDate, "yyyy-MM-dd")));
            } else if (CERT_NO.getFieldProperty().equals(fieldProperty)) {
                answer = Collections.singletonList(new FormAnswerItem(memberFormInfo.getMember().getMemberNo()));
            } else if (EXPIRE_TIME.getFieldProperty().equals(fieldProperty)) {
                String expireTime = DateUtil.format(memberFormInfo.getMember().getPayedTo(), "yyyy-MM-dd");
                answer = Collections.singletonList(new FormAnswerItem(expireTime));
            } else if (PRACTITIONER_TYPE_NAME_FIELD.equals(fieldProperty) && StringUtils.isNotBlank(practitionerTypeName)) {
                // 从业机构类型名称：有值才回填，无关联从业机构类型时留空不挡发证
                answer = Collections.singletonList(new FormAnswerItem(practitionerTypeName));
            }
            fieldBo.setAnswerItems(answer);
            certPermitBoList.add(fieldBo);
        }
        return certPermitBoList;
    }

    @Override
    public List<ZpMemberCert> getMemberCertsForWxCertCenter(Integer shId, String keyword, Integer classificationId, Integer page, Integer size, Integer certId, List<Long> hiddenMemberCert) {
        List<ZpCert> certs = certTemplateService.certList(shId, null, null, classificationId);
        if (certs.isEmpty()) {
            return new ArrayList<>();
        }
        List<Integer> certIds = certs.stream().map(ZpCert::getId).collect(Collectors.toList());
        PageHelper.startPage(page, size);
        ZPExample example = new ZPExample(ZpMemberCert.class);
        Example.Criteria criteria = example.or().andEqualTo("shId", shId).andEqualTo("auditStatus", 1).andEqualTo("awardStatus", 1).andEqualTo("invalid", 0).andEqualTo("online", 1).andEqualTo("deleted", 0).andNotEqualTo("certImg", "");
        if (StringUtils.isNotBlank(keyword)) {
            Example.Criteria criteria1 = example.and().andLike("username", "%" + keyword + "%").orLike("companyName", "%" + keyword + "%");
            example.and(criteria1);
        }
        if (CollUtil.isNotEmpty(hiddenMemberCert)) {
            criteria.andNotIn("id", hiddenMemberCert);
        }
        if (certId != null) {
            criteria.andEqualTo("certId", certId);
        } else {
            criteria.andIn("certId", certIds);
        }
        example.setOrderByClause("award_time desc,id desc");
        List<ZpMemberCert> memberCerts = memberCertMapper.selectByExample(example);
        setCertName(memberCerts);
        return memberCerts;
    }

    @Override
    public List<ZpMemberCert> getMemberCertsForAward(Integer shId, Integer certId) {
        ZpCert cert = certMapper.selectByPrimaryKey(certId);
        AssertUtils.error(cert == null, "证书模板不存在!");
        ZPExample example = new ZPExample(ZpMemberCert.class);
        Example.Criteria criteria = example.and().andEqualTo("certId", certId).andEqualTo("shId", shId).andEqualTo("auditStatus", 1).andEqualTo("deleted", false);
        if (cert.getMultiTemplate() && cert.getMultiType() != null && cert.getMultiType() == 1) {
            criteria.andIsNotNull("multPageIds");
        }
        return memberCertMapper.selectByExample(example);
    }

    @Override
    public List<ZpMemberCert> getEffectiveMemberCert(Integer certId, Long userId, Long companyId, Integer certType, boolean temporaryValid) {
        ZpCert cert = certMapper.selectByPrimaryKey(certId);
        if (cert == null) {
            return Collections.emptyList();
        }
        ZPExample example = new ZPExample(ZpMemberCert.class);
        Example.Criteria criteria = example.or().andEqualTo("certId", certId).andEqualTo("online", 1).andEqualTo("awardStatus", 1).andEqualTo("auditStatus", 1).andEqualTo("invalid", 0).andEqualTo("deleted", 0);
        if (!temporaryValid) {
            example.and(example.createCriteria().andIsNull("expireTime").orGreaterThanOrEqualTo("expireTime", new Date()));
        }
        if (certType == 1) {
            if (companyId == null) {
                return Collections.emptyList();
            }
            criteria.andEqualTo("companyId", companyId);
        } else {
            if (userId == null) {
                return Collections.emptyList();
            }
            criteria.andEqualTo("userId", userId);
        }
        example.setOrderByClause("award_time desc");
        List<ZpMemberCert> memberCerts = memberCertMapper.selectByExample(example);
        memberCerts.forEach(e -> e.setCertName(cert.getCertName()));
        return memberCerts;
    }

    @Override
    public List<ZpMemberCert> getMemberCertByIds(List<Long> ids, Integer shId) {
        if (CollUtil.isEmpty(ids)) {
            return new ArrayList<>(0);
        }
        // 证书 id 是全局主键，必须同时按租户过滤，避免调用方传别的协会 id 越权读写
        if (shId == null) {
            throw new NoAuthorityException();
        }
        ZPExample example = new ZPExample(ZpMemberCert.class);
        example.createCriteria().andIn("id", ids).andEqualTo("shId", shId).andEqualTo("deleted", false);
        return memberCertMapper.selectByExample(example);
    }

    @Override
    public List<ZpMemberCert> getMemberCertByConditionAndCertIds(Integer shId, List<Integer> certIds, List<SearchFieldVo> conditions, List<Long> hiddenMemberCert) {
        List<SearchFieldVo> searchConditions = new ArrayList<>();
        if (conditions != null) {
            for (SearchFieldVo condition : conditions) {
                if (StringUtils.isNotBlank(condition.getKeyword())) {
                    String property = com.shy.common.enums.StaticFieldPool.getFieldPropertyById(condition.getFieldId());
                    if (StringUtils.isNotBlank(property)) {
                        String columnName = StrUtil.toSymbolCase(property, '_');
                        SearchFieldVo searchCondition = new SearchFieldVo();
                        searchCondition.setFieldProperty(columnName);
                        searchCondition.setKeyword(condition.getKeyword());
                        searchCondition.setCanVague(condition.isCanVague());
                        searchConditions.add(searchCondition);
                    }
                }
            }
        }
        List<ZpMemberCert> memberCerts = memberCertMapper.getMemberCertByConditionAndCertIds(shId, certIds, searchConditions, hiddenMemberCert);
        setCertName(memberCerts);
        return memberCerts;
    }

    @Override
    public List<ZpMemberCert> getMemberCertsByKeywords(Integer shId, Integer certId, String importFormat, List<String> keywords) {
        ZPExample example = new ZPExample(ZpMemberCert.class);
        example.and().andEqualTo("shId", shId).andEqualTo("certId", certId).andEqualTo("deleted", 0).andIn(importFormat, keywords);
        return memberCertMapper.selectByExample(example);
    }

    @Override
    public List<ZpMemberCert> getMcByUserIdAndCertId(Long userId, Integer certId) {
        return getMcByUserIdAndCertId(userId, certId, null);
    }

    @Override
    public List<ZpMemberCert> getMcByUserIdAndCertId(Long userId, Integer certId, Integer shId) {
        ZPExample example = new ZPExample(ZpMemberCert.class);
        example.or().andEqualTo("userId", userId).andEqualTo("certId", certId).andEqualTo("deleted", 0);
        if (shId != null) {
            example.and().andEqualTo("shId", shId);
        }
        example.setOrderByClause("cert_level desc");
        List<ZpMemberCert> memberCerts = memberCertMapper.selectByExample(example);
        ZpCert cert = shId == null ? certMapper.selectByPrimaryKey(certId) : certMapper.selectByPrimaryKeyWithTenant(certId, shId);
        AssertUtils.error(cert == null, "证书不存在！");
        memberCerts.forEach(e -> e.setCertName(cert.getCertName()));
        return memberCerts;
    }

    @Override
    public String getCertLevelByUserIdAndCertId(Long userId, Integer certId) {
        ZPExample example = new ZPExample(ZpMemberCert.class);
        example.or().andEqualTo("certId", certId).andEqualTo("deleted", 0).andEqualTo("online", 1).andEqualTo("invalid", 0).andEqualTo("auditStatus", 1).andEqualTo("userId", userId);
        example.setOrderByClause("cert_level desc");
        ZpMemberCert memberCert = memberCertMapper.selectByExampleLimitOne(example);
        if (memberCert == null) {
            return null;
        }
        ZpCert cert = certMapper.selectByPrimaryKey(certId);
        XhyFormField levelField = formService.getFieldByProperty(cert.getShId(), cert.getFormId(), CERT_LEVEL.getFieldProperty());
        if (levelField == null || levelField.getOption() == null) {
            return null;
        }
        FormOption option = levelField.getOption().stream().filter(e -> e.getV() != null).filter(e -> e.getV().intValue() == memberCert.getCertLevel()).findAny().orElse(null);
        return option == null ? null : option.getT();
    }

    @Override
    public List<ZpMemberCert> searchCert(String certNo, String idCard, Integer shId, String companyName, String username, Integer searchType, Integer certId) {
        if (searchType == 2 && CommonUtil.isBlank(certNo) && CommonUtil.isBlank(idCard) && CommonUtil.isBlank(username)) {
            return null;
        }
        if (searchType == 1 && (CommonUtil.isBlank(certNo) || CommonUtil.isBlank(companyName))) {
            return null;
        }
        List<Integer> certIds;
        if (certId == null) {
            // 只查「对外可查」的模板：协会在控制台关掉某模板的开启查询后，官网/小程序都搜不到它的证书记录
            List<ZpCert> certs = certTemplateService.getQueryableCertByShId(shId, searchType, null);
            if (certs == null || certs.isEmpty()) {
                return null;
            }
            certIds = certs.stream().map(ZpCert::getId).collect(Collectors.toList());
        } else {
            // 指定模板时同样校验总闸：关闭「开启查询」或不属于当前协会时直接拦截并给出明确文案，
            // 避免绕过查询入口（首页图标/分享链接带 certId）拉到已关闭或别家的证书
            ZpCert target = certMapper.selectByPrimaryKey(certId);
            if (target == null || !shId.equals(target.getShId()) || !Boolean.TRUE.equals(target.getSearchShow())) {
                throw new ValidateException("该证书暂不支持查询");
            }
            certIds = Collections.singletonList(certId);
        }
        ZPExample example = new ZPExample(ZpMemberCert.class);
        example.and().andEqualTo("deleted", 0).andEqualTo("shId", shId).andIn("certId", certIds).andEqualTo("online", 1).andEqualTo("invalid", 0).andEqualTo("awardStatus", 1).andEqualTo("auditStatus", 1);
        if (CommonUtil.isNotBlank(idCard)) {
            example.and().andEqualTo("idCard", idCard);
        }
        if (CommonUtil.isNotBlank(username)) {
            example.and().andEqualTo("username", username);
        }
        if (CommonUtil.isNotBlank(certNo)) {
            example.and().andEqualTo("certNo", certNo);
        }
        if (CommonUtil.isNotBlank(companyName)) {
            example.and().andEqualTo("companyName", companyName);
        }
        List<ZpMemberCert> resultList = memberCertMapper.selectByExample(example);
        setCertName(resultList);
        return resultList;
    }

    @Override
    public List<ZpMemberCert> getExpiredCert(List<Integer> certIds, Date expireTime) {
        ZPExample example = new ZPExample(ZpMemberCert.class);
        example.and().andIn("certId", certIds).andEqualTo("deleted", 0).andGreaterThan("userId", 0).andEqualTo("auditStatus", 1).andBetween("expireTime", DateUtil.beginOfDay(expireTime), DateUtil.endOfDay(expireTime));
        return memberCertMapper.selectByExample(example);
    }

    @Override
    public int getExpiredCount(Integer shId) {
        return getExpiredCount(shId, null);
    }

    @Override
    public int getExpiredCount(Integer shId, Integer branchId) {
        if (branchId != null && branchId > 0) {
            return memberCertMapper.getExpiredCountByBranch(shId, branchId);
        }
        ZPExample example = new ZPExample(ZpMemberCert.class);
        List<ZpCert> certList = certTemplateService.getCertByShId(shId, 1, null);
        if (certList.isEmpty()) {
            return 0;
        }
        List<Integer> certIds = certList.stream().map(ZpCert::getId).collect(Collectors.toList());
        example.or().andEqualTo("shId", shId).andIn("certId", certIds).andEqualTo("deleted", 0).andGreaterThan("companyId", 0).andEqualTo("proceed", false).andLessThanOrEqualTo("expireTime", DateUtil.offsetDay(new Date(), 7));
        return memberCertMapper.selectCountByExample(example);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveCertImg(Long memberCertId, String certImg) {
        // 落库实现整段搬到 MemberCertImgWriteSupport（mapper-only 写支撑，#4049 环1），此处保留对外签名转发；
        // @Transactional 保留在原处，外部调用方的事务边界与数据源路由（save 前缀 → 写库）不变
        memberCertImgWriteSupport.saveCertImg(memberCertId, certImg);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteMemberCerts(Integer shId, List<Long> ids) {
        if (ids.isEmpty()) {
            return;
        }
        ZPExample example = new ZPExample(ZpMemberCert.class);
        example.and().andEqualTo("shId", shId).andIn("id", ids);
        ZpMemberCert record = new ZpMemberCert();
        record.setDeleted(true);
        record.setUpdateTime(new Date());
        memberCertMapper.updateByExampleSelective(record, example);
        applicationContext.publishEvent(new MemberCertDeleteEvent(shId, ids));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteDefaultBoundCerts(Integer shId, List<Long> boundMcIds) {
        if (shId == null || CollUtil.isEmpty(boundMcIds)) {
            return;
        }
        // 去重，过滤无效 id
        List<Long> candidateMcIds = boundMcIds.stream().filter(Objects::nonNull).filter(id -> id > 0).distinct().collect(Collectors.toList());
        if (candidateMcIds.isEmpty()) {
            return;
        }
        DefaultCertVo defaultCert = getDefaultCert(shId);
        if (defaultCert == null) {
            return;
        }
        // 收集四类默认证白名单 certId（未配置则跳过）
        Set<Integer> whitelist = new HashSet<>();
        if (defaultCert.getDefaultPersonalCert() != null) {
            whitelist.add(defaultCert.getDefaultPersonalCert());
        }
        if (defaultCert.getDefaultCompanyCert() != null) {
            whitelist.add(defaultCert.getDefaultCompanyCert());
        }
        if (defaultCert.getDefaultOfferCert() != null) {
            whitelist.add(defaultCert.getDefaultOfferCert());
        }
        if (defaultCert.getDefaultExpertCert() != null) {
            whitelist.add(defaultCert.getDefaultExpertCert());
        }
        if (whitelist.isEmpty()) {
            return;
        }
        // 直接按 boundMcIds 查询未删除证书，避免 getMemberCertsByIds 的 awardStatus/invalid/online/auditStatus 过滤
        ZPExample example = new ZPExample(ZpMemberCert.class);
        example.and().andIn("id", candidateMcIds).andEqualTo("shId", shId).andEqualTo("deleted", false).andIn("certId", whitelist);
        List<ZpMemberCert> memberCerts = memberCertMapper.selectByExample(example);
        if (memberCerts.isEmpty()) {
            return;
        }
        List<Long> deleteIds = memberCerts.stream().map(ZpMemberCert::getId).collect(Collectors.toList());
        // 复用 deleteMemberCerts 以保留事件发布（任职证绑定清理由对应监听器处理）
        deleteMemberCerts(shId, deleteIds);
    }

    @Override
    public void deleteMemberCertsByCertNo(Integer certId, String certNo) {
        ZPExample example = new ZPExample(ZpMemberCert.class);
        example.or().andEqualTo("certId", certId).andEqualTo("certNo", certNo).andEqualTo("deleted", false);
        ZpMemberCert record = new ZpMemberCert();
        record.setDeleted(true);
        memberCertMapper.updateByExampleSelective(record, example);
    }

    @Override
    public void deleteMemberCertByIdCore(Integer shId, Long id, Long formId) {
        memberCertMapper.logicDeleteById(id);
        deleteResultByMemberCertId(formId, id);
    }

    @Override
    public void batchOnlineMemberCert(Integer shId, List<Long> ids, Boolean online) {
        ZPExample example = new ZPExample(ZpMemberCert.class);
        example.and().andIn("id", ids).andEqualTo("shId", shId);
        ZpMemberCert record = new ZpMemberCert();
        record.setOnline(online);
        memberCertMapper.updateByExampleSelective(record, example);
    }

    @Override
    public void batchInvalidMemberCert(Integer shId, List<Long> ids, Boolean invalid) {
        ZPExample example = new ZPExample(ZpMemberCert.class);
        example.and().andIn("id", ids).andEqualTo("shId", shId);
        ZpMemberCert record = new ZpMemberCert();
        record.setInvalid(invalid);
        memberCertMapper.updateByExampleSelective(record, example);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateExpireTime(Long mcId, Date endTime, Long formId) {
        ZpMemberCert memberCert = memberCertMapper.selectByPrimaryKey(mcId);
        if (memberCert == null || memberCert.getDeleted()) {
            return;
        }
        if (memberCert.getExpireTime() != null && endTime.before(memberCert.getExpireTime())) {
            return;
        }
        memberCert.setExpireTime(endTime);
        memberCert.setAwardTime(new Date());
        memberCert.setCertImg("");
        memberCertMapper.updateByPrimaryKeySelective(memberCert);
        formService.upsertStaticFieldAnswer(memberCert.getShId(), formId, mcId, EXPIRE_TIME, Collections.singletonList(new FormAnswerItem(DateUtil.format(endTime, "yyyy-MM-dd"))));
        formService.upsertStaticFieldAnswer(memberCert.getShId(), formId, mcId, AWARD_TIME, Collections.singletonList(new FormAnswerItem(DateUtil.format(new Date(), "yyyy-MM-dd"))));
    }

    @Override
    public void memberCertOnline(Long memberCertId, Integer shId) {
        // 主键 + 租户一次查回，跨租户 memberCertId 直接查不到
        ZpMemberCert memberCert = memberCertMapper.selectByPrimaryKeyWithTenant(memberCertId, shId);
        AssertUtils.error(memberCert == null, "未找到证书");
        // 已按主键 + 租户查回，更新直接走主键；只写变更字段，避免整行覆盖并发修改
        ZpMemberCert update = new ZpMemberCert();
        update.setId(memberCertId);
        update.setOnline(!memberCert.getOnline());
        update.setUpdateTime(new Date());
        memberCertMapper.updateByPrimaryKeySelective(update);
    }

    @Override
    public void offlineCertByExpired(Integer shId) {
        ZPExample example = new ZPExample(ZpMemberCert.class);
        example.or().andEqualTo("deleted", false).andEqualTo("shId", shId).andIsNotNull("expireTime").andLessThan("expireTime", new Date());
        ZpMemberCert record = new ZpMemberCert();
        record.setOnline(false);
        memberCertMapper.updateByExampleSelective(record, example);
    }

    @Override
    public void clearCertImg(List<Long> mcIds) {
        if (CollUtil.isEmpty(mcIds)) {
            return;
        }
        List<ZpMemberCert> memberCerts = mcIds.stream().map(id -> {
            ZpMemberCert memberCert = new ZpMemberCert();
            memberCert.setId(id);
            memberCert.setCertImg("");
            return memberCert;
        }).collect(Collectors.toList());
        memberCertMapper.batchUpdateSelective(memberCerts);
    }

    @Override
    public Map<String, ZpMemberCert> getCertUniqueKeysFromDB(Integer shId, ZpCert cert, List<String> importKeys) {
        if (importKeys.isEmpty()) {
            return new HashMap<>();
        }
        ZPExample example = new ZPExample(ZpMemberCert.class);
        Example.Criteria criteria = example.and().andEqualTo("shId", shId).andNotEqualTo("certNo", "").andEqualTo("certId", cert.getId()).andIsNotNull("certNo").andEqualTo("deleted", 0);
        example.selectProperties("certNo", "companyName", "idCard", "id");
        if (!cert.getIsOnlyOne()) {
            criteria.andIn("certNo", importKeys);
            return memberCertMapper.selectByExample(example).stream().collect(Collectors.toMap(ZpMemberCert::getCertNo, e -> e));
        }
        criteria.andIn(cert.getType() == 1 ? "companyName" : "idCard", importKeys);
        return memberCertMapper.selectByExample(example).stream().collect(Collectors.toMap(e -> cert.getType() == 1 ? e.getCompanyName() : e.getIdCard(), e -> e));
    }

    @Override
    public Map<String, Long> getMcByIdCards(Integer shId, Integer certId, List<String> idCards) {
        if (idCards.isEmpty()) {
            return Collections.emptyMap();
        }
        ZPExample example = new ZPExample(ZpMemberCert.class);
        example.selectProperties("id", "idCard", "certLevel");
        example.and().andEqualTo("shId", shId).andEqualTo("certId", certId).andEqualTo("deleted", 0).andIn("idCard", idCards);
        Map<String, List<ZpMemberCert>> map = memberCertMapper.selectByExample(example).stream().collect(groupingBy(ZpMemberCert::getIdCard));
        Map<String, Long> res = new HashMap<>();
        for (Map.Entry<String, List<ZpMemberCert>> entry : map.entrySet()) {
            entry.getValue().stream().max(Comparator.comparingInt(ZpMemberCert::getCertLevel)).ifPresent(memberCert -> res.put(entry.getKey(), memberCert.getId()));
        }
        return res;
    }

    @Override
    public void setQrCodeUrl(Long mcId, String qrCode) {
        ZpMemberCert record = new ZpMemberCert();
        record.setId(mcId);
        record.setQrCode(qrCode);
        memberCertMapper.updateByPrimaryKeySelective(record);
    }

    @Override
    public void persistQrCode(Long memberCertId, String qrCode) {
        ZpMemberCert memberCert = memberCertMapper.selectByPrimaryKey(memberCertId);
        memberCert.setQrCode(qrCode);
        memberCert.setUpdateTime(new Date());
        memberCertMapper.updateByPrimaryKeySelective(memberCert);
    }

    @Override
    public List<ZpMemberCert> getByMemberCertIds(Integer shId, List<Long> memberCertIds) {
        if (memberCertIds.isEmpty()) {
            return new ArrayList<>();
        }
        ZPExample example = new ZPExample(ZpMemberCert.class);
        example.and().andEqualTo("shId", shId).andIn("id", memberCertIds).andEqualTo("deleted", 0);
        return memberCertMapper.selectByExample(example);
    }

    @Override
    public CertLevelInfo getCertLevelInfo(Integer shId, Integer certId, String idCard) {
        if (StringUtils.isBlank(idCard)) {
            return new CertLevelInfo();
        }
        ZpCert cert = certMapper.selectByPrimaryKey(certId);
        if (cert == null) {
            return new CertLevelInfo();
        }
        ZPExample example = new ZPExample(ZpMemberCert.class);
        example.or().andEqualTo("certId", certId).andEqualTo("deleted", 0).andEqualTo("online", 1).andEqualTo("invalid", 0).andEqualTo("auditStatus", 1).andEqualTo("idCard", idCard);
        example.setOrderByClause("cert_level desc");
        ZpMemberCert memberCert = memberCertMapper.selectByExampleLimitOne(example);
        XhyFormField levelField = formService.getFieldByProperty(cert.getShId(), cert.getFormId(), CERT_LEVEL.getFieldProperty());
        FormOption option = null;
        if (levelField != null && levelField.getOption() != null && memberCert != null) {
            option = levelField.getOption().stream().filter(e -> e.getV() != null).filter(e -> e.getV().intValue() == memberCert.getCertLevel()).findAny().orElse(null);
        }
        String certLevel = option == null ? null : option.getT();
        CertLevelInfo certLevelInfo = new CertLevelInfo();
        certLevelInfo.setCertLevel(certLevel == null ? "无等级" : certLevel);
        certLevelInfo.setCertName(cert.getCertName());
        certLevelInfo.setNeedUploadCert(certAuditService.getByCertId(shId, certId, 1) != null && certLevel == null);
        return certLevelInfo;
    }

    @Override
    public BigDecimal getMemberCertFee(Long mcId) {
        ZpMemberCert memberCert = memberCertMapper.selectByPrimaryKey(mcId);
        if (memberCert == null || memberCert.getDeleted()) {
            return BigDecimal.ZERO;
        }
        ZpCert cert = certMapper.selectByPrimaryKey(memberCert.getCertId());
        if (memberCert.getCertLevel() == null) {
            return cert.getCertFee();
        }
        List<FormOption> levelList = certTemplateService.getCertLevelsByCertId(memberCert.getShId(), memberCert.getCertId());
        if (levelList == null || levelList.isEmpty()) {
            return cert.getCertFee();
        }
        FormOption level = levelList.stream().filter(e -> e.getV() != null && e.getV().intValue() == memberCert.getCertLevel()).findAny().orElse(null);
        return level == null || level.getF() == null ? cert.getCertFee() : level.getF();
    }

    @Override
    public void deleteResultByMemberCertId(Long formId, Long mcId) {
        formService.deleteAnswer(mcId, formId);
    }

    @Override
    public Map<String, Object> getNoticeList(Integer shId, Date endTime, Boolean expired, Integer page, Integer size, Integer certId, String keyword, Integer type) {
        if (StringUtils.isNotBlank(keyword)) {
            keyword = "%" + keyword + "%";
        } else {
            keyword = null;
        }
        PageHelper.startPage(page, size);
        List<ZpMemberCert> noticeList = memberCertMapper.getNoticeList(shId, endTime, expired, certId, keyword, type);
        Map<String, Object> result = new HashMap<>(2);
        result.put("total", ((int) PageInfo.of(noticeList).getTotal()));
        result.put("list", noticeList);
        return result;
    }

    @Override
    public List<RegionInfo> getRegionForCertMap(Integer shId, Integer certId) {
        ZPExample example = new ZPExample(ZpMemberCertAttach.class);
        example.or().andEqualTo("shId", shId).andEqualTo("deleted", 0);
        List<ZpMemberCertAttach> memberCertAttaches = memberCertAttachMapper.selectByExample(example);
        if (memberCertAttaches == null || memberCertAttaches.isEmpty()) {
            return null;
        }
        if (certId != null) {
            List<ZpMemberCert> memberCerts = getMemberCertsByCertId(shId, certId);
            if (memberCerts == null || memberCerts.isEmpty()) {
                return null;
            }
            memberCerts = memberCerts.stream().filter(e -> e.getExpireTime() == null || e.getExpireTime().after(new Date())).collect(Collectors.toList());
            List<Long> mcIds = memberCerts.stream().map(ZpMemberCert::getId).collect(Collectors.toList());
            memberCertAttaches = memberCertAttaches.stream().filter(e -> mcIds.contains(e.getId())).collect(Collectors.toList());
        }
        List<String> regionCodes = memberCertAttaches.stream().filter(e -> StringUtils.isNotBlank(e.getLatitude()) && StringUtils.isNotBlank(e.getLongitude())).map(ZpMemberCertAttach::getRegionCode).filter(StringUtils::isNotBlank).distinct().collect(Collectors.toList());
        if (regionCodes.isEmpty()) {
            return null;
        }
        return regionService.getRegionListByCode(regionCodes);
    }

    private void setCertName(List<ZpMemberCert> memberCerts) {
        if (memberCerts.isEmpty()) {
            return;
        }
        List<Integer> certIds = memberCerts.stream().map(ZpMemberCert::getCertId).distinct().collect(Collectors.toList());
        Map<Integer, ZpCert> certMap = certTemplateService.getCertByIds(certIds);
        memberCerts.forEach(e -> {
            ZpCert cert = certMap.get(e.getCertId());
            if (cert != null) {
                e.setCertName(cert.getCertName());
            }
        });
    }

    @Override
    public List<ZpMemberCert> updateCertFormByProperty(Integer shId, Long userId, Long companyId, List<Integer> certIds, Map<String, List<FormAnswerItem>> propertyAnswerMap) {
        if (propertyAnswerMap == null || propertyAnswerMap.isEmpty()) {
            return Collections.emptyList();
        }
        List<ZpMemberCert> memberCerts = findMemberCertsByOwner(shId, userId, companyId, certIds);
        if (CollUtil.isEmpty(memberCerts)) {
            return Collections.emptyList();
        }
        Map<Integer, List<ZpMemberCert>> memberCertMap = memberCerts.stream().collect(groupingBy(ZpMemberCert::getCertId));
        Map<Integer, ZpCert> certMap = certTemplateService.getCertByIds(new ArrayList<>(memberCertMap.keySet()));
        memberCertMap.forEach((certId, certMemberList) -> {
            ZpCert cert = certMap.get(certId);
            if (cert == null || cert.getFormId() == null) {
                return;
            }
            List<Long> recordIds = certMemberList.stream().map(ZpMemberCert::getId).filter(Objects::nonNull).collect(Collectors.toList());
            if (recordIds.isEmpty()) {
                return;
            }
            List<XhyFormAnswer> formAnswers = formService.getAnsByRecordIds(shId, cert.getFormId(), recordIds);
            if (CollUtil.isEmpty(formAnswers)) {
                return;
            }
            for (XhyFormAnswer formAnswer : formAnswers) {
                if (formAnswer.getAnswers() == null) {
                    continue;
                }
                for (FormFieldBo fieldBo : formAnswer.getAnswers()) {
                    String fieldProperty = fieldBo.getFieldProperty();
                    if (StrUtil.isBlank(fieldProperty)) {
                        continue;
                    }
                    List<FormAnswerItem> newAnswers = propertyAnswerMap.get(fieldProperty);
                    if (CollUtil.isEmpty(newAnswers)) {
                        continue;
                    }
                    fieldBo.setAnswerItems(newAnswers);
                }
                formService.saveAnswers(formAnswer, false);
            }
        });
        return memberCerts;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public List<ZpMemberCert> batchCreateCert(Integer shId, Integer certId, List<BatchCreateCertBo> batchCreateCertBos) {
        CertWithFields dto = certTemplateService.getPermitList(certId, false);
        List<ZpMemberCert> addMc = new ArrayList<>();
        List<ZpMemberCert> updateMc = new ArrayList<>();
        List<XhyFormAnswer> addResults = new ArrayList<>();
        ChamberBo chamber = chamberReadSpi.getById(shId);
        AssertUtils.error(chamber == null, "协会数据错误！");
        Date now = new Date();
        CertNoGenerateSpi.CertNoBatchHandle noBatch = certNoGenerateSpi.openBatch(shId, certId);
        Boolean isOnlyOne = dto.getIsOnlyOne();
        Map<String, Long> repeatIdMap;
        if (isOnlyOne != null && isOnlyOne) {
            List<String> idCards = batchCreateCertBos.stream().map(BatchCreateCertBo::getUser).map(BatchCreateCertBo.UserLite::getIdCard).filter(Objects::nonNull).collect(Collectors.toList());
            List<String> companyNames = batchCreateCertBos.stream().map(BatchCreateCertBo::getCompany).map(BatchCreateCertBo.CompanyLite::getCompanyName).filter(Objects::nonNull).collect(Collectors.toList());
            repeatIdMap = findRepeatMemberCerts(certId, dto.getCertType(), companyNames, idCards).stream().collect(Collectors.toMap(dto.getCertType() == 1 ? ZpMemberCert::getCompanyName : ZpMemberCert::getIdCard, ZpMemberCert::getId, (a, b) -> a));
        } else {
            repeatIdMap = Collections.emptyMap();
        }
        batchCreateCertBos.forEach(e -> {
            ZpMemberCert memberCert = e.toMemberCert(certId, null, chamber.getName(), now, dto.getValidPeriod(), dto.getIsOnlyOne());
            Long repeatId = repeatIdMap.get(dto.getCertType() == 1 ? memberCert.getCompanyName() : memberCert.getIdCard());
            if (repeatId != null) {
                memberCert.setId(repeatId);
            }
            XhyFormAnswer certResult = buildCertFormAnswer(memberCert, dto, now, e.getExtFieldValueMap());
            if (memberCert.getId() == null) {
                memberCert.setId(SequenceUtils.getLongSequence());
                certResult.setRecordId(memberCert.getId());
                addMc.add(memberCert);
            } else {
                updateMc.add(memberCert);
            }
            memberCert.setCertNo(noBatch.nextNo(certResult.getAnswers()));
            certResult.getAnswer().put(CERT_NO.getId().toString(), Collections.singletonList(new FormAnswerItem(memberCert.getCertNo())));
            addResults.add(certResult);
            e.setMcId(memberCert.getId());
        });
        noBatch.commit();
        if (!addMc.isEmpty()) {
            memberCertMapper.batchInsertSelectiveWithoutGeneratedKeys(addMc);
        }
        if (!updateMc.isEmpty()) {
            memberCertMapper.batchUpdateSelective(updateMc);
        }
        addMc.addAll(updateMc);
        //只生成已颁发状态的证书图片
        List<ZpMemberCert> needGenImgRecords = addMc.stream().filter(e -> e.getAwardStatus() == 1).collect(Collectors.toList());
        certAutoGenService.certAutoGenerateImg(shId, certId, needGenImgRecords);
        formService.batchUpsertAnswer(addResults, true);
        return addMc;
    }

    @Override
    @Async("heavyTaskExecutor")
    public void batchGenMcQrCode(Integer shId, List<ZpMemberCert> memberCerts) {
        ChamberBo chamber = chamberReadSpi.getById(shId);
        if (chamber == null || CollUtil.isEmpty(memberCerts)) {
            return;
        }
        memberCerts.forEach(e -> e.setQrCode(genQrCode(chamber, e.getId())));
        memberCertMapper.batchUpdateSelective(memberCerts);
    }

    @Override
    @Async("heavyTaskExecutor")
    public void batchGenQrCode(Integer shId, List<BatchCreateCertBo> memberCerts) {
        ChamberBo chamber = chamberReadSpi.getById(shId);
        if (chamber == null || CollUtil.isEmpty(memberCerts)) {
            return;
        }
        List<ZpMemberCert> certList = memberCerts.stream().filter(e -> e.getMcId() != null).map(e -> {
            ZpMemberCert memberCert = new ZpMemberCert();
            memberCert.setQrCode(genQrCode(chamber, e.getMcId()));
            memberCert.setId(e.getMcId());
            return memberCert;
        }).collect(Collectors.toList());
        if (!certList.isEmpty()) {
            memberCertMapper.batchUpdateSelective(certList);
        }
    }

    private List<ZpMemberCert> findMemberCertsByOwner(Integer shId, Long userId, Long companyId, List<Integer> certIds) {
        ZPExample example = new ZPExample(ZpMemberCert.class);
        Example.Criteria criteria = example.or().andEqualTo("shId", shId).andEqualTo("auditStatus", 1).andEqualTo("deleted", 0);
        if (CollUtil.isNotEmpty(certIds)) {
            criteria.andIn("certId", certIds);
        }
        if (userId != null) {
            criteria.andEqualTo("userId", userId);
        }
        if (companyId != null) {
            criteria.andEqualTo("companyId", companyId);
        }
        example.setOrderByClause("award_time desc,id desc");
        List<ZpMemberCert> memberCerts = memberCertMapper.selectByExample(example);
        setCertName(memberCerts);
        return memberCerts;
    }

    private List<ZpMemberCert> findRepeatMemberCerts(Integer certId, Integer certType, List<String> companyNames, List<String> idCards) {
        ZPExample example = new ZPExample(ZpMemberCert.class);
        Example.Criteria criteria = example.or().andEqualTo("certId", certId).andEqualTo("auditStatus", 1).andEqualTo("deleted", 0);
        if (certType == 1 && CollUtil.isNotEmpty(companyNames)) {
            criteria.andIn("companyName", companyNames);
        }
        if (certType == 2 && CollUtil.isNotEmpty(idCards)) {
            criteria.andIn("idCard", idCards);
        }
        example.orderBy("awardTime").desc();
        return memberCertMapper.selectByExample(example);
    }

    private XhyFormAnswer buildCertFormAnswer(ZpMemberCert memberCert, CertWithFields dto, Date now, Map<String, List<FormAnswerItem>> extFieldValueMap) {
        Map<String, String> fieldValueMap = ReflectUtils.getFieldValueMap(memberCert);
        List<FormFieldBo> ansFields = dto.getFields().stream().map(e -> {
            FormFieldBo fieldBo = new FormFieldBo();
            BeanUtils.copyProperties(e, fieldBo);
            fieldBo.setAnswerItems(buildAnswerItems(e, fieldValueMap, extFieldValueMap));
            return fieldBo;
        }).collect(Collectors.toList());
        FormFieldBo requiredEmpty = ansFields.stream().filter(FormFieldBo::getRequired).filter(e -> !Objects.equals(e.getFieldProperty(), CERT_NO.getFieldProperty())).filter(e -> e.getAnswerItems().isEmpty()).findAny().orElse(null);
        memberCert.setAwardStatus(requiredEmpty != null ? 0 : 1);
        XhyFormAnswer result = new XhyFormAnswer();
        result.setShId(memberCert.getShId());
        result.setRecordId(memberCert.getId());
        result.setFormId(dto.getFormId());
        result.setCreateTime(now);
        result.setUpdateTime(now);
        result.setId(SequenceUtils.getLongSequence());
        result.setAnswers(ansFields);
        result.setAnswer(result.assembleAnswerMap());
        return result;
    }

    private List<FormAnswerItem> buildAnswerItems(FormFieldBo fieldBo, Map<String, String> fieldValueMap, Map<String, List<FormAnswerItem>> extFieldValueMap) {
        String answer = fieldValueMap.get(fieldBo.getFieldProperty());
        if (extFieldValueMap != null) {
            extFieldValueMap.entrySet().removeIf(e -> CollUtil.isEmpty(e.getValue()));
        }
        if (StringUtils.isBlank(answer) && extFieldValueMap != null && extFieldValueMap.containsKey(fieldBo.getAnswerMapKey())) {
            return extFieldValueMap.get(fieldBo.getAnswerMapKey());
        }
        if (StringUtils.isBlank(answer)) {
            answer = fieldBo.getDefaultValue();
        }
        // 性别文本还需保存选项编码；getByDesc 对未识别的值原样返回。
        if (GENDER.getFieldProperty().equals(fieldBo.getFieldProperty()) && StringUtils.isNotBlank(answer)) {
            String gender = GenderEnum.getByDesc(answer);
            if (!answer.equals(gender)) {
                return Collections.singletonList(new FormAnswerItem(answer, gender));
            }
        }
        return StringUtils.isBlank(answer) ? Collections.emptyList() : Collections.singletonList(new FormAnswerItem(answer));
    }

    private String genQrCode(ChamberBo chamber, long id) {
        return wxQrCodeUtil.getWxaCodeUnLimit(chamber.getAppid(), chamber.getSecret(), "package-home/pages/certDetail/certDetail", chamber.getId(), Long.toString(id), true);
    }

    @Override
    public Long generateExpertCert(CertWithFields dto, Integer shId, Long userId, String expertNo) {
        ZpMemberCert memberCert = new ZpMemberCert();
        Date now = new Date();
        memberCert.setId(SequenceUtils.getLongSequence());
        memberCert.setShId(shId);
        memberCert.setUserId(userId);
        memberCert.setCreateTime(now);
        memberCert.setCertId(dto.getCertId());
        memberCert.setCertNo(expertNo);
        memberCert.setAwardStatus(0);
        memberCert.setUpdateTime(now);
        ChamberBo chamber = chamberReadSpi.getById(shId);
        AssertUtils.error(chamber == null, "协会数据错误！");
        memberCert.setQrCode(genQrCode(chamber, memberCert.getId()));
        transactionTemplate.executeWithoutResult(e -> {
            saveMemberCertFormAnswers(dto.getFields(), memberCert, now);
            memberCertMapper.insertSelective(memberCert);
            certAutoGenService.certAutoGenerateImg(shId, dto.getCertId(), Collections.singletonList(memberCert));
        });
        return memberCert.getId();
    }

    private void saveMemberCertFormAnswers(List<FormFieldBo> results, ZpMemberCert memberCert, Date now) {
        if (CollUtil.isEmpty(results)) {
            throw new ValidateException("证书字段信息不能为空！");
        }
        Map<String, String> fieldMap = results.stream().filter(e -> StringUtils.isNotBlank(e.getFieldProperty())).collect(Collectors.toMap(FormFieldBo::getFieldProperty, FormFieldBo::getAnswer, (a, b) -> a));
        ReflectUtils.setProps(fieldMap, memberCert);
        FormFieldBo fieldBo = results.get(0);
        if (StringUtils.isNotBlank(memberCert.getCertNo())) {
            FormFieldBo certNoField = results.stream().filter(e -> CERT_NO.getFieldProperty().equals(e.getFieldProperty())).findAny().orElse(null);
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
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void syncUnissuedMemberCertFromMember(MemberCertMemberSyncBo syncBo) {
        ZpMemberCert memberCert = memberCertMapper.selectByPrimaryKey(syncBo.getMcId());
        if (memberCert == null || memberCert.getDeleted() || memberCert.getAwardStatus() == 1) {
            return;
        }
        ZpCert cert = certMapper.selectByPrimaryKey(memberCert.getCertId());
        XhyFormAnswer formAnswer = formService.getAnsByRecordIdLimitOne(memberCert.getShId(), cert.getFormId(), memberCert.getId());
        Map<String, List<FormAnswerItem>> memberCertValueMap = syncBo.getMemberCertValueMap();
        formAnswer.getAnswers().forEach(e -> {
            List<FormAnswerItem> value = memberCertValueMap.get(e.getAnswerMapKey());
            if (value != null) {
                if (!AWARD_TIME.getFieldProperty().equals(e.getFieldProperty())) {
                    e.setAnswerItems(value);
                }
            }
        });
        formService.saveAnswers(formAnswer, false);
        memberCert.setCompanyName(syncBo.getCompanyName());
        memberCert.setCertNo(syncBo.getCertNo());
        memberCert.setUsername(syncBo.getUsername());
        memberCert.setWorkPlace(syncBo.getWorkPlace());
        memberCert.setIdCard(syncBo.getIdCard());
        memberCert.setExpireTime(syncBo.getExpireTime());
        memberCertMapper.updateByPrimaryKeySelective(memberCert);
    }

    @Override
    public Map<String, Boolean> existCertTabs(Long userId) {
        LoginBo login = loginReadSpi.getByUserId(userId);
        if (login == null) {
            throw new NeedLoginException();
        }
        Map<String, Boolean> map = new HashMap<>();
        Long companyId = 0L;
        if (login.getMemberId() != null && login.getMemberId() > 0) {
            // 原经 MemberReadSpi#getCompanyId：本模块依赖不到 member 域服务，且该 SPI 实现反向依赖
            // 会员卡/会员检索服务、二者又以 @Lazy 注入本服务成环（#4049 环2）。
            // 该读能力已并入 MemberUserSpi（本服务已注入），语义与实现口径不变。
            Long memberCompanyId = memberUserSpi.getCompanyIdByMemberId(login.getMemberId());
            if (memberCompanyId != null && memberCompanyId > 0) {
                companyId = memberCompanyId;
            }
        }
        if (companyId == 0) {
            map.put("companyCert", companyCertExistByUserId(login.getShId(), userId));
            map.put("personalCert", personalCertExist(login.getUserId(), login.getShId(), 0L));
        } else {
            map.put("companyCert", companyCertExist(login.getShId(), companyId));
            map.put("personalCert", personalCertExist(login.getUserId(), login.getShId(), companyId));
        }
        return map;
    }

    private Boolean companyCertExistByUserId(Integer shId, Long userId) {
        List<ZpCert> certList = certTemplateService.getCertByShId(shId, 1, null);
        if (certList.isEmpty()) {
            return false;
        }
        List<Integer> certIds = certList.stream().map(ZpCert::getId).collect(Collectors.toList());
        ZPExample example = new ZPExample(ZpMemberCert.class);
        example.or().andEqualTo("userId", userId).andEqualTo("deleted", 0).andIn("certId", certIds);
        return memberCertMapper.selectByExampleLimitOne(example) != null;
    }

    private Boolean personalCertExist(Long userId, Integer shId, Long companyId) {
        List<ZpCert> certList = certTemplateService.getCertByShId(shId, 2, null);
        if (certList.isEmpty()) {
            return false;
        }
        List<Integer> certIds = certList.stream().map(ZpCert::getId).collect(Collectors.toList());
        ZPExample example = new ZPExample(ZpMemberCert.class);
        Example.Criteria criteria = example.or().andEqualTo("deleted", 0).andIn("certId", certIds);
        if (companyId > 0) {
            criteria.andCondition(" (company_id = " + companyId + " or (company_id = 0 and user_id = " + userId + "))");
        } else {
            criteria.andEqualTo("userId", userId);
        }
        return memberCertMapper.selectByExampleLimitOne(example) != null;
    }

    private Boolean companyCertExist(Integer shId, Long companyId) {
        List<ZpCert> certList = certTemplateService.getCertByShId(shId, 1, null);
        if (certList.isEmpty()) {
            return false;
        }
        List<Integer> certIds = certList.stream().map(ZpCert::getId).collect(Collectors.toList());
        ZPExample example = new ZPExample(ZpMemberCert.class);
        example.or().andEqualTo("companyId", companyId).andEqualTo("deleted", 0).andIn("certId", certIds);
        return memberCertMapper.selectByExampleLimitOne(example) != null;
    }

    @EventListener(MemberCertLogicDeleteEvent.class)
    public void logicDeleteReplacedCert(MemberCertLogicDeleteEvent event) {
        memberCertMapper.logicDeleteById(event.getMcId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ZpMemberCert createMemberCert(MemberCertDto certDto, boolean operateByAdmin) {
        return memberCertLifecycleSupport.createMemberCert(certDto, operateByAdmin);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long updateMemberCert(MemberCertDto certDto, Boolean operateByAdmin, Long userId) {
        return memberCertLifecycleSupport.updateMemberCert(certDto, operateByAdmin, userId);
    }

    @Override
    public List<FormFieldBo> resolveFormFields(MemberCertDto certDto) {
        return memberCertLifecycleSupport.resolveFormFields(certDto);
    }

    @Override
    public void applyMemberCertFormFields(List<FormFieldBo> results, ZpMemberCert memberCert, Date now) {
        memberCertLifecycleSupport.applyMemberCertFormFields(results, memberCert, now);
    }

    @Override
    public void applyAuditChange(ZpMemberCert memberCert, XhyMemberCertChange memberCertChange) {
        try {
            memberCertLifecycleSupport.applyAuditChange(memberCert, memberCertChange);
        } catch (IllegalAccessException e) {
            throw new ValidateException("证书更新失败！");
        }
    }

    @Override
    public void addOrUpdateMemberCertAttach(ZpMemberCert memberCert) {
        memberCertLifecycleSupport.addOrUpdateMemberCertAttach(memberCert);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public BatchCreateCertResultBo batchCreateMemberCert(Integer shId, boolean isOffer, boolean isExpert) {
        GlobalConfigBo defaultCert = chamberConfigReadSpi.getGlobalConfig(shId);
        if (defaultCert == null) {
            throw new ValidateException("请先设置会员证书模板！");
        }
        if (!isOffer && defaultCert.getDefaultCompanyCert() == null && defaultCert.getDefaultPersonalCert() == null) {
            throw new ValidateException("请先设置会员证书模板！");
        }
        if (isOffer && defaultCert.getDefaultOfferCert() == null) {
            throw new ValidateException("请先设置会员证书模板！");
        }
        if (isExpert && defaultCert.getDefaultExpertCert() == null) {
            throw new ValidateException("请先设置专家证书模板！");
        }
        List<ZpMemberCert> addMc = new ArrayList<>();
        List<ZpMemberCert> updateMc = new ArrayList<>();
        List<XhyFormAnswer> upsertResults = new ArrayList<>();
        ChamberBo chamber = chamberReadSpi.getById(shId);
        XhyGlobalFormConfig formConfig = formService.getGlobalFormConfig(shId);
        // bug 7459：候选按主体 id 游标推进。未颁发记录补齐后仍会进入候选，
        // 若不推进游标，前面满额未颁发时后面的记录永远生成不出来
        String cursorKey = certBatchCursorKey(shId, isOffer, isExpert);
        Long lastId = readCertBatchCursor(cursorKey);
        List<BatchCreateCertBo> noMcRecords;
        if (isOffer) {
            noMcRecords = memberCertMapper.getNoMcOffers(shId, lastId, CERT_BATCH_LIMIT);
        } else if (isExpert) {
            noMcRecords = memberCertMapper.getNoMcExpert(shId, lastId, CERT_BATCH_LIMIT);
        } else {
            noMcRecords = memberCertMapper.getNoMcMembers(shId, lastId, CERT_BATCH_LIMIT);
        }
        List<Long> memberIds = noMcRecords.stream().map(BatchCreateCertBo::getMemberId).filter(e -> e != null && e > 0).collect(Collectors.toList());
        List<Long> companyIds = noMcRecords.stream().map(BatchCreateCertBo::getCompanyId).filter(e -> e != null && e > 0).collect(Collectors.toList());
        List<Long> userIds = noMcRecords.stream().map(BatchCreateCertBo::getUserId).filter(e -> e != null && e > 0).collect(Collectors.toList());
        List<XhyFormAnswer> userAnswers = formService.getAnsByRecordIds(shId, formConfig.getUserPool(), userIds);
        Map<Long, Map<String, List<FormAnswerItem>>> userMap = userAnswers.stream().collect(Collectors.toMap(XhyFormAnswer::getRecordId, XhyFormAnswer::answerKeyItemMap));
        List<XhyFormAnswer> companyAnswers = formService.getAnsByRecordIds(shId, formConfig.getCompanyPool(), companyIds);
        Map<Long, Map<String, List<FormAnswerItem>>> companyMap = companyAnswers.stream().collect(Collectors.toMap(XhyFormAnswer::getRecordId, XhyFormAnswer::answerKeyItemMap));
        List<XhyFormAnswer> memberAnswers = formService.getAnsByRecordIds(shId, formConfig.getMemberPool(), memberIds);
        Map<Long, Map<String, List<FormAnswerItem>>> memberMap = memberAnswers.stream().collect(Collectors.toMap(XhyFormAnswer::getRecordId, XhyFormAnswer::answerKeyItemMap));
        Date now = new Date();
        List<CertWithFields> certs = determineCert(defaultCert, isOffer, isExpert);
        // 批量发证前一次性预取各单位已审核从业机构类型名，避免循环内查询
        Map<Long, String> companyTypeNameMap = resolveBatchCompanyTypeNames(shId, noMcRecords);
        // 已有证书（本批会纳入「有证书但未颁发」的会员）预取证书实例自身属性：
        // 发证日期/证书编号/创建时间由发证动作决定，批量重跑不得重算覆盖，否则同一张证书每跑一次日期就变
        Map<Long, ZpMemberCert> existCertMap = loadExistCertOwnProps(shId, noMcRecords);
        // 本批仍待颁发的计数（genResults 后判定），供调用方提示「还有多少条缺必填」
        AtomicInteger unawardedCount = new AtomicInteger();
        noMcRecords.forEach(e -> {
            BatchCreateCertBo.MemberLite member = e.getMemberInfo();
            Integer memberType = member.getMemberType();
            CertWithFields certDto = certs.size() == 1 ? certs.get(0) : certs.get(memberType - 1);
            Map<String, List<FormAnswerItem>> extMap = memberMap.getOrDefault(e.getMemberId(), new HashMap<>());
            if (memberType != null && memberType == 2) {
                extMap.putAll(companyMap.get(e.getCompanyId()));
                // 单位证模板含从业机构类型字段时回填该单位已审核从业机构类型名
                fillPractitionerTypeNameInExt(certDto, e.getCompanyId(), extMap, companyTypeNameMap);
            } else {
                extMap.putAll(userMap.get(e.getUserId()));
            }
            e.setExtFieldValueMap(extMap);
            if (certDto != null) {
                String certNo = isExpert ? e.getExpertNo() : member.getMemberNo();
                // 发证日期必须在生成表单答案之前定好：genResults 依据答案判必填，晚于它填日期会让发证日期被判成未填、证书落成待颁发
                Date awardDate = resolveBatchAwardDate(certDto, member, isExpert, now);
                ZpMemberCert memberCert = e.toMemberCert(certDto.getCertId(), certNo, chamber.getName(), awardDate, certDto.getValidPeriod(), certDto.getIsOnlyOne());
                // 已存在证书沿用原发证日期/编号/创建时间，重跑批量只补会员侧信息，不改证书实例自身属性
                reuseExistCertOwnProps(memberCert, existCertMap.get(memberCert.getId()), awardDate, certNo);
                if (isOffer && memberCert.getExpireTime() == null) {
                    memberCert.setExpireTime(member.getExpireTime() != null ? member.getExpireTime() : member.getPayedTo());
                }
                memberCert.setCompanyId(member.getCompanyId());
                XhyFormAnswer certResult = genResults(memberCert, certDto, now, e.getExtFieldValueMap());
                if (memberCert.getId() == null) {
                    memberCert.setId(SequenceUtils.getLongSequence());
                    certResult.setRecordId(memberCert.getId());
                    addMc.add(memberCert);
                } else {
                    updateMc.add(memberCert);
                }
                upsertResults.add(certResult);
                e.setMcId(memberCert.getId());
                // 本批处理后仍待颁发（模板必填未齐）的数量，用于前端提示
                if (Objects.equals(memberCert.getAwardStatus(), 0)) {
                    unawardedCount.incrementAndGet();
                }
            }
        });
        if (!addMc.isEmpty()) {
            memberCertMapper.batchInsertSelectiveWithoutGeneratedKeys(addMc);
        }
        if (!updateMc.isEmpty()) {
            memberCertMapper.batchUpdateSelective(updateMc);
        }
        formService.batchUpsertAnswer(upsertResults, true);
        if (isOffer) {
            List<MemberCertOfferBatchBindEvent.BindItem> binds = noMcRecords.stream().filter(e -> e.getMcId() != null).map(e -> new MemberCertOfferBatchBindEvent.BindItem(e.getSubjectId(), e.getMcId())).collect(Collectors.toList());
            applicationContext.publishEvent(new MemberCertOfferBatchBindEvent(shId, binds));
        } else if (!isExpert) {
            List<MemberCertBatchBindEvent.BindItem> binds = noMcRecords.stream().filter(e -> e.getMcId() != null).map(e -> new MemberCertBatchBindEvent.BindItem(e.getSubjectId(), e.getMcId())).collect(Collectors.toList());
            applicationContext.publishEvent(new MemberCertBatchBindEvent(shId, binds));
        }
        // 本批结果：统计 + 游标。游标在事务提交后才写，避免事务回滚后游标已前移、把这批记录跳过
        Long nextId = noMcRecords.stream().map(BatchCreateCertBo::getSubjectId).filter(Objects::nonNull).max(Long::compareTo).orElse(lastId);
        boolean hasMore = noMcRecords.size() >= CERT_BATCH_LIMIT;
        saveCertBatchCursor(cursorKey, hasMore, nextId);
        BatchCreateCertResultBo result = new BatchCreateCertResultBo();
        result.setRecords(noMcRecords);
        result.setTotalNum(noMcRecords.size());
        result.setCreatedNum(addMc.size());
        result.setUpdatedNum(updateMc.size());
        result.setUnawardedNum(unawardedCount.get());
        result.setLastId(nextId);
        result.setHasMore(hasMore);
        return result;
    }

    /**
     * 批量生成证书的单批上限：与候选查询的 limit 用同一个值，改这里即可
     */
    private static final int CERT_BATCH_LIMIT = 1000;
    /**
     * 批量生成证书的游标 key（按协会 + 证书类型区分）
     */
    private static final String CERT_BATCH_CURSOR_PREFIX = "cert:batch:cursor:";
    /**
     * 游标有效期：7 天（过期后从 0 重来，最多重复处理一轮，无副作用）
     */
    private static final long CERT_BATCH_CURSOR_TTL = 7 * 24 * 3600L;

    private String certBatchCursorKey(Integer shId, boolean isOffer, boolean isExpert) {
        String type = isExpert ? "expert" : (isOffer ? "offer" : "member");
        return CERT_BATCH_CURSOR_PREFIX + shId + ":" + type;
    }

    /**
     * 读取游标；无游标或值异常时从 0 开始（等于重新查验一轮）
     */
    private Long readCertBatchCursor(String cursorKey) {
        Object value = redisUtil.get(cursorKey);
        if (value == null) {
            return 0L;
        }
        try {
            return Long.parseLong(value.toString());
        } catch (NumberFormatException e) {
            log.warn("批量生成证书游标异常，按 0 处理：key={} value={}", cursorKey, value);
            return 0L;
        }
    }

    /**
     * 写入/清理游标：还有下一批则记住本批最大主体 id，到表尾则清掉游标，
     * 使下一次点击从 0 重新查验一轮（保留「待颁发记录反复补齐」的原有语义）。
     * 必须在事务提交后写：事务回滚时游标不能前移，否则这批记录会被跳过。
     */
    private void saveCertBatchCursor(String cursorKey, boolean hasMore, Long nextId) {
        Runnable action = () -> {
            if (hasMore) {
                redisUtil.set(cursorKey, String.valueOf(nextId), CERT_BATCH_CURSOR_TTL);
            } else {
                redisUtil.del(cursorKey);
            }
        };
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    action.run();
                }
            });
        } else {
            action.run();
        }
    }

    /**
     * 批量发证的发证日期：统一走模板口径（模板默认值 → 主体起始时间 → 发证当天）。
     * 主体起始时间：会员证取会员入会时间、任职证取任职开始时间（任职记录的 join_time）；专家证无起始时间，取当天。
     * 必须在 genResults 之前算出，否则必填校验会把发证日期当成未填。
     */
    private Date resolveBatchAwardDate(CertWithFields certDto, BatchCreateCertBo.MemberLite member, boolean isExpert, Date now) {
        // 已存在证书的发证日期在 reuseExistCertOwnProps 中沿用库里的值，此处只用于新建证书
        Date subjectStartTime = isExpert ? null : member.getJoinTime();
        return certTemplateService.resolveAwardDate(certDto.getFields(), subjectStartTime, now);
    }

    /**
     * 批量发证前预取已存在证书的自身属性（只取必要列，避免整行查询）。
     * 用于重跑批量时沿用原发证日期/编号/创建时间。
     */
    private Map<Long, ZpMemberCert> loadExistCertOwnProps(Integer shId, List<BatchCreateCertBo> records) {
        List<Long> mcIds = records.stream().map(BatchCreateCertBo::getMcId).filter(id -> id != null && id > 0).collect(Collectors.toList());
        if (mcIds.isEmpty()) {
            return Collections.emptyMap();
        }
        ZPExample example = new ZPExample(ZpMemberCert.class);
        example.and().andEqualTo("shId", shId).andEqualTo("deleted", false).andIn("id", mcIds);
        example.selectProperties("id", "awardTime", "certNo", "createTime");
        return memberCertMapper.selectByExample(example).stream().collect(Collectors.toMap(ZpMemberCert::getId, e -> e, (a, b) -> a));
    }

    /**
     * 已存在证书沿用其证书实例自身属性（发证日期/证书编号/创建时间）：
     * 这些值由发证动作或后续证书编辑决定，批量生成证书只是补齐会员侧信息，不得重算覆盖。
     * 库里的值为空时才用本次算出的值兜底，避免表单答案与必填判定因缺值把证书落成待颁发。
     */
    private void reuseExistCertOwnProps(ZpMemberCert memberCert, ZpMemberCert existCert, Date awardDate, String certNo) {
        if (existCert == null) {
            return;
        }
        memberCert.setAwardTime(existCert.getAwardTime() != null ? existCert.getAwardTime() : awardDate);
        memberCert.setCertNo(StringUtils.isNotBlank(existCert.getCertNo()) ? existCert.getCertNo() : certNo);
        if (existCert.getCreateTime() != null) {
            memberCert.setCreateTime(existCert.getCreateTime());
        }
    }

    /**
     * 批量发证预取：单位会员按 companyId 取该单位已审核从业机构类型名（英文逗号、去重）
     */
    private Map<Long, String> resolveBatchCompanyTypeNames(Integer shId, List<BatchCreateCertBo> records) {
        Set<Long> unitCompanyIds = records.stream().filter(e -> Objects.equals(e.getMemberInfo().getMemberType(), 2)).map(BatchCreateCertBo::getCompanyId).filter(Objects::nonNull).collect(Collectors.toSet());
        if (unitCompanyIds.isEmpty()) {
            return Collections.emptyMap();
        }
        return practitionerReadSpi.getCompanyApprovedPractitionerTypeNames(shId, new ArrayList<>(unitCompanyIds));
    }

    /**
     * 单位证模板含从业机构类型字段时，把该单位已审核从业机构类型名写入 extMap（key 为证书字段 answerMapKey）
     */
    private void fillPractitionerTypeNameInExt(CertWithFields certDto, Long companyId, Map<String, List<FormAnswerItem>> extMap, Map<Long, String> companyTypeNameMap) {
        if (certDto == null || extMap == null || companyId == null) {
            return;
        }
        String typeNames = companyTypeNameMap.get(companyId);
        if (StringUtils.isBlank(typeNames)) {
            return;
        }
        certDto.getFields().stream().filter(f -> PRACTITIONER_TYPE_NAME_FIELD.equals(f.getFieldProperty())).findFirst().ifPresent(f -> extMap.put(f.getAnswerMapKey(), Collections.singletonList(new FormAnswerItem(typeNames))));
    }

    private List<CertWithFields> determineCert(GlobalConfigBo defaultCert, boolean isOffer, boolean isExpert) {
        List<CertWithFields> certs = new ArrayList<>();
        if (!isOffer && !isExpert) {
            CertWithFields personCertDto = defaultCert.getDefaultPersonalCert() == null ? null : certTemplateService.getPermitList(defaultCert.getDefaultPersonalCert(), false);
            certs.add(personCertDto);
            CertWithFields companyCertDto = defaultCert.getDefaultCompanyCert() == null ? null : certTemplateService.getPermitList(defaultCert.getDefaultCompanyCert(), false);
            certs.add(companyCertDto);
        }
        if (isOffer) {
            CertWithFields offerCertDto = certTemplateService.getPermitList(defaultCert.getDefaultOfferCert(), false);
            certs.add(offerCertDto);
        }
        if (isExpert) {
            CertWithFields expertCert = certTemplateService.getPermitList(defaultCert.getDefaultExpertCert(), false);
            certs.add(expertCert);
        }
        return certs;
    }

    private XhyFormAnswer genResults(ZpMemberCert memberCert, CertWithFields dto, Date now, Map<String, List<FormAnswerItem>> extFieldValueMap) {
        Map<String, String> fieldValueMap = ReflectUtils.getFieldValueMap(memberCert);
        List<FormFieldBo> ansFields = dto.getFields().stream().map(e -> {
            FormFieldBo fieldBo = new FormFieldBo();
            BeanUtils.copyProperties(e, fieldBo);
            fieldBo.setAnswerItems(genAns(e, fieldValueMap, extFieldValueMap));
            return fieldBo;
        }).collect(Collectors.toList());
        FormFieldBo requiredEmpty = ansFields.stream().filter(FormFieldBo::getRequired).filter(e -> !Objects.equals(e.getFieldProperty(), CERT_NO.getFieldProperty())).filter(e -> e.getAnswerItems().isEmpty()).findAny().orElse(null);
        memberCert.setAwardStatus(requiredEmpty != null ? 0 : 1);
        XhyFormAnswer result = new XhyFormAnswer();
        result.setShId(memberCert.getShId());
        result.setRecordId(memberCert.getId());
        result.setFormId(dto.getFormId());
        result.setCreateTime(now);
        result.setUpdateTime(now);
        result.setId(SequenceUtils.getLongSequence());
        result.setAnswers(ansFields);
        result.setAnswer(result.assembleAnswerMap());
        return result;
    }

    private List<FormAnswerItem> genAns(FormFieldBo fieldBo, Map<String, String> fieldValueMap, Map<String, List<FormAnswerItem>> extFieldValueMap) {
        String answer = fieldValueMap.get(fieldBo.getFieldProperty());
        if (extFieldValueMap != null) {
            extFieldValueMap.entrySet().removeIf(e -> CollUtil.isEmpty(e.getValue()));
        }
        if (StringUtils.isBlank(answer) && extFieldValueMap != null && extFieldValueMap.containsKey(fieldBo.getAnswerMapKey())) {
            return extFieldValueMap.get(fieldBo.getAnswerMapKey());
        }
        if (StringUtils.isBlank(answer)) {
            answer = fieldBo.getDefaultValue();
        }
        // 性别文本还需保存选项编码；getByDesc 对未识别的值原样返回。
        if (GENDER.getFieldProperty().equals(fieldBo.getFieldProperty()) && StringUtils.isNotBlank(answer)) {
            String gender = GenderEnum.getByDesc(answer);
            if (!answer.equals(gender)) {
                return Collections.singletonList(new FormAnswerItem(answer, gender));
            }
        }
        return StringUtils.isBlank(answer) ? Collections.emptyList() : Collections.singletonList(new FormAnswerItem(answer));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateMemberCertImg(Long memberCertId, List<FormAnswerItem> answer, Integer shId) {
        Date now = new Date();
        // 主键 + 租户一次查回，跨租户 memberCertId 直接查不到
        ZpMemberCert memberCert = memberCertMapper.selectByPrimaryKeyWithTenant(memberCertId, shId);
        AssertUtils.error(memberCert == null, "未找到证书");
        // 证书也必须按当前租户查，避免数据不一致时读到别的协会模板
        ZpCert cert = certMapper.selectByPrimaryKeyWithTenant(memberCert.getCertId(), shId);
        if (cert == null) {
            throw new ValidateException("未找到证书模板！");
        }
        // 已按主键 + 租户查回，更新直接走主键；只写变更字段，避免整行覆盖并发修改
        ZpMemberCert update = new ZpMemberCert();
        update.setId(memberCertId);
        update.setCertImg(answer.stream().map(FormAnswerItem::getAnswer).collect(Collectors.joining(",")));
        update.setCertPdf("");
        update.setAwardStatus(1);
        update.setUpdateTime(now);
        memberCertMapper.updateByPrimaryKeySelective(update);
        formService.upsertStaticFieldAnswer(memberCert.getShId(), cert.getFormId(), memberCertId, CERT_IMG, answer);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void batchDeleteMemberCertImg(Integer shId, List<Long> ids, Long certId) {
        if (shId == null || ids == null || ids.isEmpty()) {
            return;
        }
        List<ZpMemberCert> memberCertList = getByMemberCertIds(shId, ids);
        if (memberCertList == null || memberCertList.isEmpty()) {
            return;
        }
        Date now = new Date();
        ZpMemberCert record = new ZpMemberCert();
        record.setCertImg("");
        record.setCertPdf("");
        record.setUpdateTime(now);
        ZPExample example = new ZPExample(ZpMemberCert.class);
        example.and().andEqualTo("shId", shId).andEqualTo("deleted", 0).andIn("id", ids);
        memberCertMapper.updateByExampleSelective(record, example);
        ZpCert cert = certMapper.selectByPrimaryKeyWithTenant(certId, shId);
        AssertUtils.error(cert == null, "未找到证书模板！");
        formService.upsertSingleFieldAnswerByRecordIds(shId, cert.getFormId(), ids, CERT_IMG, "");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteMemberCertById(Integer shId, Long id, boolean operateByAdmin, Long requestUser) {
        ZpMemberCert memberCert = memberCertMapper.selectByPrimaryKey(id);
        if (memberCert == null || memberCert.getDeleted()) {
            throw new ValidateException("未找到会员证书信息！");
        }
        if (!memberCert.getShId().equals(shId)) {
            throw new ValidateException("无操作权限！");
        }
        if (requestUser != null && !requestUser.equals(memberCert.getUserId())) {
            throw new ValidateException("无权限操作！");
        }
        ZpCert cert = certMapper.selectByPrimaryKey(memberCert.getCertId());
        if (!operateByAdmin) {
            throw new ValidateException("该证书不支持删除！");
        }
        deleteMemberCertByIdCore(shId, id, cert.getFormId());
        applicationContext.publishEvent(new MemberCertDeleteEvent(memberCert.getShId(), Collections.singletonList(memberCert.getId())));
        redisUtil.batchDel(Constants.MC_COUNT + shId + ":*");
    }

    @Override
    public void associateCertMobile(Integer shId, Long id, String mobile, String username) {
        ZPExample certExample = new ZPExample(ZpMemberCert.class);
        certExample.and().andEqualTo("shId", shId).andEqualTo("id", id).andEqualTo("deleted", 0);
        ZpMemberCert memberCert = memberCertMapper.selectByExampleLimitOne(certExample);
        Long userId = memberUserSpi.resolveUserIdForCertMobile(shId, mobile, username);
        memberCert.setUserId(userId);
        memberCertMapper.updateByPrimaryKeySelective(memberCert);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean batchUpdateCertFields(Integer shId, List<Long> ids, String fieldName, String fieldValue) {
        if (shId == null) {
            throw new NoAuthorityException();
        }
        if (CollUtil.isEmpty(ids)) {
            return false;
        }
        List<Long> distinctIds = ids.stream().filter(Objects::nonNull).distinct().collect(Collectors.toList());
        // 跨租户 id 会被 SQL 静默过滤，只处理当前协会的记录
        List<ZpMemberCert> memberCerts = getMemberCertByIds(distinctIds, shId);
        if (CollUtil.isEmpty(memberCerts)) {
            return false;
        }
        Map<Integer, List<Long>> memberCertIdMap = memberCerts.stream().collect(groupingBy(ZpMemberCert::getCertId, Collectors.mapping(ZpMemberCert::getId, Collectors.toList())));
        Map<Integer, ZpCert> certMap = certTemplateService.getCertByIds(new ArrayList<>(memberCertIdMap.keySet()), shId);
        for (Map.Entry<Integer, List<Long>> entry : memberCertIdMap.entrySet()) {
            Integer certId = entry.getKey();
            ZpCert cert = certMap.get(certId);
            if (cert == null) {
                throw new ValidateException("证书id{}不存在", certId);
            }
            formService.updateFieldAns(shId, cert.getFormId(), entry.getValue(), null, fieldValue, fieldName);
        }
        for (ZpMemberCert memberCert : memberCerts) {
            switch (fieldName) {
            case "awardSource": 
                memberCert.setAwardSource(fieldValue);
                break;
            case "awardTime": 
                memberCert.setAwardTime(DateUtil.parse(fieldValue));
                break;
            case "expireTime": 
                memberCert.setExpireTime(DateUtil.parse(fieldValue));
                break;
            default: 
                break;
            }
        }
        memberCertMapper.batchUpdateSelective(memberCerts);
        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void syncMemberExpireTime(Integer shId, Integer certId) {
        ZpCert cert = certMapper.selectByPrimaryKeyWithTenant(certId, shId);
        AssertUtils.error(cert == null, "更新失败，未找到证书模版！");
        List<ZpMemberCert> list = memberCertMapper.getExpireTimeDifList(shId, certId);
        if (list.isEmpty()) {
            return;
        }
        List<Long> mcIds = list.stream().map(ZpMemberCert::getId).collect(Collectors.toList());
        XhyFormField formField = formService.getFieldByProperty(shId, cert.getFormId(), EXPIRE_TIME.getFieldProperty());
        AssertUtils.error(formField == null, "更新失败，未找到证书有效期字段！");
        formService.upsertSingleFieldAnswerByRecordIds(shId, cert.getFormId(), mcIds, CERT_IMG, "");
        list.forEach(e -> {
            e.setCertImg("");
            e.setExpireTime(e.getMemberExpireTime());
            List<FormAnswerItem> answerItems = Collections.singletonList(new FormAnswerItem(DateUtils.formatDate(e.getMemberExpireTime())));
            formService.upsertStaticFieldAnswer(shId, cert.getFormId(), e.getId(), EXPIRE_TIME, answerItems);
        });
        memberCertMapper.batchUpdateSelective(list);
    }

    @Override
    public String genCertQrCode(Long memberCertId) {
        return genCertQrCode(memberCertId, null);
    }

    @Override
    public String genCertQrCode(Long memberCertId, Integer shId) {
        // 管理端/截图端都带租户查询；公开链路（shId=null）保持按 id 的旧行为
        ZpMemberCert memberCert = shId == null ? memberCertMapper.selectByPrimaryKey(memberCertId) : memberCertMapper.selectByPrimaryKeyWithTenant(memberCertId, shId);
        if (memberCert == null) {
            throw new ValidateException("未找到证书");
        }
        if (StringUtils.isNotBlank(memberCert.getQrCode())) {
            return memberCert.getQrCode();
        }
        ChamberBo chamber = chamberReadSpi.getById(memberCert.getShId());
        String qrCode = genQrCode(chamber, memberCertId);
        persistQrCode(memberCertId, qrCode);
        return qrCode;
    }

    @Override
    public Map<String, Object> createQrCode(Integer shId) {
        long id = SequenceUtils.getLongSequence();
        ChamberBo chamber = chamberReadSpi.getById(shId);
        String qrCode = genQrCode(chamber, id);
        Map<String, Object> map = new HashMap<>(2);
        map.put("id", id);
        map.put("qrCode", qrCode);
        return map;
    }

    @Override
    public void setQrCode(ZpMemberCert mc) {
        ChamberBo chamber = chamberReadSpi.getById(mc.getShId());
        setQrCodeUrl(mc.getId(), genQrCode(chamber, mc.getId()));
    }

    @Override
    @Async("heavyTaskExecutor")
    public void batchGenCertQrCode(Integer certId, Integer shId, String redisKey) {
        ZPExample example = new ZPExample(ZpMemberCert.class);
        example.and().andEqualTo("shId", shId).andEqualTo("certId", certId).andEqualTo("qrCode", "").andEqualTo("auditStatus", 1).andEqualTo("deleted", 0);
        example.selectProperties("id");
        int count = memberCertMapper.selectCountByExample(example);
        int limit = 1000;
        int page = count / limit + (count % limit == 0 ? 0 : 1);
        ChamberBo chamber = chamberReadSpi.getById(shId);
        if (chamber == null) {
            return;
        }
        Long lastId = 0L;
        example.setOrderByClause(" id asc limit 1000 ");
        for (int i = 0; i < page; i++) {
            example.and().andGreaterThan("id", lastId);
            List<ZpMemberCert> memberCerts = memberCertMapper.selectByExample(example);
            if (memberCerts.isEmpty()) {
                break;
            }
            for (ZpMemberCert memberCert : memberCerts) {
                memberCert.setQrCode(genQrCode(chamber, memberCert.getId()));
                memberCert.setUpdateTime(new Date());
            }
            lastId = memberCerts.get(memberCerts.size() - 1).getId();
            memberCertMapper.batchUpdateSelective(memberCerts);
        }
    }

    @Override
    public void batchNoticeRecipients(Integer shId, List<Long> ids) {
        if (shId == null || ids == null || ids.isEmpty()) {
            return;
        }
        applicationContext.publishEvent(new MemberCertBatchNoticeEvent(shId, ids));
    }

    @Override
    public Map<String, Object> judgeCertIsRedundant(Integer shId, Integer certId, String idCard, String companyName, Long memberCertId) {
        Map<String, Object> map = new HashMap<>();
        ZpCert cert = certMapper.selectByPrimaryKeyWithTenant(certId, shId);
        AssertUtils.error(cert == null, "证书模板不存在！");
        if (!cert.getIsOnlyOne()) {
            return map;
        }
        if (StringUtils.isBlank(companyName) && StringUtils.isBlank(idCard)) {
            throw new ValidateException("缺少证书主体信息！");
        }
        ZPExample example = new ZPExample(ZpMemberCert.class);
        Example.Criteria criteria = example.or().andEqualTo("shId", shId).andEqualTo("certId", certId).andEqualTo("deleted", 0);
        if (memberCertId != null) {
            criteria.andNotEqualTo("id", memberCertId);
        }
        if (StringUtils.isNotBlank(idCard)) {
            criteria.andEqualTo("idCard", idCard);
        }
        if (StringUtils.isNotBlank(companyName)) {
            criteria.andEqualTo("companyName", companyName);
        }
        ZpMemberCert memberCert = memberCertMapper.selectByExampleLimitOne(example);
        if (memberCert != null) {
            throw new ValidateException("同主体证书已存在，无法保存！");
        }
        return map;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void batchGenNo(Integer certId, List<Long> mcIds, Integer shId) {
        // 查询条件带 shId，跨租户 certId 直接查不到
        ZPExample certExample = new ZPExample(ZpCert.class);
        certExample.or().andEqualTo("id", certId).andEqualTo("shId", shId);
        ZpCert cert = certMapper.selectByExampleLimitOne(certExample);
        AssertUtils.error(cert == null, "未找到证书模板信息");
        CertNoGenerateSpi.CertNoBatchHandle certNoBatchHandle = certNoGenerateSpi.openBatch(cert.getShId(), certId);
        List<ZpMemberCert> memberCertList = getMemberCertByIds(mcIds, shId);
        Map<Long, ZpMemberCert> memberCertMap = memberCertList.stream().collect(Collectors.toMap(ZpMemberCert::getId, e -> e));
        List<XhyFormAnswer> formAnswers = formService.getAnsByRecordIds(cert.getShId(), cert.getFormId(), mcIds);
        Map<Long, XhyFormAnswer> answerMap = formAnswers.stream().collect(Collectors.toMap(XhyFormAnswer::getRecordId, e -> e));
        mcIds.forEach(e -> {
            ZpMemberCert memberCert = memberCertMap.get(e);
            XhyFormAnswer formAnswer = answerMap.get(e);
            if (memberCert != null && StringUtils.isBlank(memberCert.getCertNo()) && formAnswer != null) {
                String certNo = certNoBatchHandle.nextNo(formAnswer.getAnswers());
                memberCert.setCertNo(certNo);
                formAnswer.getAnswer().put(CERT_NO.getId().toString(), Collections.singletonList(new FormAnswerItem(certNo)));
            }
        });
        certNoBatchHandle.commit();
        memberCertMapper.batchUpdateSelective(memberCertList);
        formService.batchUpdateAnswer(formAnswers);
    }

    @Override
    public List<ZpMemberCert> getEffectiveMemberCertByUserId(Integer certId, Long userId) {
        ZpCert cert = certMapper.selectByPrimaryKey(certId);
        if (cert == null) {
            return Collections.emptyList();
        }
        UserBo user = toUserBo(userService.getById(userId));
        if (user == null) {
            return Collections.emptyList();
        }
        return getEffectiveMemberCert(certId, userId, user.getCompanyId(), cert.getType(), cert.getTemporaryValid());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateExpireTimeAndRegenerateImg(Long mcId, Date endTime) {
        ZpMemberCert memberCert = memberCertMapper.selectByPrimaryKey(mcId);
        if (memberCert == null || memberCert.getDeleted()) {
            return;
        }
        ZpCert cert = certMapper.selectByPrimaryKey(memberCert.getCertId());
        updateExpireTime(mcId, endTime, cert.getFormId());
        memberCert = memberCertMapper.selectByPrimaryKey(mcId);
        certAutoGenService.certAutoGenerateImg(memberCert.getShId(), memberCert.getCertId(), Collections.singletonList(memberCert));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateExpireTimeIfLater(Integer shId, Long mcId, Date endTime) {
        if (shId == null || mcId == null || mcId <= 0 || endTime == null) {
            return;
        }
        // 必须锁后比较当前期限；无限期证书不能被有限日期收窄，相同日期也不重复清图。
        ZpMemberCert memberCert = memberCertMapper.selectByIdForUpdate(shId, mcId);
        if (memberCert == null || memberCert.getExpireTime() == null || !endTime.after(memberCert.getExpireTime())) {
            return;
        }
        ZpCert cert = certMapper.selectByPrimaryKey(memberCert.getCertId());
        if (cert == null || Boolean.TRUE.equals(cert.getDeleted()) || !Objects.equals(shId, cert.getShId()) || cert.getFormId() == null) {
            throw new ValidateException("会员证书模板不存在，无法同步有效期！");
        }
        // 仅写实际变化字段，不改颁发时间，也不把查询快照中的其他证书属性写回。
        ZpMemberCert update = new ZpMemberCert();
        update.setId(mcId);
        update.setExpireTime(endTime);
        update.setCertImg("");
        update.setUpdateTime(new Date());
        memberCertMapper.updateByPrimaryKeySelective(update);
        formService.upsertStaticFieldAnswer(shId, cert.getFormId(), mcId, EXPIRE_TIME, Collections.singletonList(new FormAnswerItem(DateUtil.format(endTime, "yyyy-MM-dd"))));
        // 这里只写既有生图队列，与证书/会费事务同进退；外部图片生成由消费者完成。
        certAutoGenService.certAutoGenerateImg(shId, memberCert.getCertId(), Collections.singletonList(memberCert));
    }

    @Override
    public int countEffectiveDefaultCerts(Integer shId, List<Integer> defaultCertIds) {
        if (shId == null || CollUtil.isEmpty(defaultCertIds)) {
            return 0;
        }
        return memberCertMapper.countEffectiveDefaultCerts(shId, defaultCertIds);
    }

    @Override
    public UpdateMemberCertStatBo updateMemberCertFromMemberForm(Integer shId, List<Integer> defaultCertIds, Set<Integer> syncPayedToCertIds) {
        UpdateMemberCertStatBo stat = new UpdateMemberCertStatBo();
        if (shId == null || CollUtil.isEmpty(defaultCertIds)) {
            return stat;
        }
        XhyGlobalFormConfig formConfig = formService.getGlobalFormConfig(shId);
        Map<Integer, CertWithFields> certTemplateCache = new HashMap<>();
        Long lastId = 0L;
        final int batchSize = 1000;
        while (true) {
            List<EffectiveDefaultCertBo> batch = memberCertMapper.listEffectiveDefaultCerts(shId, defaultCertIds, lastId, batchSize);
            if (CollUtil.isEmpty(batch)) {
                break;
            }
            stat.addRound();
            processUpdateMemberCertBatch(shId, formConfig, certTemplateCache, batch, syncPayedToCertIds, stat);
            lastId = batch.get(batch.size() - 1).getMemberCert().getId();
            if (batch.size() < batchSize) {
                break;
            }
        }
        return stat;
    }

    /**
     * 处理一批有效默认证：批量预加载比对所需数据 → 逐条决策更新 → 按模板汇总入队生图。
     */
    private void processUpdateMemberCertBatch(Integer shId, XhyGlobalFormConfig formConfig, Map<Integer, CertWithFields> certTemplateCache, List<EffectiveDefaultCertBo> batch, Set<Integer> syncPayedToCertIds, UpdateMemberCertStatBo stat) {
        // 1. 收集本批证书关联的会员/单位/用户主体 ID，供后续批量拉表单
        List<Long> memberIds = batch.stream().map(EffectiveDefaultCertBo::getMemberId).filter(id -> id != null && id > 0).distinct().collect(Collectors.toList());
        List<Long> companyIds = batch.stream().map(EffectiveDefaultCertBo::getCompanyId).filter(id -> id != null && id > 0).distinct().collect(Collectors.toList());
        List<Long> userIds = batch.stream().map(EffectiveDefaultCertBo::getUserId).filter(id -> id != null && id > 0).distinct().collect(Collectors.toList());
        // 2. 批量加载会员/单位/用户表单答案，按 recordId → answerMapKey → AnswerItems 索引，避免循环内单条查库
        Map<Long, Map<String, List<FormAnswerItem>>> memberMap = loadAnswerKeyMap(shId, formConfig.getMemberPool(), memberIds);
        Map<Long, Map<String, List<FormAnswerItem>>> companyMap = loadAnswerKeyMap(shId, formConfig.getCompanyPool(), companyIds);
        Map<Long, Map<String, List<FormAnswerItem>>> userMap = loadAnswerKeyMap(shId, formConfig.getUserPool(), userIds);
        // 3. 按证书表单 formId 分组 mcId；formId 缺失时从证书模板缓存补齐
        Map<Long, List<Long>> mcIdsByFormId = new HashMap<>();
        for (EffectiveDefaultCertBo item : batch) {
            Long formId = item.getFormId();
            if (formId == null && item.getMemberCert() != null) {
                CertWithFields template = getCertTemplateCached(item.getMemberCert().getCertId(), certTemplateCache);
                formId = template == null ? null : template.getFormId();
                item.setFormId(formId);
            }
            if (formId == null || item.getMemberCert() == null) {
                continue;
            }
            mcIdsByFormId.computeIfAbsent(formId, k -> new ArrayList<>()).add(item.getMemberCert().getId());
        }
        // 4. 按 formId 批量加载当前证书实例表单答案，再反查为 mcId → XhyFormAnswer，供字段比对
        Map<Long, XhyFormAnswer> certAnswerByMcId = new HashMap<>();
        for (Map.Entry<Long, List<Long>> entry : mcIdsByFormId.entrySet()) {
            List<XhyFormAnswer> answers = formService.getAnsByRecordIds(shId, entry.getKey(), entry.getValue());
            if (CollUtil.isEmpty(answers)) {
                continue;
            }
            for (XhyFormAnswer answer : answers) {
                certAnswerByMcId.put(answer.getRecordId(), answer);
            }
        }
        // 5. 逐条比对并决策（规则1~4）；单条异常记失败并继续，不中断本批
        //    needGenImgByCertId：本批需要补图/重生图的证书，按 certId 汇总，避免循环内多次入队
        //    promoteAwardMcIds：字段已齐、仅需提升颁发状态的证书，本批结束后统一批量更新
        Map<Integer, List<ZpMemberCert>> needGenImgByCertId = new HashMap<>();
        List<Long> promoteAwardMcIds = new ArrayList<>();
        for (EffectiveDefaultCertBo item : batch) {
            ZpMemberCert memberCert = item.getMemberCert();
            if (memberCert == null) {
                continue;
            }
            try {
                dealOneEffectiveDefaultCert(shId, item, memberMap, companyMap, userMap, certTemplateCache, certAnswerByMcId, needGenImgByCertId, promoteAwardMcIds, syncPayedToCertIds, stat);
            } catch (Exception e) {
                stat.addFailed();
                log.error("【会员证更新task】处理证书异常 shId={} mcId={} certId={}", shId, memberCert.getId(), memberCert.getCertId(), e);
            }
        }
        // 6. 本批结束后：先批量提升颁发状态，再预检过滤 Node 必失败的证书，最后入队
        batchPromoteCertToAwarded(promoteAwardMcIds);
        preCheckCanNodeGenerateImg(shId, needGenImgByCertId, certTemplateCache, certAnswerByMcId, stat);
        needGenImgByCertId.forEach((certId, list) -> certAutoGenService.certAutoGenerateImg(shId, certId, list, CertAutoGenTaskSourceEnum.MEMBER_CERT_SYNC.getCode()));
    }

    // ==================== 生图预检：对齐 Node checkInfo + 页面解析 ====================
    /**
     * 匹配 #{fieldName} 占位符
     */
    private static final java.util.regex.Pattern PLACEHOLDER_PATTERN = java.util.regex.Pattern.compile("#\\{([^}]+)\\}");
    /**
     * 日期字段后缀归一：#{颁发日期-年月} → 颁发日期（对齐 Node normalizeDatePermitName）
     */
    private static final java.util.regex.Pattern DATE_SUFFIX_PATTERN = java.util.regex.Pattern.compile("-(年月|年)$");

    /**
     * 预检：对齐 Node certAutoForNode.vue 的 checkInfo + 页面解析，过滤 Node 必失败的生图任务。
     * 会从 needGenImgByCertId 中移除不可能生成图片的成员证，被移除的计入 stat.skipped。
     */
    private void preCheckCanNodeGenerateImg(Integer shId, Map<Integer, List<ZpMemberCert>> needGenImgByCertId, Map<Integer, CertWithFields> certTemplateCache, Map<Long, XhyFormAnswer> certAnswerByMcId, UpdateMemberCertStatBo stat) {
        Iterator<Map.Entry<Integer, List<ZpMemberCert>>> certIter = needGenImgByCertId.entrySet().iterator();
        while (certIter.hasNext()) {
            Map.Entry<Integer, List<ZpMemberCert>> entry = certIter.next();
            Integer certId = entry.getKey();
            List<ZpMemberCert> mcList = entry.getValue();
            // 1. 加载证书页（带 editorContent），无页则全跳过
            List<ZpCertPage> pages;
            try {
                pages = certTemplateService.findByCertId(shId, certId, true);
            } catch (Exception e) {
                log.warn("【会员证更新task】预检查-加载证书页失败 certId={}，跳过{}条", certId, mcList.size(), e);
                skipAll(stat, mcList);
                certIter.remove();
                continue;
            }
            if (CollUtil.isEmpty(pages)) {
                log.warn("【会员证更新task】预检查-跳过 certId={} 无证书页，共{}条", certId, mcList.size());
                skipAll(stat, mcList);
                certIter.remove();
                continue;
            }
            // 2. 提取所有页 editorContent 中 #{fieldName} 占位符
            Set<String> renderFieldNames = extractRenderFieldNames(pages);
            CertWithFields template = certTemplateCache.get(certId);
            Long formId = template != null ? template.getFormId() : null;
            // 3. 逐个 MC 检查
            Iterator<ZpMemberCert> mcIter = mcList.iterator();
            while (mcIter.hasNext()) {
                ZpMemberCert mc = mcIter.next();
                // 3.1 多模板：必须能解析到页
                if (template != null && Boolean.TRUE.equals(template.getMultiTemplate())) {
                    try {
                        Integer resolvedId = certTemplateService.getMultiTemplatePageIds(shId, template.getMultiType(), certId, mc.getId());
                        if (resolvedId == null) {
                            log.warn("【会员证更新task】预检查-多模板未匹配 mcId={} certId={}", mc.getId(), certId);
                            stat.addSkipped();
                            mcIter.remove();
                            continue;
                        }
                    } catch (Exception e) {
                        log.warn("【会员证更新task】预检查-多模板解析异常 mcId={} certId={}，跳过", mc.getId(), certId, e);
                        stat.addSkipped();
                        mcIter.remove();
                        continue;
                    }
                }
                // 3.2 必填占位符检查：模板引用字段在证书答案中是否已填
                if (!renderFieldNames.isEmpty()) {
                    XhyFormAnswer certAnswer = certAnswerByMcId.get(mc.getId());
                    if (certAnswer == null && formId != null) {
                        try {
                            certAnswer = formService.getAnsByRecordIdLimitOne(shId, formId, mc.getId());
                        } catch (Exception e) {
                            log.warn("【会员证更新task】预检查-加载答案失败 mcId={}", mc.getId(), e);
                        }
                    }
                    if (!checkRenderRequiredFields(certAnswer, renderFieldNames)) {
                        log.warn("【会员证更新task】预检查-必填渲染字段无值 mcId={} certId={}", mc.getId(), certId);
                        stat.addSkipped();
                        mcIter.remove();
                    }
                }
            }
            if (mcList.isEmpty()) {
                certIter.remove();
            }
        }
    }

    private void skipAll(UpdateMemberCertStatBo stat, List<ZpMemberCert> mcList) {
        for (int i = 0; i < mcList.size(); i++) {
            stat.addSkipped();
        }
    }

    /**
     * 从证书页 editorContent 中提取 #{fieldName} 占位符字段名。
     * 对齐 Node getCertImgSettingArr + normalizeDatePermitName，排除 certMinaCode/memberCertMinaCode。
     */
    private Set<String> extractRenderFieldNames(List<ZpCertPage> pages) {
        Set<String> names = new HashSet<>();
        for (ZpCertPage page : pages) {
            List<ZpCertPageContent> contents = page.getCertPageContentList();
            if (CollUtil.isEmpty(contents)) {
                continue;
            }
            for (ZpCertPageContent content : contents) {
                String editor = content.getEditorContent();
                if (StringUtils.isBlank(editor)) {
                    continue;
                }
                java.util.regex.Matcher m = PLACEHOLDER_PATTERN.matcher(editor);
                while (m.find()) {
                    String rawName = m.group(1);
                    String normalized = DATE_SUFFIX_PATTERN.matcher(rawName).replaceFirst("");
                    if ("certMinaCode".equals(normalized) || "memberCertMinaCode".equals(normalized)) {
                        continue;
                    }
                    names.add(normalized);
                }
            }
        }
        return names;
    }

    /**
     * 检查证书答案是否覆盖所有必填渲染字段（对齐 Node checkInfo）。
     * 字段未匹配时放行（Node 仅 warning），必填且无值才返回 false。
     */
    private boolean checkRenderRequiredFields(XhyFormAnswer certAnswer, Set<String> renderFieldNames) {
        if (renderFieldNames.isEmpty()) {
            return true;
        }
        if (certAnswer == null || CollUtil.isEmpty(certAnswer.getAnswers())) {
            return false;
        }
        Map<String, FormFieldBo> fieldMap = certAnswer.getAnswers().stream().filter(f -> StringUtils.isNotBlank(f.getFieldName())).collect(Collectors.toMap(FormFieldBo::getFieldName, f -> f, (a, b) -> a));
        for (String fieldName : renderFieldNames) {
            FormFieldBo field = fieldMap.get(fieldName);
            if (field == null) {
                continue; // Node 仅 warning，保守放行
            }
            if (Boolean.TRUE.equals(field.getRequired()) && StringUtils.isBlank(field.getAnswer())) {
                return false;
            }
        }
        return true;
    }

    /**
     * 处理单条有效默认证：用会员信息算出期望字段，与证书当前答案比对后按规则 1~4 决策。
     * <p>
     * 规则1：字段一致且已有证书图 → 通常跳过；若仍为未颁发则仅提升为已颁发<br>
     * 规则2：字段一致但无证书图 → 仅汇总补图；未颁发则同时改为已颁发<br>
     * 规则3：映射后必填仍缺失 → 跳过（不用空值覆盖，未颁发保持 0）<br>
     * 规则4：任一可比对字段不一致 → 更新表单+实体、清空图片并汇总入队重生；必填已齐则改为已颁发
     * <p>
     * 未颁发（awardStatus=0）特殊逻辑：发证时因必填未齐会落成未颁发；本任务在确认「会员侧能补齐全部证书必填」后，
     * 将其改为已颁发（1）。必填仍缺则不改状态。
     */
    private void dealOneEffectiveDefaultCert(Integer shId, EffectiveDefaultCertBo item, Map<Long, Map<String, List<FormAnswerItem>>> memberMap, Map<Long, Map<String, List<FormAnswerItem>>> companyMap, Map<Long, Map<String, List<FormAnswerItem>>> userMap, Map<Integer, CertWithFields> certTemplateCache, Map<Long, XhyFormAnswer> certAnswerByMcId, Map<Integer, List<ZpMemberCert>> needGenImgByCertId, List<Long> promoteAwardMcIds, Set<Integer> syncPayedToCertIds, UpdateMemberCertStatBo stat) {
        ZpMemberCert memberCert = item.getMemberCert();
        // 1. 取证书模板字段定义；模板不存在则无法比对，计为跳过
        CertWithFields template = getCertTemplateCached(memberCert.getCertId(), certTemplateCache);
        if (template == null || CollUtil.isEmpty(template.getFields())) {
            stat.addSkipped();
            return;
        }
        // 2. 合并该主体在会员/单位/用户表单中的答案，作为「会员侧」数据源
        Map<String, List<FormAnswerItem>> extMap = buildExtFieldValueMap(item, memberMap, companyMap, userMap);
        // 3. 取出证书当前表单答案，按字段 id 索引，便于与期望值比对
        XhyFormAnswer certAnswer = certAnswerByMcId.get(memberCert.getId());
        Map<Long, List<FormAnswerItem>> currentByFieldId = new HashMap<>();
        if (certAnswer != null && CollUtil.isNotEmpty(certAnswer.getAnswers())) {
            for (FormFieldBo fieldBo : certAnswer.getAnswers()) {
                currentByFieldId.put(fieldBo.getId(), fieldBo.getAnswerItems());
            }
        }
        boolean requiredMissing = false;
        boolean hasDiff = false;
        // fieldsToApply：本证需要同步的期望字段（含与当前一致的，便于规则4整单写回）
        List<FormFieldBo> fieldsToApply = new ArrayList<>();
        // 4. 遍历模板字段：算期望答案、检测必填缺失与差异
        //    跳过 awardTime/awardSource/certImg/certNo（编号/颁发信息/图片不随会员信息强行覆盖）；
        //    expireTime 仅对个人/单位会员证同步"已缴费至"，其余证书仍跳过
        boolean syncPayedToExpire = CollUtil.isNotEmpty(syncPayedToCertIds) && syncPayedToCertIds.contains(memberCert.getCertId());
        for (FormFieldBo templateField : template.getFields()) {
            String fieldProperty = templateField.getFieldProperty();
            boolean isExpireField = EXPIRE_TIME.getFieldProperty().equals(fieldProperty);
            if (isSyncSkippedProperty(fieldProperty) && !(syncPayedToExpire && isExpireField)) {
                continue;
            }
            List<FormAnswerItem> expected;
            if (syncPayedToExpire && isExpireField) {
                // 个人/单位会员证：证书有效期期望值 = 会员"已缴费至"
                if (item.getPayedTo() == null) {
                    // 会员未缴费/已缴费至为空：不强制改证书有效期，保持原值
                    continue;
                }
                expected = Collections.singletonList(new FormAnswerItem(DateUtil.format(item.getPayedTo(), "yyyy-MM-dd")));
            } else {
                // 期望值：按 answerMapKey 从会员侧取；无来源则不强制改
                expected = resolveExpectedAnswer(templateField, extMap);
            }
            boolean expectedEmpty = isAnswerEmpty(expected);
            // 必填且会员侧仍无值 → 标记规则3
            if (Boolean.TRUE.equals(templateField.getRequired()) && expectedEmpty) {
                requiredMissing = true;
                break;
            }
            // 无期望值：不参与比对、也不写入 fieldsToApply，避免用空覆盖已有内容
            if (expectedEmpty) {
                continue;
            }
            List<FormAnswerItem> current = currentByFieldId.get(templateField.getId());
            if (!Objects.equals(FormAnswerUtils.getAnswer(current), FormAnswerUtils.getAnswer(expected))) {
                hasDiff = true;
            }
            FormFieldBo applyField = new FormFieldBo();
            BeanUtils.copyProperties(templateField, applyField);
            applyField.setAnswerItems(expected);
            fieldsToApply.add(applyField);
        }
        // 5. 规则3：会员侧填不满证书必填 → 跳过更新（未颁发也不提升状态）
        if (requiredMissing) {
            stat.addSkipped();
            return;
        }
        // 走到此处说明：可比对的证书必填均可由会员侧补齐，未颁发证允许改为已颁发
        boolean unawarded = isUnawardedCert(memberCert);
        boolean hasCertImg = StringUtils.isNotBlank(memberCert.getCertImg());
        // 6. 字段相对会员侧完全一致
        if (!hasDiff) {
            // 特殊：字段已齐但仍为未颁发 → 先记入本批提升列表（循环结束后批量 UPDATE），有图则不再入队；无图走下方补图
            if (unawarded) {
                promoteAwardMcIds.add(memberCert.getId());
                memberCert.setAwardStatus(1);
            }
            // 规则1：已有证书图 → 无字段变更则结束（若刚提升颁发状态仍计为已更新）
            if (hasCertImg) {
                if (unawarded) {
                    stat.addUpdated();
                } else {
                    stat.addSkipped();
                }
                return;
            }
            // 规则2：无图 → 仅加入补图队列，不改正文字段
            needGenImgByCertId.computeIfAbsent(memberCert.getCertId(), k -> new ArrayList<>()).add(memberCert);
            stat.addUpdated();
            return;
        }
        // 7. 规则4：存在差异 → 写回证书表单答案（无答案则新建，有则按字段 id 覆盖）
        if (certAnswer == null) {
            certAnswer = new XhyFormAnswer();
            certAnswer.setId(SequenceUtils.getLongSequence());
            certAnswer.setShId(shId);
            certAnswer.setFormId(template.getFormId());
            certAnswer.setRecordId(memberCert.getId());
            certAnswer.setCreateTime(new Date());
            certAnswer.setAnswers(fieldsToApply);
        } else {
            if (certAnswer.getAnswers() == null) {
                certAnswer.setAnswers(new ArrayList<>());
            }
            Map<Long, FormFieldBo> answerFieldMap = certAnswer.getAnswers().stream().collect(Collectors.toMap(FormFieldBo::getId, e -> e, (a, b) -> a));
            for (FormFieldBo applyField : fieldsToApply) {
                FormFieldBo exist = answerFieldMap.get(applyField.getId());
                if (exist != null) {
                    exist.setAnswerItems(applyField.getAnswerItems());
                } else {
                    certAnswer.getAnswers().add(applyField);
                }
            }
        }
        certAnswer.setUpdateTime(new Date());
        formService.saveAnswers(certAnswer, false);
        // 8. 同步实体静态列（username/companyName 等），清空证书图触发重生；
        //    未颁发且必填已齐 → 同步改为已颁发
        ZpMemberCert updateCert = new ZpMemberCert();
        updateCert.setId(memberCert.getId());
        Map<String, String> fieldMap = fieldsToApply.stream().filter(e -> StringUtils.isNotBlank(e.getFieldProperty())).filter(e -> !isCertOwnProperty(e.getFieldProperty())).collect(Collectors.toMap(FormFieldBo::getFieldProperty, FormFieldBo::getAnswer, (a, b) -> a));
        ReflectUtils.setProps(fieldMap, updateCert);
        updateCert.setCertImg("");
        if (unawarded) {
            updateCert.setAwardStatus(1);
            memberCert.setAwardStatus(1);
        }
        updateCert.setUpdateTime(new Date());
        memberCertMapper.updateByPrimaryKeySelective(updateCert);
        memberCert.setCertImg("");
        // 证书表单中的 certImg 字段一并清空，与实体保持一致
        formService.upsertStaticFieldAnswer(shId, template.getFormId(), memberCert.getId(), CERT_IMG, Collections.singletonList(new FormAnswerItem("")));
        // 9. 汇总到本批生图队列（由 processUpdateMemberCertBatch 末尾统一入队）
        needGenImgByCertId.computeIfAbsent(memberCert.getCertId(), k -> new ArrayList<>()).add(memberCert);
        stat.addUpdated();
    }

    /**
     * 是否未颁发证书（awardStatus=0）。发证时必填未齐会落此状态。
     */
    private boolean isUnawardedCert(ZpMemberCert memberCert) {
        return memberCert != null && Objects.equals(memberCert.getAwardStatus(), 0);
    }

    /**
     * 批量将未颁发证书提升为已颁发。
     * <p>
     * 仅处理「字段已齐、无正文差异」路径汇总的 mcId；规则4 有差异写回时已在单条 UPDATE 中带上 awardStatus。
     */
    private void batchPromoteCertToAwarded(List<Long> mcIds) {
        if (CollUtil.isEmpty(mcIds)) {
            return;
        }
        memberCertMapper.batchPromoteAwardStatus(mcIds);
    }

    private Map<Long, Map<String, List<FormAnswerItem>>> loadAnswerKeyMap(Integer shId, Long formId, List<Long> recordIds) {
        if (formId == null || CollUtil.isEmpty(recordIds)) {
            return Collections.emptyMap();
        }
        List<XhyFormAnswer> answers = formService.getAnsByRecordIds(shId, formId, recordIds);
        if (CollUtil.isEmpty(answers)) {
            return Collections.emptyMap();
        }
        return answers.stream().collect(Collectors.toMap(XhyFormAnswer::getRecordId, XhyFormAnswer::answerKeyItemMap, (a, b) -> a));
    }

    private Map<String, List<FormAnswerItem>> buildExtFieldValueMap(EffectiveDefaultCertBo item, Map<Long, Map<String, List<FormAnswerItem>>> memberMap, Map<Long, Map<String, List<FormAnswerItem>>> companyMap, Map<Long, Map<String, List<FormAnswerItem>>> userMap) {
        Map<String, List<FormAnswerItem>> extMap = new HashMap<>();
        if (item.getMemberId() != null && item.getMemberId() > 0) {
            extMap.putAll(memberMap.getOrDefault(item.getMemberId(), Collections.emptyMap()));
        }
        Integer memberType = item.getMemberType();
        if (memberType != null && memberType == 2 && item.getCompanyId() != null && item.getCompanyId() > 0) {
            extMap.putAll(companyMap.getOrDefault(item.getCompanyId(), Collections.emptyMap()));
        } else if (item.getUserId() != null && item.getUserId() > 0) {
            extMap.putAll(userMap.getOrDefault(item.getUserId(), Collections.emptyMap()));
        } else if (item.getCompanyId() != null && item.getCompanyId() > 0) {
            extMap.putAll(companyMap.getOrDefault(item.getCompanyId(), Collections.emptyMap()));
        }
        return extMap;
    }

    private List<FormAnswerItem> resolveExpectedAnswer(FormFieldBo field, Map<String, List<FormAnswerItem>> extMap) {
        // certNo / expireTime 已在 isSyncSkippedProperty 中跳过，此处只按 answerMapKey 取会员侧答案
        if (extMap == null || !extMap.containsKey(field.getAnswerMapKey())) {
            return Collections.emptyList();
        }
        List<FormAnswerItem> answer = extMap.get(field.getAnswerMapKey());
        return CollUtil.isEmpty(answer) ? Collections.emptyList() : answer;
    }

    /**
     * 不随会员信息同步的证书字段。expireTime 特殊：个人/单位会员证需随"已缴费至"同步，
     * 因此在比对处按 {@code syncPayedToCertIds} 单独放行，而非全局跳过。
     */
    private boolean isSyncSkippedProperty(String fieldProperty) {
        return AWARD_TIME.getFieldProperty().equals(fieldProperty) || AWARD_SOURCE.getFieldProperty().equals(fieldProperty) || CERT_IMG.getFieldProperty().equals(fieldProperty) || CERT_NO.getFieldProperty().equals(fieldProperty) || EXPIRE_TIME.getFieldProperty().equals(fieldProperty);
    }

    /**
     * 证书实例自身属性（编号/颁发时间/颁发来源/图片），由发证动作决定，永不写回实体静态列。
     * expireTime 不在此列：个人/单位会员证已把"已缴费至"并入 fieldsToApply，需要写回 zp_member_cert.expire_time。
     */
    private boolean isCertOwnProperty(String fieldProperty) {
        return AWARD_TIME.getFieldProperty().equals(fieldProperty) || AWARD_SOURCE.getFieldProperty().equals(fieldProperty) || CERT_IMG.getFieldProperty().equals(fieldProperty) || CERT_NO.getFieldProperty().equals(fieldProperty);
    }

    private boolean isAnswerEmpty(List<FormAnswerItem> items) {
        if (CollUtil.isEmpty(items)) {
            return true;
        }
        return items.stream().allMatch(e -> e == null || StringUtils.isBlank(e.getAnswer()));
    }

    private CertWithFields getCertTemplateCached(Integer certId, Map<Integer, CertWithFields> cache) {
        if (certId == null) {
            return null;
        }
        return cache.computeIfAbsent(certId, id -> {
            try {
                return certTemplateService.getPermitList(id, false);
            } catch (Exception e) {
                log.warn("【会员证更新task】加载证书模板失败 certId={}", id, e);
                return null;
            }
        });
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
