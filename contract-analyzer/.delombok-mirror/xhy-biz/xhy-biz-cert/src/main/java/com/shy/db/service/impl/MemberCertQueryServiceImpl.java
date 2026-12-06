package com.shy.db.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DatePattern;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.exceptions.ValidateException;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.google.common.collect.Lists;
import com.shy.common.bo.*;
import com.shy.common.enums.FormFieldTypeEnum;
import com.shy.common.enums.SubjectEnum;
import com.shy.common.exception.BizException;
import com.shy.common.process.ProcessUserBo;
import com.shy.common.util.AssertUtils;
import com.shy.common.util.FormAnswerUtils;
import com.shy.common.util.MobileCoverUtil;
import com.shy.common.vo.SearchFieldVo;
import com.shy.db.bo.CertSearchBo;
import com.shy.db.dao.XhyMemberCertChangeMapper;
import com.shy.db.dao.ZpCertMapper;
import com.shy.db.dao.ZpMemberCertMapper;
import com.shy.db.dto.CertDetail;
import com.shy.db.entity.*;
import com.shy.db.process.pipeline.ProcessApplicationService;
import com.shy.db.service.*;
import com.shy.db.spi.chamber.ChamberConfigReadSpi;
import com.shy.db.spi.login.LoginReadSpi;
import com.shy.db.spi.member.MemberFeeReadSpi;
import com.shy.db.spi.member.MemberReadSpi;
import com.shy.db.spi.cert.CertClassHourBindSpi;
import com.shy.db.spi.cert.CertClassHourRecordBo;
import com.shy.db.util.ZPExample;
import com.shy.db.vo.AuditVo;
import com.shy.db.vo.CertClassificationColumnVo;
import com.shy.db.vo.MemberViewCertDetailVo;
import com.shy.db.vo.MemberViewCertFieldVo;
import com.shy.db.vo.MemberViewCertTabVo;
import com.shy.db.vo.MemberViewCertVo;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import tk.mybatis.mapper.entity.Example;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

import static com.shy.common.enums.StaticFieldPool.CERT_IMG;
import static com.shy.common.enums.StaticFieldPool.CERT_NO;
import static com.shy.common.enums.StaticFieldPool.CERT_QR_CODE;
import static com.shy.common.enums.StaticFieldPool.ID_CARD;
import static java.util.stream.Collectors.groupingBy;

@Service
public class MemberCertQueryServiceImpl implements MemberCertQueryService {

    @Resource
    private ZpMemberCertMapper memberCertMapper;
    @Resource
    private ZpCertMapper certMapper;
    @Resource
    private FormService formService;
    @Resource
    private CertTemplateService certTemplateService;
    @Resource
    private CertClassificationFieldService certClassificationFieldService;
    @Resource
    private CertAuditService certAuditService;
    @Resource
    private XhyMemberCertChangeMapper memberCertChangeMapper;
    @Resource
    private ProcessApplicationService processApplicationService;
    @Resource
    private ProcessLogService processLogService;
    @Resource
    private UserService userService;
    @Resource
    private CompanyService companyService;
    @Resource
    private LoginReadSpi loginReadSpi;
    @Resource
    private MemberReadSpi memberReadSpi;
    @Resource
    private MemberFeeReadSpi memberFeeReadSpi;
    @Resource
    private ChamberConfigReadSpi chamberConfigReadSpi;
    @Resource
    private MemberCertService memberCertService;
    @Resource
    private FieldSearchService fieldSearchService;
    @Resource
    private CertClassHourBindSpi certClassHourBindSpi;

    @Override
    public CertDetail getCertDetail(Long memberCertId, Long myUserId, boolean hiddenField) {
        return getCertDetail(memberCertId, null, myUserId, hiddenField);
    }

    @Override
    public CertDetail getCertDetail(Long memberCertId, Integer shId, Long myUserId, boolean hiddenField) {
        // shId 非空时走 id + 租户查询：截图/管理端都从上下文或任务记录取租户，避免按 id 跨租户读
        ZpMemberCert memberCert = shId == null
                ? memberCertMapper.selectByPrimaryKey(memberCertId)
                : memberCertMapper.selectByPrimaryKeyWithTenant(memberCertId, shId);
        if (memberCert == null || memberCert.getDeleted()) {
            throw new BizException("该证书不存在！");
        }

        if (myUserId != -1 && !memberCert.getOnline()) {
            throw new BizException("该证书不存在！");
        }
        if (hiddenField && memberCert.getInvalid()) {
            throw new BizException("该证书已作废！");
        }
        if (hiddenField && memberCert.getExpireTime() != null && memberCert.getExpireTime().before(new Date())) {
            throw new BizException("该证书已于{}过期失效！", DateUtil.format(memberCert.getExpireTime(), DatePattern.CHINESE_DATE_PATTERN));
        }

        ZpCert cert = certMapper.selectByPrimaryKey(memberCert.getCertId());

        XhyFormAnswer formAnswer = formService.getAnsByRecordIdLimitOne(memberCert.getShId(), cert.getFormId(), memberCertId);

        boolean isCover = isCover(myUserId, memberCert);
        formAnswer.getAnswers().forEach(e -> {
            if (isCover) {
                if (ID_CARD.getFieldProperty().equals(e.getFieldProperty()) && CollUtil.isNotEmpty(e.getAnswerItems())) {
                    e.getAnswerItems().get(0).setAnswer(MobileCoverUtil.coverIdCard(e.getAnswerItems().get(0).getAnswer()));
                }
            }
        });
        if (hiddenField) {
            List<Long> showFieldIds = certTemplateService.getShowFieldIds(memberCert.getShId(), cert.getId(), 1);
            // 协会有配置「详情设置」时只展示配置的字段；未配置（空）时保持默认行为——展示全部字段。
            // 若无条件按空集合裁剪，未配置的证书详情会被剪成空白页。
            if (CollUtil.isNotEmpty(showFieldIds)) {
                formAnswer.getAnswers().removeIf(e -> !showFieldIds.contains(e.getId()));
            }
            // 详情跟随「列表字段」的脱敏/过期标识（取模板级列表配置），
            // 避免列表里已打码、点进详情反而看到明文。
            Map<Long, FormFieldBo> listFlags = certTemplateService.showCertFields(memberCert.getShId(), cert.getId(), 2)
                    .stream()
                    .collect(Collectors.toMap(FormFieldBo::getId, field -> field, (left, right) -> left));
            formAnswer.getAnswers().forEach(e -> {
                FormFieldBo flag = listFlags.get(e.getId());
                if (flag == null) {
                    return;
                }
                // 详情只把「过期标识」回传给前端（前端据此标红）；脱敏在服务端完成，原始值不下发
                e.setMarkExpired(Boolean.TRUE.equals(flag.getMarkExpired()));
                if (Boolean.TRUE.equals(flag.getNeedCover()) && isCoverableParamType(e.getParamType())) {
                    e.getAnswerItems().forEach(item -> item.setAnswer(
                            MobileCoverUtil.coverByPropertyOrText(e.getFieldProperty(), item.getAnswer())));
                }
            });
        }

        CertDetail certDetail = new CertDetail();
        certDetail.setFormAnswers(formAnswer.getAnswers());
        certDetail.setUserId(memberCert.getUserId());
        certDetail.setCertType(cert.getType());
        certDetail.setAuditStatus(memberCert.getAuditStatus());
        certDetail.setCompanyId(memberCert.getCompanyId());
        certDetail.setAwardStatus(memberCert.getAwardStatus());

        XhyCertAudit certAudit = certAuditService.getByCertId(memberCert.getShId(), cert.getId(), 2);
        certDetail.setCertAudit(certAudit);
        certDetail.setNewCanEdit(!isCover && certAudit != null && !hiddenField);
        certDetail.setApplyStatus(cert.getApplyEnable() ? 0 : -1);
        certDetail.setQrCode(memberCert.getQrCode());
        certDetail.setCertName(cert.getCertName());
        certDetail.setIsOnlyOne(cert.getIsOnlyOne());
        certDetail.setMultiTemplate(cert.getMultiTemplate());
        certDetail.setMultiType(cert.getMultiType());
        certDetail.setCertId(cert.getId());
        certDetail.setUploadUser(memberCert.getUploadUser());
        setCertOwner(memberCert);
        certDetail.setCertOwn(memberCert.getCertOwn());

        List<ZpCertPage> certPages = certTemplateService.findByCertId(cert.getShId(), cert.getId(), true);
        if (certPages != null && !certPages.isEmpty()) {
            certDetail.setPages(certPages);
        }

        if (cert.getMultiTemplate()) {
            certDetail.setMultPageIds(certTemplateService.getMultiTemplatePageIds(cert.getShId(), cert.getMultiType(), cert.getId(), memberCertId));
        }

        XhyMemberCertChange memberCertChange = getLatestMemberCertChange(memberCert.getShId(), memberCert.getId());
        if (memberCertChange != null && memberCertChange.getProcessId() != null) {
            certDetail.setChangeId(memberCertChange.getId());
            certDetail.setProcessUserBo(processApplicationService.getCurOperateUserInfo(memberCert.getShId(), memberCertChange.getProcessId()));
        }

        List<CertClassHourRecordBo> classHourRecords = certClassHourBindSpi.getClassHourRecordsByMcId(memberCert.getShId(), memberCertId);
        if (CollUtil.isNotEmpty(classHourRecords)) {
            certDetail.setClassHourRecords(classHourRecords);
        }

        return certDetail;
    }

    @Override
    public String getRejectReason(Integer shId, Long memberCertId) {
        if (shId == null || memberCertId == null) {
            return null;
        }
        XhyMemberCertChange latestMemberCertChange = getLatestMemberCertChange(shId, memberCertId);
        if (latestMemberCertChange == null) {
            return null;
        }
        if (latestMemberCertChange.getProcessId() == null) {
            return null;
        }
        return processLogService.getRefuseReasonByProcessId(shId, latestMemberCertChange.getProcessId());
    }

    @Override
    public List<XhyFormField> getCertAuditFields(Integer shId, Integer certId, Integer type, Long mcId) {
        AssertUtils.error(type == 2 && mcId == null, "证书id不能为空！");
        ZpCert cert = certMapper.selectByPrimaryKey(certId);
        // certId 是全局主键，字段读取也必须限制在当前协会模板内
        AssertUtils.error(cert == null || Boolean.TRUE.equals(cert.getDeleted())
                || !Objects.equals(cert.getShId(), shId), "证书不存在");
        List<XhyFormField> fields;
        if (type == 1) {
            fields = formService.getFields(shId, cert.getFormId(), true);
        } else {
            fields = formService.getEditableFields(shId, cert.getFormId());
        }
        if (mcId != null) {
            XhyFormAnswer formAnswer = formService.getAnsByRecordIdLimitOne(shId, cert.getFormId(), mcId);
            if (formAnswer != null) {
                formAnswer.trans2Answers(fields);
                Map<String, List<FormAnswerItem>> realedAnswerItemMap = formAnswer.answerKeyItemMap();
                fields.forEach(field -> field.setAnswerItems(realedAnswerItemMap.get(field.getAnswerMapKey())));
            }
        }
        fields.forEach(e -> {
            e.setOnShow(1);
            e.setEditable(true);
        });
        return fields;
    }

    @Override
    public Map<String, Object> searchMemberCerts(CertSearchBo certSearchBo) {
        Map<String, Object> map = new HashMap<>(2);
        certSearchBo.checkSortField();

        if (CollUtil.isNotEmpty(certSearchBo.getSearchCondition())) {
            ZpCert cert = certMapper.selectByPrimaryKey(certSearchBo.getCertId());
            List<Long> ids;
            try {
                ids = formService.searchRecord(certSearchBo.getShId(), cert.getFormId(), certSearchBo.getSearchCondition(), true);
            } catch (Exception e) {
                return map;
            }
            certSearchBo.setIds(ids);
        }

        PageHelper.startPage(certSearchBo.getPage(), certSearchBo.getSize());

        List<ZpMemberCert> list = memberCertMapper.searchMemberCerts(certSearchBo);

        setCertName(list);
        setCertOwner(list);
        setStatus(list);
        if (certSearchBo.getCertId() != null) {
            ZpCert cert = certMapper.selectByPrimaryKey(certSearchBo.getCertId());
            formService.setListColumnFormAnswers(certSearchBo.getShId(), cert.getFormId(), list, false);
            // 未颁发证书补「缺哪些必填字段」的原因：前端据此提示，避免只看到状态、不知道差什么
            fillUnawardReason(cert, list);
        }

        map.put("list", list);
        map.put("total", ((int) PageInfo.of(list).getTotal()));

        return map;
    }

    @Override
    public Map<String, Object> getMemberCerts(Integer shId, Long companyId, Integer certType, Long userId,
                                              String certName, Integer page, Integer size) {
        List<ZpCert> certList = certTemplateService.getCertByShId(shId, certType, certName);
        if (certList.isEmpty()) {
            return null;
        }
        List<Integer> certIds = certList.stream().map(ZpCert::getId).collect(Collectors.toList());
        PageHelper.startPage(page, size);
        List<ZpMemberCert> list = getMemberCertsByCertIds(companyId, userId, certIds, shId);

        Map<String, Object> map = new HashMap<>(2);
        map.put("list", list);
        map.put("total", ((int) PageInfo.of(list).getTotal()));
        return map;
    }

    @Override
    public Map<String, Object> getMemberCertByUserId(Long userId, Long companyId, Integer certType, Integer page, Integer size,
                                                     String certName, String certNo, String username, Integer certId, Boolean withField) {
        XhyUser user = userService.getById(userId);
        Map<String, Object> map = new HashMap<>(2);

        if (!oweFeeDisplay(user.getShId())) {
            boolean oweFee = memberFeeReadSpi.isOweFee(user.getShId(), userId, companyId);
            if (oweFee) {
                return map;
            }
        }

        List<ZpCert> certList;
        if (certId != null) {
            ZpCert cert = certMapper.selectByPrimaryKey(certId);
            certList = Collections.singletonList(cert);
        } else {
            certList = certTemplateService.getCertByShId(user.getShId(), certType, certName);
        }

        if (certList.isEmpty()) {
            return map;
        }
        List<Integer> certIds = certList.stream().map(ZpCert::getId).collect(Collectors.toList());
        Map<Integer, ZpCert> certMap = certList.stream().collect(Collectors.toMap(ZpCert::getId, e -> e));

        List<ZpMemberCert> memberCerts;
        PageHelper.startPage(page, size);
        if (companyId != null && companyId > 0) {
            memberCerts = getMemberCertsByCompanyId(user.getShId(), companyId, userId, certIds, certNo, username);
        } else {
            memberCerts = memberCertService.getMemberCertsByUserId(user.getShId(), userId, certIds, certNo, username);
        }
        setCertName(memberCerts);

        List<Long> mcIds = memberCerts.stream().map(ZpMemberCert::getId).collect(Collectors.toList());
        if (CollUtil.isNotEmpty(mcIds)) {
            List<XhyMemberCertChange> lastChanges = memberCertChangeMapper.getLastChanges(user.getShId(), mcIds);
            if (CollUtil.isNotEmpty(lastChanges)) {
                Map<Long, Long> mcProcessIdMap = lastChanges.stream().collect(Collectors.toMap(XhyMemberCertChange::getMcId, XhyMemberCertChange::getProcessId));
                List<Long> processIds = lastChanges.stream().map(XhyMemberCertChange::getProcessId).collect(Collectors.toList());
                Map<Long, ProcessUserBo> processUserBoMap = processApplicationService.getCurOperateUserInfoBatch(user.getShId(), processIds);
                memberCerts.forEach(e -> {
                    Long processId = mcProcessIdMap.get(e.getId());
                    if (processId != null) {
                        e.setProcessUserBo(processUserBoMap.get(processId));
                    }
                });
            }
        }

        if (withField != null && withField) {
            Map<Integer, List<ZpMemberCert>> memberCertMap = memberCerts.stream().collect(groupingBy(ZpMemberCert::getCertId));
            for (Map.Entry<Integer, List<ZpMemberCert>> entry : memberCertMap.entrySet()) {
                ZpCert cert = certMap.getOrDefault(entry.getKey(), new ZpCert());
                if (cert == null || cert.getShId() == null || cert.getFormId() == null || cert.getFormId() == 0) {
                    continue;
                }
                formService.setListColumnFormAnswers(cert.getShId(), cert.getFormId(), entry.getValue(), false);
            }
        }

        map.put("total", ((int) PageInfo.of(memberCerts).getTotal()));
        map.put("list", memberCerts);

        return map;
    }

    @Override
    public List<ZpMemberCert> getMemberCertByConditionAndCertIds(Integer shId, List<Integer> certIds, List<SearchFieldVo> conditions, List<Long> hiddenMemberCert) {
        List<ZpMemberCert> memberCerts = memberCertService.getMemberCertByConditionAndCertIds(shId, certIds, conditions, hiddenMemberCert);
        dealOweFeeUser(shId, memberCerts);
        return memberCerts;
    }

    @Override
    public List<ZpMemberCert> searchCert(String certNo, String idCard, Integer shId, String companyName, String username, Integer searchType, Integer certId) {
        List<ZpMemberCert> resultList = memberCertService.searchCert(certNo, idCard, shId, companyName, username, searchType, certId);
        dealOweFeeUser(shId, resultList);
        return resultList;
    }

    @Override
    public Map<String, Object> getAuditList(Integer shId, Integer certType, Integer page, Integer size, Integer auditStatus, String searchText) {
        PageHelper.startPage(page, size);
        List<AuditVo> auditList = memberCertMapper.getAuditList(shId, certType, auditStatus, searchText);

        List<Long> processIds = auditList.stream().map(AuditVo::getProcessId).filter(Objects::nonNull).collect(Collectors.toList());
        Map<Long, ProcessUserBo> processUserBoMap = new HashMap<>();
        if (CollUtil.isNotEmpty(processIds)) {
            processUserBoMap = processApplicationService.getCurOperateUserInfoBatch(shId, processIds);
        }

        Map<Long, ProcessUserBo> finalProcessUserBoMap = processUserBoMap;
        auditList.forEach(e -> {
            if (e.getAuditUser() == null || e.getAuditUser() == 0) {
                e.setAuditTime(null);
            }
            if (e.getProcessId() != null) {
                e.setProcessUserBo(finalProcessUserBoMap.get(e.getProcessId()));
            }
        });

        Map<String, Object> map = new HashMap<>();
        map.put("total", ((int) PageInfo.of(auditList).getTotal()));
        map.put("list", auditList);

        return map;
    }

    private XhyMemberCertChange getLatestMemberCertChange(Integer shId, Long memberCertId) {
        ZPExample example = new ZPExample(XhyMemberCertChange.class);
        example.and()
                .andEqualTo("deleted", 0)
                .andEqualTo("shId", shId)
                .andEqualTo("mcId", memberCertId);

        example.setOrderByClause("create_time desc");
        return memberCertChangeMapper.selectByExampleLimitOne(example);
    }

    private boolean isCover(Long myUserId, ZpMemberCert memberCert) {
        boolean isCover = true;
        if (myUserId > 0) {
            if (myUserId.equals(memberCert.getUserId())) {
                isCover = false;
            } else if (memberCert.getCompanyId() > 0) {
                LoginBo login = loginReadSpi.getByUserId(myUserId);
                if (login != null && login.getMemberId() > 0) {
                    if (memberReadSpi.isSameCompany(login.getMemberId(), memberCert.getCompanyId())) {
                        isCover = false;
                    }
                }
            }
        } else if (myUserId == -1) {
            isCover = false;
        }
        return isCover;
    }

    private List<ZpMemberCert> getMemberCertsByCertIds(Long companyId, Long userId, List<Integer> certIds, Integer shId) {
        ZPExample example = new ZPExample(ZpMemberCert.class);
        Example.Criteria criteria = example.or()
                .andEqualTo("shId", shId)
                .andEqualTo("auditStatus", 1)
                .andEqualTo("deleted", 0);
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

    private List<ZpMemberCert> getMemberCertsByCompanyId(Integer shId, Long companyId, Long userId, List<Integer> certIds, String certNo,
                                                           String username) {
        ZPExample example = new ZPExample(ZpMemberCert.class);
        example.or().andEqualTo("shId", shId).andEqualTo("deleted", 0)
                .andEqualTo("online", 1)
                .andEqualTo("awardStatus", 1)
                .andEqualTo("invalid", 0)
                .andIn("certId", certIds);
        if (StringUtils.isNotBlank(certNo)) {
            example.and().andLike("certNo", "%" + certNo + "%");
        }
        if (StringUtils.isNotBlank(username)) {
            example.and().andLike("username", "%" + username + "%");
        }
        example.and().orEqualTo("companyId", companyId).orCondition(" (user_id = " + userId + " and company_id = 0)");

        example.setOrderByClause("award_time desc,id desc");
        return memberCertMapper.selectByExample(example);
    }

    private void setCertName(List<ZpMemberCert> memberCerts) {
        if (memberCerts.isEmpty()) {
            return;
        }
        List<Integer> certIds = memberCerts.stream().map(ZpMemberCert::getCertId).distinct().collect(Collectors.toList());
        Map<Integer, ZpCert> certMap = certTemplateService.getCertByIds(certIds);
        memberCerts.forEach(e -> {
            ZpCert cert = certMap.getOrDefault(e.getCertId(), new ZpCert());
            e.setCertName(cert.getCertName());
            e.setCertType(cert.getType());
            e.setMobile(MobileCoverUtil.coverMobile(e.getMobile()));
        });
    }

    private void setStatus(List<ZpMemberCert> list) {
        list.forEach(e -> {
            if (e.getInvalid()) {
                e.setStatus("已作废");
            } else if (!e.getOnline()) {
                e.setStatus("已下线");
            } else {
                e.setStatus(e.getAwardStatus() == 1 ? "已颁发" : "未颁发");
            }
        });
    }

    /**
     * 未颁发证书补缺项原因（前端用于提示「未颁发：缺少 xx」）。
     * <p>
     * 证书状态由模板必填字段是否都有值决定，与发证日期无关：证书编号不参与判定（发证时自动生成），
     * 证书图片由系统异步出图、出图后状态自动转为已颁发。因此未颁发一定是别的必填字段缺值。
     */
    private void fillUnawardReason(ZpCert cert, List<ZpMemberCert> list) {
        List<ZpMemberCert> unawardList = list.stream()
                .filter(e -> Objects.equals(e.getAwardStatus(), 0))
                .collect(Collectors.toList());
        if (unawardList.isEmpty() || cert == null || cert.getFormId() == null) {
            return;
        }
        // 模板必填字段（证书编号除外），口径与发证时 genResults 的判定保持一致
        List<FormFieldBo> requiredFields = certTemplateService.getPermitList(cert.getId(), false).getFields().stream()
                .filter(f -> Boolean.TRUE.equals(f.getRequired()))
                .filter(f -> !CERT_NO.getFieldProperty().equals(f.getFieldProperty()))
                .collect(Collectors.toList());
        if (requiredFields.isEmpty()) {
            return;
        }
        List<Long> mcIds = unawardList.stream().map(ZpMemberCert::getId).collect(Collectors.toList());
        // 证书表单多页时同一 recordId 会有多条答案，这里按 recordId 合并（与其它证书查询一致）
        List<XhyFormAnswer> answerList = formService.getAnsByRecordIds(cert.getShId(), cert.getFormId(), mcIds);
        Map<Long, Map<String, List<FormAnswerItem>>> answerMap = CollUtil.isEmpty(answerList) ? Collections.emptyMap()
                : answerList.stream().collect(Collectors.toMap(XhyFormAnswer::getRecordId, XhyFormAnswer::answerKeyItemMap, (a, b) -> a));
        unawardList.forEach(e -> {
            Map<String, List<FormAnswerItem>> answers = answerMap.getOrDefault(e.getId(), Collections.emptyMap());
            e.setUnawardReason(requiredFields.stream()
                    .filter(f -> isAnswerEmpty(answers.get(f.getAnswerMapKey())))
                    .map(FormFieldBo::getFieldName)
                    .collect(Collectors.joining("、")));
        });
    }

    /** 答案是否为空：无答案项或全部为空白 */
    private boolean isAnswerEmpty(List<FormAnswerItem> answerItems) {
        if (CollUtil.isEmpty(answerItems)) {
            return true;
        }
        return answerItems.stream().allMatch(item -> item == null || StringUtils.isBlank(item.getAnswer()));
    }

    private void setCertOwner(List<ZpMemberCert> list) {
        List<Long> userIds = list.stream().map(ZpMemberCert::getUserId).filter(e -> e != null && e > 0).distinct().collect(Collectors.toList());
        Map<Long, XhyUser> userMap = userService.getByIds(userIds);

        List<Long> companyIds = list.stream().map(ZpMemberCert::getCompanyId).filter(e -> e != null && e > 0).distinct().collect(Collectors.toList());
        Map<Long, XhyCompany> companyMap = companyService.getByIds(companyIds);

        for (ZpMemberCert memberCert : list) {
            XhyUser user = userMap.get(memberCert.getUserId());
            if (memberCert.getCompanyId() != null && memberCert.getCompanyId() > 0) {
                XhyCompany company = companyMap.get(memberCert.getCompanyId());
                memberCert.setCertOwn(company == null ? "" : company.getCompanyName() +
                        (user == null || StringUtils.isBlank(user.getUsername()) ? "" : "(" + user.getUsername() + ")"));
            } else {
                if (user != null) {
                    memberCert.setCertOwn((StringUtils.isEmpty(user.getUsername()) ? user.getMobile() : user.getUsername()));
                }
            }
        }
    }

    private void setCertOwner(ZpMemberCert memberCert) {
        if (memberCert.getCompanyId() != null && memberCert.getCompanyId() > 0) {
            XhyCompany company = companyService.findById(memberCert.getCompanyId(), false);
            XhyUser user = userService.getById(memberCert.getUserId());
            memberCert.setCertOwn(company.getCompanyName() + (user == null || StringUtils.isBlank(user.getUsername()) ? "" : "(" + user.getUsername() + ")"));
        } else if (memberCert.getUserId() != null && memberCert.getUserId() > 0) {
            XhyUser user = userService.getById(memberCert.getUserId());
            memberCert.setCertOwn((StringUtils.isEmpty(user.getUsername()) ? user.getMobile() : user.getUsername()));
        }
    }

    private void dealOweFeeUser(Integer shId, List<ZpMemberCert> memberCertList) {
        if (memberCertList != null && !memberCertList.isEmpty()) {
            if (!oweFeeDisplay(shId)) {
                Map<Long, List<ZpMemberCert>> companyMap = new HashMap<>();
                Map<Long, List<ZpMemberCert>> userMap = new HashMap<>();
                for (ZpMemberCert memberCert : memberCertList) {
                    if (memberCert.getCompanyId() > 0) {
                        List<ZpMemberCert> memberCerts = companyMap.getOrDefault(memberCert.getCompanyId(), new ArrayList<>());
                        memberCerts.add(memberCert);
                        companyMap.put(memberCert.getCompanyId(), memberCerts);
                    } else if (memberCert.getUserId() > 0) {
                        List<ZpMemberCert> memberCerts = userMap.getOrDefault(memberCert.getUserId(), new ArrayList<>());
                        memberCerts.add(memberCert);
                        userMap.put(memberCert.getUserId(), memberCerts);
                    }
                }
                if (!companyMap.isEmpty()) {
                    List<Long> companyIds = memberFeeReadSpi.getOweFeeCompanyIds(shId, Lists.newArrayList(companyMap.keySet()));
                    if (companyIds != null && !companyIds.isEmpty()) {
                        companyIds.forEach(e -> memberCertList.removeAll(companyMap.get(e)));
                    }
                }
                if (!userMap.isEmpty()) {
                    List<Long> userIds = memberFeeReadSpi.getOweFeeUserIds(shId, Lists.newArrayList(userMap.keySet()));
                    if (userIds != null && !userIds.isEmpty()) {
                        userIds.forEach(e -> memberCertList.removeAll(userMap.get(e)));
                    }
                }
            }
        }
    }

    private boolean oweFeeDisplay(Integer shId) {
        GlobalConfigBo config = chamberConfigReadSpi.getGlobalConfig(shId);
        return config != null && config.getCertConfig() != null && config.getCertConfig().isOweFeeDisplay();
    }

    @Override
    public List<Long> getHiddenMemberCert(Integer shId, Integer certId) {
        GlobalConfigBo globalConfig = chamberConfigReadSpi.getGlobalConfig(shId);
        if (globalConfig == null) {
            throw new ValidateException("未找到配置信息！");
        }
        if (oweFeeDisplay(shId)) {
            return null;
        }
        if (certId != null && !certId.equals(globalConfig.getDefaultCompanyCert())
                && !certId.equals(globalConfig.getDefaultPersonalCert())) {
            return null;
        }
        return memberCertMapper.getExpiredMemberCert(shId);
    }

    @Override
    public Map<String, Object> searchCertByCondition(Integer shId, List<SearchFieldVo> conditions, Integer certId, Integer page, Integer size) {
        fieldSearchService.checkKeyWord(shId, conditions, certId.longValue(), SubjectEnum.CERT.getSubjectType(), false);
        ZpCert cert = certMapper.selectByPrimaryKey(certId);
        // certId 来自请求：不属于当前协会时按"没有这个证书"处理，避免跨租户读模板
        if (cert == null || !shId.equals(cert.getShId())) {
            throw new ValidateException("未找到证书信息！");
        }
        // 「开启查询」关闭的模板对外不可查：入口已隐藏，这里再拦一道防止按 certId 直接调用
        if (!Boolean.TRUE.equals(cert.getSearchShow())) {
            throw new ValidateException("该证书暂不支持查询");
        }
        List<Long> hiddenMemberCert = getHiddenMemberCert(shId, certId);
        List<XhyFormAnswer> certResultList = formService.getByConditions(shId, cert.getFormId(), conditions);
        if (certResultList.isEmpty()) {
            return new HashMap<>();
        }
        List<Long> mcIds = certResultList.stream().map(XhyFormAnswer::getRecordId).collect(Collectors.toList());
        PageHelper.startPage(page, size);
        List<ZpMemberCert> memberCerts = memberCertService.getMemberCertsByIds(shId, mcIds, hiddenMemberCert);
        memberCerts.forEach(e -> {
            e.setCertName(cert.getCertName());
            e.setCertType(cert.getType());
        });
        Map<String, Object> map = new HashMap<>();
        map.put("list", memberCerts);
        map.put("total", ((int) PageInfo.of(memberCerts).getTotal()));
        return map;
    }

    @Override
    public Map<String, Object> searchByClassification(Integer shId, List<SearchFieldVo> conditions, Long subjectId, Integer page, Integer size, Integer certId) {
        fieldSearchService.checkKeyWord(shId, conditions, subjectId, SubjectEnum.CLASSIFICATION.getSubjectType(), false);
        // 只查「对外可查」的模板：协会关掉某模板的开启查询后，分类查询的下拉与结果集都不再出现它
        List<ZpCert> queryableCerts;
        if (certId != null) {
            ZpCert target = certMapper.selectByPrimaryKey(certId);
            // 指定了已关闭查询的模板（或不属于当前协会）：直接拦截，页面停留期间状态变化也不会查出数据
            if (target == null || !shId.equals(target.getShId()) || !Boolean.TRUE.equals(target.getSearchShow())) {
                throw new ValidateException("该证书暂不支持查询");
            }
            queryableCerts = Collections.singletonList(target);
        } else {
            queryableCerts = certTemplateService.getQueryableCertByClassification(shId, subjectId.intValue());
            if (queryableCerts.isEmpty()) {
                throw new ValidateException("该分类下暂无可查询的证书");
            }
        }
        List<Integer> certIds = queryableCerts.stream().map(ZpCert::getId).collect(Collectors.toList());
        List<Long> hiddenMemberCert = new ArrayList<>();
        certIds.forEach(e -> {
            List<Long> hideMcIds = getHiddenMemberCert(shId, e);
            if (hideMcIds != null) {
                hiddenMemberCert.addAll(hideMcIds);
            }
        });
        if (page != null && size != null) {
            PageHelper.startPage(page, size);
        }
        List<ZpMemberCert> memberCertList = getMemberCertByConditionAndCertIds(shId, certIds, conditions, hiddenMemberCert);
        // 列表列由「证书分类-查询配置-列表字段」决定：按所属模板补齐行答案，前端据此渲染动态列
        fillClassificationFieldAnswers(shId, memberCertList, certClassificationFieldService.getColumns(shId, subjectId.intValue()));
        Map<String, Object> map = new HashMap<>(2);
        map.put("list", memberCertList);
        map.put("total", ((int) PageInfo.of(memberCertList).getTotal()));
        return map;
    }

    /**
     * 按分类级列表字段配置给列表行装配表单答案。
     * <p>
     * 分类下各模板字段 id 不同，所以这里按"行所属模板"取该模板的字段 id 集合，
     * 只下发配置命中的字段（未配置的字段不下发，避免公开页面泄露未展示内容）。
     */
    private void fillClassificationFieldAnswers(Integer shId, List<ZpMemberCert> memberCerts,
                                                List<CertClassificationColumnVo> columns) {
        if (CollUtil.isEmpty(memberCerts) || CollUtil.isEmpty(columns)) {
            return;
        }
        // 证书模板 id → 该模板需要装配的字段 id
        Map<Integer, Set<Long>> fieldIdsByCert = new HashMap<>();
        for (CertClassificationColumnVo column : columns) {
            column.getFieldIds().forEach((certId, fieldId) ->
                    fieldIdsByCert.computeIfAbsent(certId, k -> new HashSet<>()).add(fieldId));
        }
        // 「列表字段」里开了脱敏的列：先翻译成各模板的字段 id，装配答案后统一打码
        Set<Long> coverFieldIds = columns.stream()
                .filter(column -> Boolean.TRUE.equals(column.getNeedCover()))
                .filter(column -> isCoverableParamType(column.getParamType()))
                .flatMap(column -> column.getFieldIds().values().stream())
                .collect(Collectors.toSet());
        Map<Integer, List<ZpMemberCert>> rowsByCert = memberCerts.stream()
                .filter(e -> e.getCertId() != null)
                .collect(Collectors.groupingBy(ZpMemberCert::getCertId));
        if (rowsByCert.isEmpty()) {
            return;
        }
        // 一次取本批行涉及的模板（不按 certId 循环查），归属在下面统一校验
        Map<Integer, ZpCert> certMap = certTemplateService.getCertByIds(new ArrayList<>(rowsByCert.keySet()));
        // 一次取所有需要的字段元数据：只用于认出证件号字段（脱敏口径）
        Set<Long> allFieldIds = new HashSet<>();
        fieldIdsByCert.values().forEach(allFieldIds::addAll);
        Map<Long, XhyFormField> fieldMap = new HashMap<>();
        if (CollUtil.isNotEmpty(allFieldIds)) {
            formService.getFieldListByIds(new ArrayList<>(allFieldIds))
                    .forEach(field -> fieldMap.put(field.getId(), field));
        }
        rowsByCert.forEach((certId, rows) -> {
            Set<Long> fieldIds = fieldIdsByCert.get(certId);
            if (CollUtil.isEmpty(fieldIds)) {
                return;
            }
            ZpCert cert = certMap.get(certId);
            // 模板不存在 / 不属于当前协会 / 没有表单：不装配答案（页面上该行对应列显示「—」）
            if (cert == null || !shId.equals(cert.getShId()) || cert.getFormId() == null || cert.getFormId() == 0) {
                return;
            }
            // 证件号需要按公开页面口径脱敏：字段元数据已在循环外一次性取好
            XhyFormField idCardField = fieldIds.stream()
                    .map(fieldMap::get)
                    .filter(Objects::nonNull)
                    .filter(e -> ID_CARD.getFieldProperty().equals(e.getFieldProperty()))
                    .findFirst().orElse(null);
            List<Long> recordIds = rows.stream().map(ZpMemberCert::getId).collect(Collectors.toList());
            Map<Long, Map<Long, List<FormAnswerItem>>> answerMap = formService.getFieldAnswers(shId, cert.getFormId(), recordIds);
            rows.forEach(row -> {
                Map<Long, List<FormAnswerItem>> answers = new HashMap<>(
                        answerMap.getOrDefault(row.getId(), Collections.emptyMap()));
                answers.keySet().retainAll(fieldIds);
                if (idCardField != null) {
                    coverIdCardAnswer(answers, idCardField.getId());
                }
                // 配置里开了脱敏的列按字段属性打码：姓名/手机号/邮箱/电话沿用既有口径，证书编号等走通用文本掩码
                if (!coverFieldIds.isEmpty()) {
                    answers.forEach((fieldId, items) -> {
                        if (!coverFieldIds.contains(fieldId) || CollUtil.isEmpty(items)) {
                            return;
                        }
                        XhyFormField field = fieldMap.get(fieldId);
                        String property = field == null ? null : field.getFieldProperty();
                        items.forEach(item -> item.setAnswer(
                                MobileCoverUtil.coverByPropertyOrText(property, item.getAnswer())));
                    });
                }
                row.setFieldAnswers(answers);
            });
        });
    }

    /** 证书查询/证书名录共用：证件号按公开页面脱敏口径覆盖 */
    private void coverIdCardAnswer(Map<Long, List<FormAnswerItem>> answers, Long idCardFieldId) {
        if (answers == null || idCardFieldId == null) {
            return;
        }
        List<FormAnswerItem> items = answers.get(idCardFieldId);
        if (CollUtil.isEmpty(items)) {
            return;
        }
        items.forEach(a -> a.setAnswer(MobileCoverUtil.coverIdCard(a.getAnswer())));
    }

    /**
     * 附件/图片/视频/富文本列打码会把地址或 HTML 破坏掉，这些类型不参与脱敏。
     * <p>
     * 枚举里还有 {@code multiFileUpload}（多文件）与 {@code displayFile}（示例文件），原实现漏了这两类，
     * 补上避免把文件地址打码成半截。
     */
    private boolean isCoverableParamType(String paramType) {
        return !("imgUpload".equals(paramType) || "multiUpload".equals(paramType)
                || "fileUpload".equals(paramType) || "multiFileUpload".equals(paramType)
                || "displayFile".equals(paramType) || "video".equals(paramType)
                || "fullInput".equals(paramType));
    }

    @Override
    public Map<String, Object> searchCertByConditionReturnFields(Integer shId, List<SearchFieldVo> conditions, Long subjectId, Integer page, Integer size, boolean canAllEmpty) {
        // bug 7876：名录入口（canAllEmpty=true）搜索条件由「名录列表字段(location=2)」派生、与查询规则表脱钩——
        // 不经过 checkKeyWord（否则提交字段不在 xhy_field_search_condition 会误报「不存在的搜索条件」导致搜索全失败），
        // 与会员名录一致直接按表单答案查询；证书查询入口（canAllEmpty=false）条件来自规则表，保留原校验语义
        if (canAllEmpty) {
            if (CollUtil.isNotEmpty(conditions)) {
                // 移除空条件，避免空值条件参与查询（与会员名录行为一致）
                conditions.removeIf(e -> !e.hasSearchValue());
            }
        } else {
            fieldSearchService.checkKeyWord(shId, conditions, subjectId, SubjectEnum.CERT.getSubjectType(), false);
        }
        ZpCert cert = certMapper.selectByPrimaryKey(subjectId.intValue());
        // 证书 id 来自请求：不属于当前协会时按"没有这个证书"处理，避免跨租户读模板与字段
        if (cert == null || !shId.equals(cert.getShId())) {
            throw new ValidateException("未找到证书信息！");
        }
        // 名录入口(canAllEmpty=true)只受「展示名录」开关控制，不走这里；
        // 证书查询入口(canAllEmpty=false)被关闭「开启查询」即拦截，页面停留期间状态变化也不能再查出数据
        if (!canAllEmpty && !Boolean.TRUE.equals(cert.getSearchShow())) {
            throw new ValidateException("该证书暂不支持查询");
        }
        List<XhyFormAnswer> certResultList = formService.getByConditions(shId, cert.getFormId(), conditions);
        if (certResultList.isEmpty()) {
            return new HashMap<>();
        }
        List<Long> showFieldIds = certTemplateService.getShowFieldIds(cert.getShId(), cert.getId(), 2);
        List<XhyFormField> fieldList = formService.getFieldListByIds(showFieldIds);
        XhyFormField idCardField = fieldList.stream()
                .filter(e -> ID_CARD.getFieldProperty().equals(e.getFieldProperty())).findAny().orElse(null);
        List<Long> hiddenMemberCert = getHiddenMemberCert(shId, subjectId.intValue());
        // 证书表单多页时同一 recordId 会有多条 xhy_form_answer，需合并各页答案，不能直接 toMap
        Map<Long, Map<Long, List<FormAnswerItem>>> mcResultMap = certResultList.stream()
                .peek(e -> e.trans2Answers(fieldList))
                .collect(Collectors.toMap(XhyFormAnswer::getRecordId, XhyFormAnswer::realAnswerItemMap, (a, b) -> {
                    Map<Long, List<FormAnswerItem>> merged = new HashMap<>(a);
                    merged.putAll(b);
                    return merged;
                }));
        PageHelper.startPage(page, size);
        List<ZpMemberCert> memberCerts = memberCertService.getMemberCertsByIds(shId, new ArrayList<>(mcResultMap.keySet()), hiddenMemberCert);
        // 模板级「列表字段」配置：二维码虚拟字段与脱敏开关都取自这里
        List<FormFieldBo> showFieldList = certTemplateService.showCertFields(cert.getShId(), cert.getId(), 2);
        Map<Long, FormFieldBo> showFieldMap = showFieldList.stream()
                .collect(Collectors.toMap(FormFieldBo::getId, field -> field, (left, right) -> left));
        Long qrAnswerFieldId = showFieldList.stream()
                .filter(f -> CERT_QR_CODE.getFieldProperty().equals(f.getFieldProperty()))
                .map(FormFieldBo::getId)
                .findFirst()
                .orElse(null);
        boolean needQrCode = qrAnswerFieldId != null;
        memberCerts.forEach(e -> {
            Map<Long, List<FormAnswerItem>> answers = mcResultMap.get(e.getId());
            if (needQrCode) {
                if (answers == null) {
                    answers = new HashMap<>();
                }
                answers.put(qrAnswerFieldId,
                        Collections.singletonList(new FormAnswerItem(StringUtils.defaultString(e.getQrCode()))));
            }
            e.setFieldAnswers(answers);
            if (idCardField != null && e.getFieldAnswers() != null && e.getFieldAnswers().containsKey(idCardField.getId())) {
                e.getFieldAnswers().get(idCardField.getId()).forEach(a -> a.setAnswer(MobileCoverUtil.coverIdCard(a.getAnswer())));
            }
            // 列表字段开了脱敏的列按字段属性打码（证件号另有上面的兜底）
            if (answers != null) {
                answers.forEach((fieldId, items) -> {
                    FormFieldBo showField = showFieldMap.get(fieldId);
                    if (showField == null || !Boolean.TRUE.equals(showField.getNeedCover())
                            || !isCoverableParamType(showField.getParamType()) || CollUtil.isEmpty(items)) {
                        return;
                    }
                    items.forEach(item -> item.setAnswer(
                            MobileCoverUtil.coverByPropertyOrText(showField.getFieldProperty(), item.getAnswer())));
                });
            }
            e.setCertName(cert.getCertName());
            e.setCertType(cert.getType());
        });
        Map<String, Object> map = new HashMap<>();
        map.put("list", memberCerts);
        map.put("total", ((int) PageInfo.of(memberCerts).getTotal()));
        return map;
    }

    @Override
    public Map<String, Object> getMemberViewCerts(Integer shId, Long memberId, Integer certType, Integer page, Integer size) {
        AssertUtils.error(certType == null || (certType != 1 && certType != 2), "参数不对！");
        int safePage = page == null || page < 1 ? 1 : page;
        int safeSize = size == null || size < 1 ? 10 : size;
        boolean firstPage = safePage == 1;

        Map<String, Object> result = new HashMap<>(8);
        result.put("list", new ArrayList<MemberViewCertVo>());
        result.put("total", 0);
        result.put("certType", certType);
        // page>1 时不给 tabs（前端据此保留已有计数）：这里必须是 null，不能给空数组
        result.put("tabs", null);

        MemberBo member = getMemberViewMember(shId, memberId);
        if (member == null) {
            // 会员不存在 / 不属于当前协会 / 已删除 / 类型不是 1、2：空结构，不抛错
            result.put("tabs", Collections.emptyList());
            return result;
        }

        boolean unitMember = Objects.equals(member.getMemberType(), 2);
        // 单位会员的两个 tab 都按单位归属；个人会员只有「个人」tab，按本人 userId
        Long unitCompanyId = unitMember ? positiveId(member.getCompanyId()) : null;
        Long personCompanyId = unitCompanyId;
        Long personUserId = unitMember ? null : positiveId(member.getUserId());

        boolean unitQueryable = unitCompanyId != null;
        boolean personQueryable = unitMember ? personCompanyId != null : personUserId != null;

        Long currentCompanyId = certType == 1 ? unitCompanyId : personCompanyId;
        Long currentUserId = certType == 1 ? null : personUserId;
        boolean currentQueryable = certType == 1 ? unitQueryable : personQueryable;

        int otherCertType = certType == 1 ? 2 : 1;
        Long otherCompanyId = otherCertType == 1 ? unitCompanyId : personCompanyId;
        Long otherUserId = otherCertType == 1 ? null : personUserId;
        boolean otherQueryable = otherCertType == 1 ? unitQueryable : personQueryable;

        // 1) 另一个 tab 的有效总数：必须在 startPage 之前算完
        Integer otherTotal = null;
        if (firstPage && otherQueryable) {
            otherTotal = memberCertMapper.countMemberViewCerts(shId, otherCompanyId, otherUserId, otherCertType, true);
        }

        // 2) startPage 紧挨列表查询，中间不得插入任何查询/分支查询
        List<MemberViewCertVo> list = new ArrayList<>();
        int currentTotal = 0;
        if (currentQueryable) {
            PageHelper.startPage(safePage, safeSize);
            list = memberCertMapper.listMemberViewCerts(shId, currentCompanyId, currentUserId, certType, true);
            currentTotal = ((int) PageInfo.of(list).getTotal());
            fillMemberViewCertText(list);
        }
        result.put("list", list);
        result.put("total", currentTotal);

        // 3) 已脱离 startPage，才允许补查「另有 N 条」的记录数：各自总数是 0 时才查
        int currentRecordTotal = 0;
        if (firstPage && currentQueryable && currentTotal == 0) {
            currentRecordTotal = memberCertMapper.countMemberViewCerts(shId, currentCompanyId, currentUserId, certType, false);
        }
        int otherRecordTotal = 0;
        if (firstPage && otherQueryable && Objects.equals(otherTotal, 0)) {
            otherRecordTotal = memberCertMapper.countMemberViewCerts(shId, otherCompanyId, otherUserId, otherCertType, false);
        }

        if (firstPage) {
            List<MemberViewCertTabVo> tabs = new ArrayList<>(2);
            tabs.add(MemberViewCertTabVo.of(1, "单位", unitMember,
                    certType == 1 ? currentTotal : defaultInt(otherTotal),
                    certType == 1 ? currentRecordTotal : otherRecordTotal));
            tabs.add(MemberViewCertTabVo.of(2, "个人", true,
                    certType == 1 ? defaultInt(otherTotal) : currentTotal,
                    certType == 1 ? otherRecordTotal : currentRecordTotal));
            result.put("tabs", tabs);
        }
        return result;
    }

    @Override
    public MemberViewCertDetailVo getMemberViewCertDetail(Integer shId, Long memberId, Long memberCertId) {
        MemberBo member = getMemberViewMember(shId, memberId);
        if (member == null || memberCertId == null || memberCertId <= 0) {
            throw new BizException("该证书不存在！");
        }
        // 证书行同时看租户和未删除；模板再校验一次归属，避免跨协会读模板
        ZpMemberCert memberCert = memberCertMapper.selectByPrimaryKeyWithTenant(memberCertId, shId);
        if (memberCert == null || Boolean.TRUE.equals(memberCert.getDeleted())) {
            throw new BizException("该证书不存在！");
        }
        ZpCert cert = certMapper.selectByPrimaryKey(memberCert.getCertId());
        if (cert == null || Boolean.TRUE.equals(cert.getDeleted()) || !Objects.equals(cert.getShId(), shId)) {
            throw new BizException("该证书不存在！");
        }
        // 与列表同一套有效口径：已下线、已过期可以看；未审核通过、未颁发、已作废不能看
        if (Boolean.TRUE.equals(memberCert.getInvalid())
                || !Objects.equals(memberCert.getAuditStatus(), 1)
                || !Objects.equals(memberCert.getAwardStatus(), 1)) {
            throw new BizException("该证书不存在！");
        }
        if (!isMemberViewCertOwner(member, memberCert, cert)) {
            throw new BizException("该证书不存在！");
        }

        MemberViewCertDetailVo detail = new MemberViewCertDetailVo();
        detail.setMcId(memberCert.getId());
        detail.setCertId(cert.getId());
        detail.setCertName(cert.getCertName());
        detail.setCertImg(firstCertImg(memberCert.getCertImg()));
        detail.setDisplayFields(buildMemberViewDisplayFields(shId, cert, memberCertId));
        return detail;
    }

    /**
     * 会员视图证书查询的会员解析：只认本协会、未删除、类型 1 / 2 的会员。
     * <p>
     * 只能走 {@link MemberReadSpi#getById}（证书域不依赖会员域 Service），而该 SPI 不过滤 deleted，必须自己判。
     */
    private MemberBo getMemberViewMember(Integer shId, Long memberId) {
        if (shId == null || memberId == null || memberId <= 0) {
            return null;
        }
        MemberBo member = memberReadSpi.getById(memberId);
        if (member == null || Boolean.TRUE.equals(member.getDeleted()) || !Objects.equals(member.getShId(), shId)) {
            return null;
        }
        if (!Objects.equals(member.getMemberType(), 1) && !Objects.equals(member.getMemberType(), 2)) {
            return null;
        }
        return member;
    }

    /**
     * 详情归属判断：与列表同一套「按证书所属」口径。
     * <p>
     * 单位会员：只能打开所属就是这家单位的证书（单位证 + 登记到本单位的个人证）；
     * 个人会员：只能打开所属不是单位（company_id 为 0 或空）的人员证。
     */
    private boolean isMemberViewCertOwner(MemberBo member, ZpMemberCert memberCert, ZpCert cert) {
        Long certCompanyId = memberCert.getCompanyId();
        if (Objects.equals(member.getMemberType(), 2)) {
            Long memberCompanyId = positiveId(member.getCompanyId());
            return memberCompanyId != null
                    && certCompanyId != null && certCompanyId > 0 && certCompanyId.equals(memberCompanyId)
                    && (Objects.equals(cert.getType(), 1) || Objects.equals(cert.getType(), 2));
        }
        if (Objects.equals(member.getMemberType(), 1)) {
            Long memberUserId = positiveId(member.getUserId());
            return Objects.equals(cert.getType(), 2)
                    && memberUserId != null && memberUserId.equals(memberCert.getUserId())
                    && (certCompanyId == null || certCompanyId == 0);
        }
        return false;
    }

    /**
     * 详情展示字段：按模板「详情设置」(location=1) 裁剪，按模板「列表字段」(location=2) 的 needCover 打码。
     * <p>
     * 与 bug 8279 同口径：配了 needCover 才打码，不另立「一律脱敏」。答案按 recordId 取全部页再合并，
     * 不能只取一页（多页表单的字段分散在不同 xhy_form_answer 行上）。
     */
    private List<MemberViewCertFieldVo> buildMemberViewDisplayFields(Integer shId, ZpCert cert, Long memberCertId) {
        if (cert.getFormId() == null || cert.getFormId() <= 0) {
            return Collections.emptyList();
        }
        List<XhyFormAnswer> answerPages = formService.getAnsByRecordIdExact(shId, cert.getFormId(), memberCertId);
        if (CollUtil.isEmpty(answerPages)) {
            return Collections.emptyList();
        }
        List<FormFieldBo> fields = new ArrayList<>();
        answerPages.forEach(page -> {
            if (page != null && CollUtil.isNotEmpty(page.getAnswers())) {
                fields.addAll(page.getAnswers());
            }
        });
        if (fields.isEmpty()) {
            return Collections.emptyList();
        }

        List<Long> showFieldIds = certTemplateService.getShowFieldIds(shId, cert.getId(), 1);
        Map<Long, FormFieldBo> listFlags = certTemplateService.showCertFields(shId, cert.getId(), 2).stream()
                .filter(field -> field.getId() != null)
                .collect(Collectors.toMap(FormFieldBo::getId, field -> field, (left, right) -> left));

        List<MemberViewCertFieldVo> displayFields = new ArrayList<>(fields.size());
        for (FormFieldBo field : fields) {
            if (field == null || StringUtils.isBlank(field.getFieldName())) {
                continue;
            }
            // 证书图单独走 certImg；子表单答案结构不同，本期不展开
            if (CERT_IMG.getFieldProperty().equals(field.getFieldProperty()) || "subForm".equals(field.getParamType())) {
                continue;
            }
            // 模板配置了「详情设置」才裁剪；空表示未配置，保持默认全展示
            if (CollUtil.isNotEmpty(showFieldIds) && !showFieldIds.contains(field.getId())) {
                continue;
            }
            FormFieldBo flag = field.getId() == null ? null : listFlags.get(field.getId());
            // 当页未填写的字段 answerItems 为 null，不能直接 forEach
            if (flag != null && Boolean.TRUE.equals(flag.getNeedCover()) && isCoverableParamType(field.getParamType())
                    && CollUtil.isNotEmpty(field.getAnswerItems())) {
                field.getAnswerItems().forEach(item -> {
                    if (item != null) {
                        item.setAnswer(MobileCoverUtil.coverByPropertyOrText(field.getFieldProperty(), item.getAnswer()));
                    }
                });
            }
            // 日期字段与列表同一套文案：9999 前缀「永久有效」、9998 前缀「至今」
            if (FormFieldTypeEnum.DATE.getCode().equals(field.getParamType())
                    && CollUtil.isNotEmpty(field.getAnswerItems())) {
                field.getAnswerItems().forEach(item -> {
                    if (item != null) {
                        item.setAnswer(formatCertDateAnswer(item.getAnswer()));
                    }
                });
            }
            MemberViewCertFieldVo fieldVo = new MemberViewCertFieldVo();
            fieldVo.setFieldName(field.getFieldName());
            fieldVo.setParamType(field.getParamType());
            fieldVo.setAnswer(FormAnswerUtils.getAnswer(field.getAnswerItems()));
            displayFields.add(fieldVo);
        }
        return displayFields;
    }

    /** 列表行的日期文案与首图归一化（前端不再自己格式化，也不自己拆多图） */
    private void fillMemberViewCertText(List<MemberViewCertVo> list) {
        if (CollUtil.isEmpty(list)) {
            return;
        }
        list.forEach(vo -> {
            vo.setAwardTimeText(formatCertDateText(vo.getAwardTime()));
            vo.setExpireTimeText(formatCertDateText(vo.getExpireTime()));
            vo.setCertImg(firstCertImg(vo.getCertImg()));
        });
    }

    /**
     * 证书日期文案：9999 前缀「永久有效」、9998 前缀「至今」、空「—」，其余取日期部分。
     * <p>
     * {@code Constants.isForever} 不含 9999-12-31，{@code FormDateUtils.displayAnswer} 在未开启「允许至今」时会留下 9998-12-31，
     * 所以这里按前缀自己转，不能只调那两个方法。
     */
    private String formatCertDateText(Date date) {
        if (date == null) {
            return "—";
        }
        String text = DateUtil.format(date, DatePattern.NORM_DATE_PATTERN);
        if (text.startsWith("9999")) {
            return "永久有效";
        }
        if (text.startsWith("9998")) {
            return "至今";
        }
        return text;
    }

    /** 详情日期字段文案：与列表同一套规则，按前缀转「永久有效」「至今」（含 9999-12-31 等哨兵值） */
    private String formatCertDateAnswer(String answer) {
        if (StringUtils.isBlank(answer)) {
            return answer;
        }
        String text = answer.trim();
        if (text.startsWith("9999")) {
            return "永久有效";
        }
        if (text.startsWith("9998")) {
            return "至今";
        }
        return answer;
    }

    /** 证书图片可能是逗号分隔的多张，列表与弹窗都只取第一张；空为 "" */
    private String firstCertImg(String certImg) {        if (StringUtils.isBlank(certImg)) {
            return "";
        }
        return Arrays.stream(certImg.split(","))
                .map(String::trim)
                .filter(StringUtils::isNotBlank)
                .findFirst()
                .orElse("");
    }

    private Long positiveId(Long id) {
        return id == null || id <= 0 ? null : id;
    }

    private int defaultInt(Integer value) {
        return value == null ? 0 : value;
    }

}
