package com.shy.db.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.exceptions.ValidateException;
import com.alibaba.excel.EasyExcel;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONException;
import com.google.common.collect.Maps;
import com.shy.common.bo.FormFieldBo;
import com.shy.common.dto.bizForm.PractitionerRegistrationFormDto;
import com.shy.common.enums.ClassificationTypeEnum;
import com.shy.common.bo.FormAnswerItem;
import com.shy.common.util.ImportCacheJsonUtils;
import com.shy.common.util.RedisUtil;
import com.shy.common.util.SequenceUtils;
import com.shy.common.util.UUIDGen;
import com.shy.db.bo.PractitionerImportBo;
import com.shy.db.bo.listener.PracticingInstitutionImportListener;
import com.shy.db.dao.XhyPractitionerMapper;
import com.shy.db.dao.XhyPractitionerRegistrationMapper;
import com.shy.db.entity.*;
import com.shy.common.dto.bizForm.CompanyFormDto;
import com.shy.common.dto.bizForm.UserFormDto;
import com.shy.db.service.*;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import com.shy.db.util.ZPExample;
import com.shy.db.vo.ActorTypeVo;

import javax.annotation.Resource;
import java.io.IOException;
import java.util.*;
import java.util.stream.Collectors;

import static com.shy.common.enums.StaticFieldPool.*;

@Service
public class PractitionerImportServiceImpl implements PractitionerImportService {

    // 主体↔类型归属（归属表在主体域，建行统一走它的 Service）
    @Autowired
    private ActorTypeRefService actorTypeRefService;
    @Autowired
    private PractitionerTypeService practitionerTypeService;
    @Autowired
    private PractitionerRegistrationService practitionerRegistrationService;
    @Autowired
    private PractitionerFormService practitionerFormService;
    @Autowired
    private FormService formService;
    @Autowired
    private ClassificationService classificationService;
    @Autowired
    private RedisUtil redisUtil;
    @Resource
    private CompanyService companyService;
    @Resource
    private UserService userService;
    @Autowired
    private XhyPractitionerRegistrationMapper registrationMapper;
    // 导入时要按 id 查（含已软删的）从业记录：判断复用的归属行 id 上是否还躺着一条被删的记录
    @Autowired
    private XhyPractitionerMapper practitionerMapper;

    @Override
    public String getImportTemplate(Integer shId, Long practitionerType, Boolean needRegistration, Boolean isMms) {
        // 查询对应从业类型
        ActorTypeVo typeInfo = practitionerTypeService.getTypeInfo(practitionerType);
        if (typeInfo == null) {
            throw new ValidateException("未找到从业类型！");
        }
        List<Long> formIds = !needRegistration ? Collections.singletonList(typeInfo.getFormId())
                : Arrays.asList(typeInfo.getFormId(), typeInfo.getRegistrationFormId());
        List<String> filterProp = new ArrayList<>(isMms ? Arrays.asList(COMPANY_ID.getFieldProperty(), DEPART_TIME.getFieldProperty())
                : Collections.singletonList(DEPART_TIME.getFieldProperty()));
        if (needRegistration) {
            Boolean showRegistrationNo = practitionerRegistrationService.showRegistrationNo(shId, practitionerType);
            if (!showRegistrationNo) {
                filterProp.add(REGISTRATION_NO.getFieldProperty());
            }
        }
        String sheetName = typeInfo.getTypeName() + "导入模板" + System.currentTimeMillis();
        return formService.getImportExcelTemplate(shId, formIds, sheetName, filterProp, isMms);
    }

    @Override
    public Map<String, Object> importPreview(MultipartFile file, Integer shId, Long practitionerType, Boolean needRegistration, Long companyId) throws IOException {
        List<PractitionerImportBo> importData = new ArrayList<>();
        Map<String, Integer> tagNameIdMap = classificationService.getTagNameIdMap(shId, ClassificationTypeEnum.INDUSTRY.getType());

        ActorTypeVo typeInfo = practitionerTypeService.getTypeInfo(practitionerType);
        if (typeInfo == null) {
            throw new ValidateException("未找到从业类型！");
        }
        List<Long> formIds = !needRegistration ? Collections.singletonList(typeInfo.getFormId())
                : Arrays.asList(typeInfo.getFormId(), typeInfo.getRegistrationFormId());
        List<String> filterProp = new ArrayList<>(companyId != null ? Arrays.asList(COMPANY_ID.getFieldProperty(), DEPART_TIME.getFieldProperty())
                : Collections.singletonList(DEPART_TIME.getFieldProperty()));
        if (needRegistration) {
            Boolean showRegistrationNo = practitionerRegistrationService.showRegistrationNo(shId, practitionerType);
            if (!showRegistrationNo) {
                filterProp.add(REGISTRATION_NO.getFieldProperty());
            }
        }
        List<XhyFormField> fields = formService.getImportFields(shId, formIds, companyId != null, filterProp);

        Map<String, XhyFormField> fieldMap = fields.stream()
                .collect(Collectors.toMap(XhyFormField::getFieldName, e -> e, (a, b) -> a));
        // 导出结果集
        EasyExcel.read(file.getInputStream(),
                        new PracticingInstitutionImportListener(formService, companyService, importData,
                                fieldMap, typeInfo, tagNameIdMap, companyId))
                .headRowNumber(1)
                .autoTrim(true)
                .autoCloseStream(true)
                .sheet()
                .doReadSync();
        if (importData.size() > 5000) {
            throw new ValidateException("单次导入数据建议不超过5000条");
        }

        String impKey = UUIDGen.getUUID();
        // 只缓存导入落库需要的字段（见 ImportCacheJsonUtils），避免整份表单元数据撑成大 key
        redisUtil.set(impKey, ImportCacheJsonUtils.toJson(importData), 600);

        Map<String, Object> map = Maps.newHashMap();
        map.put("impKey", impKey);
        map.put("total", importData.size());
        return map;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> importPracticingInstitutionData(Integer shId, Long practitionerType, String impKey) {
        Object cache = redisUtil.get(impKey);
        List<PractitionerImportBo> importData;
        if (cache != null) {
            try {
                importData = JSON.parseArray(cache.toString(), PractitionerImportBo.class);
            } catch (JSONException e) {
                // 旧版缓存里可能残留 $ref 引用标记，读不回来时提示重新上传，而不是把底层解析异常抛给前端
                throw new ValidateException("导入预检数据已损坏，请重新上传文件后再导入！");
            }
        } else {
            throw new ValidateException("导入预检数据已失效，请重新点击上传！");
        }
        if (importData == null || importData.isEmpty()) {
            throw new ValidateException("无新增数据！");
        }
        Date now = new Date();
        // 处理主体数据
        upsertPractitionerSubject(shId, importData);
        // 处理从业信息
        upsertPractitionerData(shId, importData, now, practitionerType);
        // 处理登记信息
        upsertPracticingRegistration(shId, importData, now, practitionerType);
        //处理行业信息
        List<CompanyFormDto> companyListWithIndustry = importData.stream().map(PractitionerImportBo::getCompany)
                .filter(e -> e != null && CollUtil.isNotEmpty(e.getIndustryIds()))
                .collect(Collectors.toList());
        if (!companyListWithIndustry.isEmpty()) {
            companyService.updateCompanyIndustry(shId, companyListWithIndustry, now);
        }

        Map<String, Object> resultMap = new HashMap<>();
        resultMap.put("importCount", importData.size());

        redisUtil.del(impKey);
        return resultMap;
    }

    @Override
    public void upsertPractitionerSubject(Integer shId, List<PractitionerImportBo> importData) {
        List<String> companyNameList = importData.stream().filter(e -> e.getCompany() != null)
                .map(e -> e.getCompany().getCompanyName()).collect(Collectors.toList());
        Map<String, Long> companyNameMapCompanyId = companyService.getIdMapByCompanyNames(shId, companyNameList);

        List<String> idCardList = importData.stream().filter(e -> e.getUser() != null)
                .map(e -> e.getUser().getIdCard()).collect(Collectors.toList());
        Map<String, XhyUser> userIdCardMap = userService.getByIdCards(shId, idCardList);
        List<String> mobiles = importData.stream().filter(e -> e.getUser() != null && StringUtils.isNotBlank(e.getUser().getMobile()))
                .map(e -> e.getUser().getMobile()).collect(Collectors.toList());
        Map<String, XhyUser> userMobileMap = userService.getByMobiles(shId, mobiles);

        List<CompanyFormDto> addCompanyList = new ArrayList<>();
        List<CompanyFormDto> updateCompanyList = new ArrayList<>();
        List<UserFormDto> addUserList = new ArrayList<>();
        List<UserFormDto> updateUserList = new ArrayList<>();
        for (PractitionerImportBo data : importData) {
            CompanyFormDto company = data.getCompany();
            if (company != null) {
                Long companyId = companyNameMapCompanyId.get(company.getCompanyName());
                if (companyId != null) {
                    company.setCompanyId(companyId);
                    company.setShId(shId);
                    updateCompanyList.add(company);
                } else {
                    company.setCompanyId(SequenceUtils.getLongSequence());
                    company.setShId(shId);
                    addCompanyList.add(company);
                }
                data.setSubjectId(company.getCompanyId());
            } else {
                UserFormDto user = data.getUser();
                XhyUser xhyUser = userIdCardMap.getOrDefault(user.getIdCard(), userMobileMap.get(user.getMobile()));
                if (xhyUser != null) {
                    XhyUser idCardUser = userIdCardMap.get(user.getIdCard());
                    XhyUser mobileUser = userMobileMap.get(user.getMobile());
                    if (idCardUser != null && mobileUser != null && !idCardUser.getId().equals(mobileUser.getId())) {
                        throw new ValidateException("身份证号:{}与手机号:{}不匹配，请前往用户列表修正数据后导入", user.getIdCard(), user.getMobile());
                    }

                    user.setUserId(xhyUser.getId());
                    user.setShId(shId);
                    updateUserList.add(user);
                } else {
                    user.setUserId(SequenceUtils.getLongSequence());
                    user.setShId(shId);
                    addUserList.add(user);
                }
                data.setSubjectId(user.getUserId());
            }
        }

        if (!addCompanyList.isEmpty()) {
            companyService.batchInsert(shId, addCompanyList);
        }
        if (!updateCompanyList.isEmpty()) {
            companyService.batchUpdate(shId, updateCompanyList);
        }
        if (!addUserList.isEmpty()) {
            userService.batchInsert(shId, addUserList);
        }
        if (!updateUserList.isEmpty()) {
            userService.batchUpdate(shId, updateUserList);
        }
    }

    private void upsertPractitionerData(Integer shId, List<PractitionerImportBo> importData, Date now, Long practitionerType) {
        List<Long> subjectIds = importData.stream().map(PractitionerImportBo::getSubjectId).collect(Collectors.toList());

        // 处理从业数据
        Map<Long, XhyPractitioner> practitionerMap = practitionerFormService.getPractitionerInfoBySubjectIds(subjectIds, practitionerType);
        ActorTypeVo typeInfo = practitionerTypeService.getTypeInfo(practitionerType);

        List<XhyPractitioner> addList = new ArrayList<>();
        List<XhyPractitioner> updateList = new ArrayList<>();
        // 新建的从业记录要同步建归属行（归属在 xhy_actor_type_ref，两者共享 id）。
        // 这里只收集「主体 id → 新建从业记录 id」，行怎么建、要不要避开重复归属，
        // 统一由主体域的 ActorTypeRefService 负责。
        Map<Long, Long> addRefIdBySubjectId = new LinkedHashMap<>();
        Integer subjectType = Objects.equals(typeInfo.getSubjectType(), 2) ? 2 : 1;
        // 已有归属行、却还没有从业记录的主体（例如先按专家类型入库的人）：这次导入要沿用该归属行的 id，
        // 因为从业记录与归属行共享 id，从业列表/详情都是按 id 关联归属表取类型的 ——
        // 另生成新 id 的话，下面的建行会被 ActorTypeRefService 判为"已有有效归属"而跳过，两边就对不上
        Map<Long, Long> existRefIdBySubjectId = actorTypeRefService
                .listActiveByTypeAndSubjects(subjectIds, practitionerType).stream()
                .filter(e -> Objects.equals(e.getSubjectType(), subjectType))
                .collect(Collectors.toMap(XhyActorTypeRef::getSubjectId, XhyActorTypeRef::getId, (a, b) -> a));
        // 这些归属行 id 上可能还躺着一条**被软删的**从业记录（从业人员删过、归属行按口径不失效）：
        // 那种情况下要用"恢复原行"的办法，不能再插一条同 id 的记录（主键冲突）
        Map<Long, XhyPractitioner> practitionerById = new HashMap<>(existRefIdBySubjectId.size());
        if (!existRefIdBySubjectId.isEmpty()) {
            ZPExample practitionerExample = new ZPExample(XhyPractitioner.class);
            practitionerExample.and().andEqualTo("shId", shId)
                    .andIn("id", new ArrayList<>(existRefIdBySubjectId.values()));
            practitionerMapper.selectByExample(practitionerExample).forEach(e -> practitionerById.put(e.getId(), e));
        }

        for (PractitionerImportBo item : importData) {
            XhyPractitioner thePractitioner = practitionerMap.get(item.getSubjectId());
            if (thePractitioner != null) {
                thePractitioner.setUpdateTime(now);
                updateList.add(thePractitioner);
            } else {
                Long existRefId = existRefIdBySubjectId.get(item.getSubjectId());
                // 该 id 上已有一条被软删的从业记录：恢复它（归属行与从业记录本来就是同一份 id）
                XhyPractitioner existPractitioner = existRefId == null ? null : practitionerById.get(existRefId);
                if (existPractitioner != null) {
                    existPractitioner.setDeleted(false);
                    existPractitioner.setUpdateTime(now);
                    updateList.add(existPractitioner);
                    bindPractitionerId(item, existPractitioner.getId());
                    continue;
                }
                thePractitioner = new XhyPractitioner();
                Long practitionerId = existRefId != null ? existRefId : SequenceUtils.getLongSequence();
                thePractitioner.setId(practitionerId);
                thePractitioner.setShId(shId);
                thePractitioner.setCreateTime(now);
                thePractitioner.setUpdateTime(now);
                addList.add(thePractitioner);

                // 归属行的 id 就是这条从业记录的 id（沿用同一个值）；归属行已存在的不用再建
                if (existRefId == null) {
                    addRefIdBySubjectId.put(item.getSubjectId(), practitionerId);
                }
            }
            bindPractitionerId(item, thePractitioner.getId());
        }

        if (!addList.isEmpty()) {
            practitionerFormService.batchInsert(addList);
        }
        if (!addRefIdBySubjectId.isEmpty()) {
            actorTypeRefService.batchCreate(shId, subjectType, practitionerType, addRefIdBySubjectId);
        }
        if (!updateList.isEmpty()) {
            practitionerFormService.batchUpdate(updateList);
        }

        List<XhyFormAnswer> answers = new ArrayList<>();

        for (PractitionerImportBo item : importData) {
            List<FormFieldBo> formAnswers = item.getPractitioner().getFormAnswers();

            XhyFormAnswer answer = new XhyFormAnswer();
            answer.setShId(shId);
            answer.setFormId(typeInfo.getFormId());
            answer.setRecordId(item.getPractitionerId());
            answer.setAnswers(formAnswers);
            answer.setAnswer(answer.assembleAnswerMap());
            answers.add(answer);
        }

        formService.batchUpsertAnswer(answers, true);
    }

    /**
     * 把从业记录 id 绑到导入行与它的登记数据上（登记表按这个 id 关联从业记录）。
     */
    private void bindPractitionerId(PractitionerImportBo item, Long practitionerId) {
        item.setPractitionerId(practitionerId);
        if (item.getPractitioner().getRegistration() != null) {
            item.getPractitioner().getRegistration().setPractitionerId(practitionerId);
        }
    }

    private void upsertPracticingRegistration(Integer shId, List<PractitionerImportBo> importData, Date now, Long practitionerType) {
        List<PractitionerRegistrationFormDto> registrations = importData.stream()
                .filter(e -> e.getPractitioner().getRegistration() != null)
                .map(e -> e.getPractitioner().getRegistration())
                .collect(Collectors.toList());
        if (registrations.isEmpty()) {
            return;
        }
        ActorTypeVo typeInfo = practitionerTypeService.getTypeInfo(practitionerType);
        Boolean showRegistrationNo = practitionerRegistrationService.showRegistrationNo(typeInfo.getShId(), practitionerType);
        XhyFormField regNoField = null;
        if (!showRegistrationNo) {
            regNoField = formService.getFieldByProperty(typeInfo.getShId(), typeInfo.getRegistrationFormId(), REGISTRATION_NO.getFieldProperty());
        }
        // 收集这些从业人员的id
        List<Long> practitionerIds = importData.stream()
                .map(PractitionerImportBo::getPractitionerId).collect(Collectors.toList());
        // 获取这些从业者的有效注册登记记录
        List<XhyPractitionerRegistration> existRegistrations = getEffectiveRegistrationList(shId, practitionerIds);
        // 制作从业人员id映射执业登记
        Map<Long, XhyPractitionerRegistration> existRegMap = existRegistrations.stream()
                .collect(Collectors.toMap(XhyPractitionerRegistration::getPractitionerId, e -> e, (a, b) -> b));

        List<XhyPractitionerRegistration> insertRegistrationList = new ArrayList<>();
        List<XhyPractitionerRegistration> updateRegistrationList = new ArrayList<>();
        List<XhyFormAnswer> formAnswers = new ArrayList<>();

        for (PractitionerRegistrationFormDto item : registrations) {
            Long practitionerId = item.getPractitionerId();
            // 如果该从业者有有效的执业登记记录 则需要将原来的登记记录改为注销
            XhyPractitionerRegistration existRegistration = existRegMap.get(practitionerId);
            if (item.getRegistrationNo() != null && existRegistration != null && !existRegistration.getRegistrationNo().equals(item.getRegistrationNo())) {
                throw new ValidateException("该从业人员已存在有效的执业登记记录，无法修改登记编号！");
            }
            //如果登记编号字段不是空，说明配置了编号规则
            if (regNoField != null) {
                //不存在登记记录，或者登记记录编号为空 自动生成编号
                if (existRegistration == null || StringUtils.isBlank(existRegistration.getRegistrationNo())) {
                    String registrationNo = practitionerRegistrationService.incRegistrationNo(typeInfo.getShId(), practitionerType);
                    item.setRegistrationNo(registrationNo);
                    FormFieldBo fieldBo = new FormFieldBo();
                    BeanUtils.copyProperties(regNoField, fieldBo);
                    fieldBo.setAnswerItems(Collections.singletonList(new FormAnswerItem(registrationNo)));
                    item.getFormAnswers().add(fieldBo);
                }
            }
            XhyPractitionerRegistration dbRegistration = new XhyPractitionerRegistration();
            BeanUtils.copyProperties(item, dbRegistration);
            if (existRegistration != null) {
                // 修改已有登记记录
                dbRegistration.setId(existRegistration.getId());
                updateRegistrationList.add(dbRegistration);
            }else {
                // 新增一条执业登记记录
                dbRegistration.setId(SequenceUtils.getLongSequence());
                dbRegistration.setShId(shId);
                dbRegistration.setPractitionerId(practitionerId);
                dbRegistration.setAuditStatus(1);
                dbRegistration.setStatus(true);
                dbRegistration.setCreateTime(now);
                dbRegistration.setUpdateTime(now);
                dbRegistration.setDeleted(false);
                insertRegistrationList.add(dbRegistration);
            }

            // 保存表单答案
            XhyFormAnswer answer = new XhyFormAnswer();
            answer.setId(SequenceUtils.getLongSequence());
            answer.setShId(shId);
            answer.setRecordId(dbRegistration.getId());
            answer.setFormId(typeInfo.getRegistrationFormId());
            answer.setAnswer(item.assembleAnswerMap());
            answer.setCreateTime(now);
            answer.setUpdateTime(now);
            formAnswers.add(answer);
        }
        if (!insertRegistrationList.isEmpty()) {
            registrationMapper.batchInsertSelectiveWithoutGeneratedKeys(insertRegistrationList);
        }
        if (!updateRegistrationList.isEmpty()) {
            registrationMapper.batchUpdateSelective(updateRegistrationList);
        }
        formService.batchUpsertAnswer(formAnswers,true);
    }

    private List<XhyPractitionerRegistration> getEffectiveRegistrationList(Integer shId, List<Long> practitionerIds) {
        if (practitionerIds == null || practitionerIds.isEmpty()) {
            return new ArrayList<>(0);
        }
        ZPExample example = new ZPExample(XhyPractitionerRegistration.class);
        example.or()
                .andEqualTo("deleted", 0)
                .andEqualTo("shId", shId)
                .andEqualTo("status", 1)
                .andIn("practitionerId", practitionerIds);

        example.setOrderByClause("create_time desc");
        return registrationMapper.selectByExample(example);
    }
}
