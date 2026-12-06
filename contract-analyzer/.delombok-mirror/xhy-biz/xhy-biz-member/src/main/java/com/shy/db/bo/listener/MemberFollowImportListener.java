package com.shy.db.bo.listener;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.excel.context.AnalysisContext;
import com.alibaba.excel.event.AnalysisEventListener;
import com.shy.common.bo.FormFieldBo;
import com.shy.common.enums.MemberFollowTypeEnum;
import com.shy.common.vo.MemberListItem;
import com.shy.db.dto.MemberFollowImportInfo;
import com.shy.db.entity.*;
import com.shy.db.service.FormService;
import com.shy.db.service.MemberFollowService;
import com.shy.db.service.MemberSearchService;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 跟进记录导入Listener
 * @author ：ZhaoYuhao
 * @date   ：2025/10/31 17:55
 */
public class MemberFollowImportListener extends AnalysisEventListener<Map<Integer, String>> {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(MemberFollowImportListener.class);
    /**
     * 每隔1000条存储数据库
     */
    private static final int BATCH_COUNT = 1000;
    private final List<MemberFollowImportInfo> cachedDataList = new ArrayList<>(BATCH_COUNT);
    /**
     * 记录总条数
     */
    private int totalCount = 0;
    /**
     * 表头名称List
     */
    private List<String> headNameList = new ArrayList<>();
    /**
     * 记录表单信息开始的下标号
     */
    private int formInfoSeparator = Integer.MAX_VALUE;
    private static final String FORM_INFO_HEAD_NAME = "表单信息";
    /**
     * 初始化参数
     */
    private final Integer shId;
    private final Long optUserId;
    private final MemberFollowService memberFollowService;
    private final FormService formService;
    private final MemberSearchService memberSearchService;
    private static final String MEMBER_TYPE_USER = "个人";
    private static final String MEMBER_TYPE_COMPANY = "单位";
    private static final String FIELD_PROPERTY_NOTE = "followUpNote";

    public MemberFollowImportListener(Integer shId, Long optUserId, MemberFollowService memberFollowService, FormService formService, MemberSearchService memberSearchService) {
        this.shId = shId;
        this.optUserId = optUserId;
        this.memberFollowService = memberFollowService;
        this.formService = formService;
        this.memberSearchService = memberSearchService;
    }

    /**
     * 解析表头 这里会一行行的返回头
     */
    @Override
    public void invokeHeadMap(Map<Integer, String> headMap, AnalysisContext context) {
        //获取当前行号
        Integer rowIndex = context.readRowHolder().getRowIndex();
        //遍历当前行所有表头
        for (int i = 0; i < headMap.size(); i++) {
            //先判断是否为第一层表头 获取到"表单信息"下标位置 该下标后的数据全为表单数据
            if (rowIndex == 0) {
                if (headMap.get(i) != null && headMap.get(i).equals(FORM_INFO_HEAD_NAME)) {
                    formInfoSeparator = i;
                    return;
                }
            } else if (rowIndex == 1) {
                //第二层表头为实际的字段名称
                headNameList = new ArrayList<>(headMap.values());
            }
        }
    }

    @Override
    public void invoke(Map<Integer, String> data, AnalysisContext context) {
        cachedDataList.add(dealRowData(data));
        if (cachedDataList.size() >= BATCH_COUNT) {
            saveData();
            cachedDataList.clear();
        }
    }

    @Override
    public void doAfterAllAnalysed(AnalysisContext context) {
        saveData();
        log.info("【跟进记录导入】所有数据解析完成！共{}条数据", totalCount);
    }

    /**
     * 批量处理数据并入库
     */
    private void saveData() {
        if (CollUtil.isEmpty(cachedDataList)) {
            return;
        }
        //获取跟进类型 且携带表单字段
        Map<String, XhyMemberFollowType> followTypeMap = getFollowTypeWithFields();
        //获取单位名称和会员的关联Map
        Map<String, MemberListItem> companyNameMemberMap = getMemberMapByCompanyNames();
        //获取个人手机号和会员的关联Map
        Map<String, MemberListItem> userMobileMemberMap = getMemberMapByUserMobiles();
        //根据类型分类
        Map<String, List<MemberFollowImportInfo>> followMapByType = cachedDataList.stream().collect(Collectors.groupingBy(MemberFollowImportInfo::getFollowType));
        //遍历每个类型
        List<ZpMemberFollowUp> followUpList = new ArrayList<>();
        for (Map.Entry<String, List<MemberFollowImportInfo>> entry : followMapByType.entrySet()) {
            String followTypeName = entry.getKey();
            List<MemberFollowImportInfo> followImportInfos = entry.getValue();
            //获取跟进类型
            XhyMemberFollowType followType = followTypeMap.get(followTypeName);
            if (followType == null) {
                continue;
            }
            //获取表单字段
            List<XhyFormField> formFields = followType.getFormFields();
            Map<String, XhyFormField> fieldNameMap = formFields.stream().collect(Collectors.toMap(XhyFormField::getFieldName, e -> e, (a, b) -> a));
            Map<String, XhyFormField> fieldPropertyMap = formFields.stream().collect(Collectors.toMap(XhyFormField::getFieldProperty, e -> e, (a, b) -> a));
            //处理每条数据
            for (MemberFollowImportInfo info : followImportInfos) {
                try {
                    //构造跟进记录对象
                    ZpMemberFollowUp zpMemberFollowUp = new ZpMemberFollowUp();
                    zpMemberFollowUp.setShId(shId);
                    zpMemberFollowUp.setAdminId(optUserId);
                    zpMemberFollowUp.setNote(info.getContent());
                    zpMemberFollowUp.setTypeId(followType.getId());
                    zpMemberFollowUp.setPublishTime(DateUtil.parse(info.getFollowTime()));
                    if (MEMBER_TYPE_COMPANY.equals(info.getType())) {
                        //单位对象
                        MemberListItem memberListItem = companyNameMemberMap.get(info.getName());
                        zpMemberFollowUp.setMemberId(memberListItem.getMemberId());
                        zpMemberFollowUp.setSubjectId(memberListItem.getCompanyId());
                        zpMemberFollowUp.setType(MemberFollowTypeEnum.COMPANY.getType());
                    } else if (MEMBER_TYPE_USER.equals(info.getType())) {
                        //个人对象
                        MemberListItem memberListItem = userMobileMemberMap.get(info.getMobile());
                        zpMemberFollowUp.setMemberId(memberListItem.getMemberId());
                        zpMemberFollowUp.setSubjectId(memberListItem.getUserId());
                        zpMemberFollowUp.setType(MemberFollowTypeEnum.PERSONAL.getType());
                    } else {
                        continue;
                    }
                    //构造表单内容
                    zpMemberFollowUp.setAnswers(buildFormAnswer(info, followType, formFields, fieldNameMap, fieldPropertyMap));
                    //添加到list
                    followUpList.add(zpMemberFollowUp);
                } catch (Exception ignore) {
                }
            }
        }
        //批量保存
        memberFollowService.batchCreate(followUpList, optUserId);
        //统计数量
        totalCount += followUpList.size();
    }

    /**
     * 构造表单内容
     */
    private XhyFormAnswer buildFormAnswer(MemberFollowImportInfo info, XhyMemberFollowType followType, List<XhyFormField> formFields, Map<String, XhyFormField> fieldNameMap, Map<String, XhyFormField> fieldPropertyMap) {
        //遍历所有表单字段 构造成字段对象
        List<FormFieldBo> fieldBos = new ArrayList<>();
        for (Map.Entry<String, String> entry : info.getFormAnswerMap().entrySet()) {
            String fieldName = entry.getKey();
            String fieldAnswer = entry.getValue();
            //根据字段名称匹配字段对象
            XhyFormField field = fieldNameMap.get(fieldName);
            if (field == null) {
                continue;
            }
            FormFieldBo fieldBo = field.trans2Bo();
            fieldBo.setAnswerItems(fieldBo.dealAnswer(fieldAnswer, null, true));
            fieldBos.add(fieldBo);
        }
        //跟进内容也要加入表单
        XhyFormField noteField = fieldPropertyMap.get(FIELD_PROPERTY_NOTE);
        if (noteField != null) {
            FormFieldBo fieldBo = noteField.trans2Bo();
            fieldBo.setAnswerItems(fieldBo.dealAnswer(info.getContent(), null, true));
            fieldBos.add(fieldBo);
        }
        //构造答案对象
        XhyFormAnswer answer = new XhyFormAnswer();
        answer.setShId(shId);
        answer.setFormId(followType.getFormId());
        answer.setUserId(optUserId);
        answer.setAnswers(fieldBos);
        return answer;
    }

    /**
     * 获取单位名称和会员的关联Map
     */
    private Map<String, MemberListItem> getMemberMapByCompanyNames() {
        List<String> companyNames = cachedDataList.stream().filter(e -> MEMBER_TYPE_COMPANY.equals(e.getType())).map(MemberFollowImportInfo::getName).filter(Objects::nonNull).distinct().collect(Collectors.toList());
        if (CollUtil.isEmpty(companyNames)) {
            return new HashMap<>();
        }
        return memberSearchService.getMemberMapByCompanyNames(shId, companyNames);
    }

    /**
     * 获取个人手机号和会员的关联Map
     */
    private Map<String, MemberListItem> getMemberMapByUserMobiles() {
        List<String> mobiles = cachedDataList.stream().filter(e -> MEMBER_TYPE_USER.equals(e.getType())).map(MemberFollowImportInfo::getMobile).filter(Objects::nonNull).distinct().collect(Collectors.toList());
        if (CollUtil.isEmpty(mobiles)) {
            return new HashMap<>();
        }
        return memberSearchService.getMemberMapByUserMobiles(shId, mobiles);
    }

    /**
     * 获取跟进类型和对应的字段Map <跟进类型名称，表单字段list>
     */
    private Map<String, XhyMemberFollowType> getFollowTypeWithFields() {
        //获取所有跟进类型
        Map<String, XhyMemberFollowType> typeNameMap = memberFollowService.getTypeList(shId, true).stream().collect(Collectors.toMap(XhyMemberFollowType::getTypeName, e -> e, (a, b) -> a));
        List<XhyMemberFollowType> typeList = cachedDataList.stream().map(e -> typeNameMap.get(e.getFollowType())).filter(Objects::nonNull).distinct().collect(Collectors.toList());
        //筛选出需要查询表单字段的类型
        List<Long> formIds = typeList.stream().map(XhyMemberFollowType::getFormId).filter(Objects::nonNull).distinct().collect(Collectors.toList());
        //查询表单字段
        List<XhyFormField> fields = formService.getFieldsByFormIds(shId, formIds, false);
        Map<Long, List<XhyFormField>> fieldMap = fields.stream().collect(Collectors.groupingBy(XhyFormField::getFormId));
        for (XhyMemberFollowType type : typeList) {
            type.setFormFields(fieldMap.getOrDefault(type.getFormId(), new ArrayList<>()));
        }
        return typeList.stream().collect(Collectors.toMap(XhyMemberFollowType::getTypeName, e -> e, (a, b) -> a));
    }

    /**
     * 处理每行数据
     */
    private MemberFollowImportInfo dealRowData(Map<Integer, String> rowDataMap) {
        MemberFollowImportInfo info = new MemberFollowImportInfo();
        for (int i = 0; i < headNameList.size(); i++) {
            //获取该列表头
            String head = headNameList.get(i);
            if (StrUtil.isBlank(head)) {
                continue;
            }
            //获取该列数据
            String rowData = rowDataMap.get(i);
            //处理基本信息
            if (i < formInfoSeparator) {
                info.setField(head, rowData);
            } else {
                //处理表单信息
                info.addFormField(head, rowData);
            }
        }
        return info;
    }
}
