package com.shy.db.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateUnit;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.date.TimeInterval;
import cn.hutool.core.exceptions.ValidateException;
import com.shy.common.bo.ExportTaskBo;
import com.shy.common.bo.FormAnswerItem;
import com.shy.common.bo.FormFieldBo;
import com.shy.common.bo.FormPageBo;
import com.shy.common.bo.PageFieldBo;
import com.shy.common.dto.MemberFormInfo;
import com.shy.common.dto.UserIdentityDto;
import com.shy.common.entity.FormExportResult;
import com.shy.common.enums.CosFilePathEnum;
import com.shy.common.enums.FileSuffixEnum;
import com.shy.common.enums.FormFieldTypeEnum;
import com.shy.common.export.excel.ExcelUtils;
import com.shy.common.export.excel.exp.FixedSheetData;
import com.shy.common.util.COSClientUtils;
import com.shy.common.util.CommonUtil;
import com.shy.common.util.DateUtils;
import com.shy.common.util.FileUtils;
import com.shy.common.util.FormDateUtils;
import com.shy.common.vo.MemberListItem;
import com.shy.db.bo.MemberSearchBo;
import com.shy.db.dao.XhyMemberApplyTypeMapper;
import com.shy.db.entity.*;
import com.shy.db.enums.MemberTypeEnum;
import com.shy.db.service.*;
import com.shy.db.util.FileExportUtil;
import com.shy.db.util.ZPExample;
import com.shy.db.vo.MemShipFeeExpireRecordListForExport;
import com.shy.db.vo.MemberExpireInfo;
import com.shy.db.vo.UserManageVo;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.shy.db.service.MemberUserService;
import javax.servlet.http.HttpServletRequest;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;
import static com.shy.common.enums.StaticFieldPool.APPLY_JOB;
import static com.shy.common.enums.StaticFieldPool.JOB_ID;

@Service
public class MemberExportServiceImpl implements MemberExportService {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(MemberExportServiceImpl.class);
    @Autowired
    private MemberFormInfoService memberFormInfoService;
    @Autowired
    private MemberUserService MemberUserService;
    @Autowired
    private MemberSearchService memberSearchService;
    @Autowired
    private MemberOfferSearchService memberOfferSearchService;
    @Autowired
    private MemberFormService memberFormService;
    @Autowired
    private MemberExpireQueryService memberExpireQueryService;
    @Autowired
    private FormService formService;
    @Autowired
    private ChamberService chamberService;
    @Autowired
    private FileExportUtil fileExportUtil;
    @Autowired
    private COSClientUtils cosClientUtils;
    @Autowired
    private XhyMemberApplyTypeMapper memberApplyTypeMapper;
    @Autowired
    private UserService userService;
    @Autowired
    private MemberUserService memberUserService;
    @Autowired
    private JobService jobService;

    @Override
    public String exportMemberInfo(Integer shId, Long memberId) {
        return exportMemberInfo(shId, memberId, null);
    }

    @Override
    public String exportMemberInfo(Integer shId, Long memberId, Integer overrideJobId) {
        return exportMemberApplyDoc(shId, memberId, overrideJobId, null);
    }

    @Override
    public String exportMemberApplyDoc(Integer shId, Long memberId, Integer overrideJobId, Map<Integer, List<List<FormFieldBo>>> flagAnswers) {
        MemberFormInfo memberInfo = memberFormInfoService.buildMemberFormInfo(shId, memberId, this::resolveIdentities);
        if (overrideJobId != null) {
            overrideJobInFormPages(memberInfo.getFormPages(), overrideJobId);
        }
        overlayPageAnswers(memberInfo.getFormPages(), flagAnswers);
        return genApplyDocFromMember(memberInfo);
    }

    @Override
    public String exportOfferInfo(Integer shId, Long offerId) {
        MemberFormInfo memberInfo = memberFormInfoService.buildOfferFormInfo(shId, offerId);
        return genApplyDocFromMember(memberInfo);
    }

    @Override
    public String exportMemberInfo(MemberSearchBo params, String exportType, ExportTaskBo task) {
        TkChamber chamber = chamberService.findById(params.getShId());
        if (chamber == null) {
            throw new ValidateException("未找到协会信息！");
        }
        List<? extends MemberListItem> memberList;
        if (params.isOfferList()) {
            memberList = memberOfferSearchService.getOfferListItems(params, task.getUserId());
        } else {
            memberList = memberSearchService.getMembersByCondition(params, task.getUserId(), params.getCurrentAdminBranch(), params.getCurrentAdminLevel());
        }
        List<Long> selectedMemberIds = params.getSelectedMemberIds();
        if (selectedMemberIds != null && !selectedMemberIds.isEmpty()) {
            memberList.removeIf(e -> !selectedMemberIds.contains(e.getMemberId()));
        }
        String fileKey = params.isOfferList() ? "任职信息" : "会员信息";
        if (memberList.isEmpty()) {
            throw new ValidateException("当前无" + fileKey);
        }
        memberSearchService.fillMemberTags(params.getShId(), new ArrayList<>(memberList));
        List<PageFieldBo> memberFields = formService.getMemberPageFields(params.getShId(), params.getMemberType());
        for (PageFieldBo pageFieldBo : memberFields) {
            pageFieldBo.getFields().removeIf(e -> params.getFieldIds() != null && !params.getFieldIds().contains(e.getId()));
        }
        memberFields.removeIf(e -> e.getFields().isEmpty());
        LinkedList<List<String>> headers = new LinkedList<>(dealHeaders(memberFields));
        if (params.getMemberType() == 0) {
            headers.addFirst(Arrays.asList("会员名称", "会员名称"));
        }
        headers.addLast(Arrays.asList("会员标签", "会员标签"));
        headers.addLast(Arrays.asList("管理员", "管理员"));
        Map<String, Long> pageNameMap = memberFields.stream().collect(Collectors.toMap(PageFieldBo::getPageName, PageFieldBo::getId));
        List<List<Object>> data = new ArrayList<>();
        Map<String, String> attachments = new HashMap<>();
        Set<String> richTexts = new HashSet<>();
        for (MemberListItem memberInfo : memberList) {
            List<FormFieldBo> formAnswers = memberInfo.getFormAnswers();
            Map<Long, Map<String, FormFieldBo>> fieldValueMap = formAnswers.stream().collect(Collectors.groupingBy(FormFieldBo::getPageId, Collectors.toMap(FormFieldBo::getFieldName, e -> e, (a, b) -> a)));
            setRowData(memberInfo, fieldValueMap, data, headers, attachments, exportType, richTexts, pageNameMap);
        }
        FixedSheetData exportResult = new FixedSheetData();
        exportResult.setData(data);
        exportResult.setSheetName(fileKey);
        exportResult.setHeaders(headers);
        exportResult.setFields(memberFields);
        String tempKey = "shy/" + DateUtils.formatDate(new Date(), "yyyy-MM") + "/" + task.getShId() + "/zipTemp/" + task.getId() + "/save/";
        String saveKey = "shy/" + params.getShId() + "/excel/" + chamber.getName() + "_导出" + fileKey + DateUtil.current() + ".zip";
        FormExportResult exportDto = fileExportUtil.buildFormExportDataDto(fileKey, Collections.singletonList(exportResult), attachments);
        fileExportUtil.exportWithAttachment(Collections.singletonList(exportDto), tempKey);
        return cosClientUtils.fileCompress(saveKey, tempKey, task.getId());
    }

    @Override
    public void exportAllMemberInfo(Integer shId, Date startTime, Date endTime, Long taskId, String saveKey, Long adminId) {
        TimeInterval timer = DateUtil.timer();
        log.info("开始导出全量会员信息任务");
        MemberSearchBo searchBo = new MemberSearchBo();
        searchBo.setShId(shId);
        searchBo.setStartTime(startTime);
        searchBo.setEndTime(endTime);
        List<MemberListItem> memberList = memberSearchService.getMembersByCondition(searchBo, adminId);
        memberFormService.fillMemberListFieldAnswers(shId, memberList.stream().filter(e -> MemberTypeEnum.PERSONAL.getMemberType() == e.getMemberType()).collect(Collectors.toList()), MemberTypeEnum.PERSONAL.getMemberType(), false);
        memberFormService.fillMemberListFieldAnswers(shId, memberList.stream().filter(e -> MemberTypeEnum.COMPANY.getMemberType() == e.getMemberType()).collect(Collectors.toList()), MemberTypeEnum.COMPANY.getMemberType(), false);
        log.info("获取时间段内所有新增会员信息{}条,耗时{}ms", memberList.size(), timer.intervalRestart());
        if (memberList.isEmpty()) {
            log.error("当前无会员信息！");
        }
        List<PageFieldBo> personalMemberFields = formService.getMemberPageFields(shId, 1);
        List<List<String>> personalHeaders = dealHeaders(personalMemberFields);
        List<PageFieldBo> companyMemberFields = formService.getMemberPageFields(shId, 2);
        List<List<String>> companyHeaders = dealHeaders(companyMemberFields);
        Map<String, Long> personalPageNameMap = personalMemberFields.stream().collect(Collectors.toMap(PageFieldBo::getPageName, PageFieldBo::getId));
        Map<String, Long> companyPageNameMap = companyMemberFields.stream().collect(Collectors.toMap(PageFieldBo::getPageName, PageFieldBo::getId));
        log.info("构造导出会员信息excel表头,耗时{}ms", timer.intervalRestart());
        List<List<Object>> personalData = new ArrayList<>();
        List<List<Object>> companyData = new ArrayList<>();
        Map<String, String> attachments = new HashMap<>();
        Set<String> richTexts = new HashSet<>();
        for (MemberListItem memberInfo : memberList) {
            List<FormFieldBo> formAnswers = memberInfo.getFormAnswers();
            Map<Long, Map<String, FormFieldBo>> fieldValueMap = formAnswers.stream().collect(Collectors.groupingBy(FormFieldBo::getFormId, Collectors.toMap(FormFieldBo::getFieldName, e -> e, (a, b) -> a)));
            if (MemberTypeEnum.PERSONAL.getMemberType() == memberInfo.getMemberType()) {
                setRowData(memberInfo, fieldValueMap, personalData, personalHeaders, attachments, "fileExcel", richTexts, personalPageNameMap);
            } else if (MemberTypeEnum.COMPANY.getMemberType() == memberInfo.getMemberType()) {
                setRowData(memberInfo, fieldValueMap, companyData, companyHeaders, attachments, "fileExcel", richTexts, companyPageNameMap);
            }
        }
        log.info("处理会员信息excel数据,耗时{}ms", timer.intervalRestart());
        List<FixedSheetData> exportList = new ArrayList<>();
        FixedSheetData personalDto = new FixedSheetData();
        personalDto.setData(personalData);
        personalDto.setHeaders(personalHeaders);
        personalDto.setSheetName("个人会员信息");
        personalDto.setFields(personalMemberFields);
        exportList.add(personalDto);
        FixedSheetData companyDto = new FixedSheetData();
        companyDto.setData(companyData);
        companyDto.setHeaders(companyHeaders);
        companyDto.setSheetName("单位会员信息");
        companyDto.setFields(companyMemberFields);
        exportList.add(companyDto);
        FormExportResult exportDto = fileExportUtil.buildFormExportDataDto("会员信息", exportList, attachments);
        log.info("构造会员信息文件导出对象,耗时{}ms", timer.intervalRestart());
        fileExportUtil.exportWithAttachment(Collections.singletonList(exportDto), saveKey);
        log.info("导出会员信息文件,耗时{}ms", timer.intervalRestart());
    }

    @Override
    public String exportMemberFeeExpireRecord(Integer shId, Date expireTime, Long adminId, String keyword, Boolean expired, HttpServletRequest request, List<Long> memberIds, Integer jobId) {
        List<MemberExpireInfo> members = memberExpireQueryService.getMemberExpireList(shId, expireTime, adminId, keyword, expired, request, memberIds, jobId);
        if (members == null || members.isEmpty()) {
            throw new ValidateException("要导出的记录为空！");
        }
        List<MemShipFeeExpireRecordListForExport> memShipFeeExpireRecordList = new ArrayList<>();
        for (MemberExpireInfo eachMemberExpireInfo : members) {
            MemShipFeeExpireRecordListForExport memShipFeeExpire = new MemShipFeeExpireRecordListForExport();
            BeanUtils.copyProperties(eachMemberExpireInfo, memShipFeeExpire);
            Date payedTo = eachMemberExpireInfo.getPayedTo();
            if (payedTo != null) {
                String status = "";
                Long daysOfTwo = null;
                try {
                    daysOfTwo = DateUtil.between(new Date(), payedTo, DateUnit.DAY, false);
                } catch (Exception ignore) {
                }
                if (daysOfTwo == null) {
                    status = "";
                } else if (daysOfTwo == 0) {
                    status = "今日逾期";
                } else if (daysOfTwo < 0) {
                    status = "逾期" + -daysOfTwo + "天";
                } else if (daysOfTwo < 30) {
                    status = daysOfTwo + "天后到期";
                } else {
                    status = "正常";
                }
                memShipFeeExpire.setStatus(status);
            }
            memShipFeeExpireRecordList.add(memShipFeeExpire);
        }
        byte[] bytes = ExcelUtils.writeExcel(memShipFeeExpireRecordList, "会费预警", null, MemShipFeeExpireRecordListForExport.class);
        return cosClientUtils.uploadFile(bytes, shId, CosFilePathEnum.EXCEL, FileSuffixEnum.XLSX);
    }

    private String genApplyDocFromMember(MemberFormInfo memberInfo) {
        if (memberInfo.getOfferId() > 0) {
            XhyGlobalFormConfig formConfig = formService.getGlobalFormConfig(memberInfo.getShId());
            return formService.exportFormDoc(memberInfo.getShId(), formConfig.getOfferForm(), memberInfo.getFormPages());
        }
        XhyMemberApplyType applyType = getApplyType(memberInfo.getShId(), memberInfo.getMemberType(), 0L);
        if (applyType == null) {
            return "";
        }
        Long formId = applyType.getFormId();
        List<XhyFormField> fields = formService.getFields(memberInfo.getShId(), formId, false);
        Map<Long, Map<String, Long>> pageFieldMap = fields.stream().collect(Collectors.groupingBy(XhyFormField::getPageId, Collectors.toMap(XhyFormField::getAnswerMapKey, XhyFormField::getId)));
        List<XhyFormPage> pageList = formService.getPageList(memberInfo.getShId(), formId);
        Map<Integer, Long> flagPageMap = pageList.stream().collect(Collectors.toMap(XhyFormPage::getFlag, XhyFormPage::getId));
        for (FormPageBo formPage : memberInfo.getFormPages()) {
            List<Long> refFormIds = formPage.getPageFieldAnswers().stream().flatMap(e -> e.getFields().stream()).map(FormFieldBo::getRefForm).filter(e -> e != null && e > 0).collect(Collectors.toList());
            List<FormPageBo> subFormAnswers = formService.getSubFormAnswers(memberInfo.getShId(), refFormIds, formPage.getRecordId(), false);
            Map<Long, List<PageFieldBo>> subAnsMap = subFormAnswers.stream().collect(Collectors.toMap(FormPageBo::getFormId, FormPageBo::getPageFieldAnswers));
            for (PageFieldBo pageFieldBo : formPage.getPageFieldAnswers()) {
                Long pageId = flagPageMap.get(formPage.getFlag());
                formPage.setId(pageId);
                if (!pageFieldMap.containsKey(pageId)) {
                    continue;
                }
                for (FormFieldBo field : pageFieldBo.getFields()) {
                    field.setPageId(pageId);
                    field.setSubFieldAnswers(subAnsMap.get(field.getRefForm()));
                    field.setId(pageFieldMap.get(pageId).getOrDefault(field.getAnswerMapKey(), field.getId()));
                }
            }
        }
        return formService.exportFormDoc(memberInfo.getShId(), formId, memberInfo.getFormPages());
    }

    /**
     * 用本次填写的答案覆盖指定 flag 的页。按 answerMapKey 对齐，页面提交的答案直接覆盖，含空值。
     */
    private void overlayPageAnswers(List<FormPageBo> formPages, Map<Integer, List<List<FormFieldBo>>> flagAnswers) {
        if (CollUtil.isEmpty(formPages) || flagAnswers == null || flagAnswers.isEmpty()) {
            return;
        }
        for (FormPageBo formPage : formPages) {
            List<List<FormFieldBo>> portions = flagAnswers.get(formPage.getFlag());
            if (CollUtil.isEmpty(portions)) {
                continue;
            }
            PageFieldBo template = CollUtil.isEmpty(formPage.getPageFieldAnswers()) ? null : formPage.getPageFieldAnswers().get(0);
            List<FormFieldBo> templateFields = template == null ? null : template.getFields();
            List<PageFieldBo> replaced = new ArrayList<>();
            int idx = 1;
            for (List<FormFieldBo> answers : portions) {
                if (CollUtil.isEmpty(answers)) {
                    continue;
                }
                PageFieldBo portion = new PageFieldBo();
                if (template != null) {
                    portion.setPageId(template.getPageId());
                    portion.setShId(template.getShId());
                    portion.setFormId(template.getFormId());
                    portion.setRecordId(template.getRecordId());
                    portion.setFlag(template.getFlag());
                    portion.setPageName(template.getPageName());
                }
                portion.setIdx(idx++);
                portion.setFields(mergeFieldAnswers(templateFields, answers));
                replaced.add(portion);
            }
            if (!replaced.isEmpty()) {
                formPage.setPageFieldAnswers(replaced);
            }
        }
    }

    /**
     * 会员表单字段保留原结构，答案以页面提交为准。页面没带的字段仍用库里的值。
     */
    private List<FormFieldBo> mergeFieldAnswers(List<FormFieldBo> templateFields, List<FormFieldBo> answers) {
        if (CollUtil.isEmpty(templateFields)) {
            return answers;
        }
        Map<String, FormFieldBo> pageAnswers = new HashMap<>();
        for (FormFieldBo answer : answers) {
            if (answer == null || StringUtils.isBlank(answer.getAnswerMapKey())) {
                continue;
            }
            pageAnswers.put(answer.getAnswerMapKey(), answer);
        }
        List<FormFieldBo> merged = new ArrayList<>();
        for (FormFieldBo field : templateFields) {
            FormFieldBo copy = new FormFieldBo();
            BeanUtils.copyProperties(field, copy);
            String key = field.getAnswerMapKey();
            if (StringUtils.isNotBlank(key) && pageAnswers.containsKey(key)) {
                copy.setAnswerItems(pageAnswers.get(key).getAnswerItems());
            }
            merged.add(copy);
        }
        return merged;
    }

    /**
     * 将会员表单中的职务/申请职务字段覆盖为目标等级，供等级变更申请表填充
     */
    private void overrideJobInFormPages(List<FormPageBo> formPages, Integer overrideJobId) {
        TKJob job = jobService.findById(overrideJobId);
        if (job == null) {
            throw new ValidateException("会员等级不存在");
        }
        if (CollUtil.isEmpty(formPages)) {
            return;
        }
        FormAnswerItem jobAnswer = new FormAnswerItem(job.getJobName(), job.getId().toString());
        for (FormPageBo formPage : formPages) {
            if (CollUtil.isEmpty(formPage.getPageFieldAnswers())) {
                continue;
            }
            for (PageFieldBo pageFieldBo : formPage.getPageFieldAnswers()) {
                if (CollUtil.isEmpty(pageFieldBo.getFields())) {
                    continue;
                }
                for (FormFieldBo field : pageFieldBo.getFields()) {
                    String prop = field.getFieldProperty();
                    if (JOB_ID.getFieldProperty().equals(prop) || APPLY_JOB.getFieldProperty().equals(prop)) {
                        field.setAnswerItems(Collections.singletonList(jobAnswer));
                    }
                }
            }
        }
    }

    private XhyMemberApplyType getApplyType(Integer shId, Integer memberType, Long practitionerType) {
        ZPExample example = new ZPExample(XhyMemberApplyType.class);
        example.and().andEqualTo("shId", shId).andEqualTo("memberType", memberType).andEqualTo("practitionerType", practitionerType);
        example.setOrderByClause("id desc");
        return memberApplyTypeMapper.selectByExampleLimitOne(example);
    }

    private List<UserIdentityDto> resolveIdentities(XhyMember member, XhyUser user) {
        List<UserManageVo> userManageVoList = new ArrayList<>();
        UserManageVo userManageVo = new UserManageVo();
        userManageVo.setCompanyId(member.getCompanyId());
        userManageVo.setMemberId(member.getId());
        userManageVo.setBranchId(member.getBranchId());
        userManageVo.setUserId(user.getId());
        userManageVo.setCompanyName(user.getCompanyName());
        userManageVoList.add(userManageVo);
        if (member.getCompanyId() > 0) {
            MemberUserService.buildCompanyIdentity(userManageVoList, member.getShId());
        } else {
            memberUserService.buildPersonalIdentity(userManageVoList, member.getShId(), false);
        }
        List<UserIdentityDto> respList = new ArrayList<>();
        for (UserManageVo vo : userManageVoList) {
            respList.addAll(vo.getIdentityList());
        }
        return respList;
    }

    private List<List<String>> dealHeaders(List<PageFieldBo> formPageBos) {
        return formPageBos.stream().flatMap(e -> e.getFields().stream().map(f -> Arrays.asList(e.getPageName(), f.getFieldName()))).collect(Collectors.toList());
    }

    private void setRowData(MemberListItem memberInfo, Map<Long, Map<String, FormFieldBo>> valueMap, List<List<Object>> data, List<List<String>> headers, Map<String, String> attachments, String exportType, Set<String> richTexts, Map<String, Long> pageNameMap) {
        List<Object> row = new ArrayList<>();
        for (List<String> header : headers) {
            if (Objects.equals(header.get(1), "会员名称")) {
                row.add(memberInfo.getMemberName());
                continue;
            }
            if (Objects.equals(header.get(1), "会员标签")) {
                row.add(StringUtils.defaultString(memberInfo.getMemberTags()));
                continue;
            }
            if (Objects.equals(header.get(1), "管理员")) {
                row.add(memberInfo.getAdminName());
                continue;
            }
            Long pageId = pageNameMap.get(header.get(0));
            FormFieldBo answer = valueMap.getOrDefault(pageId, new HashMap<>()).get(header.get(1));
            if (answer == null) {
                row.add("");
                continue;
            }
            String val = FormDateUtils.displayAnswer(answer.lineSeparatorAnswer(), answer.getParamType(), answer.getFormParamLimit());
            if (Objects.equals("fileExcel", exportType) && FormFieldTypeEnum.needHyperlink(answer.getParamType())) {
                if (CommonUtil.isBlank(val)) {
                    row.add("");
                    continue;
                } else if ("-".equals(val)) {
                    row.add("-");
                    continue;
                }
                AtomicInteger ai = new AtomicInteger(1);
                val = Arrays.stream(val.split(System.lineSeparator())).filter(CommonUtil::isNotBlank).map(e -> {
                    String fileName = memberInfo.getMemberName() + "-" + buildHeaderName(header) + "-行号" + (data.size() + 2) + "-序号" + ai.getAndIncrement() + "-" + FileUtils.getSuffix(e);
                    attachments.put(fileName, e);
                    return fileName;
                }).collect(Collectors.joining(";"));
                row.add(val);
            } else if (StringUtils.isBlank(val)) {
                row.add("");
            } else {
                if (FormFieldTypeEnum.FULL_INPUT.getCode().equals(answer.getParamType())) {
                    if (val.startsWith("http")) {
                        row.add(COSClientUtils.getContentByUrl(val));
                    } else {
                        row.add(val);
                    }
                    richTexts.add(answer.getFieldName());
                } else if (FormFieldTypeEnum.needHyperlink(answer.getParamType())) {
                    row.add(COSClientUtils.dealExportAddress(val));
                } else {
                    row.add(val);
                }
            }
        }
        data.add(row);
    }

    private String buildHeaderName(List<String> header) {
        if (CollUtil.isEmpty(header)) {
            return "";
        }
        return "(" + String.join(",", header) + ")";
    }
}
