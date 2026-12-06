package com.shy.db.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.extra.spring.SpringUtil;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.shy.common.bo.FormAnswerItem;
import com.shy.common.bo.FormFieldBo;
import com.shy.common.bo.FormPageBo;
import com.shy.common.bo.PageFieldBo;
import com.shy.common.dto.bizForm.CompanyFormDto;
import com.shy.common.dto.bizForm.UserFormDto;
import com.shy.common.enums.GenderEnum;
import com.shy.common.enums.OpEnum;
import com.shy.common.enums.SubjectEnum;
import com.shy.common.event.MemberModifyEvent;
import com.shy.common.util.AssertUtils;
import com.shy.common.util.SequenceUtils;
import com.shy.db.dao.XhyMemberSupplementMapper;
import com.shy.db.dto.CompanySupplementApplyFieldsDto;
import com.shy.db.dto.MemberSupplementCommitDto;
import com.shy.db.entity.*;
import com.shy.db.enums.MemberTypeEnum;
import com.shy.db.service.*;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tk.mybatis.mapper.entity.Example;
import com.shy.db.service.MemberUserService;
import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;
import static com.shy.common.enums.StaticFieldPool.COMPANY_NAME;
import static com.shy.common.enums.StaticFieldPool.MOBILE;

@Service
public class MemberSupplementServiceImpl implements MemberSupplementService {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(MemberSupplementServiceImpl.class);
    @Autowired
    private MemberUserService MemberUserService;
    @Resource
    private XhyMemberSupplementMapper memberSupplementMapper;
    @Resource
    private FormService formService;
    @Resource
    private MemberService memberService;
    @Resource
    private MemberExportService memberExportService;
    @Resource
    private UserService userService;
    @Resource
    private MemberUserService memberUserService;
    @Resource
    private CompanyService companyService;
    @Resource
    private UserApplyConfigService userApplyConfigService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long insert(Integer shId, Integer memberType, Long memberId, Long applyFormId, Long applyUser) {
        AssertUtils.error(shId == null || shId <= 0, "shId不能为空！");
        AssertUtils.error(memberType == null || (memberType != 1 && memberType != 2), "memberType不合法！");
        AssertUtils.error(memberId == null || memberId <= 0, "memberId不能为空！");
        AssertUtils.error(applyFormId == null || applyFormId <= 0, "applyFormId不能为空！");
        AssertUtils.error(applyUser == null || applyUser <= 0, "applyUser不能为空！");
        Date now = new Date();
        XhyMemberSupplement supplement = new XhyMemberSupplement();
        supplement.setId(SequenceUtils.getLongSequence());
        supplement.setShId(shId);
        supplement.setMemberType(memberType);
        supplement.setMemberId(memberId);
        supplement.setApplyFormId(applyFormId);
        supplement.setAuditStatus(0);
        supplement.setApplyUser(applyUser);
        supplement.setCreateTime(now);
        supplement.setUpdateTime(now);
        supplement.setDeleted(false);
        memberSupplementMapper.insertSelective(supplement);
        return supplement.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void audit(Integer shId, Long id, Integer auditStatus, Long auditUserId, String reason) {
        AssertUtils.error(shId == null || shId <= 0, "shId不能为空！");
        AssertUtils.error(id == null || id <= 0, "id不能为空！");
        AssertUtils.error(auditUserId == null || auditUserId <= 0, "auditUserId不能为空！");
        AssertUtils.error(auditStatus == null || (auditStatus != 1 && auditStatus != 2), "审核状态不合法！");
        XhyMemberSupplement dbItem = getById(id);
        AssertUtils.error(dbItem == null || !shId.equals(dbItem.getShId()), "补录申请不存在！");
        AssertUtils.error(Boolean.TRUE.equals(dbItem.getDeleted()), "补录申请已删除！");
        AssertUtils.error(dbItem.getAuditStatus() == null || dbItem.getAuditStatus() != 0, "当前申请已审核，请勿重复操作！");
        XhyMemberSupplement updateItem = new XhyMemberSupplement();
        updateItem.setAuditStatus(auditStatus);
        updateItem.setAuditUserId(auditUserId);
        updateItem.setAuditTime(new Date());
        updateItem.setReason(auditStatus == 2 ? reason : null);
        updateItem.setUpdateTime(new Date());
        // 带上“待审核”作为更新条件：两个页面同时审核时只有一个能改成功，避免后者覆盖前者的审核结果
        Example auditExample = new Example(XhyMemberSupplement.class);
        auditExample.createCriteria().andEqualTo("id", id).andEqualTo("auditStatus", 0);
        int rows = memberSupplementMapper.updateByExampleSelective(updateItem, auditExample);
        AssertUtils.error(rows == 0, "当前申请已审核，请勿重复操作！");
    }

    @Override
    public XhyMemberSupplement getById(Long id) {
        return memberSupplementMapper.selectByPrimaryKey(id);
    }

    @Override
    public PageInfo<XhyMemberSupplement> getList(Integer shId, Integer page, Integer size, Integer auditStatus) {
        AssertUtils.error(shId == null || shId <= 0, "shId不能为空！");
        AssertUtils.error(page == null || page <= 0, "page不能为空！");
        AssertUtils.error(size == null || size <= 0, "size不能为空！");
        Example example = new Example(XhyMemberSupplement.class);
        Example.Criteria criteria = example.createCriteria().andEqualTo("shId", shId).andEqualTo("deleted", false);
        if (auditStatus != null && auditStatus != 99) {
            criteria.andEqualTo("auditStatus", auditStatus);
        }
        example.orderBy("createTime").desc();
        PageHelper.startPage(page, size);
        List<XhyMemberSupplement> list = memberSupplementMapper.selectByExample(example);
        return new PageInfo<>(list);
    }

    @Override
    public CompanySupplementApplyFieldsDto getCompanySupplementApplyPageFields(Integer shId) {
        AssertUtils.error(shId == null || shId <= 0, "shId不能为空！");
        //获取默认的单位入会申请表单
        List<XhyMemberApplyType> applyTypes = userApplyConfigService.getApplyTypes(shId, true);
        XhyMemberApplyType applyType = applyTypes.stream().filter(e -> e.getMemberType() == MemberTypeEnum.COMPANY.getMemberType()).findAny().orElse(null);
        AssertUtils.error(applyType == null, "未找到入会申请表单配置！");
        Long formId = applyType.getFormId();
        List<FormPageBo> pages = formService.getPagesWithAnswer(shId, formId, null, true);
        AssertUtils.error(CollUtil.isEmpty(pages), "单位入会申请表单未配置任何页面！");
        pages.sort(Comparator.comparing(FormPageBo::getSortOrder, Comparator.nullsLast(Integer::compareTo)));
        int memberInfoPageFlag = SubjectEnum.MEMBER_FIELD_FORM.getSubjectType();
        pages = pages.stream().filter(p -> !Objects.equals(p.getFlag(), memberInfoPageFlag)).collect(Collectors.toList());
        CompanySupplementApplyFieldsDto dto = new CompanySupplementApplyFieldsDto();
        dto.setMemberApplyTypeId(0L);
        dto.setFormId(formId);
        dto.setPages(pages);
        return dto;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long supplementCommit(MemberSupplementCommitDto dto, Long applyUser) {
        AssertUtils.error(dto == null, "提交参数不能为空！");
        AssertUtils.error(applyUser == null || applyUser <= 0, "申请人不能为空！");
        AssertUtils.error(CollUtil.isEmpty(dto.getFormAnswers()), "请先填写补录信息！");
        if (dto.getMemberId() != null && dto.getMemberId() <= 0) {
            dto.setMemberId(null);
        }
        //获取默认的单位入会申请表单
        List<XhyMemberApplyType> applyTypes = userApplyConfigService.getApplyTypes(dto.getShId(), true);
        XhyMemberApplyType applyType = applyTypes.stream().filter(e -> e.getMemberType() == MemberTypeEnum.COMPANY.getMemberType()).findAny().orElse(null);
        AssertUtils.error(applyType == null, "未找到入会申请表单配置！");
        Long bundleFormId = applyType.getFormId();
        XhyMember companyMember = requireCompanyMember(dto.getShId(), dto.getFormAnswers());
        dto.setMemberId(companyMember.getId());
        Long supplementId = insert(dto.getShId(), 2, dto.getMemberId(), bundleFormId, applyUser);
        XhyFormAnswer answer = new XhyFormAnswer();
        answer.setShId(dto.getShId());
        answer.setFormId(bundleFormId);
        answer.setRecordId(supplementId);
        answer.setUserId(applyUser);
        answer.setAnswers(dto.getFormAnswers());
        formService.saveAnswers(answer, false);
        saveSupplementScan(supplementId, dto.getApplyScanResource());
        return supplementId;
    }

    @Override
    public String genCompanySupplementApplyDoc(MemberSupplementCommitDto dto, Long applyUser) {
        AssertUtils.error(dto == null, "提交参数不能为空！");
        AssertUtils.error(applyUser == null || applyUser <= 0, "申请人不能为空！");
        AssertUtils.error(CollUtil.isEmpty(dto.getFormAnswers()), "请先填写补录信息！");
        AssertUtils.error(dto.getApplyFormId() == null || dto.getApplyFormId() <= 0, "applyFormId不能为空");
        XhyMember companyMember = requireCompanyMember(dto.getShId(), dto.getFormAnswers());
        Map<Integer, List<List<FormFieldBo>>> overlay = groupAnswersByFlag(dto.getShId(), dto.getApplyFormId(), dto.getFormAnswers());
        return memberExportService.exportMemberApplyDoc(dto.getShId(), companyMember.getId(), null, overlay);
    }

    private XhyMember requireCompanyMember(Integer shId, List<FormFieldBo> answers) {
        String companyName = extractCompanyNameFromSupplementAnswers(answers);
        AssertUtils.error(StrUtil.isBlank(companyName), "请填写单位名称！");
        XhyMember companyMember = memberService.checkCompanyIsMember(shId, companyName.trim(), false);
        AssertUtils.error(companyMember == null, "该单位为非会员，无法进行信息补录！");
        return companyMember;
    }

    private void saveSupplementScan(Long supplementId, String applyScanResource) {
        if (StrUtil.isBlank(applyScanResource)) {
            return;
        }
        XhyMemberSupplement patch = new XhyMemberSupplement();
        patch.setId(supplementId);
        patch.setApplyScanResource(applyScanResource);
        patch.setUpdateTime(new Date());
        memberSupplementMapper.updateByPrimaryKeySelective(patch);
    }

    /**
     * 补录答案按页面 flag、份数分组。会员信息页保持库里的值，不参与覆盖。
     */
    private Map<Integer, List<List<FormFieldBo>>> groupAnswersByFlag(Integer shId, Long formId, List<FormFieldBo> answers) {
        Map<Long, Integer> pageFlag = new HashMap<>();
        List<XhyFormPage> pages = formService.getPageList(shId, formId);
        if (CollUtil.isNotEmpty(pages)) {
            for (XhyFormPage page : pages) {
                pageFlag.put(page.getId(), page.getFlag());
            }
        }
        int memberFlag = SubjectEnum.MEMBER_FIELD_FORM.getSubjectType();
        Map<Integer, Map<Integer, List<FormFieldBo>>> grouped = new HashMap<>();
        for (FormFieldBo field : answers) {
            if (field == null) {
                continue;
            }
            Integer flag = field.getFlag();
            if (flag == null && field.getPageId() != null) {
                flag = pageFlag.get(field.getPageId());
            }
            if (flag == null || Objects.equals(flag, memberFlag)) {
                continue;
            }
            int idx = field.getIdx() == null || field.getIdx() < 1 ? 1 : field.getIdx();
            grouped.computeIfAbsent(flag, key -> new TreeMap<>()).computeIfAbsent(idx, key -> new ArrayList<>()).add(field);
        }
        Map<Integer, List<List<FormFieldBo>>> result = new HashMap<>();
        for (Map.Entry<Integer, Map<Integer, List<FormFieldBo>>> entry : grouped.entrySet()) {
            result.put(entry.getKey(), new ArrayList<>(entry.getValue().values()));
        }
        return result;
    }

    @Override
    public Map<String, Object> memberSupplementList(Integer shId, Integer page, Integer size, Integer auditStatus) {
        PageInfo<XhyMemberSupplement> pageInfo = getList(shId, page, size, auditStatus);
        Map<String, Object> data = new HashMap<>();
        data.put("total", pageInfo.getTotal());
        data.put("list", pageInfo.getList());
        List<XhyMemberSupplement> list = pageInfo.getList();
        if (CollUtil.isEmpty(list)) {
            return data;
        }
        List<Long> applyUserIds = list.stream().map(XhyMemberSupplement::getApplyUser).filter(Objects::nonNull).distinct().collect(Collectors.toList());
        Map<Long, XhyUser> userMap = CollUtil.isEmpty(applyUserIds) ? new HashMap<>() : MemberUserService.getByIds(applyUserIds);
        List<Long> memberIds = list.stream().map(XhyMemberSupplement::getMemberId).filter(Objects::nonNull).distinct().collect(Collectors.toList());
        Map<Long, XhyMember> memberMap = CollUtil.isEmpty(memberIds) ? new HashMap<>() : memberService.getByMemberIds(memberIds).stream().collect(Collectors.toMap(XhyMember::getId, e -> e, (a, b) -> a));
        List<Long> companyIds = memberMap.values().stream().map(XhyMember::getCompanyId).filter(e -> e != null && e > 0).distinct().collect(Collectors.toList());
        Map<Long, XhyCompany> companyMap = CollUtil.isEmpty(companyIds) ? new HashMap<>() : companyService.getByIds(companyIds);
        List<Map<String, Object>> viewList = list.stream().map(item -> {
            Map<String, Object> row = new HashMap<>();
            row.put("id", item.getId());
            row.put("auditStatus", item.getAuditStatus());
            row.put("createTime", item.getCreateTime());
            row.put("auditTime", item.getAuditTime());
            row.put("reason", item.getReason());
            row.put("memberId", item.getMemberId());
            XhyUser applyUser = userMap.get(item.getApplyUser());
            row.put("applyUserName", applyUser == null ? "" : applyUser.getUsername());
            row.put("username", applyUser == null ? "" : applyUser.getUsername());
            row.put("mobile", applyUser == null ? "" : applyUser.getMobile());
            XhyMember member = memberMap.get(item.getMemberId());
            XhyCompany company = member == null ? null : companyMap.get(member.getCompanyId());
            row.put("companyName", company == null ? "" : company.getCompanyName());
            row.put("applyScanResource", item.getApplyScanResource());
            return row;
        }).collect(Collectors.toList());
        data.put("list", viewList);
        return data;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void memberSupplementAudit(Integer shId, Long id, Integer auditStatus, Long auditUserId, String reason) {
        XhyMemberSupplement supplement = getById(id);
        AssertUtils.error(supplement == null || !Objects.equals(supplement.getShId(), shId), "补录申请不存在！");
        AssertUtils.error(supplement.getAuditStatus() == null || supplement.getAuditStatus() != 0, "当前申请已审核，请勿重复操作！");
        audit(shId, id, auditStatus, auditUserId, reason);
        if (!Objects.equals(auditStatus, 1)) {
            return;
        }
        // 修改会员和人员的关联关系
        adjustMemberUserLinksBeforePoolSync(supplement);
        // 保存表单
        syncSupplementAnswersToPools(supplement);
        // 同步实体表
        syncBizEntitiesFromPoolsAfterSupplementApproved(supplement);
    }

    @Override
    public List<FormPageBo> memberSupplementDetail(Integer shId, Long id) {
        AssertUtils.error(shId == null || shId <= 0, "shId不能为空！");
        AssertUtils.error(id == null || id <= 0, "id不能为空！");
        XhyMemberSupplement supplement = getById(id);
        AssertUtils.error(supplement == null || !Objects.equals(supplement.getShId(), shId), "补录申请不存在！");
        AssertUtils.error(Boolean.TRUE.equals(supplement.getDeleted()), "补录申请不存在！");
        List<FormPageBo> pages = formService.getPagesWithAnswer(shId, supplement.getApplyFormId(), supplement.getId(), true);
        pages = pages.stream().filter(p -> !Objects.equals(p.getFlag(), SubjectEnum.MEMBER_FIELD_FORM.getSubjectType())).collect(Collectors.toList());
        pages.sort(Comparator.comparing(FormPageBo::getSortOrder, Comparator.nullsLast(Integer::compareTo)));
        return pages;
    }

    /**
     * 补录联络人页涉及的 userId：按每条里的手机号，在已关联联络人中解析（与写池规则一致）。
     * 须在 {@link #adjustMemberUserLinksBeforePoolSync} 之后调用。
     */
    private Set<Long> resolveSupplementContactUserIds(XhyMemberSupplement supplement) {
        List<XhyUser> contacts = memberUserService.getByMemberIdAndUserType(supplement.getMemberId(), 3);
        contacts = contacts.stream().filter(e -> !Boolean.TRUE.equals(e.getDeleted())).sorted(Comparator.comparing(XhyUser::getId)).collect(Collectors.toList());
        List<FormPageBo> pages = formService.getPagesWithAnswer(supplement.getShId(), supplement.getApplyFormId(), supplement.getId(), true);
        if (CollUtil.isEmpty(pages)) {
            return Collections.emptySet();
        }
        Set<Long> userIds = new HashSet<>();
        for (FormPageBo page : pages) {
            if (!Objects.equals(page.getFlag(), SubjectEnum.CONTACT_FIELD_FORM.getSubjectType())) {
                continue;
            }
            if (CollUtil.isEmpty(page.getPageFieldAnswers())) {
                continue;
            }
            for (PageFieldBo pageField : page.getPageFieldAnswers()) {
                String mobile = extractMobileFromPageFields(pageField.getFields());
                Long uid = findLinkedContactUserIdByMobile(contacts, mobile);
                if (uid != null && uid > 0) {
                    userIds.add(uid);
                }
            }
        }
        return userIds;
    }

    /**
     * 当前会员已关联联络人中，手机号对应的 userId（未关联返回 null）
     */
    private Long findLinkedContactUserIdByMobile(List<XhyUser> contacts, String mobile) {
        if (StrUtil.isBlank(mobile) || CollUtil.isEmpty(contacts)) {
            return null;
        }
        String m = mobile.trim();
        return contacts.stream().filter(c -> m.equals(c.getMobile())).map(XhyUser::getId).findFirst().orElse(null);
    }

    /**
     * 审核通过写池之前：根据补录表单更新会员-用户关联。
     * <ul>
     *   <li>代表人：补录手机号与当前主用户不一致则 {@link MemberService#changeDelegate}</li>
     *   <li>联络人：按本条手机号判断该用户是否已是本会员联络人，已关联则不加 {@code xhy_member_user}，
     *   未关联则查找/建用户后 {@link MemberService#addContact}</li>
     * </ul>
     */
    private void adjustMemberUserLinksBeforePoolSync(XhyMemberSupplement supplement) {
        Integer shId = supplement.getShId();
        Long memberId = supplement.getMemberId();
        XhyMember member = memberService.getMemberById(memberId);
        if (member == null || Boolean.TRUE.equals(member.getDeleted())) {
            return;
        }
        List<FormPageBo> pages = formService.getPagesWithAnswer(shId, supplement.getApplyFormId(), supplement.getId(), true);
        if (CollUtil.isEmpty(pages)) {
            return;
        }
        //更换代表人
        String delegateMobile = extractDelegateMobileFromSupplementPages(pages);
        if (StrUtil.isNotBlank(delegateMobile)) {
            XhyUser user = userService.getById(member.getUserId());
            if (user != null && !delegateMobile.equals(user.getMobile())) {
                memberService.changeDelegate(shId, memberId, delegateMobile);
            }
        }
        //增加联络人
        List<XhyUser> contacts = memberUserService.getByMemberIdAndUserType(memberId, 3);
        contacts = contacts.stream().filter(e -> !Boolean.TRUE.equals(e.getDeleted())).sorted(Comparator.comparing(XhyUser::getId)).collect(Collectors.toList());
        for (FormPageBo page : pages) {
            if (!Objects.equals(page.getFlag(), SubjectEnum.CONTACT_FIELD_FORM.getSubjectType())) {
                continue;
            }
            if (CollUtil.isEmpty(page.getPageFieldAnswers())) {
                continue;
            }
            List<PageFieldBo> sortedFields = page.getPageFieldAnswers().stream().sorted(Comparator.comparing(pf -> pf.getIdx() == null || pf.getIdx() <= 0 ? 0 : pf.getIdx())).collect(Collectors.toList());
            for (PageFieldBo pageField : sortedFields) {
                String contactMobile = extractMobileFromPageFields(pageField.getFields());
                if (StrUtil.isBlank(contactMobile)) {
                    continue;
                }
                contactMobile = contactMobile.trim();
                if (findLinkedContactUserIdByMobile(contacts, contactMobile) != null) {
                    continue;
                }
                XhyUser exist = MemberUserService.getOneByMobile(shId, contactMobile);
                if (exist == null) {
                    exist = userService.createUserByAuthMobile(shId, contactMobile);
                }
                Long userId = exist.getId();
                if (contacts.stream().anyMatch(c -> Objects.equals(c.getId(), userId))) {
                    continue;
                }
                UserFormDto link = new UserFormDto();
                BeanUtil.copyProperties(exist, link);
                link.setUserId(exist.getId());
                // 补录场景的联络人归属补录所属会员；新建的用户没有会员/单位信息，必须显式回填
                link.setShId(shId);
                link.setMemberId(memberId);
                link.setCompanyId(member.getCompanyId());
                link.setFormAnswers(pageField.getFields());
                memberService.addContact(link, true);
                contacts.add(exist);
            }
        }
    }

    private String extractDelegateMobileFromSupplementPages(List<FormPageBo> pages) {
        for (FormPageBo page : pages) {
            Integer flag = page.getFlag();
            if (!Objects.equals(flag, SubjectEnum.PERSON_FIELD_FORM.getSubjectType()) && !Objects.equals(flag, SubjectEnum.DELEGATE_FIELD_FORM.getSubjectType())) {
                continue;
            }
            if (CollUtil.isEmpty(page.getPageFieldAnswers())) {
                continue;
            }
            for (PageFieldBo pf : page.getPageFieldAnswers()) {
                String m = extractMobileFromPageFields(pf.getFields());
                if (StrUtil.isNotBlank(m)) {
                    return m.trim();
                }
            }
        }
        return null;
    }

    private String extractMobileFromPageFields(List<FormFieldBo> fields) {
        if (CollUtil.isEmpty(fields)) {
            return null;
        }
        for (FormFieldBo f : fields) {
            if (f == null || !Objects.equals(MOBILE.getFieldProperty(), f.getFieldProperty())) {
                continue;
            }
            if (StrUtil.isNotBlank(f.getAnswer())) {
                return f.getAnswer().trim();
            }
            if (CollUtil.isNotEmpty(f.getAnswerItems()) && f.getAnswerItems().get(0) != null) {
                String a = f.getAnswerItems().get(0).getAnswer();
                if (StrUtil.isNotBlank(a)) {
                    return a.trim();
                }
            }
        }
        return null;
    }

    /**
     * 资料池已更新后：把池里答案同步到单位表、用户表，并发会员变更事件。
     */
    private void syncBizEntitiesFromPoolsAfterSupplementApproved(XhyMemberSupplement supplement) {
        Integer shId = supplement.getShId();
        // 1. 定位会员与全局表单配置
        XhyMember member = memberService.getMemberById(supplement.getMemberId());
        if (member == null || Boolean.TRUE.equals(member.getDeleted())) {
            log.error("会员信息补录审核通过但会员不存在，supplementId={}", supplement.getId());
            return;
        }
        XhyGlobalFormConfig formConfig = formService.getGlobalFormConfig(shId);
        if (formConfig == null) {
            return;
        }
        // 2. 单位会员：单位池答案 → upsert 单位表（含池内表单）
        if (Objects.equals(member.getMemberType(), 2) && member.getCompanyId() != null && member.getCompanyId() > 0) {
            List<FormFieldBo> companyAnswers = flattenPoolFormFieldAnswers(shId, formConfig.getCompanyPool(), member.getCompanyId());
            if (CollUtil.isNotEmpty(companyAnswers)) {
                CompanyFormDto company = new CompanyFormDto();
                company.setShId(shId);
                company.setCompanyId(member.getCompanyId());
                company.setFormAnswers(companyAnswers);
                company.fillPropertyValues();
                companyService.upsertCompanyInfo(company, OpEnum.SYSTEM_ADMIN.getCode());
            }
        }
        // 3. 当前单位名称（给用户池 DTO 补「单位名称」字段用）
        String companyNameForUser = null;
        if (member.getCompanyId() != null && member.getCompanyId() > 0) {
            XhyCompany co = companyService.findById(member.getCompanyId(), false);
            if (co != null) {
                companyNameForUser = co.getCompanyName();
            }
        }
        // 4. 代表人：用户池答案 → updatePersonInfo
        List<FormFieldBo> primaryAnswers = flattenPoolFormFieldAnswers(shId, formConfig.getUserPool(), member.getUserId());
        if (CollUtil.isNotEmpty(primaryAnswers)) {
            UserFormDto userDto = new UserFormDto();
            userDto.setShId(shId);
            userDto.setUserId(member.getUserId());
            userDto.setMemberId(member.getId());
            userDto.setFormAnswers(primaryAnswers);
            userDto.fillPropertyValues();
            if (StrUtil.isNotBlank(userDto.getGender())) {
                userDto.setGender(GenderEnum.getByDesc(userDto.getGender()));
            }
            ensureCompanyNameAnswerOnUserForm(userDto, companyNameForUser, shId, formConfig);
            userService.updatePersonInfo(userDto, OpEnum.SYSTEM_ADMIN.getCode(), false, true);
        }
        // 5. 联络人：仅补录解析到的 userId 回写用户表；补录未涉及的联络人保留
        List<XhyUser> contacts = memberUserService.getByMemberIdAndUserType(member.getId(), 3);
        contacts = contacts.stream().filter(e -> !Boolean.TRUE.equals(e.getDeleted())).sorted(Comparator.comparing(XhyUser::getId)).collect(Collectors.toList());
        // 补录联络人解析出的 userId；仅对这些用户做联络人 updatePersonInfo，未出现在补录里的联络人保留
        Set<Long> supplementContactUserIds = resolveSupplementContactUserIds(supplement);
        for (XhyUser contact : contacts) {
            if (CollUtil.isEmpty(supplementContactUserIds) || !supplementContactUserIds.contains(contact.getId())) {
                continue;
            }
            List<FormFieldBo> contactAnswers = flattenPoolFormFieldAnswers(shId, formConfig.getUserPool(), contact.getId());
            if (CollUtil.isEmpty(contactAnswers)) {
                continue;
            }
            UserFormDto contactDto = new UserFormDto();
            contactDto.setShId(shId);
            contactDto.setUserId(contact.getId());
            contactDto.setMemberId(member.getId());
            contactDto.setFormAnswers(contactAnswers);
            contactDto.fillPropertyValues();
            if (StrUtil.isNotBlank(contactDto.getGender())) {
                contactDto.setGender(GenderEnum.getByDesc(contactDto.getGender()));
            }
            ensureCompanyNameAnswerOnUserForm(contactDto, companyNameForUser, shId, formConfig);
            userService.updatePersonInfo(contactDto, OpEnum.SYSTEM_ADMIN.getCode(), false, true);
        }
        // 6. 会员检索等监听：标记待同步
        SpringUtil.publishEvent(MemberModifyEvent.builder().memberId(member.getId()).build());
    }

    private List<FormFieldBo> flattenPoolFormFieldAnswers(Integer shId, Long poolFormId, Long recordId) {
        if (poolFormId == null || poolFormId <= 0 || recordId == null || recordId <= 0) {
            return Collections.emptyList();
        }
        Map<Long, List<XhyFormAnswer>> pageMap = formService.getAnsByRecordId(shId, poolFormId, recordId);
        if (CollUtil.isEmpty(pageMap)) {
            return Collections.emptyList();
        }
        List<FormFieldBo> all = new ArrayList<>();
        for (List<XhyFormAnswer> pageAnswers : pageMap.values()) {
            if (CollUtil.isEmpty(pageAnswers)) {
                continue;
            }
            for (XhyFormAnswer ans : pageAnswers) {
                if (CollUtil.isNotEmpty(ans.getAnswers())) {
                    all.addAll(ans.getAnswers());
                }
            }
        }
        return all;
    }

    private void ensureCompanyNameAnswerOnUserForm(UserFormDto user, String companyName, Integer shId, XhyGlobalFormConfig formConfig) {
        if (StrUtil.isBlank(companyName)) {
            return;
        }
        List<FormFieldBo> answers = user.getFormAnswers();
        FormFieldBo fieldBo = CollUtil.isEmpty(answers) ? null : answers.stream().filter(e -> e != null && Objects.equals(COMPANY_NAME.getFieldProperty(), e.getFieldProperty())).findAny().orElse(null);
        if (fieldBo == null) {
            XhyFormField field = formService.getFieldByProperty(shId, formConfig.getUserPool(), COMPANY_NAME.getFieldProperty());
            if (field == null) {
                return;
            }
            fieldBo = field.trans2Bo();
            fieldBo.setAnswerItems(Collections.singletonList(new FormAnswerItem(companyName)));
            if (user.getFormAnswers() == null) {
                user.setFormAnswers(new ArrayList<>());
            }
            user.getFormAnswers().add(fieldBo);
        } else {
            fieldBo.setAnswerItems(Collections.singletonList(new FormAnswerItem(companyName)));
        }
    }

    /**
     * 把补录单上的答案按 refId 写入资料池；联络人按手机号匹配已关联用户写池，不依赖表单 idx。
     */
    private void syncSupplementAnswersToPools(XhyMemberSupplement supplement) {
        // 1. 会员、配置、主用户、联络人（用于按页 flag 解析目标 recordId）
        XhyMember member = memberService.getMemberById(supplement.getMemberId());
        AssertUtils.error(member == null || Boolean.TRUE.equals(member.getDeleted()), "未找到补录对应会员！");
        XhyGlobalFormConfig formConfig = formService.getGlobalFormConfig(supplement.getShId());
        AssertUtils.error(formConfig == null, "未找到协会表单配置！");
        XhyUser primaryUser = userService.getById(member.getUserId());
        List<XhyUser> contacts = memberUserService.getByMemberIdAndUserType(supplement.getMemberId(), 3);
        contacts = contacts.stream().filter(e -> !Boolean.TRUE.equals(e.getDeleted())).sorted(Comparator.comparing(XhyUser::getId)).collect(Collectors.toList());
        // 2. 补录单各页带答案（recordId = 补录主键）
        List<FormPageBo> pages = formService.getPagesWithAnswer(supplement.getShId(), supplement.getApplyFormId(), supplement.getId(), true);
        if (CollUtil.isEmpty(pages)) {
            return;
        }
        // 3. 每页映射到资料池 formId + 业务 recordId，有 refId 的字段改成根字段 id 后 saveAnswers（不写业务表）
        for (FormPageBo page : pages) {
            Integer flag = page.getFlag();
            Long targetFormId = getTargetPoolFormId(formConfig, flag);
            if (targetFormId == null || targetFormId <= 0 || CollUtil.isEmpty(page.getPageFieldAnswers())) {
                continue;
            }
            List<PageFieldBo> pageFields = page.getPageFieldAnswers();
            if (Objects.equals(flag, SubjectEnum.CONTACT_FIELD_FORM.getSubjectType())) {
                pageFields = pageFields.stream().sorted(Comparator.comparing(pf -> pf.getIdx() == null || pf.getIdx() <= 0 ? 0 : pf.getIdx())).collect(Collectors.toList());
            }
            for (PageFieldBo pageField : pageFields) {
                Long targetRecordId;
                if (Objects.equals(flag, SubjectEnum.CONTACT_FIELD_FORM.getSubjectType())) {
                    String mobile = extractMobileFromPageFields(pageField.getFields());
                    targetRecordId = findLinkedContactUserIdByMobile(contacts, mobile);
                } else {
                    targetRecordId = getTargetRecordIdByFlag(flag, member, primaryUser);
                }
                if (targetRecordId == null || targetRecordId <= 0 || CollUtil.isEmpty(pageField.getFields())) {
                    continue;
                }
                List<FormFieldBo> updateAnswers = pageField.getFields().stream().filter(Objects::nonNull).filter(f -> f.getRefId() != null && f.getRefId() > 0 && CollUtil.isNotEmpty(f.getAnswerItems())).map(this::toRootFieldAnswer).collect(Collectors.toList());
                if (CollUtil.isEmpty(updateAnswers)) {
                    continue;
                }
                XhyFormAnswer formAnswer = new XhyFormAnswer();
                formAnswer.setShId(supplement.getShId());
                formAnswer.setFormId(targetFormId);
                formAnswer.setRecordId(targetRecordId);
                formAnswer.setAnswers(updateAnswers);
                formService.saveAnswers(formAnswer, false);
            }
        }
    }

    private FormFieldBo toRootFieldAnswer(FormFieldBo source) {
        FormFieldBo target = new FormFieldBo();
        BeanUtils.copyProperties(source, target);
        target.setId(source.getRefId());
        return target;
    }

    private Long getTargetPoolFormId(XhyGlobalFormConfig formConfig, Integer flag) {
        if (flag == null) {
            return null;
        }
        if (Objects.equals(flag, SubjectEnum.COMPANY_FIELD_FORM.getSubjectType())) {
            return formConfig.getCompanyPool();
        }
        if (Objects.equals(flag, SubjectEnum.MEMBER_FIELD_FORM.getSubjectType())) {
            return formConfig.getMemberPool();
        }
        if (Objects.equals(flag, SubjectEnum.DELEGATE_FIELD_FORM.getSubjectType()) || Objects.equals(flag, SubjectEnum.PERSON_FIELD_FORM.getSubjectType()) || Objects.equals(flag, SubjectEnum.CONTACT_FIELD_FORM.getSubjectType())) {
            return formConfig.getUserPool();
        }
        return null;
    }

    private Long getTargetRecordIdByFlag(Integer flag, XhyMember member, XhyUser primaryUser) {
        if (flag == null) {
            return null;
        }
        if (Objects.equals(flag, SubjectEnum.COMPANY_FIELD_FORM.getSubjectType())) {
            return member.getCompanyId();
        }
        if (Objects.equals(flag, SubjectEnum.MEMBER_FIELD_FORM.getSubjectType())) {
            return member.getId();
        }
        if (Objects.equals(flag, SubjectEnum.DELEGATE_FIELD_FORM.getSubjectType()) || Objects.equals(flag, SubjectEnum.PERSON_FIELD_FORM.getSubjectType())) {
            return primaryUser == null ? null : primaryUser.getId();
        }
        return null;
    }

    private String extractCompanyNameFromSupplementAnswers(List<FormFieldBo> answers) {
        if (CollUtil.isEmpty(answers)) {
            return null;
        }
        for (FormFieldBo f : answers) {
            if (f == null || !Objects.equals(COMPANY_NAME.getFieldProperty(), f.getFieldProperty())) {
                continue;
            }
            if (StrUtil.isNotBlank(f.getAnswer())) {
                return f.getAnswer().trim();
            }
            if (CollUtil.isNotEmpty(f.getAnswerItems()) && f.getAnswerItems().get(0) != null) {
                String a = f.getAnswerItems().get(0).getAnswer();
                if (StrUtil.isNotBlank(a)) {
                    return a.trim();
                }
            }
        }
        return null;
    }
}
