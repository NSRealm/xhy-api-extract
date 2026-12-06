package com.shy.db.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.exceptions.ValidateException;
import cn.hutool.core.util.StrUtil;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.google.common.collect.Maps;
import com.shy.common.bo.*;
import com.shy.common.dto.ExpertApplyDto;
import com.shy.common.dto.ExpertFormInfo;
import com.shy.common.dto.FormDocExportDto;
import com.shy.common.dto.bizForm.UserFormDto;
import com.shy.common.dto.export.FormExportDto;
import com.shy.common.entity.FormExportResult;
import com.shy.common.enums.*;
import com.shy.common.export.excel.ExcelUtils;
import com.shy.common.export.excel.exp.FormExportUtils;
import com.shy.common.process.dto.ProcessAuditDto;
import com.shy.common.process.dto.StartProcessRequest;
import com.shy.common.process.enums.ProcessStatusEnum;
import com.shy.common.process.enums.ProcessTypeEnum;
import com.shy.common.util.AssertUtils;
import com.shy.common.util.COSClientUtils;
import com.shy.common.util.CommonUtil;
import com.shy.common.util.DateUtils;
import com.shy.db.bo.ExpertApplyExportBo;
import com.shy.db.dao.ZpExpertApplyDescribeMapper;
import com.shy.db.dao.ZpExpertApplyMapper;
import com.shy.db.entity.*;
import com.shy.db.enums.MemberTypeEnum;
import com.shy.db.notice.VarReplaceBo;
import com.shy.db.process.pipeline.ProcessApplicationService;
import com.shy.db.service.*;
import com.shy.db.service.support.ExpertApplyTypeSupport;
import com.shy.db.spi.member.MemberUserSpi;
import com.shy.db.util.ZPExample;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tk.mybatis.mapper.entity.Example;
import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;
import static com.shy.common.enums.StaticFieldPool.CLASSIFICATION_ID_LIST;
import static com.shy.common.enums.StaticFieldPool.EXPERT_NO;
import static com.shy.common.enums.StaticFieldPool.MOBILE;

@Service
public class ExpertApplyServiceImpl implements ExpertApplyService {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(ExpertApplyServiceImpl.class);
    @Resource
    private ZpExpertApplyDescribeMapper expertApplyDescribeMapper;
    @Resource
    private ZpExpertApplyMapper expertApplyMapper;
    @Resource
    private UserService userService;
    @Autowired
    private MemberUserSpi memberUserSpi;
    @Autowired
    private AdminService adminService;
    @Resource
    private ExpertService expertService;
    @Autowired
    private FormService formService;
    @Resource
    private ClassificationService classificationService;
    @Resource
    private SubscribeTemplateService subscribeTemplateService;
    @Resource
    private COSClientUtils cosClientUtils;
    @Resource
    private XhyNoService xhyNoService;
    @Resource
    private ProcessTemplateService processTemplateService;
    @Resource
    private ProcessApplicationService processApplicationService;
    @Resource
    private ExpertApplyTypeService expertApplyTypeService;
    @Resource
    private ExpertApplyTypeSupport expertApplyTypeSupport;
    private static final String AUDIT_REMARK_ADMIN_FINISH = "管理员结束申请";
    private static final String AUDIT_REMARK_APPLY_USER_FINISH = "申请人结束申请";
    /**
     * 主体类型：1 人员 2 单位（对应 {@code xhy_actor_type.subject_type}）
     */
    private static final Integer SUBJECT_TYPE_PERSON = 1;

    @Override
    public void saveApplyDescribe(ZpExpertApplyDescribe desc) {
        if (desc.getId() != null) {
            // 按主键更新前先校验归属，防止把别家的申请前言改掉
            ZpExpertApplyDescribe exist = expertApplyDescribeMapper.selectByPrimaryKeyWithTenant(desc.getId(), desc.getShId());
            AssertUtils.error(exist == null || Integer.valueOf(1).equals(exist.getDeleted()), "申请前言不存在");
            expertApplyDescribeMapper.updateByPrimaryKeySelective(desc);
        } else {
            expertApplyDescribeMapper.insertSelective(desc);
        }
    }

    @Override
    public ZpExpertApplyDescribe getApplyDescribeByShId(Integer shId) {
        ZPExample example = new ZPExample(ZpExpertApplyDescribe.class);
        example.or().andEqualTo("shId", shId).andEqualTo("deleted", 0);
        return expertApplyDescribeMapper.selectOneByExample(example);
    }

    @Override
    public ZpExpertApplyDescribe getApplyDescribeByShId(Integer shId, Long userId) {
        ZpExpertApplyDescribe desc = getApplyDescribeByShId(shId);
        if (desc != null) {
            desc.setCompanyMember(isCompanyMember(shId, userId));
        }
        return desc;
    }

    private boolean isCompanyMember(Integer shId, Long userId) {
        if (userId == null || userId <= 0) {
            return false;
        }
        // 复用代表人、联络人会籍关系，不把普通工作单位关联视为推荐资格。
        UserBo user = memberUserSpi.getByIdWithMemberInfo(userId);
        return user != null && !Boolean.TRUE.equals(user.getDeleted()) && Objects.equals(shId, user.getShId()) && user.getMemberInfos().stream().anyMatch(member -> Objects.equals(shId, member.getShId()) && !Boolean.TRUE.equals(member.getDeleted()) && Objects.equals(member.getMemberType(), MemberTypeEnum.COMPANY.getMemberType()));
    }

    @Override
    public ZpExpertApply findByApplyUser(Integer shId, Long applyUser, List<Integer> applyStatus) {
        ZPExample example = new ZPExample(ZpExpertApply.class);
        Example.Criteria criteria = example.and().andEqualTo("shId", shId).andEqualTo("applyUser", applyUser).andEqualTo("deleted", false);
        if (applyStatus != null && !applyStatus.isEmpty()) {
            criteria.andIn("applyStatus", applyStatus);
        } else {
            // 小程序按经办人取最近申请时排除 MMS 端草稿（-1），避免遮盖在途申请或误判为已申请。
            criteria.andNotEqualTo("applyStatus", -1);
        }
        example.setOrderByClause(" create_time desc");
        return expertApplyMapper.selectByExampleLimitOne(example);
    }

    @Override
    public ZpExpertApply findByApplyUserWithProcess(Integer shId, Long applyUser) {
        return findByApplyUserWithProcess(shId, applyUser, null);
    }

    @Override
    public ZpExpertApply findByApplyUserWithProcess(Integer shId, Long applyUser, Integer applyId) {
        ZpExpertApply expertApply = applyId == null ? findByApplyUser(shId, applyUser, null) : expertApplyMapper.selectByPrimaryKey(applyId);
        if (applyId != null) {
            checkApplyAccess(expertApply, shId, applyUser);
            if (Objects.equals(expertApply.getApplyStatus(), -1)) {
                return null;
            }
        }
        if (expertApply != null) {
            processApplicationService.setProcessUser(shId, expertApply);
        }
        return expertApply;
    }

    @Override
    public ZpExpertApply getById(Integer id) {
        if (id == null) {
            return null;
        }
        ZpExpertApply apply = expertApplyMapper.selectByPrimaryKey(id);
        if (apply == null || Boolean.TRUE.equals(apply.getDeleted())) {
            return null;
        }
        return apply;
    }

    @Override
    public Map<String, Object> getApplyAnswerDetail(Integer shId, Long applyId) {
        return getApplyAnswerDetail(shId, applyId, null);
    }

    @Override
    public Map<String, Object> getApplyAnswerDetail(Integer shId, Long applyId, Long userId) {
        ZpExpertApply expertApply = expertApplyMapper.selectByPrimaryKeyWithTenant(applyId, shId);
        AssertUtils.error(expertApply == null || Boolean.TRUE.equals(expertApply.getDeleted()), "申请记录不存在");
        checkApplyAccess(expertApply, shId, userId);
        // 查询申请
        XhyGlobalFormConfig globalFormConfig = formService.getGlobalFormConfig(shId);
        Map<String, Object> result = new HashMap<>();
        // 个人信息页按该申请的专家类型出资料，专家属性页与其他页仍是全局专家表单那一份
        result.put("form", replacePersonPage(shId, globalFormConfig.getExpertForm(), expertApply.getId().longValue(), expertApply.getActorTypeId(), formService.getApplyAnswers(shId, globalFormConfig.getExpertForm(), applyId)));
        processApplicationService.setProcessUser(shId, expertApply);
        fillActorTypeName(shId, Collections.singletonList(expertApply));
        result.put("expertApply", expertApply);
        return result;
    }

    private void checkApplyAccess(ZpExpertApply apply, Integer shId, Long userId) {
        AssertUtils.error(apply == null || Boolean.TRUE.equals(apply.getDeleted()), "专家申请记录不存在！");
        AssertUtils.check(Objects.equals(shId, apply.getShId()), "无权操作其他协会的专家申请！");
        if (userId != null) {
            AssertUtils.check(Objects.equals(userId, apply.getApplyUser()), "无权操作他人的专家申请！");
        }
    }

    /**
     * 申请的个人信息按专家类型出字段；手机号可填写，不沿用正式档案的只读配置。
     */
    private List<FormPageBo> replacePersonPage(Integer shId, Long expertFormId, Long applyId, Long actorTypeId, List<FormPageBo> pages) {
        Long typeFormId = expertApplyTypeService.getTypeFormId(shId, actorTypeId);
        // applyUser 是经办人，缺失答案不能从其个人资料池补入被推荐专家的资料。
        pages = expertApplyTypeSupport.replacePersonPage(shId, expertFormId, applyId, null, typeFormId, pages);
        pages.stream().filter(page -> Objects.equals(page.getFlag(), SubjectEnum.PERSON_FIELD_FORM.getSubjectType())).flatMap(page -> page.getPageFieldAnswers().stream()).flatMap(answer -> answer.getFields().stream()).filter(field -> MOBILE.getFieldProperty().equals(field.getFieldProperty())).forEach(field -> field.setEditable(true));
        return pages;
    }

    /**
     * 归一申请时选择的专家类型：没传（老版本小程序）、或该类型不存在/已停用时按默认专家类型处理，
     * 避免把不可选的类型写进申请记录。
     */
    private Long resolveActorTypeId(Integer shId, Long actorTypeId, ZpExpertApply exist) {
        // 已存在的草稿/驳回重填：沿用记录上的类型，即使该类型已停用也不能回退成默认类型，
        // 否则重填会把资料字段换成默认表单、审核通过后类型也丢掉
        if (exist != null && exist.getActorTypeId() != null && !ExpertApplyTypeService.DEFAULT_ACTOR_TYPE_ID.equals(exist.getActorTypeId())) {
            return exist.getActorTypeId();
        }
        if (actorTypeId == null || ExpertApplyTypeService.DEFAULT_ACTOR_TYPE_ID.equals(actorTypeId)) {
            return ExpertApplyTypeService.DEFAULT_ACTOR_TYPE_ID;
        }
        boolean selectable = expertApplyTypeService.getEnabledList(shId).stream().anyMatch(e -> actorTypeId.equals(e.getActorTypeId()));
        if (!selectable) {
            log.warn("申请的专家类型不存在或已停用，按默认专家类型处理。shId={}, actorTypeId={}", shId, actorTypeId);
            return ExpertApplyTypeService.DEFAULT_ACTOR_TYPE_ID;
        }
        return actorTypeId;
    }

    /**
     * 给申请记录补专家类型名称：列表/详情/各端只读展示用，类型停用后也照常显示原名
     */
    private void fillActorTypeName(Integer shId, List<ZpExpertApply> applies) {
        if (CollUtil.isEmpty(applies)) {
            return;
        }
        Map<Long, String> nameMap = expertApplyTypeService.getList(shId, null).stream().filter(e -> e.getActorTypeId() != null && e.getTypeName() != null).collect(Collectors.toMap(XhyExpertApplyType::getActorTypeId, XhyExpertApplyType::getTypeName, (a, b) -> a));
        applies.forEach(apply -> apply.setActorTypeName(nameMap.getOrDefault(apply.getActorTypeId(), "默认专家")));
    }

    @Override
    public HashMap<String, Object> getExpertApplyList(ExpertApplyDto expertApplyDto) {
        List<ZpExpertApply> expertApplies = getExpertApplies(expertApplyDto);
        setTagName(expertApplyDto.getShId(), expertApplies);
        setMcId(expertApplyDto.getShId(), expertApplies);
        fillActorTypeName(expertApplyDto.getShId(), expertApplies);
        processApplicationService.setProcessUser(expertApplyDto.getShId(), expertApplies);
        HashMap<String, Object> map = Maps.newHashMap();
        map.put("list", expertApplies);
        if (expertApplyDto.getNeedPage()) {
            map.put("count", ((int) PageInfo.of(expertApplies).getTotal()));
        }
        return map;
    }

    private List<ZpExpertApply> getExpertApplies(ExpertApplyDto expertApplyDto) {
        ZPExample example = new ZPExample(ZpExpertApply.class);
        Example.Criteria criteria = example.and().andEqualTo("shId", expertApplyDto.getShId()).andEqualTo("deleted", false);
        if (expertApplyDto.getApplyStatus() != null) {
            criteria.andEqualTo("applyStatus", expertApplyDto.getApplyStatus());
        } else {
            criteria.andNotEqualTo("applyStatus", -1);
        }
        if (StringUtils.isNotBlank(expertApplyDto.getKeyword())) {
            example.and().orLike("username", "%" + expertApplyDto.getKeyword() + "%").orLike("mobile", "%" + expertApplyDto.getKeyword() + "%");
        }
        example.setOrderByClause("update_time desc");
        if (expertApplyDto.getNeedPage()) {
            PageHelper.startPage(expertApplyDto.getPage(), expertApplyDto.getLimit());
        }
        return expertApplyMapper.selectByExample(example);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void commitApply(ZpExpertApply apply, Long myUserId, Boolean isDraft) {
        AssertUtils.error(CollUtil.isEmpty(apply.getFormPages()), "请升级小程序！");
        XhyUser operator = userService.getById(myUserId);
        AssertUtils.check(operator != null && !Boolean.TRUE.equals(operator.getDeleted()) && Objects.equals(apply.getShId(), operator.getShId()), "登录用户与申请协会不一致！");
        ZpExpertApply exist = apply.getId() == null ? null : expertApplyMapper.selectByPrimaryKeyWithTenant(apply.getId(), apply.getShId());
        if (apply.getId() != null) {
            checkApplyAccess(exist, apply.getShId(), myUserId);
            AssertUtils.error(Objects.equals(exist.getApplyStatus(), 1), "记录暂不支持修改！");
        }
        // 流程 id 只能由服务端维护，避免请求参数绕过重复申请校验。
        apply.setProcessId(exist == null ? null : exist.getProcessId());
        //校验专家申请是否关闭
        ZpExpertApplyDescribe applyDescribe = getApplyDescribeByShId(apply.getShId());
        if (applyDescribe == null || Boolean.TRUE.equals(applyDescribe.getApplyClose())) {
            throw new ValidateException("专家申请已关闭！请联系秘书处处理");
        }
        AssertUtils.check(!Boolean.TRUE.equals(applyDescribe.getOnlyCompanyMember()) || isCompanyMember(apply.getShId(), myUserId), "仅限会员单位推荐专家，请联系秘书处。");
        // 记录本次申请选择的专家类型：草稿/驳回重填沿用原记录类型，新申请才校验启用状态
        apply.setActorTypeId(resolveActorTypeId(apply.getShId(), apply.getActorTypeId(), exist));
        // 用服务端页 id 和字段定义识别人，避免请求伪造 flag / 存储 key，或省略旧个人页绕过查重。
        FormPageBo userPageDefinition = getApplyPageFields(apply.getShId(), true, apply.getActorTypeId()).stream().filter(page -> Objects.equals(page.getFlag(), SubjectEnum.PERSON_FIELD_FORM.getSubjectType())).findFirst().orElse(null);
        AssertUtils.notNull(userPageDefinition, "未找到个人信息页，请联系秘书处处理！");
        List<FormPageBo> userPages = apply.getFormPages().stream().filter(page -> Objects.equals(page.getId(), userPageDefinition.getId())).collect(Collectors.toList());
        AssertUtils.check(userPages.size() <= 1 && (isDraft || !userPages.isEmpty()), "请提交完整的个人信息页！");
        if (!userPages.isEmpty()) {
            List<PageFieldBo> userAnswers = userPages.get(0).getPageFieldAnswers();
            AssertUtils.check(userAnswers != null && userAnswers.size() == 1, "个人信息页仅允许填写一份，请刷新后重试！");
            List<FormFieldBo> fields = userAnswers.get(0).getFields();
            AssertUtils.notNull(fields, "请提交完整的个人信息字段！");
            Map<Long, FormFieldBo> fieldDefinitions = userPageDefinition.getPageFieldAnswers().get(0).getFields().stream().collect(Collectors.toMap(FormFieldBo::getId, field -> field));
            Set<Long> submittedFieldIds = new HashSet<>();
            for (FormFieldBo field : fields) {
                FormFieldBo definition = fieldDefinitions.get(field.getId());
                AssertUtils.check(definition != null && submittedFieldIds.add(field.getId()), "申请字段已变更，请刷新后重新填写！");
                field.setFieldProperty(definition.getFieldProperty());
                field.setRefId(definition.getRefId());
                field.setParamType(definition.getParamType());
            }
            UserFormDto userFormDto = new UserFormDto();
            userFormDto.setShId(apply.getShId());
            userFormDto.setFormAnswers(fields);
            userFormDto.fillPropertyValues();
            AssertUtils.check(StringUtils.equals(StringUtils.defaultString(apply.getMobile()), StringUtils.defaultString(userFormDto.getMobile())), "申请手机号与个人信息中的手机号不一致，请重新填写！");
            userService.checkByUniqueFlag(apply.getShId(), userFormDto, null);
        }
        //校验当前手机号是否已经是专家
        XhyUser user = userService.getOneByMobileWithoutMemberInfo(apply.getShId(), apply.getMobile());
        if (user != null) {
            ZpExpertInfo expertInfo = expertService.getByUserId(user.getId());
            AssertUtils.check(expertInfo == null, "当前手机号已经是专家，请不要重复申请！");
        }
        if (!isDraft) {
            ZpExpertApply existByMobile = getExistByMobile(apply.getMobile(), apply.getShId(), apply.getId());
            AssertUtils.error(existByMobile != null, "当前手机号已提交过申请，请勿重复操作！");
        }
        // 保存专家申请记录
        apply.setApplyUser(myUserId);
        apply.setApplyStatus(isDraft ? -1 : 0);
        XhyGlobalProcessConfig processConfig = processTemplateService.getProcessConfig(apply.getShId());
        Integer processTemplateId = processConfig.getExpertApply();
        Integer existProcessStatus = exist == null ? null : processApplicationService.getProcessStatus(exist.getProcessId());
        // 已有在途流程时不能存草稿：否则会出现 apply_status=-1（草稿）而 process_status=0（审核中）的脏状态
        boolean processAuditing = Objects.equals(existProcessStatus, ProcessStatusEnum.AUDITING.getType());
        AssertUtils.error(isDraft && processAuditing, "申请正在审核中，不能保存为草稿；如需修改请先撤回申请");
        if (exist == null) {
            apply.setCreateTime(new Date());
            apply.setUpdateTime(new Date());
            expertApplyMapper.insertSelective(apply);
        } else {
            apply.setUpdateTime(new Date());
            expertApplyMapper.updateByPrimaryKeySelective(apply);
        }
        // 草稿首次提交才新起流程；已有流程（审核中/驳回/撤回）都回到原流程重提，保留历次审批日志
        if (!isDraft) {
            if (exist != null && exist.getProcessId() != null && existProcessStatus != null) {
                if (!processAuditing) {
                    processApplicationService.reopenForResubmit(exist.getProcessId(), myUserId);
                }
                processApplicationService.audit(new ProcessAuditDto(exist.getProcessId(), myUserId, 1, "修改内容，重新提交"));
            } else {
                startExpertApplyProcess(apply, processTemplateId);
            }
        }
        // 保存申请答案
        saveApplyRecord(apply);
    }

    /**
     * 首次提交专家申请时启动流程；没有配置审核流程则直接置为审核通过。
     * 已有流程的驳回/撤回重提走 reopenForResubmit，复用原流程并保留历史日志。
     */
    private void startExpertApplyProcess(ZpExpertApply apply, Integer processTemplateId) {
        if (processTemplateId == null || processTemplateId <= 0) {
            //没有配置流程，则表示不用审核
            apply.setApplyStatus(1);
            expertApplyMapper.updateByPrimaryKeySelective(apply);
            return;
        }
        XhyProcess process = processApplicationService.start(StartProcessRequest.builder().shId(apply.getShId()).subjectId(apply.getId().longValue()).processType(ProcessTypeEnum.EXPERT_APPLY.getType()).processTemplateId(processTemplateId).applyUserId(apply.getApplyUser()).build());
        ZpExpertApply updateItem = new ZpExpertApply();
        updateItem.setId(apply.getId());
        updateItem.setProcessId(process.getId());
        expertApplyMapper.updateByPrimaryKeySelective(updateItem);
        apply.setProcessId(process.getId());
    }

    public List<ZpExpertApply> getByIds(List<Long> applyIds) {
        ZPExample example = new ZPExample(ZpExpertApply.class);
        example.and().andIn("id", applyIds).andEqualTo("deleted", false);
        return expertApplyMapper.selectByExample(example);
    }

    @Override
    public Map<Long, String> getApplySubject(Integer shId, List<Long> applyIds) {
        Map<Long, String> result = new HashMap<>();
        List<ZpExpertApply> expertApplies = getByIds(applyIds);
        if (CommonUtil.collectionIsNotNull(expertApplies)) {
            for (ZpExpertApply item : expertApplies) {
                result.put(item.getId().longValue(), "专家申请 - " + item.getUsername());
            }
        }
        return result;
    }

    @Override
    public List<Long> searchApplySubject(Integer shId, String applySubject) {
        if (shId == null || CommonUtil.isBlank(applySubject)) {
            return Collections.emptyList();
        }
        return expertApplyMapper.searchProcessIdsByApplySubject(shId, applySubject);
    }

    private ZpExpertApply getExistByMobile(String mobile, Integer shId, Integer id) {
        if (StringUtils.isBlank(mobile)) {
            return null;
        }
        ZPExample example = new ZPExample(ZpExpertApply.class);
        Example.Criteria criteria = example.and().andEqualTo("shId", shId).andEqualTo("mobile", mobile).andEqualTo("deleted", 0).andIn("applyStatus", Arrays.asList(0, 3));
        if (id != null) {
            criteria.andNotEqualTo("id", id);
        }
        return expertApplyMapper.selectByExampleLimitOne(example);
    }

    @Override
    public Map<Long, List<List<FormFieldBo>>> getApplyFields(Integer shId, Long myUserId) {
        ZpExpertApply exist = findByApplyUser(shId, myUserId, Arrays.asList(0, 2));
        XhyGlobalFormConfig formConfig = formService.getGlobalFormConfig(shId);
        Map<Long, List<List<FormFieldBo>>> fieldsWithAnswer = formService.getFieldsWithAnswer(shId, formConfig.getExpertForm(), exist == null ? null : exist.getId().longValue(), true);
        List<XhyApplyField> applyFields = formService.getApplyFields(formConfig.getExpertForm());
        Set<Long> applyFieldIds = applyFields.stream().map(XhyApplyField::getId).collect(Collectors.toSet());
        fieldsWithAnswer.values().forEach(e -> {
            e.forEach(f -> f.removeIf(a -> !applyFieldIds.contains(a.getId())));
        });
        return fieldsWithAnswer;
    }

    @Override
    public List<ZpExpertApply> getByApplyUser(Integer shId, Long userId) {
        ZPExample example = new ZPExample(ZpExpertApply.class);
        example.and().andEqualTo("shId", shId).andEqualTo("applyUser", userId).andEqualTo("deleted", false);
        example.setOrderByClause(" create_time desc");
        List<ZpExpertApply> list = expertApplyMapper.selectByExample(example);
        processApplicationService.setProcessUser(shId, list);
        return list;
    }

    @Override
    public String exportExpertApplyList(ExpertApplyDto expertApplyDto) {
        expertApplyDto.setNeedPage(false);
        List<ZpExpertApply> expertApplies = getExpertApplies(expertApplyDto);
        AssertUtils.error(CollUtil.isEmpty(expertApplies), "暂无数据!");
        setTagName(expertApplyDto.getShId(), expertApplies);
        processApplicationService.setProcessUser(expertApplyDto.getShId(), expertApplies);
        List<String> customerHeaders = Arrays.asList("序号", "姓名", "手机号", "单位名称", "专家分类", "修改时间", "流程节点", "流程执行人");
        List<Long> recordIds = expertApplies.stream().map(ZpExpertApply::getId).filter(Objects::nonNull).map(Integer::longValue).collect(Collectors.toList());
        AssertUtils.error(CollUtil.isEmpty(recordIds), "暂无可导出的申请记录!");
        Map<Long, List<Object>> customerData = new HashMap<>(recordIds.size());
        int rowNum = 1;
        for (ZpExpertApply e : expertApplies) {
            if (e.getId() == null) {
                continue;
            }
            customerData.put(e.getId().longValue(), Arrays.asList(String.valueOf(rowNum++), StrUtil.blankToDefault(e.getUsername(), "-"), StrUtil.blankToDefault(e.getMobile(), "-"), StrUtil.blankToDefault(e.getCompanyName(), "-"), StrUtil.blankToDefault(e.getTagName(), "-"), e.getUpdateTime() == null ? "-" : DateUtils.formatDate(e.getUpdateTime(), "yyyy-MM-dd HH:mm:ss"), StrUtil.blankToDefault(buildExpertApplyProcessNodeText(e), "-"), StrUtil.blankToDefault(buildExpertApplyProcessExecutorName(e), "-")));
        }
        FormExportDto formExportDto = FormExportDto.builder().shId(expertApplyDto.getShId()).recordIds(recordIds).exportTitle("专家申请列表").customerHeaders(customerHeaders).customerData(customerData).needAttachments(false).needCommitInfo(false).build();
        try {
            XhyGlobalFormConfig globalFormConfig = formService.getGlobalFormConfig(expertApplyDto.getShId());
            if (globalFormConfig == null || globalFormConfig.getExpertForm() == null) {
                log.warn("专家申请未配置表单，降级默认导出。shId={}", expertApplyDto.getShId());
                return exportDefaultExpertApplyList(expertApplies, expertApplyDto.getShId());
            }
            formExportDto.setFormId(globalFormConfig.getExpertForm());
            FormExportResult exportResult = formService.formExportDataByPage(formExportDto);
            if (exportResult == null || CollUtil.isEmpty(exportResult.getData())) {
                log.warn("专家申请自定义字段导出无有效数据，降级默认导出。shId={}, recordSize={}", expertApplyDto.getShId(), recordIds.size());
                return exportDefaultExpertApplyList(expertApplies, expertApplyDto.getShId());
            }
            if (exportResult.getData().size() != recordIds.size()) {
                log.warn("专家申请自定义字段导出行数异常，降级默认导出。shId={}, recordSize={}, exportSize={}", expertApplyDto.getShId(), recordIds.size(), exportResult.getData().size());
                return exportDefaultExpertApplyList(expertApplies, expertApplyDto.getShId());
            }
            byte[] bytes = FormExportUtils.writeFormExcel(exportResult);
            if (bytes == null || bytes.length == 0) {
                log.warn("专家申请导出生成空文件，降级默认导出。shId={}, recordSize={}", expertApplyDto.getShId(), recordIds.size());
                return exportDefaultExpertApplyList(expertApplies, expertApplyDto.getShId());
            }
            return cosClientUtils.uploadFile(bytes, expertApplyDto.getShId(), "专家申请列表", CosFilePathEnum.EXCEL, FileSuffixEnum.XLSX);
        } catch (Exception e) {
            log.error("专家申请导出自定义字段失败，降级默认导出。shId={}, err={}", expertApplyDto.getShId(), e.getMessage(), e);
            return exportDefaultExpertApplyList(expertApplies, expertApplyDto.getShId());
        }
    }

    /**
     * 历史申请记录可能不存在表单答案，兜底导出默认字段，避免空表。
     */
    private String exportDefaultExpertApplyList(List<ZpExpertApply> expertApplies, Integer shId) {
        int rowNum = 1;
        List<ExpertApplyExportBo> exportBos = new ArrayList<>(expertApplies.size());
        for (ZpExpertApply e : expertApplies) {
            ExpertApplyExportBo exportBo = new ExpertApplyExportBo();
            exportBo.setIndex(rowNum++);
            exportBo.setUsername(e.getUsername());
            exportBo.setMobile(e.getMobile());
            exportBo.setCompanyName(e.getCompanyName());
            exportBo.setTagName(e.getTagName());
            exportBo.setUpdateTime(e.getUpdateTime());
            exportBo.setProcessNode(buildExpertApplyProcessNodeText(e));
            exportBo.setProcessExecutorName(buildExpertApplyProcessExecutorName(e));
            exportBos.add(exportBo);
        }
        byte[] bytes = ExcelUtils.writeExcel(exportBos, "专家申请列表", null, ExpertApplyExportBo.class);
        return cosClientUtils.uploadFile(bytes, shId, CosFilePathEnum.EXCEL, FileSuffixEnum.XLSX);
    }

    @Override
    public List<FormPageBo> getApplyPageFields(Integer shId, Long myUserId) {
        ZpExpertApply exist = findByApplyUser(shId, myUserId, Arrays.asList(0, 2));
        XhyGlobalFormConfig formConfig = formService.getGlobalFormConfig(shId);
        return formService.getPagesWithAnswer(shId, formConfig.getExpertForm(), exist == null ? null : exist.getId().longValue(), true, true);
    }

    @Override
    public List<FormPageBo> getApplyPageFields(Integer shId, Long myUserId, Long actorTypeId) {
        ZpExpertApply exist = findByApplyUser(shId, myUserId, Arrays.asList(0, 2));
        XhyGlobalFormConfig formConfig = formService.getGlobalFormConfig(shId);
        List<FormPageBo> pages = formService.getPagesWithAnswer(shId, formConfig.getExpertForm(), exist == null ? null : exist.getId().longValue(), true, true);
        // 本次请求带来的类型优先；没带就看申请记录上记的类型（回显场景）；都没有则不替换
        Long type = actorTypeId != null ? actorTypeId : (exist == null ? null : exist.getActorTypeId());
        return replacePersonPage(shId, formConfig.getExpertForm(), exist == null ? null : exist.getId().longValue(), type, pages);
    }

    @Override
    public String genApplyDoc(Integer shId, String username, List<FormPageBo> formAnswers) {
        // 老调用方（会员管理系统）拿不到申请的类型，按默认专家类型出全局模板，行为与改动前一致
        return genApplyDoc(shId, username, formAnswers, null);
    }

    @Override
    public String genApplyDoc(Integer shId, String username, List<FormPageBo> formAnswers, Long actorTypeId) {
        XhyGlobalFormConfig formConfig = formService.getGlobalFormConfig(shId);
        // 模板取该专家类型的：类型没配模板、以及默认专家类型都回退全局专家表单那一份
        String docTemplate = expertApplyTypeService.getDocTemplate(shId, actorTypeId);
        AssertUtils.error(StringUtils.isBlank(docTemplate), "生成失败，未找到模板！");
        if (formAnswers != null) {
            // 页签可能来自前端回传（小程序），formId/flag/multiAble/页级模板不全时先按库里的补一遍
            formService.fillDocPageBos(shId, formConfig.getExpertForm(), formAnswers);
            // 上面会把所有页的 formId 盖成专家表单；个人信息页的字段其实来自该类型的人员类型表单，
            // 导出是按"页所属表单"取字段表取值的，这里再把那一页的表单归属指回去（默认类型不受影响）
            expertApplyTypeSupport.markPersonPageFormForExport(shId, expertApplyTypeService.getTypeFormId(shId, actorTypeId), formAnswers);
        }
        FormDocExportDto docExportDto = FormDocExportDto.builder().shId(shId).formId(formConfig.getExpertForm()).formPages(formAnswers).docTemplate(docTemplate).build();
        return formService.exportFormDocByTemplate(docExportDto);
    }

    @Override
    public void saveApplyDocTemplate(Integer shId, String docTemplate) {
        XhyGlobalFormConfig formConfig = formService.getGlobalFormConfig(shId);
        formService.uploadDocTemplate(formConfig.getExpertForm(), docTemplate);
    }

    @Override
    public String getApplyDocTemplate(Integer shId) {
        XhyGlobalFormConfig formConfig = formService.getGlobalFormConfig(shId);
        return formService.getDocTemplate(formConfig.getExpertForm());
    }

    @Override
    public String genApplyDocByApplyId(Integer shId, Long applyId) {
        log.info("开始导出专家申请扫描件，shId: {}, applyId: {}", shId, applyId);
        // 1. 按当前租户验证申请是否存在
        ZpExpertApply expertApply = expertApplyMapper.selectByPrimaryKeyWithTenant(applyId, shId);
        AssertUtils.notNull(expertApply, "申请记录不存在");
        AssertUtils.error(Boolean.TRUE.equals(expertApply.getDeleted()), "申请记录已删除");
        // 2. 获取申请答案详情
        XhyGlobalFormConfig globalFormConfig = formService.getGlobalFormConfig(shId);
        AssertUtils.notNull(globalFormConfig, "未找到表单配置");
        AssertUtils.notNull(globalFormConfig.getExpertForm(), "未配置专家申请表单");
        List<FormPageBo> formAnswers = formService.getApplyAnswers(shId, globalFormConfig.getExpertForm(), applyId);
        AssertUtils.error(CollUtil.isEmpty(formAnswers), "未找到申请答案数据");
        // 个人信息页按该申请的专家类型出资料（扫描件要与申请页看到的一致）
        formAnswers = replacePersonPage(shId, globalFormConfig.getExpertForm(), expertApply.getId().longValue(), expertApply.getActorTypeId(), formAnswers);
        List<Long> refFormIds = formAnswers.stream().flatMap(e -> e.getPageFieldAnswers().stream()).flatMap(e -> e.getFields().stream()).map(FormFieldBo::getRefForm).filter(e -> e != null && e > 0).collect(Collectors.toList());
        List<FormPageBo> subFormAnswers = formService.getSubFormAnswers(expertApply.getShId(), refFormIds, Long.valueOf(expertApply.getId()), false);
        Map<Long, List<PageFieldBo>> subAnsMap = subFormAnswers.stream().collect(Collectors.toMap(FormPageBo::getFormId, FormPageBo::getPageFieldAnswers));
        formAnswers.forEach(e -> {
            e.getPageFieldAnswers().forEach(f -> {
                f.getFields().forEach(field -> {
                    field.setSubFieldAnswers(subAnsMap.get(field.getRefForm()));
                });
            });
        });
        // 3. 调用现有的导出方法（模板用该申请选的专家类型那一份）
        return genApplyDoc(shId, expertApply.getUsername(), formAnswers, expertApply.getActorTypeId());
    }

    @Override
    public List<FormPageBo> getApplyPageFields(Integer shId, boolean showAllPage) {
        XhyGlobalFormConfig formConfig = formService.getGlobalFormConfig(shId);
        return formService.getApplyPageFields(shId, formConfig.getExpertForm(), showAllPage);
    }

    @Override
    public List<FormPageBo> getApplyPageFields(Integer shId, boolean showAllPage, Long actorTypeId) {
        XhyGlobalFormConfig formConfig = formService.getGlobalFormConfig(shId);
        List<FormPageBo> pages = formService.getApplyPageFields(shId, formConfig.getExpertForm(), showAllPage);
        // 新申请及秘书处字段配置页都不带历史答案。
        return replacePersonPage(shId, formConfig.getExpertForm(), null, actorTypeId, pages);
    }

    private void saveApplyRecord(ZpExpertApply apply) {
        XhyGlobalFormConfig globalFormConfig = formService.getGlobalFormConfig(apply.getShId());
        formService.saveAnswer(new FormBo(apply.getFormPages(), globalFormConfig.getExpertForm(), apply.getId().longValue(), apply.getApplyUser()));
    }

    private void setMcId(Integer shId, List<ZpExpertApply> expertApplies) {
        List<Long> expertIds = expertApplies.stream().map(ZpExpertApply::getExpertId).filter(Objects::nonNull).collect(Collectors.toList());
        List<ZpExpertInfo> list = expertService.getExpertByIds(shId, expertIds);
        Map<Long, Long> map = list.stream().filter(e -> e.getMcId() != null).collect(Collectors.toMap(ZpExpertInfo::getId, ZpExpertInfo::getMcId));
        expertApplies.forEach(e -> {
            e.setMcId(map.get(e.getExpertId()));
        });
    }

    private void setTagName(Integer shId, List<ZpExpertApply> expertApplies) {
        if (CollUtil.isEmpty(expertApplies)) {
            return;
        }
        XhyGlobalFormConfig formConfig = formService.getGlobalFormConfig(shId);
        if (formConfig == null || formConfig.getExpertForm() == null) {
            return;
        }
        List<Long> applyIds = expertApplies.stream().map(ZpExpertApply::getId).filter(Objects::nonNull).map(Integer::longValue).collect(Collectors.toList());
        if (CollUtil.isEmpty(applyIds)) {
            return;
        }
        List<FormPageBo> pageBos = formService.getPagesWithAnswer(shId, formConfig.getExpertForm(), applyIds, false, true);
        Map<Long, List<FormAnswerItem>> tagItemsMap = new HashMap<>();
        for (FormPageBo pageBo : pageBos) {
            if (CollUtil.isEmpty(pageBo.getPageFieldAnswers())) {
                continue;
            }
            for (PageFieldBo pageFieldBo : pageBo.getPageFieldAnswers()) {
                if (pageFieldBo.getRecordId() == null || CollUtil.isEmpty(pageFieldBo.getFields())) {
                    continue;
                }
                for (FormFieldBo field : pageFieldBo.getFields()) {
                    if (!CLASSIFICATION_ID_LIST.getFieldProperty().equals(field.getFieldProperty()) || CollUtil.isEmpty(field.getAnswerItems())) {
                        continue;
                    }
                    tagItemsMap.computeIfAbsent(pageFieldBo.getRecordId(), key -> new ArrayList<>()).addAll(field.getAnswerItems());
                }
            }
        }
        List<Integer> tagIds = tagItemsMap.values().stream().flatMap(Collection::stream).map(FormAnswerItem::getBizValue).filter(StrUtil::isNotBlank).map(this::parseTagId).filter(Objects::nonNull).distinct().collect(Collectors.toList());
        Map<Integer, String> tagNameMap = CollUtil.isEmpty(tagIds) ? Collections.emptyMap() : classificationService.getTagNameByIds(shId, tagIds);
        for (ZpExpertApply expertApply : expertApplies) {
            Long applyId = expertApply.getId() == null ? null : expertApply.getId().longValue();
            List<FormAnswerItem> answerItems = applyId == null ? Collections.emptyList() : tagItemsMap.getOrDefault(applyId, Collections.emptyList());
            expertApply.setTagName(buildTagName(answerItems, tagNameMap));
        }
    }

    private Integer parseTagId(String bizValue) {
        try {
            return Integer.valueOf(bizValue);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private String buildTagName(List<FormAnswerItem> answerItems, Map<Integer, String> tagNameMap) {
        if (CollUtil.isEmpty(answerItems)) {
            return "";
        }
        LinkedHashSet<String> names = new LinkedHashSet<>();
        for (FormAnswerItem answerItem : answerItems) {
            Integer tagId = parseTagId(answerItem.getBizValue());
            if (tagId != null && StrUtil.isNotBlank(tagNameMap.get(tagId))) {
                names.add(tagNameMap.get(tagId));
                continue;
            }
            if (StrUtil.isNotBlank(answerItem.getAnswer())) {
                names.add(answerItem.getAnswer());
            }
        }
        return String.join(",", names);
    }

    /**
     * 入会审核重构 审核通过时 存储用户申请时 填写的字段信息
     *
     * @param id           mysql expertApply 的id
     * @param shId         商会id
     * @param applyStatus  审核状态
     * @param rejectRemark 拒绝备注
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void audit(Integer id, Integer shId, Integer applyStatus, String rejectRemark) {
        // 审核必须按登录租户查回，避免用自家 shId 去审核别家的申请
        ZpExpertApply expertApply = expertApplyMapper.selectByPrimaryKeyWithTenant(id, shId);
        AssertUtils.notNull(expertApply, "申请不存在");
        AssertUtils.error(Boolean.TRUE.equals(expertApply.getDeleted()), "申请记录已删除");
        AssertUtils.error(!Arrays.asList(0, 3).contains(expertApply.getApplyStatus()), "当前申请已审核");
        expertApply.setApplyStatus(applyStatus);
        expertApply.setRejectRemark(rejectRemark);
        // 审核拒绝
        if (applyStatus == 2) {
            expertApplyMapper.updateByPrimaryKeySelective(expertApply);
            //审核拒绝 且不是申请人自己操作 则发送通知
            if (!StrUtil.equals(rejectRemark, AUDIT_REMARK_APPLY_USER_FINISH)) {
                VarReplaceBo varReplaceBo = VarReplaceBo.builder().reason(StrUtil.blankToDefault(rejectRemark, "（审核方未填写原因）")).build();
                subscribeTemplateService.push(shId, expertApply.getApplyUser(), null, SystemMessageTypeEnum.EXPERT_APPLY_FAIL, varReplaceBo, null);
            }
            return;
        }
        //忽略状态
        if (applyStatus == 3) {
            expertApplyMapper.updateByPrimaryKeySelective(expertApply);
            return;
        }
        // 入库申请通过 新增专家信息 从 入库申请文档中查询入库答案
        XhyGlobalFormConfig globalFormConfig = formService.getGlobalFormConfig(expertApply.getShId());
        // 个人信息页按申请的专家类型出资料：页上若是主表单的字段，类型专属字段的答案会因为 key 对不上而读不出来
        List<FormPageBo> pageBoList = replacePersonPage(shId, globalFormConfig.getExpertForm(), expertApply.getId().longValue(), expertApply.getActorTypeId(), formService.getPagesWithAnswer(shId, globalFormConfig.getExpertForm(), id.longValue(), false));
        ExpertFormInfo expertFormInfo = new ExpertFormInfo();
        expertFormInfo.setShId(shId);
        expertFormInfo.setFormPages(pageBoList);
        List<FormFieldBo> fields = pageBoList.stream().map(FormPageBo::getPageFieldAnswers).flatMap(Collection::stream).flatMap(e -> e.getFields().stream()).collect(Collectors.toList());
        FormFieldBo expertNoField = fields.stream().filter(e -> EXPERT_NO.getFieldProperty().equals(e.getFieldProperty())).findAny().orElse(null);
        if (expertNoField != null && StringUtils.isBlank(expertNoField.getAnswer())) {
            //生成专家编号
            String expertNo = xhyNoService.genExpertNo(shId, fields);
            expertFormInfo.setExpertNo(expertNo);
            expertNoField.setAnswerItems(Collections.singletonList(new FormAnswerItem(expertNo)));
        }
        // 带上下本次申请选择的专家类型：保存专家时按它建「主体↔类型」归属
        // （专家的类型一律以归属为准，可多个）；默认专家类型、以及老数据没记类型的情况都不建归属
        expertFormInfo.setActorTypeId(expertApply.getActorTypeId() == null ? ExpertApplyTypeService.DEFAULT_ACTOR_TYPE_ID : expertApply.getActorTypeId());
        expertService.saveExpertInfo(expertFormInfo);
        copySubFormAnswersToExpert(shId, pageBoList, id.longValue(), expertFormInfo.getExpertId());
        expertApply.setExpertId(expertFormInfo.getExpertId());
        expertApply.setUpdateTime(new Date());
        expertApplyMapper.updateByPrimaryKeySelective(expertApply);
        //生成专家证书
        expertService.genExpertCert(expertFormInfo.getShId(), expertFormInfo.getExpertId());
    }

    /**
     * 审核通过后将申请记录下的子表单答案复制到专家 recordId
     */
    private void copySubFormAnswersToExpert(Integer shId, List<FormPageBo> pageBoList, Long applyId, Long expertId) {
        List<Long> refFormIds = pageBoList.stream().flatMap(e -> e.getPageFieldAnswers().stream()).flatMap(e -> e.getFields().stream()).filter(f -> FormFieldTypeEnum.SUB_FORM.getCode().equalsIgnoreCase(f.getParamType())).map(FormFieldBo::getRefForm).filter(refForm -> refForm != null && refForm > 0).distinct().collect(Collectors.toList());
        for (Long refFormId : refFormIds) {
            formService.copyFormAnswer(shId, refFormId, applyId, expertId);
        }
    }

    @Override
    public void revokeApply(Integer shId, Long applyId, Long userId) {
        //获取申请信息
        ZpExpertApply expertApply = expertApplyMapper.selectByPrimaryKey(applyId);
        checkApplyAccess(expertApply, shId, null);
        if (expertApply.getApplyUser() == null) {
            throw new ValidateException("申请人信息不存在！");
        }
        //校验是否为本人或管理员操作
        if (!expertApply.getApplyUser().equals(userId) && !adminService.getIsAdminByUserId(userId)) {
            throw new ValidateException("无操作权限，仅申请人或管理员可操作撤回！");
        }
        //结束流程
        String remark = expertApply.getApplyUser().equals(userId) ? AUDIT_REMARK_APPLY_USER_FINISH : AUDIT_REMARK_ADMIN_FINISH;
        ProcessAuditDto processAuditDto = new ProcessAuditDto(expertApply.getProcessId(), userId, -2, remark);
        processAuditDto.setShId(expertApply.getShId());
        processApplicationService.adminTerminate(processAuditDto, userId);
    }

    @Override
    public Map<String, Object> getToolbarPurview(Integer shId, Long userId) {
        // 先给结果集初始值
        Map<String, Object> result = new HashMap<>(4);
        result.put("hasAuthority", true);
        result.put("toolbarPurview", 0);
        // 取出专家入库的权限值
        ZpExpertApplyDescribe expertApplyDescribe = getApplyDescribeByShId(shId);
        if (expertApplyDescribe == null) {
            return result;
        }
        if (Boolean.TRUE.equals(expertApplyDescribe.getOnlyCompanyMember())) {
            if (userId == null || userId <= 0) {
                result.put("hasAuthority", false);
                result.put("toolbarPurview", 1);
                return result;
            }
            if (!isCompanyMember(shId, userId)) {
                result.put("hasAuthority", false);
                result.put("toolbarPurview", 4);
                result.put("message", "仅限会员单位推荐专家，请联系秘书处。");
                return result;
            }
        }
        if (expertApplyDescribe.getApplyUserType() == null) {
            return result;
        }
        Integer toolbarPurview = expertApplyDescribe.getApplyUserType();
        result.put("toolbarPurview", toolbarPurview);
        // 如果权限值大于等于1 先检测有没有授权手机号
        if (toolbarPurview >= 1 && (userId == null || userId <= 0)) {
            result.put("hasAuthority", false);
            result.put("toolbarPurview", 1);
            return result;
        }
        // 判断该用户是否有权限
        switch (toolbarPurview) {
        // 授权了手机号且要有用户名
        case 2: 
            XhyUser theUser = userService.getById(userId);
            if (theUser == null || StringUtils.isBlank(theUser.getUsername())) {
                result.put("hasAuthority", false);
            }
            break;
        // 要有会员身份
        case 3: 
            if (!Boolean.TRUE.equals(expertApplyDescribe.getOnlyCompanyMember())) {
                UserBo user = memberUserSpi.getByIdWithMemberInfo(userId);
                if (user == null || user.getMemberInfos().isEmpty()) {
                    result.put("hasAuthority", false);
                }
            }
            break;
        default: 
            break;
        }
        return result;
    }

    /**
     * 与控制台 joinReview 列表「流程节点」展示规则一致
     */
    private static String buildExpertApplyProcessNodeText(ZpExpertApply e) {
        Integer status = e.getApplyStatus();
        if (status == null) {
            return "";
        }
        if (status == 0 && e.getProcessUserBo() != null) {
            return e.getProcessUserBo().getNodeName() != null ? e.getProcessUserBo().getNodeName() : "";
        }
        if (status == 1) {
            return "审核通过";
        }
        if (status == 2) {
            if (StringUtils.isNotBlank(e.getRejectRemark())) {
                return "审核拒绝（" + e.getRejectRemark() + "）";
            }
            return "审核拒绝";
        }
        if (status == 3) {
            return "已忽略";
        }
        return "";
    }

    private static String buildExpertApplyProcessExecutorName(ZpExpertApply e) {
        if (e.getProcessUserBo() != null && StringUtils.isNotBlank(e.getProcessUserBo().getName())) {
            return e.getProcessUserBo().getName();
        }
        return "";
    }
}
