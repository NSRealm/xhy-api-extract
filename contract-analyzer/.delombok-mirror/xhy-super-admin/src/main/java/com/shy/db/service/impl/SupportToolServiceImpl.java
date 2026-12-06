package com.shy.db.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.exceptions.ValidateException;
import cn.hutool.core.io.FileUtil;
import com.shy.common.bo.FormAnswerItem;
import com.shy.common.bo.FormFieldBo;
import com.shy.common.bo.FormPageBo;
import com.shy.common.bo.PageFieldBo;
import com.shy.common.client.ApiClient;
import com.shy.common.client.InfoClient;
import com.shy.common.dto.ExpertFormInfo;
import com.shy.common.dto.SingleFieldAnswer;
import com.shy.common.enums.*;
import com.shy.common.util.*;
import com.shy.db.dao.XhyApplyFieldMapper;
import com.shy.db.dto.SimpleMemberInfoDto;
import com.shy.db.entity.*;
import com.shy.db.service.*;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.shy.db.service.MemberUserService;
import javax.annotation.Resource;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * @author lxl
 * @Description 
 * @createTime 2025年05月12日 10:29:00
 */
@Service
public class SupportToolServiceImpl implements SupportToolService {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(SupportToolServiceImpl.class);
    @Autowired
    private FormService formService;
    @Autowired
    private MemberUserService MemberUserService;
    @Autowired
    private ExpertService expertService;
    @Autowired
    private CompanyService companyService;
    @Autowired
    private UserService userService;
    @Autowired
    private COSClientUtils cosClientUtils;
    @Autowired
    private CertService certService;
    @Autowired
    private ApiClient apiClient;
    @Autowired
    private PayNotifyService payNotifyService;
    @Autowired
    private ChamberBranchService chamberBranchService;
    @Autowired
    private JobService jobService;
    @Autowired
    private MemberService memberService;
    @Autowired
    private MemberUserService memberUserService;
    @Autowired
    private MemberOfferService memberOfferService;
    @Autowired
    private OfferNoGenerateService offerNoGenerateService;
    @Autowired
    private MembershipPaymentService membershipPaymentService;
    @Autowired
    private UserApplyService userApplyService;
    @Autowired
    private AdSpaceService adSpaceService;
    @Resource
    private InfoClient infoClient;

    @Override
    public void importExpertFormAnswerJson(Integer shId, Map<String, Object> answerJson) {
        XhyGlobalFormConfig formConfig = formService.getGlobalFormConfig(shId);
        List<XhyFormField> fields = formService.getFields(shId, formConfig.getExpertForm(), false);
        List<XhyFormPage> pageList = formService.getPageList(shId, formConfig.getExpertForm());
        Map<Long, Map<String, XhyFormField>> pageFieldMap = fields.stream().collect(Collectors.groupingBy(XhyFormField::getPageId, Collectors.toMap(XhyFormField::getFieldName, e -> e)));
        List<Long> refFormIds = fields.stream().filter(e -> e.getParamType().equals(FormFieldTypeEnum.SUB_FORM.getCode())).map(XhyFormField::getRefForm).collect(Collectors.toList());
        List<XhyFormField> refFields = formService.getFieldsByFormIds(shId, refFormIds, false);
        Map<Long, List<XhyFormField>> refFieldMap = refFields.stream().collect(Collectors.groupingBy(XhyFormField::getFormId));
        List<FormPageBo> pageBoList = pageList.stream().map(e -> {
            Object answer = answerJson.get(e.getPageName());
            if (answer == null) {
                return null;
            }
            return dealAnswer(answer, pageFieldMap.get(e.getId()), e, refFieldMap);
        }).filter(Objects::nonNull).collect(Collectors.toList());
        ExpertFormInfo expertFormInfo = new ExpertFormInfo();
        expertFormInfo.setShId(shId);
        expertFormInfo.setFormPages(pageBoList);
        expertService.saveExpertInfo(expertFormInfo);
    }

    private FormPageBo dealAnswer(Object answer, Map<String, XhyFormField> fieldMap, XhyFormPage formPage, Map<Long, List<XhyFormField>> refFieldMap) {
        FormPageBo formPageBo = new FormPageBo();
        BeanUtils.copyProperties(formPage, formPageBo);
        if (answer instanceof Map) {
            List<PageFieldBo> pageFieldAnswers = new ArrayList<>();
            PageFieldBo fieldAnswers = getFieldAnswers(answer, fieldMap, refFieldMap);
            if (fieldAnswers != null) {
                pageFieldAnswers.add(fieldAnswers);
            }
            formPageBo.setPageFieldAnswers(pageFieldAnswers);
        }
        if (answer instanceof List) {
            List<?> list = (List<?>) answer;
            List<PageFieldBo> pageFieldBos = list.stream().map(e -> getFieldAnswers(e, fieldMap, refFieldMap)).filter(Objects::nonNull).collect(Collectors.toList());
            formPageBo.setPageFieldAnswers(pageFieldBos);
        }
        return formPageBo;
    }

    private PageFieldBo getFieldAnswers(Object obj, Map<String, XhyFormField> fieldMap, Map<Long, List<XhyFormField>> refFieldMap) {
        if (obj instanceof Map) {
            PageFieldBo pageFieldBo = new PageFieldBo();
            Map<?, ?> answer = (Map<?, ?>) obj;
            List<FormFieldBo> answers = answer.entrySet().stream().map(e -> {
                XhyFormField field = fieldMap.get(e.getKey().toString());
                if (field == null || FormFieldTypeEnum.needHyperlink(field.getParamType()) || e.getValue() == null) {
                    return null;
                }
                FormFieldBo formFieldBo = field.trans2Bo();
                if (field.getParamType().equals(FormFieldTypeEnum.SUB_FORM.getCode())) {
                    List<XhyFormField> fieldList = refFieldMap.get(field.getRefForm());
                    Map<String, XhyFormField> refMap = fieldList.stream().collect(Collectors.toMap(XhyFormField::getFieldName, f -> f));
                    FormPageBo formPageBo = dealAnswer(e.getValue(), refMap, new XhyFormPage(), refFieldMap);
                    List<FormFieldBo> subAnswers = formPageBo.getPageFieldAnswers().stream().flatMap(p -> p.getFields().stream()).collect(Collectors.toList());
                    formFieldBo.setSubFormAnswers(subAnswers);
                } else {
                    String value = e.getValue().toString();
                    if (e.getValue() instanceof List) {
                        value = ((List) e.getValue()).stream().map(Object::toString).collect(Collectors.joining(",")).toString();
                    }
                    formFieldBo.setAnswerItems(formFieldBo.dealAnswer(value, null, true));
                }
                return formFieldBo;
            }).filter(Objects::nonNull).collect(Collectors.toList());
            pageFieldBo.setFields(answers);
            return pageFieldBo;
        }
        return null;
    }

    @Override
    public List<String> uploadAttach(Integer shId, Long fieldId, InputStream inputStream, Long userId) throws IOException {
        XhyUser admin = userService.getById(userId);
        log.info("====={}上传附件压缩包,shId:{},fieldId:{}", admin.getUsername(), shId, fieldId);
        XhyFormField field = formService.getRootField(fieldId);
        XhyGlobalFormConfig formConfig = formService.getGlobalFormConfig(shId);
        SubjectEnum subjectEnum = formConfig.poolType(field.getFormId(), false);
        try {
            File unzipDir = CompressUtil.decompress(inputStream);
            Map<String, List<File>> fileMap = Arrays.stream(Objects.requireNonNull(unzipDir.listFiles())).collect(Collectors.groupingBy(e -> e.getName().substring(0, e.getName().indexOf('.'))));
            Map<String, Long> idMap;
            if (subjectEnum == SubjectEnum.COMPANY_FIELD_FORM) {
                idMap = companyService.getIdMapByCompanyNames(shId, new ArrayList<>(fileMap.keySet()));
            } else {
                idMap = userService.getListByMobiles(shId, new ArrayList<>(fileMap.keySet())).stream().collect(Collectors.toMap(XhyUser::getMobile, XhyUser::getId));
            }
            Map<Long, ZpExpertInfo> expertMap = expertService.getExpertMapByUserIds(new ArrayList<>(idMap.values()));
            List<String> fileNames = new ArrayList<>();
            for (Map.Entry<String, List<File>> entry : fileMap.entrySet()) {
                Long recordId = idMap.get(entry.getKey());
                if (recordId == null) {
                    fileNames.add(entry.getKey());
                    continue;
                }
                if (subjectEnum == SubjectEnum.EXPERT_FIELD_FORM) {
                    ZpExpertInfo expertInfo = expertMap.get(recordId);
                    if (expertInfo == null) {
                        fileNames.add(entry.getKey());
                        continue;
                    }
                    recordId = expertInfo.getId();
                }
                List<FormAnswerItem> answerItems = uploadFile(shId, entry);
                SingleFieldAnswer singleFieldAnswer = new SingleFieldAnswer();
                singleFieldAnswer.setRecordId(recordId);
                singleFieldAnswer.setFieldId(fieldId);
                singleFieldAnswer.setAnswers(answerItems);
                formService.updateSingleFieldAns(singleFieldAnswer, false, false);
            }
            FileUtil.del(unzipDir);
            return fileNames;
        } catch (Exception e) {
            log.error("解压缩文件失败", e);
            throw new ValidateException("解压缩文件失败：" + e.getMessage());
        }
    }

    @Override
    public List<String> uploadCertAttach(Integer shId, Long fieldId, InputStream inputStream, Integer certId, Long userId, String importFormat) {
        if (!Arrays.asList("username", "idCard", "companyName", "certNo").contains(importFormat)) {
            throw new ValidateException("不支持的文件命名规则！");
        }
        XhyUser admin = userService.getById(userId);
        if (admin != null) {
            log.info("====={}上传附件压缩包,shId:{},fieldId:{}", admin.getUsername(), shId, fieldId);
        }
        try {
            File unzipDir = CompressUtil.decompress(inputStream);
            Map<String, List<File>> fileMap = Arrays.stream(Objects.requireNonNull(unzipDir.listFiles())).collect(Collectors.groupingBy(e -> e.getName().substring(0, e.getName().indexOf('.'))));
            List<String> keywords = fileMap.keySet().stream().map(String::trim).collect(Collectors.toList());
            List<ZpMemberCert> memberCertList = certService.getMemberCertsByKeywords(shId, certId, importFormat, keywords);
            Map<String, List<ZpMemberCert>> memberCertMap;
            if (importFormat.equals("username")) {
                memberCertMap = memberCertList.stream().collect(Collectors.groupingBy(ZpMemberCert::getUsername));
            } else if (importFormat.equals("idCard")) {
                memberCertMap = memberCertList.stream().collect(Collectors.groupingBy(ZpMemberCert::getIdCard));
            } else if (importFormat.equals("certNo")) {
                memberCertMap = memberCertList.stream().collect(Collectors.groupingBy(ZpMemberCert::getCertNo));
            } else {
                memberCertMap = memberCertList.stream().collect(Collectors.groupingBy(ZpMemberCert::getCompanyName));
            }
            List<String> fileNames = new ArrayList<>();
            List<XhyFormAnswer> answers = new ArrayList<>();
            XhyFormField field = formService.getFieldById(fieldId);
            for (Map.Entry<String, List<File>> entry : fileMap.entrySet()) {
                String keyword = entry.getKey().trim();
                List<ZpMemberCert> memberCerts = memberCertMap.get(keyword);
                if (CollUtil.isEmpty(memberCerts)) {
                    fileNames.add(entry.getKey());
                    continue;
                }
                if (importFormat.equals("username") && memberCerts.size() > 1) {
                    throw new ValidateException("姓名：" + keyword + "重复，导入失败");
                }
                List<FormAnswerItem> itemList = uploadFile(shId, entry);
                FormFieldBo formFieldBo = field.trans2Bo();
                formFieldBo.setAnswerItems(itemList);
                for (ZpMemberCert memberCert : memberCerts) {
                    XhyFormAnswer formAnswer = new XhyFormAnswer();
                    formAnswer.setShId(shId);
                    formAnswer.setFormId(field.getFormId());
                    formAnswer.setAnswers(Collections.singletonList(formFieldBo));
                    formAnswer.setRecordId(memberCert.getId());
                    formAnswer.setPageId(formFieldBo.getPageId());
                    formAnswer.setAnswer(formAnswer.assembleAnswerMap());
                    answers.add(formAnswer);
                }
            }
            formService.batchUpsertAnswer(answers, true);
            FileUtil.del(unzipDir);
            return fileNames;
        } catch (Exception e) {
            log.error("解压缩文件失败", e);
            throw new ValidateException("解压缩文件失败：" + e.getMessage());
        }
    }

    private List<FormAnswerItem> uploadFile(Integer shId, Map.Entry<String, List<File>> entry) {
        List<File> fileList = entry.getValue();
        return fileList.stream().map(e -> {
            byte[] bytes = FileUtil.readBytes(e);
            String extName = FileUtil.extName(e);
            String url = cosClientUtils.uploadFile(bytes, shId, CosFilePathEnum.MEMBER, extName);
            FormAnswerItem formAnswerItem = new FormAnswerItem();
            formAnswerItem.setAnswer(url);
            return formAnswerItem;
        }).collect(Collectors.toList());
    }

    @Override
    public List<XhyFormField> attachFields(Integer shId, Integer subjectType) {
        XhyGlobalFormConfig formConfig = formService.getGlobalFormConfig(shId);
        SubjectEnum subjectEnum = SubjectEnum.getByType(subjectType);
        Long formId = formConfig.subjectPoolForm(subjectEnum);
        List<XhyFormField> fields = formService.getFields(shId, formId, false);
        fields.removeIf(e -> !FormFieldTypeEnum.needHyperlink(e.getParamType()));
        return fields;
    }

    @Override
    public List<XhyFormField> attachFields(Integer shId, Long formId) {
        List<XhyFormField> fields = formService.getFields(shId, formId, false);
        fields.removeIf(e -> !FormFieldTypeEnum.needHyperlink(e.getParamType()));
        return fields;
    }

    @Override
    public List<String> checkMobileRepeat(Integer shId) {
        return Collections.emptyList();
    }

    @Override
    public void fixPayStatus(Integer payId, String outTradNo, Long userId) {
        // 超管容器排除了 signup/training 等模块，活动报名等订单在这里没有对应 PayHandler；
        // 修复动作回到 xhy-api（完整业务上下文）执行，避免 handler 为空导致 NPE。
        apiClient.fixPayStatus(payId, outTradNo, userId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void transBranchMemberJob2Chamber(Integer shId, Integer branchId) {
        List<TKJob> jobList = jobService.findByShId(shId, 0, 1);
        List<TKJob> branchJobs = jobService.findByShId(shId, branchId, 1);
        Map<String, Integer> jobNameMap = jobList.stream().collect(Collectors.toMap(TKJob::getJobName, TKJob::getId));
        Map<Integer, String> jobIdNameMap = jobList.stream().collect(Collectors.toMap(TKJob::getId, TKJob::getJobName));
        branchJobs.stream().filter(e -> !jobNameMap.containsKey(e.getJobName())).findAny().ifPresent(e -> {
            throw new ValidateException("总会未找到分支机构对应的职务：{}", e.getJobName());
        });
        //分支机构jobId -> 总会jobId
        Map<Integer, Integer> branchJobId2ChamberJobMap = branchJobs.stream().collect(Collectors.toMap(TKJob::getId, e -> jobNameMap.get(e.getJobName())));
        List<XhyMember> members = memberService.getByBranchId(shId, branchId);
        if (members.isEmpty()) {
            return;
        }
        List<Long> memberIds = members.stream().map(XhyMember::getId).collect(Collectors.toList());
        XhyGlobalFormConfig formConfig = formService.getGlobalFormConfig(shId);
        List<XhyFormAnswer> formAnswers = formService.getAnsByRecordIds(shId, formConfig.getMemberPool(), memberIds);
        Map<Long, XhyFormAnswer> answerMap = formAnswers.stream().collect(Collectors.toMap(XhyFormAnswer::getRecordId, e -> e));
        for (XhyMember member : members) {
            member.setJobId(branchJobId2ChamberJobMap.get(member.getJobId()));
            member.setJob2(branchJobId2ChamberJobMap.get(member.getJob2()));
            member.setJob3(branchJobId2ChamberJobMap.get(member.getJob3()));
            String jobName = Stream.of(member.getJobId(), member.getJob2(), member.getJob3()).filter(e -> e != null && e > 0).map(jobIdNameMap::get).collect(Collectors.joining(","));
            member.setJobName(jobName);
            List<FormAnswerItem> itemList = Stream.of(member.getJobId(), member.getJob2(), member.getJob3()).filter(e -> e != null && e > 0).map(e -> {
                FormAnswerItem answerItem = new FormAnswerItem();
                answerItem.setAnswer(jobIdNameMap.get(e));
                answerItem.setBizValue(e.toString());
                return answerItem;
            }).collect(Collectors.toList());
            XhyFormAnswer answer = answerMap.get(member.getId());
            if (answer != null && !itemList.isEmpty()) {
                answer.getAnswer().put(StaticFieldPool.JOB_ID.getId().toString(), itemList);
            }
        }
        memberService.batchUpdateSelective(members);
        formService.batchUpdateAnswer(formAnswers);
        List<XhyMembershipPayment> paymentList = membershipPaymentService.findByMemberId(shId, memberIds, true);
        paymentList.forEach(e -> {
            e.setJobId(branchJobId2ChamberJobMap.get(e.getJobId()));
        });
        membershipPaymentService.batchUpdate(paymentList);
        List<XhyMemberApply> applyList = userApplyService.getListByShId(shId);
        List<XhyMemberApply> list = applyList.stream().filter(e -> e.getBranchId().equals(branchId)).collect(Collectors.toList());
        if (list.isEmpty()) {
            return;
        }
        list.forEach(e -> {
            e.setApplyJob(branchJobId2ChamberJobMap.get(e.getApplyJob()));
        });
        userApplyService.batchUpdate(list);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String transBranchMemberJob2Offer(Integer shId, Integer branchId, Integer memberType, Boolean keepBranchAsManager, Integer sourceType) {
        XhyGlobalFormConfig formConfig = formService.getGlobalFormConfig(shId);
        Map<Integer, String> branchMap = chamberBranchService.getBranchMap(shId, true);
        StringBuilder info = new StringBuilder();
        if (sourceType == 1) {
            AssertUtils.error(memberType == 2, "不支持迁移单位会员到任职并且任职来源为个人");
            dealPersonTrans(shId, branchId, info, formConfig, branchMap, keepBranchAsManager);
        } else {
            dealCompanyTrans(shId, branchId, info, formConfig, branchMap, keepBranchAsManager, memberType);
        }
        return info.toString();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void copyChamberData(Integer sourceShId, Integer destShId, Integer bit) {
        //复制广告位
        if ((bit & 1) == 1) {
            List<ZpAdSpace> adSpaces = adSpaceService.getList(sourceShId, null);
            if (!adSpaces.isEmpty()) {
                adSpaces.forEach(e -> {
                    e.setId(null);
                    e.setShId(destShId);
                    e.setBannerImg(cosClientUtils.copyFile(destShId, e.getBannerImg()));
                });
                adSpaceService.batchInsert(adSpaces);
            }
        }
        //复制轮播
        if ((bit >> 1 & 1) == 1) {
            infoClient.copyWebBanner(sourceShId, destShId);
        }
        //复制字段
        if ((bit >> 2 & 1) == 1) {
            copyChamberForm(sourceShId, destShId);
        }
    }

    private void copyChamberForm(Integer sourceShId, Integer destShId) {
        XhyGlobalFormConfig destFormConfig = formService.getGlobalFormConfig(destShId);
        XhyGlobalFormConfig sourceFormConfig = formService.getGlobalFormConfig(sourceShId);
        List<XhyFormField> existFields = formService.getFieldsByFormIds(destShId, Arrays.asList(destFormConfig.getUserPool(), destFormConfig.getCompanyPool(), destFormConfig.getMemberPool()), false);
        AssertUtils.error(!existFields.isEmpty(), "目标协会已配置了字段池字段，如未使用，请清空字段池后再试");
        //复制字段池字段
        List<XhyFormField> sourcePoolFields = formService.getFieldsByFormIds(sourceShId, Arrays.asList(sourceFormConfig.getUserPool(), sourceFormConfig.getCompanyPool(), sourceFormConfig.getMemberPool()), false);
        AssertUtils.error(sourcePoolFields.isEmpty(), "源协会未配置字段");
        Date now = new Date();
        List<XhyFormField> allSubFields = new ArrayList<>();
        ConcurrentHashMap<Long, Long> oldNewIdMap = new ConcurrentHashMap<>();
        sourcePoolFields.forEach(e -> {
            Long newId = SequenceUtils.getLongSequence();
            oldNewIdMap.put(e.getId(), newId);
            e.setId(newId);
            e.setFormId(destFormConfig.refForm(sourceFormConfig.poolType(e.getFormId(), false).getSubjectType()));
            e.setShId(destShId);
            e.setCreateTime(now);
            e.setUpdateTime(now);
            copySubForm(sourceShId, destShId, e, oldNewIdMap, now, allSubFields);
        });
        sourcePoolFields.addAll(allSubFields);
        //复制个人、单位字段
        List<XhyFormField> personFields = copyWithoutPage(sourceShId, sourceFormConfig.getUserForm(), destShId, destFormConfig.getUserForm(), now, oldNewIdMap);
        sourcePoolFields.addAll(personFields);
        List<XhyFormField> companyFields = copyWithoutPage(sourceShId, sourceFormConfig.getCompanyForm(), destShId, destFormConfig.getCompanyForm(), now, oldNewIdMap);
        sourcePoolFields.addAll(companyFields);
        //复制会员字段
        List<XhyFormField> personMemberFields = copyWithPage(sourceShId, sourceFormConfig.getPersonalMemberForm(), destShId, destFormConfig.getPersonalMemberForm(), now, oldNewIdMap);
        sourcePoolFields.addAll(personMemberFields);
        List<XhyFormField> companyMemberFields = copyWithPage(sourceShId, sourceFormConfig.getCompanyMemberForm(), destShId, destFormConfig.getCompanyMemberForm(), now, oldNewIdMap);
        sourcePoolFields.addAll(companyMemberFields);
        //复制任职字段
        List<XhyFormField> offerFields = copyWithPage(sourceShId, sourceFormConfig.getOfferForm(), destShId, destFormConfig.getOfferForm(), now, oldNewIdMap);
        sourcePoolFields.addAll(offerFields);
        //复制专家字段
        List<XhyFormField> expertFields = copyWithPage(sourceShId, sourceFormConfig.getExpertForm(), destShId, destFormConfig.getExpertForm(), now, oldNewIdMap);
        sourcePoolFields.addAll(expertFields);
        //复制入会申请字段
        copyMemberApplyField(sourceShId, destShId, now, oldNewIdMap, sourcePoolFields);
        //复制任职申请字段
        copyApplyField(sourceShId, sourceFormConfig.getOfferForm(), destShId, destFormConfig.getOfferForm(), now, oldNewIdMap, offerFields);
        //复制专家申请字段
        copyApplyField(sourceShId, sourceFormConfig.getExpertForm(), destShId, destFormConfig.getExpertForm(), now, oldNewIdMap, expertFields);
        formService.batchInsertField(sourcePoolFields);
    }

    @Resource
    private XhyApplyFieldMapper applyFieldMapper;

    private void copyApplyField(Integer sourceShId, Long sourceFormId, Integer destShId, Long destFormId, Date now, ConcurrentHashMap<Long, Long> oldNewIdMap, List<XhyFormField> destFields) {
        List<XhyApplyField> sourceApplyFields = formService.getApplyFields(sourceFormId);
        if (sourceApplyFields.isEmpty()) {
            return;
        }
        List<XhyFormField> sourceFields = formService.getFields(sourceShId, sourceFormId, false);
        Map<Long, Long> refIdMap = sourceFields.stream().collect(Collectors.toMap(XhyFormField::getId, XhyFormField::getRefId));
        Map<Long, String> refIdNameMap = sourceFields.stream().collect(Collectors.toMap(XhyFormField::getId, XhyFormField::getFieldName));
        Map<Long, Long> idRefMap = destFields.stream().filter(e -> e.getRefId() > 0).collect(Collectors.toMap(XhyFormField::getRefId, XhyFormField::getId));
        Map<String, Long> idNameRefMap = destFields.stream().filter(e -> e.getRefId() == -1).collect(Collectors.toMap(XhyFormField::getFieldName, XhyFormField::getId, FunctionUtils.mapMerge()));
        Set<Long> ids = new HashSet<>();
        sourceApplyFields.forEach(e -> {
            Long poolId = refIdMap.get(e.getId());
            String fieldName = refIdNameMap.get(e.getId());
            if (poolId != null && poolId > 0) {
                e.setId(idRefMap.get(oldNewIdMap.get(poolId)));
            } else {
                e.setId(idNameRefMap.get(fieldName));
            }
            if (e.getId() == null) {
                log.error("=========复制申请字段不存在，shId:{},fieldName:{}", sourceShId, fieldName);
            } else if (!ids.add(e.getId())) {
                e.setId(null);
                log.error("=========复制申请字段重复，shId:{},fieldName:{}", sourceShId, fieldName);
            }
            e.setFormId(destFormId);
            e.setShId(destShId);
            e.setCreateTime(now);
            e.setUpdateTime(now);
        });
        sourceApplyFields.removeIf(e -> e.getId() == null);
        if (!sourceApplyFields.isEmpty()) {
            applyFieldMapper.batchInsertSelectiveWithoutGeneratedKeys(sourceApplyFields);
        }
    }

    @Resource
    private UserApplyConfigService userApplyConfigService;

    private void copyMemberApplyField(Integer sourceShId, Integer destShId, Date now, ConcurrentHashMap<Long, Long> oldNewIdMap, List<XhyFormField> sourcePoolFields) {
        List<XhyMemberApplyType> sourceApplyTypes = userApplyConfigService.getApplyTypes(sourceShId, null);
        Map<Integer, Long> formMap = sourceApplyTypes.stream().filter(e -> e.getPractitionerType() == 0).collect(Collectors.toMap(XhyMemberApplyType::getMemberType, XhyMemberApplyType::getFormId));
        List<XhyMemberApplyType> destApplyTypes = userApplyConfigService.getApplyTypes(destShId, null);
        for (XhyMemberApplyType destApplyType : destApplyTypes) {
            List<XhyFormField> formFields = copyWithPage(sourceShId, formMap.get(destApplyType.getMemberType()), destShId, destApplyType.getFormId(), now, oldNewIdMap);
            sourcePoolFields.addAll(formFields);
        }
    }

    private void copySubForm(Integer sourceShId, Integer destShId, XhyFormField e, ConcurrentHashMap<Long, Long> oldNewIdMap, Date now, List<XhyFormField> allSubFields) {
        //处理子表单
        if (FormFieldTypeEnum.SUB_FORM.getCode().equals(e.getParamType())) {
            List<XhyFormField> subFields = formService.getFields(sourceShId, e.getRefForm(), false);
            Long form = formService.createForm(destShId, 1, e.getFieldName());
            oldNewIdMap.put(e.getRefForm(), form);
            e.setRefForm(form);
            subFields.forEach(s -> {
                s.setShId(destShId);
                s.setFormId(e.getRefForm());
                s.setId(SequenceUtils.getLongSequence());
                s.setCreateTime(now);
                s.setUpdateTime(now);
            });
            allSubFields.addAll(subFields);
        }
    }

    private List<XhyFormField> copyWithPage(Integer sourceShId, Long sourceFormId, Integer destShId, Long destFormId, Date now, ConcurrentHashMap<Long, Long> oldNewIdMap) {
        List<XhyFormPage> destPage = formService.getPageList(destShId, destFormId);
        List<XhyFormPage> sourcePage = formService.getPageList(sourceShId, sourceFormId);
        Map<Integer, Long> flagIdMap = destPage.stream().filter(e -> e.getFlag() > 0).collect(Collectors.toMap(XhyFormPage::getFlag, XhyFormPage::getId));
        Map<Long, String> pageNameMap = sourcePage.stream().filter(e -> e.getFlag() == -1).collect(Collectors.toMap(XhyFormPage::getId, XhyFormPage::getPageName));
        //处理自定义tab
        List<XhyFormPage> addPage = sourcePage.stream().filter(e -> e.getFlag() == -1).map(e -> {
            XhyFormPage page = new XhyFormPage();
            BeanUtils.copyProperties(e, page);
            page.setId(SequenceUtils.getLongSequence());
            page.setFormId(destFormId);
            page.setShId(destShId);
            page.setCreateTime(now);
            page.setUpdateTime(now);
            return page;
        }).collect(Collectors.toList());
        formService.batchInsertPage(addPage);
        Map<String, Long> newPageNameMap = addPage.stream().collect(Collectors.toMap(XhyFormPage::getPageName, XhyFormPage::getId));
        Map<Long, Long> pageMap = sourcePage.stream().filter(e -> e.getFlag() > 0).collect(Collectors.toMap(XhyFormPage::getId, e -> flagIdMap.get(e.getFlag())));
        List<XhyFormField> formFields = copyWithoutPage(sourceShId, sourceFormId, destShId, destFormId, now, oldNewIdMap);
        formFields.forEach(e -> {
            if (Objects.equals(e.getFormId(), destFormId)) {
                String pageName = pageNameMap.get(e.getPageId());
                if (pageName == null) {
                    e.setPageId(pageMap.get(e.getPageId()));
                } else {
                    e.setPageId(newPageNameMap.get(pageName));
                }
            }
        });
        return formFields;
    }

    private List<XhyFormField> copyWithoutPage(Integer sourceShId, Long sourceFormId, Integer destShId, Long destFormId, Date now, ConcurrentHashMap<Long, Long> oldNewIdMap) {
        List<XhyFormField> formFields = formService.getFields(sourceShId, sourceFormId, false);
        List<XhyFormField> subFields = new ArrayList<>();
        formFields.forEach(e -> {
            e.setShId(destShId);
            e.setId(SequenceUtils.getLongSequence());
            e.setFormId(destFormId);
            e.setCreateTime(now);
            e.setUpdateTime(now);
            copySubForm(sourceShId, destShId, e, oldNewIdMap, now, subFields);
            e.setRefId(oldNewIdMap.getOrDefault(e.getRefId(), -1L));
        });
        formFields.addAll(subFields);
        return formFields;
    }

    private void dealCompanyTrans(Integer shId, Integer branchId, StringBuilder info, XhyGlobalFormConfig formConfig, Map<Integer, String> branchMap, Boolean keepBranchAsManager, Integer memberType) {
        List<TKJob> offerJobs = jobService.findByShId(shId, branchId, 2);
        Map<String, TKJob> offerJobMap = offerJobs.stream().collect(Collectors.toMap(TKJob::getJobName, e -> e));
        List<TKJob> branchJobs = jobService.findByShId(shId, branchId, 1);
        TKJob notExistOfferJob = branchJobs.stream().filter(e -> !offerJobMap.containsKey(e.getJobName())).findAny().orElse(null);
        if (notExistOfferJob != null) {
            throw new ValidateException("任职职务缺失：{}", notExistOfferJob.getJobName());
        }
        Map<Integer, TKJob> jobMap = new HashMap<>();
        if (memberType == 2) {
            List<TKJob> chamberJobs = jobService.findByShId(shId, 0, 1);
            Map<String, Integer> chamberJobMap = chamberJobs.stream().collect(Collectors.toMap(TKJob::getJobName, TKJob::getId));
            TKJob notExistJob = branchJobs.stream().filter(e -> !chamberJobMap.containsKey(e.getJobName())).findAny().orElse(null);
            if (notExistJob != null) {
                throw new ValidateException("总会会员等级缺失：{}", notExistJob.getJobName());
            }
            Map<String, Integer> branchJobMap = branchJobs.stream().collect(Collectors.toMap(TKJob::getJobName, TKJob::getId));
            jobMap = chamberJobs.stream().filter(e -> branchJobMap.containsKey(e.getJobName())).collect(Collectors.toMap(e -> branchJobMap.get(e.getJobName()), e -> e));
        }
        //查找分支机构对应的会员
        List<SimpleMemberInfoDto> branchMembers = memberService.getAllMember(shId, branchId, memberType);
        //查找总会的单位会员
        List<SimpleMemberInfoDto> chamberMembers = memberService.getAllMember(shId, 0, 2);
        //根据单位名称映射
        Map<String, SimpleMemberInfoDto> chamberMemberMap = chamberMembers.stream().collect(Collectors.toMap(SimpleMemberInfoDto::getCompanyName, e -> e));
        Map<Integer, TKJob> jobIdMap = branchJobs.stream().collect(Collectors.toMap(TKJob::getId, e -> offerJobMap.get(e.getJobName())));
        List<XhyMemberOffer> addOffers = new ArrayList<>();
        List<XhyFormAnswer> formAnswers = new ArrayList<>();
        List<Long> deleteMemberIds = new ArrayList<>();
        List<XhyMember> members = new ArrayList<>();
        for (SimpleMemberInfoDto branchMember : branchMembers) {
            List<Integer> jobs = Stream.of(branchMember.getJob2(), branchMember.getJob3(), branchMember.getJobId()).filter(e -> e > 0).collect(Collectors.toList());
            if (jobs.size() > 1) {
                info.append(String.format("========会员：%s，有多个职务需手动处理\n", branchMember.getMemberTag()));
            }
            TKJob offerJob = jobIdMap.get(branchMember.getJobId());
            if (offerJob == null) {
                info.append(String.format("========会员：%s，未找到对应任职职务需手动处理\n", branchMember.getMemberTag()));
                continue;
            }
            SimpleMemberInfoDto chamberMember = chamberMemberMap.get(branchMember.getCompanyName());
            XhyMemberOffer offer = new XhyMemberOffer();
            offer.setId(branchMember.getMemberId());
            offer.setJobId(offerJob.getId());
            offer.setShId(shId);
            offer.setBranchId(branchId);
            //如果分支机构没有代表人，取总会的代表人为任职人员
            offer.setUserId(StringUtils.isBlank(branchMember.getUsername()) && chamberMember != null ? chamberMember.getUserId() : branchMember.getUserId());
            if (chamberMember == null) {
                //如果通过单位名称没找到总会的单位会员，个人会员暂时设定为非会员任职
                if (memberType == 1) {
                    offer.setMemberId(-1L);
                    info.append(String.format("========会员：%s，未找到单位对应的会籍，需手动处理\n", branchMember.getMemberTag()));
                } else {
                    //需要将分支机构的单位会员的会籍变为总会
                    XhyMember member = new XhyMember();
                    member.setId(branchMember.getMemberId());
                    TKJob job = jobMap.get(branchMember.getJobId());
                    member.setJobId(job.getId());
                    member.setJobName(job.getJobName());
                    member.setBranchId(keepBranchAsManager ? branchId : 0);
                    members.add(member);
                    offer.setId(SequenceUtils.getLongSequence());
                    offer.setMemberId(branchMember.getMemberId());
                    XhyFormAnswer memberAns = new XhyFormAnswer();
                    memberAns.setRecordId(member.getId());
                    memberAns.setShId(shId);
                    memberAns.setFormId(formConfig.getMemberPool());
                    Map<String, List<FormAnswerItem>> memberAnsMap = new HashMap<>();
                    memberAnsMap.put(StaticFieldPool.BRANCH_ID.getId().toString(), Collections.singletonList(new FormAnswerItem(branchMap.get(branchId), branchId.toString())));
                    memberAnsMap.put(StaticFieldPool.JOB_ID.getId().toString(), Collections.singletonList(new FormAnswerItem(job.getJobName(), job.getId().toString())));
                    memberAns.setAnswer(memberAnsMap);
                    formAnswers.add(memberAns);
                }
            } else {
                //删除分支机构会员
                deleteMemberIds.add(branchMember.getMemberId());
                //如果保留分支机构作为管理机构，需要修改总会会员的branchId
                if (keepBranchAsManager) {
                    XhyMember member = new XhyMember();
                    member.setId(chamberMember.getMemberId());
                    member.setBranchId(branchId);
                    members.add(member);
                    XhyFormAnswer memberAns = new XhyFormAnswer();
                    memberAns.setRecordId(member.getId());
                    memberAns.setShId(shId);
                    memberAns.setFormId(formConfig.getMemberPool());
                    Map<String, List<FormAnswerItem>> memberAnsMap = new HashMap<>();
                    memberAnsMap.put(StaticFieldPool.BRANCH_ID.getId().toString(), Collections.singletonList(new FormAnswerItem(branchMap.get(branchId), branchId.toString())));
                    memberAns.setAnswer(memberAnsMap);
                    formAnswers.add(memberAns);
                }
                offer.setMemberId(chamberMember.getMemberId());
            }
            addOffers.add(offer);
            XhyFormAnswer offerAns = new XhyFormAnswer();
            offerAns.setRecordId(offer.getId());
            offerAns.setShId(shId);
            offerAns.setFormId(formConfig.getMemberPool());
            Map<String, List<FormAnswerItem>> memberAnsMap = new HashMap<>();
            memberAnsMap.put(StaticFieldPool.BRANCH_ID.getId().toString(), Collections.singletonList(new FormAnswerItem(branchMap.get(branchId), branchId.toString())));
            memberAnsMap.put(StaticFieldPool.JOB_ID.getId().toString(), Collections.singletonList(new FormAnswerItem(offerJob.getJobName(), offerJob.getJobId().toString())));
            offerAns.setAnswer(memberAnsMap);
            formAnswers.add(offerAns);
        }
        memberOfferService.batchInsert(addOffers);
        formService.batchUpsertAnswer(formAnswers, true);
        // 迁移产生的任职同样带任职编号：答案行已存在，这里把编号合并进字段池答案
        addOffers.forEach(e -> offerNoGenerateService.saveNoAnswer(shId, e.getId(), e.getMemberNo()));
        memberService.batchUpdateSelective(members);
        memberUserService.batchDeleteUserMember(deleteMemberIds);
        memberService.deleteByIds(deleteMemberIds);
    }

    private void dealPersonTrans(Integer shId, Integer branchId, StringBuilder info, XhyGlobalFormConfig formConfig, Map<Integer, String> branchMap, Boolean keepBranchAsManager) {
        List<TKJob> jobList = jobService.findByShId(shId, 0, 1);
        TKJob personalJob = jobList.stream().filter(e -> e.getJobName().equals("个人会员")).findAny().orElse(null);
        AssertUtils.error(personalJob == null, "未找到名为个人会员的会员等级！");
        List<TKJob> offerJobs = jobService.findByShId(shId, branchId, 2);
        Map<String, TKJob> offerJobMap = offerJobs.stream().collect(Collectors.toMap(TKJob::getJobName, e -> e));
        List<TKJob> oldJobs = jobService.findByShId(shId, branchId, 1);
        TKJob notExistOfferJob = oldJobs.stream().filter(e -> !offerJobMap.containsKey(e.getJobName())).findAny().orElse(null);
        if (notExistOfferJob != null) {
            throw new ValidateException("任职职务缺失：{}", notExistOfferJob.getJobName());
        }
        Map<Integer, TKJob> jobIdMap = oldJobs.stream().collect(Collectors.toMap(TKJob::getId, e -> offerJobMap.get(e.getJobName())));
        List<SimpleMemberInfoDto> branchMembers = memberService.getAllMember(shId, branchId, 1);
        List<SimpleMemberInfoDto> chamberMembers = memberService.getAllMember(shId, 0, 1);
        List<Long> branchMemberIds = branchMembers.stream().map(SimpleMemberInfoDto::getMemberId).collect(Collectors.toList());
        //查询分支机构的缴费记录
        List<XhyMembershipPayment> paymentList = membershipPaymentService.findByMemberId(shId, branchMemberIds, true);
        List<Integer> payIds = paymentList.stream().map(XhyMembershipPayment::getPayId).distinct().collect(Collectors.toList());
        // getByIds 已改为按支付单 id 返回 Map；orders 仍需 List（下方 batchUpdate 用），故取 values
        List<TkPayNotify> orders = new ArrayList<>(payNotifyService.getByIds(payIds).values());
        Map<Integer, TkPayNotify> notifyMap = orders.stream().collect(Collectors.toMap(TkPayNotify::getId, e -> e));
        Map<Long, List<XhyMembershipPayment>> paymentMap = paymentList.stream().collect(Collectors.groupingBy(XhyMembershipPayment::getMemberId));
        membershipPaymentService.batchUpdate(paymentList);
        Map<Long, SimpleMemberInfoDto> chamberUserMemberMap = chamberMembers.stream().collect(Collectors.toMap(SimpleMemberInfoDto::getUserId, e -> e));
        List<Long> deleteMemberIds = new ArrayList<>();
        List<XhyMemberOffer> addOffers = new ArrayList<>();
        List<XhyMember> updateMembers = new ArrayList<>();
        List<XhyFormAnswer> formAnswers = new ArrayList<>();
        int finalBranchId = keepBranchAsManager ? branchId : 0;
        for (SimpleMemberInfoDto branchMember : branchMembers) {
            List<Integer> jobs = Stream.of(branchMember.getJob2(), branchMember.getJob3(), branchMember.getJobId()).filter(e -> e > 0).collect(Collectors.toList());
            if (jobs.size() > 1) {
                info.append(String.format("========会员：%s，有多个职务需手动处理\n", branchMember.getMemberTag()));
            }
            TKJob offerJob = jobIdMap.get(branchMember.getJobId());
            if (offerJob == null) {
                info.append(String.format("========会员：%s，未找到对应任职职务需手动处理\n", branchMember.getMemberTag()));
                continue;
            }
            XhyMember member = new XhyMember();
            XhyMemberOffer offer = new XhyMemberOffer();
            //看总会是否已有会籍
            SimpleMemberInfoDto chamberMember = chamberUserMemberMap.get(branchMember.getUserId());
            //如果没有将这条分支机构的会籍转移到总会，同时会员等级变更为个人会员
            if (chamberMember == null) {
                info.append(String.format("========会员：%s，在总会没有会籍\n", branchMember.getMemberTag()));
                member.setId(branchMember.getMemberId());
                member.setJobId(personalJob.getId());
                member.setJobName(personalJob.getJobName());
                member.setBranchId(finalBranchId);
                member.setSortOrder(Constants.MEMBER_DEFAULT_SORT_VAL);
                updateMembers.add(member);
                XhyFormAnswer memberAnswer = new XhyFormAnswer();
                memberAnswer.setRecordId(member.getId());
                memberAnswer.setShId(shId);
                memberAnswer.setFormId(formConfig.getMemberPool());
                Map<String, List<FormAnswerItem>> memberAnsMap = new HashMap<>();
                memberAnsMap.put(StaticFieldPool.BRANCH_ID.getId().toString(), Collections.singletonList(new FormAnswerItem(branchMap.get(finalBranchId), "0")));
                memberAnsMap.put(StaticFieldPool.JOB_ID.getId().toString(), Collections.singletonList(new FormAnswerItem(personalJob.getJobName(), personalJob.getJobId().toString())));
                memberAnswer.setAnswer(memberAnsMap);
                formAnswers.add(memberAnswer);
                offer.setId(SequenceUtils.getLongSequence());
                offer.setShId(shId);
                offer.setJobId(offerJob.getId());
                offer.setBranchId(branchId);
                offer.setMemberId(branchMember.getMemberId());
                offer.setUserId(branchMember.getUserId());
                addOffers.add(offer);
                XhyFormAnswer offerAnswer = new XhyFormAnswer();
                offerAnswer.setRecordId(offer.getId());
                offerAnswer.setShId(shId);
                offerAnswer.setFormId(formConfig.getMemberPool());
                Map<String, List<FormAnswerItem>> offerAnsMap = new HashMap<>();
                offerAnsMap.put(StaticFieldPool.BRANCH_ID.getId().toString(), Collections.singletonList(new FormAnswerItem(branchMap.get(branchId), branchId.toString())));
                offerAnsMap.put(StaticFieldPool.JOB_ID.getId().toString(), Collections.singletonList(new FormAnswerItem(offerJob.getJobName(), offerJob.getJobId().toString())));
                offerAnswer.setAnswer(offerAnsMap);
                formAnswers.add(offerAnswer);
            } else {
                info.append(String.format("========会员：%s，在总会存在会籍\n", branchMember.getMemberTag()));
                List<XhyMembershipPayment> payments = paymentMap.get(branchMember.getMemberId());
                if (CollUtil.isNotEmpty(payments)) {
                    info.append(String.format("========会员：%s，在分支机构存在缴费记录\n", branchMember.getMemberTag()));
                    //修改缴费记录管理的会员为总会记录
                    payments.forEach(e -> {
                        e.setMemberId(chamberMember.getMemberId());
                        e.setJobId(chamberMember.getJobId());
                        TkPayNotify payNotify = notifyMap.get(e.getPayId());
                        payNotify.setMemberId(chamberMember.getMemberId());
                        payNotify.setOrderSn(chamberMember.getJobId().toString());
                    });
                }
                if (finalBranchId > 0) {
                    member.setId(chamberMember.getMemberId());
                    member.setBranchId(finalBranchId);
                    updateMembers.add(member);
                    XhyFormAnswer memberAnswer = new XhyFormAnswer();
                    memberAnswer.setRecordId(member.getId());
                    memberAnswer.setShId(shId);
                    memberAnswer.setFormId(formConfig.getMemberPool());
                    Map<String, List<FormAnswerItem>> memberAnsMap = new HashMap<>();
                    memberAnsMap.put(StaticFieldPool.BRANCH_ID.getId().toString(), Collections.singletonList(new FormAnswerItem(branchMap.get(finalBranchId), "0")));
                    memberAnswer.setAnswer(memberAnsMap);
                    formAnswers.add(memberAnswer);
                }
                //删除分支机构的会籍
                deleteMemberIds.add(branchMember.getMemberId());
                //在总会有会籍，保留总会的会籍，将现有分支机构的会籍变更为对应的任职即可
                offer.setId(branchMember.getMemberId());
                offer.setJobId(offerJob.getId());
                offer.setShId(shId);
                offer.setBranchId(branchId);
                offer.setUserId(branchMember.getUserId());
                offer.setMemberId(chamberMember.getMemberId());
                addOffers.add(offer);
                XhyFormAnswer memberAnswer = new XhyFormAnswer();
                memberAnswer.setRecordId(offer.getId());
                memberAnswer.setShId(shId);
                memberAnswer.setFormId(formConfig.getMemberPool());
                Map<String, List<FormAnswerItem>> memberAnsMap = new HashMap<>();
                memberAnsMap.put(StaticFieldPool.BRANCH_ID.getId().toString(), Collections.singletonList(new FormAnswerItem(branchMap.get(branchId), branchId.toString())));
                memberAnsMap.put(StaticFieldPool.JOB_ID.getId().toString(), Collections.singletonList(new FormAnswerItem(offerJob.getJobName(), offerJob.getJobId().toString())));
                memberAnswer.setAnswer(memberAnsMap);
                formAnswers.add(memberAnswer);
            }
        }
        memberService.deleteByIds(deleteMemberIds);
        memberService.batchUpdateSelective(updateMembers);
        formService.batchUpsertAnswer(formAnswers, true);
        payNotifyService.batchUpdate(orders);
        membershipPaymentService.batchUpdate(paymentList);
        memberOfferService.batchInsert(addOffers);
        // 迁移产生的任职同样带任职编号：答案行已存在，这里把编号合并进字段池答案
        addOffers.forEach(e -> offerNoGenerateService.saveNoAnswer(shId, e.getId(), e.getMemberNo()));
    }
}
