package com.shy.db.bo.listener;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.exceptions.ExceptionUtil;
import cn.hutool.core.exceptions.ValidateException;
import cn.hutool.core.util.PhoneUtil;
import com.alibaba.excel.context.AnalysisContext;
import com.alibaba.excel.event.AnalysisEventListener;
import com.shy.common.bo.FormAnswerItem;
import com.shy.common.bo.FormFieldBo;
import com.shy.common.bo.PageFieldBo;
import com.shy.common.dto.MemberFullInfoDto;
import com.shy.common.dto.bizForm.CompanyFormDto;
import com.shy.common.dto.bizForm.MemberFormDto;
import com.shy.common.dto.bizForm.UserFormDto;
import com.shy.common.entity.FormOption;
import com.shy.common.enums.Constants;
import com.shy.common.enums.FormFieldTypeEnum;
import com.shy.common.enums.StaticFieldPool;
import com.shy.common.enums.SubjectEnum;
import com.shy.common.enums.DataImportNecessaryColumn;
import com.shy.common.util.AssertUtils;
import com.shy.common.util.CommonUtil;
import com.shy.db.entity.TKJob;
import com.shy.db.enums.MemberTypeEnum;
import com.shy.db.service.FormService;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;

import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Function;
import java.util.stream.Collectors;

import static com.shy.common.enums.StaticFieldPool.*;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2020/10/23
 */
public class MemberImportNoModelListener extends AnalysisEventListener<Map<Integer, String>> {

    public static final String ADMIN_MOBILE = "管理员";
    public static final String MEMBER_TAG = "会员标签";
    public static final String OFFER_BRANCH = "拟任职机构";
    public static final String OFFER_JOB = "拟任职职务";
    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    private final List<MemberFullInfoDto> list;

    private final List<String> headers;

    private final Integer startRow;

    private final Integer memberType;

    private Map<Integer, String> headMap;

    private final Map<String, TKJob> jobMap;
    private final Map<String, TKJob> offerJobMap;
    private final Map<String, Integer> branchNameMap;

    private final Map<String, Integer> industryMap;

    private final Map<String, FormFieldBo> fieldMap;

    private final FormFieldBo mustField;

    private final Set<String> fieldSet;

    private final Map<String, Long> adminMobileMap;

    private final Map<String, Integer> tagMap;

    private final Map<Integer, Long> pageFlagMap;

    private final Set<String> importMemberNos;

    private final Boolean needCheckMobile;

    /**
     * 解析阶段的行数上限（null 表示不限）：EasyExcel 的 doReadSync 会把整份表先读进内存，
     * 只在读完后再校验行数，几十万行的文件在解析阶段就会把内存打满，所以要在解析过程中提前中断。
     */
    private final Integer maxRows;

    public MemberImportNoModelListener(Integer shId, List<MemberFullInfoDto> list, Integer startRow,
                                       Integer memberType, FormService formService, Map<Integer, Map<String, TKJob>> jobMap,
                                       Map<String, Integer> branchNameMap, Map<String, Integer> industryMap,
                                       Map<String, Long> adminMobileMap, Map<String, Integer> tagMap) {
        this(shId, list, startRow, memberType, formService, jobMap, branchNameMap, industryMap,
                adminMobileMap, tagMap, null);
    }

    /**
     * @param maxRows 解析阶段的行数上限，传 null 表示不限；非空时解析到第 maxRows + 1 行即抛错中断
     */
    public MemberImportNoModelListener(Integer shId, List<MemberFullInfoDto> list, Integer startRow,
                                       Integer memberType, FormService formService, Map<Integer, Map<String, TKJob>> jobMap,
                                       Map<String, Integer> branchNameMap, Map<String, Integer> industryMap,
                                       Map<String, Long> adminMobileMap, Map<String, Integer> tagMap, Integer maxRows) {

        this.list = list;
        this.maxRows = maxRows;
        this.headers = new ArrayList<>();
        this.startRow = startRow;
        this.memberType = memberType;
        this.jobMap = jobMap.get(1);
        this.offerJobMap = jobMap.get(2);
        this.branchNameMap = branchNameMap;
        this.industryMap = industryMap;
        this.adminMobileMap = adminMobileMap;
        this.tagMap = tagMap;
        this.importMemberNos = new HashSet<>();
        this.needCheckMobile = Constants.isProd();

        List<PageFieldBo> memberPageFields = formService.getMemberPageFields(shId, memberType);
        pageFlagMap = memberPageFields.stream().filter(e -> e.getFlag() != null)
                .collect(Collectors.toMap(PageFieldBo::getFlag, PageFieldBo::getId));
        List<FormFieldBo> memberFields = memberPageFields.stream().flatMap(e -> e.getFields().stream()).collect(Collectors.toList());
        fieldSet = memberFields.stream().map(FormFieldBo::getFieldName).collect(Collectors.toSet());

        fieldSet.add(MEMBER_TAG);
        fieldSet.add(ADMIN_MOBILE);
        fieldSet.add(OFFER_JOB);
        fieldSet.add(OFFER_BRANCH);
        if (memberType == MemberTypeEnum.COMPANY.getMemberType()) {
            mustField = memberFields.stream().filter(e -> e.getFieldProperty().equals(StaticFieldPool.COMPANY_NAME.getFieldProperty()))
                    .findFirst().orElse(null);
            //导入单位会员移除个人的单位名称字段
            memberFields.removeIf(e -> e.getFieldProperty().equals(StaticFieldPool.COMPANY_NAME.getFieldProperty())
                    && e.getPageId().equals(pageFlagMap.get(SubjectEnum.PERSON_FIELD_FORM.getSubjectType())));
        } else {
            mustField = memberFields.stream().filter(e -> e.getFieldProperty().equals(StaticFieldPool.MOBILE.getFieldProperty()))
                    .findFirst().orElse(null);
        }
        fieldMap = memberFields.stream().collect(Collectors.toMap(FormFieldBo::getFieldName, Function.identity(), (a, b) -> a));

        AssertUtils.error(mustField == null, "未找到必填字段");

    }

    @Override
    public void invokeHeadMap(Map<Integer, String> headMap, AnalysisContext context) {
        Integer rowIndex = context.readRowHolder().getRowIndex();
        if (!startRow.equals(rowIndex + 1)) {
            return;
        }

        List<String> columns = headMap.values().stream().filter(StringUtils::isNotBlank).collect(Collectors.toList());
        headers.addAll(columns);
        logger.info("=======解析excel表头：{}", headers);

        List<String> memberImportNecessary = DataImportNecessaryColumn.getMemberImportNecessary(memberType);
        for (String necessaryColumn : memberImportNecessary) {
            if (!headers.contains(mustField.getFieldName())) {
                throw new ValidateException("缺少必要列：" + necessaryColumn);
            }
        }
        if (headers.isEmpty()) {
            throw new ValidateException("表头行号错误或缺少必须行，请修改后重新上传");
        }

        List<String> columnNameList = headers.stream().filter(e -> !fieldSet.contains(e)).collect(Collectors.toList());
        if (!columnNameList.isEmpty()) {
            throw new ValidateException("未识别到表头：{}", String.join(",", columnNameList));
        }

        this.headMap = headMap;

    }

    @Override
    public void invoke(Map<Integer, String> data, AnalysisContext context) {
        if (headers.isEmpty()) {
            return;
        }
        // 超量文件在解析阶段就中断，避免把几十万行读进内存后才被 service 层的行数校验拒绝
        if (maxRows != null && list.size() >= maxRows) {
            throw new ValidateException("单次最多导入 {} 条会员数据，当前文件已超过上限，请拆分文件后分批导入", maxRows);
        }
        MemberFullInfoDto memberFullInfoDto = new MemberFullInfoDto();

        memberFullInfoDto.setRowIndex(context.readRowHolder().getRowIndex() + 1);
        List<FormFieldBo> formFieldBos = new ArrayList<>();
        //解析数据行， 数据格式：列号=>数据值，例 1=>"张三"
        for (Map.Entry<Integer, String> entry : data.entrySet()) {
            String value = entry.getValue();
            if (StringUtils.isBlank(value)) {
                continue;
            }
            value = value.trim();
            //获取到当前列表头名称
            //根据表头名称拿到对应字段
            String headerName = this.headMap.get(entry.getKey());
            if (ADMIN_MOBILE.equals(headerName)) {
                Long adminId = adminMobileMap.get(value);
                AssertUtils.error(adminId == null, "管理员手机号:{} 不存在", value);
                memberFullInfoDto.setAdminId(adminId);
                continue;
            }
            if (MEMBER_TAG.equals(headerName)) {
                memberFullInfoDto.setTagIds(dealTag(value));
                continue;
            }
            if (OFFER_BRANCH.equals(headerName)) {
                Integer offerBranch = branchNameMap.get(value);
                AssertUtils.error(offerBranch == null, "任职机构:{} 不存在", value);
                memberFullInfoDto.setOfferBranch(offerBranch);
                continue;
            }
            if (memberType != 4 && OFFER_JOB.equals(headerName)) {
                TKJob offerJob = offerJobMap.get(value);
                AssertUtils.error(offerJob == null, "任职职务:{} 不存在", value);
                memberFullInfoDto.setOfferJob(offerJob.getId());
                continue;
            }

            FormFieldBo formField = fieldMap.get(headerName);
            if (formField == null) {
                throw new ValidateException("表头名称：{}，未找到对应表单字段", headerName);
            }
            if (FormFieldTypeEnum.hasOption(formField.getParamType())
                    && !JOB_ID.getFieldProperty().equals(formField.getFieldProperty())
                    && !BRANCH_ID.getFieldProperty().equals(formField.getFieldProperty())
                    && !APPLY_JOB.getFieldProperty().equals(formField.getFieldProperty())
                    && !INTERNATIONAL_CODE.getFieldProperty().equals(formField.getFieldProperty())
                    && !INDUSTRY_IDS.getFieldProperty().equals(formField.getFieldProperty())
                    && !COMMITTEES.getFieldProperty().equals(formField.getFieldProperty())) {
                if (CollUtil.isEmpty(formField.getOption())) {
                    throw new ValidateException("字段：{}，未配置选项", headerName);
                }

                //过滤带输入的选项
                List<String> optionNames = formField.getOption().stream()
                        .map(FormOption::getT).collect(Collectors.toList());
                //单选
                String[] arr =  value.split("\\r?\\n");
                if (!FormFieldTypeEnum.multiSelect(formField.getParamType()) && !optionNames.contains(arr[0])) {
                    throw new ValidateException("字段：{}，选项值：{} 不存在,可选值为：{}", headerName, value, String.join(",", optionNames));
                }
                //多选
                if (FormFieldTypeEnum.multiSelect(formField.getParamType()) && !optionNames.contains(value)) {
                    Arrays.stream(value.split(",")).filter(e -> {
                                String[] val =  e.trim().split("\\r?\\n");
                                return !optionNames.contains(val[0]);
                            })
                            .findAny().ifPresent(e -> {
                                throw new ValidateException("字段：{}，选项值：{} 不存在,可选值为：{}", headerName, e, String.join(",", optionNames));
                            });
                }
            }
            FormFieldBo formFieldBo = new FormFieldBo();
            BeanUtils.copyProperties(formField, formFieldBo);
            formFieldBo.setAnswerItems(formFieldBo.dealAnswer(value, industryMap, true));
            //处理职务
            dealJob(memberFullInfoDto, value, formFieldBo);
            //处理关注专委会
            dealCommittee(value, formFieldBo, memberFullInfoDto.getRowIndex());
            //处理分支机构
            dealBranchId(value, formFieldBo, memberFullInfoDto.getRowIndex());
            //处理行业
            dealIndustry(value, formFieldBo, memberFullInfoDto.getRowIndex());

            dealMobile(value, formFieldBo, memberFullInfoDto.getRowIndex());

            formFieldBos.add(formFieldBo);
        }
        Map<Long, List<FormFieldBo>> map = formFieldBos.stream().collect(Collectors.groupingBy(FormFieldBo::getPageId));
        UserFormDto userFormDto = new UserFormDto();
        userFormDto.setFormAnswers(map.get(pageFlagMap.get(SubjectEnum.PERSON_FIELD_FORM.getSubjectType())));
        userFormDto.fillPropertyValues();

        CompanyFormDto companyFormDto = new CompanyFormDto();
        companyFormDto.setFormAnswers(map.get(pageFlagMap.get(SubjectEnum.COMPANY_FIELD_FORM.getSubjectType())));
        companyFormDto.fillPropertyValues();

        MemberFormDto memberFormDto = new MemberFormDto();
        memberFormDto.setFormAnswers(map.get(pageFlagMap.get(SubjectEnum.MEMBER_FIELD_FORM.getSubjectType())));
        memberFormDto.fillPropertyValues();
        //校验会员编号
        if (StringUtils.isNotBlank(memberFormDto.getMemberNo()) && !importMemberNos.add(memberFormDto.getMemberNo())) {
            throw new ValidateException("导入数据中存在重复的会员编号：{}", memberFormDto.getMemberNo());
        }

        UserFormDto contact = new UserFormDto();
        contact.setFormAnswers(map.get(pageFlagMap.get(SubjectEnum.CONTACT_FIELD_FORM.getSubjectType())));
        contact.fillPropertyValues();
        List<UserFormDto> contactList = dealContact(contact, userFormDto, memberFullInfoDto.getRowIndex());

        memberFullInfoDto.setMember(memberFormDto);
        memberFullInfoDto.setCompany(companyFormDto);
        memberFullInfoDto.setUser(userFormDto);
        memberFullInfoDto.setContactUserList(contactList);

        list.add(memberFullInfoDto);
    }

    private void dealBranchId(String value, FormFieldBo formFieldBo, Integer rowIndex) {
        if (BRANCH_ID.getFieldProperty().equals(formFieldBo.getFieldProperty())) {
            if (!branchNameMap.containsKey(value)) {
                throw new ValidateException("第{}行{}：{}不存在，请创建后再导入！", formFieldBo.getFieldName(), rowIndex, value);
            }
            trans2AnswerItem(formFieldBo, Collections.singletonList(value), branchNameMap);
        }
    }

    private List<Integer> dealTag(String value) {
        String[] tags = value.split("，");
        for (String tag : tags) {
            AssertUtils.error(!tagMap.containsKey(tag), "会员标签不存在：{}", tag);
        }
        return Arrays.stream(tags).map(tagMap::get).collect(Collectors.toList());
    }

    private List<UserFormDto> dealContact(UserFormDto contact, UserFormDto userFormDto, Integer rowIndex) {
        List<String> nameAndMobile = new ArrayList<>();
        //对联系人进行遍历处理
        List<String> mobile = CommonUtil.getTrimBothCharsArray(contact.getMobile());
        //加入同一行会员的手机号一起判重
        //将list集合转为数组传参, 进行判重
        String repeatMobile = checkRepeatMobile(mobile.toArray(new String[0]));
        if (repeatMobile != null) {
            throw new ValidateException("第{}行存在重复手机号{}", rowIndex, repeatMobile);
        }

        List<String> exceedOne = CommonUtil.getTrimBothCharsArray(userFormDto.getUsername());
        if (exceedOne.size() > 1) {
            throw new ValidateException("第{}行存在多个负责人", rowIndex);
        }
        List<String> name = CommonUtil.getTrimBothCharsArray(contact.getUsername());
        List<String> companyJobs = CommonUtil.getTrimBothCharsArray(contact.getCompanyJob());
        List<String> emails = CommonUtil.getTrimBothCharsArray(contact.getEmail());
        //将联系人下面手机号放在一块
        nameAndMobile.addAll(name);
        nameAndMobile.addAll(mobile);
        boolean flag = checkContactCellException(nameAndMobile);
        if (flag) {
            throw new ValidateException("第{}行联系人姓名手机号填写不完整或者格式错误", rowIndex);
        }
        AtomicInteger idx = new AtomicInteger(0);
        List<FormFieldBo> formAnswers = contact.getFormAnswers();
        return mobile.stream().map(e -> {
            UserFormDto contactItem = new UserFormDto();
            contactItem.setUsername(name.get(idx.get()));
            contactItem.setMobile(e);
            contactItem.setCompanyJob(companyJobs.size() > idx.get() ? companyJobs.get(idx.get()) : "");
            contactItem.setEmail(emails.size() > idx.get() ? emails.get(idx.get()) : "");
            idx.getAndIncrement();
            List<FormFieldBo> boList = formAnswers.stream().map(f -> {
                FormFieldBo formFieldBo = new FormFieldBo();
                BeanUtils.copyProperties(f, formFieldBo);
                if (StaticFieldPool.USERNAME.getFieldProperty().equals(f.getFieldProperty())) {
                    formFieldBo.setAnswerItems(Collections.singletonList(new FormAnswerItem(contactItem.getUsername())));
                }
                if (StaticFieldPool.MOBILE.getFieldProperty().equals(f.getFieldProperty())) {
                    formFieldBo.setAnswerItems(Collections.singletonList(new FormAnswerItem(contactItem.getMobile())));
                }
                if (StaticFieldPool.COMPANY_JOB.getFieldProperty().equals(f.getFieldProperty())) {
                    formFieldBo.setAnswerItems(Collections.singletonList(new FormAnswerItem(contactItem.getCompanyJob())));
                }
                if (StaticFieldPool.EMAIL.getFieldProperty().equals(f.getFieldProperty())) {
                    formFieldBo.setAnswerItems(Collections.singletonList(new FormAnswerItem(contactItem.getEmail())));
                }
                return formFieldBo;
            }).collect(Collectors.toList());
            contactItem.setFormAnswers(boList);
            return contactItem;
        }).collect(Collectors.toList());
    }

    private void dealIndustry(String value, FormFieldBo formFieldBo, Integer rowIndex) {
        if (INDUSTRY_IDS.getFieldProperty().equals(formFieldBo.getFieldProperty())) {
            List<String> tags = Arrays.stream(value.split("/")).filter(StringUtils::isNotBlank)
                    .distinct().filter(StringUtils::isNotBlank).collect(Collectors.toList());
            List<String> notExist = tags.stream().filter(e -> !industryMap.containsKey(e)).collect(Collectors.toList());
            if (!notExist.isEmpty()) {
                throw new ValidateException("第{}行{}不存在：{}", formFieldBo.getFieldName(), rowIndex, String.join(",", notExist));
            }
            trans2AnswerItem(formFieldBo, tags, industryMap);
        }
    }

    private void trans2AnswerItem(FormFieldBo formFieldBo, List<String> tags, Map<String, Integer> bizMap) {
        List<FormAnswerItem> answerItemList = tags.stream().map(c -> {
            FormAnswerItem answer = new FormAnswerItem();
            answer.setBizValue(bizMap.get(c).toString());
            answer.setAnswer(c);
            return answer;
        }).collect(Collectors.toList());
        formFieldBo.setAnswerItems(answerItemList);
    }

    private void dealMobile(String value, FormFieldBo formFieldBo, Integer rowIndex) {
        if (StaticFieldPool.MOBILE.getFieldProperty().equals(formFieldBo.getFieldProperty())) {
            Long contactPageId = pageFlagMap.get(SubjectEnum.CONTACT_FIELD_FORM.getSubjectType());
            //判断字段所在页是否为联络人，联络人手机号可以填多个
            if (!formFieldBo.getPageId().equals(contactPageId)) {
                validMobile(value, rowIndex);
            } else {
                validMultiMobile(value, rowIndex);
            }
        }
    }

    /**
     * 一人一手机号， 如果不对应则返回相应的结果
     *
     * @param list
     */
    private boolean checkContactCellException(List<String> list) {
        byte count = (byte) list.stream().filter(StringUtils::isNotBlank).count();
        return count % 2 == 1;
    }

    /**
     * 校验联系人是否有重复的手机号
     *
     * @param mobile 联系人手机号1, 联系人手机号2, ...
     * @return
     */
    private String checkRepeatMobile(String... mobile) {
        Set<String> newNums = new HashSet<>();
        String isRepeatMobile;
        for (String s : mobile) {
            isRepeatMobile = s;
            //去除空格
            if (isRepeatMobile != null) {
                isRepeatMobile = isRepeatMobile.replaceAll(" ", "");
            }
            //判重
            if (newNums.contains(isRepeatMobile) && isRepeatMobile != null && !isRepeatMobile.isEmpty()) {
                return isRepeatMobile;
            } else {
                newNums.add(isRepeatMobile);
            }
        }
        return null;
    }
    private void dealCommittee(String finalValue, FormFieldBo formFieldBo, Integer rowIndex) {
        if (COMMITTEES.getFieldProperty().equals(formFieldBo.getFieldProperty())) {
            List<String> branchNames = Arrays.stream(finalValue.split("，")).collect(Collectors.toList());
            String noExists = branchNames.stream().filter(e -> !branchNameMap.containsKey(e)).collect(Collectors.joining(","));
            if (StringUtils.isNotBlank(noExists)) {
                throw new ValidateException("第{}行{}：{}不存在，请创建后再导入！", formFieldBo.getFieldName(), rowIndex, noExists);
            }

            trans2AnswerItem(formFieldBo, branchNames, branchNameMap);
        }
    }

    private void dealJob(MemberFullInfoDto memberFullInfoDto, String value, FormFieldBo formFieldBo) {
        if (JOB_ID.getFieldProperty().equals(formFieldBo.getFieldProperty()) || APPLY_JOB.getFieldProperty().equals(formFieldBo.getFieldProperty())) {
            String std = value.replaceAll(",", ",").replaceAll("，", ",")
                    .replaceAll(" ", "").replaceAll("/", ",")
                    .replaceAll("\\\\", ",");
            List<String> jobList = Arrays.stream(std.split(",")).collect(Collectors.toList());
            Map<String, TKJob> map = memberType == 4 ? offerJobMap : jobMap;
            List<String> noExist = jobList.stream().filter(e -> !map.containsKey(e)).collect(Collectors.toList());
            String head = memberType == 4 ? "任职职务" : "会员等级";
            if (!noExist.isEmpty()) {
                throw new ValidateException("第{}行存在无法识别的{}:{}，请修改后重新上传", memberFullInfoDto.getRowIndex(), head, String.join(",", noExist));
            }
            if (jobList.isEmpty()) {
                throw new ValidateException("第{}行，{}不能为空！", memberFullInfoDto.getRowIndex(), head);
            }
            Map<String, Integer> jobIdMap = map.entrySet().stream().collect(Collectors.toMap(Map.Entry::getKey, e -> e.getValue().getId()));
            trans2AnswerItem(formFieldBo, jobList, jobIdMap);
        }
    }

    private void validMobile(String mobile,Integer rowIndex) {
        if (needCheckMobile && StringUtils.isNotBlank(mobile)) {
            if (!PhoneUtil.isPhone(mobile)) {
                throw new ValidateException("第" + rowIndex + "行，手机号码不合法！");
            }
        }
    }

    private void validMultiMobile(String multiMobiles,Integer rowIndex) {
        if (needCheckMobile && StringUtils.isNotBlank(multiMobiles)) {
            List<String> mobiles = CommonUtil.getTrimBothCharsArray(multiMobiles);
            for (String item : mobiles) {
                if (StringUtils.isNotBlank(item) && !PhoneUtil.isPhone(item)) {
                    throw new ValidateException("第" + rowIndex + "行，联系人手机号码" + item + "不合法！");
                }
            }
        }
    }


    @Override
    public void doAfterAllAnalysed(AnalysisContext analysisContext) {

    }

    @Override
    public void onException(Exception exception, AnalysisContext context) {
        int rowIndex = context.readRowHolder().getRowIndex() + 1;
        Throwable rootCause = ExceptionUtil.getRootCause(exception);
        logger.error("excel解析出错，第{}行：{}", rowIndex, rootCause.getMessage(), rootCause);
        throw new ValidateException("excel解析出错，第" + rowIndex + "行：" + exception.getMessage());
    }
}
