package com.shy.db.service.impl;

import cn.hutool.core.exceptions.ValidateException;
import com.alibaba.excel.write.handler.CellWriteHandler;
import com.alibaba.excel.write.handler.context.CellWriteHandlerContext;
import com.alibaba.excel.write.style.column.LongestMatchColumnWidthStyleStrategy;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.shy.common.bo.ArticleInteractiveData;
import com.shy.common.bo.FormFieldBo;
import com.shy.common.bo.UserBo;
import com.shy.common.dto.export.WorkCommissionExportDto;
import com.shy.common.entity.FormExportResult;
import com.shy.common.enums.FormFieldTypeEnum;
import com.shy.common.enums.UserAttendSubjectTypeEnum;
import com.shy.common.export.excel.ExcelUtils;
import com.shy.common.util.*;
import com.shy.db.dao.XhyWorksCommissionMapper;
import com.shy.db.entity.*;
import com.shy.db.enums.QuestionnaireTypeEnum;
import com.shy.db.service.*;
import com.shy.db.spi.attend.UserAttendWriteSpi;
import com.shy.db.spi.member.MemberUserSpi;
import com.shy.db.util.ZPExample;
import org.apache.commons.lang3.StringUtils;
import org.apache.poi.common.usermodel.HyperlinkType;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CreationHelper;
import org.apache.poi.ss.usermodel.Hyperlink;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tk.mybatis.mapper.entity.Example;
import javax.annotation.Resource;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

/**
 * @author lxl
 * @Description 作品投稿
 * @createTime 2023年04月03日 16:59:00
 */
@Service
public class WorksCommissionServiceImpl implements WorksCommissionService {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(WorksCommissionServiceImpl.class);
    @Autowired
    private XhyWorksCommissionMapper worksCommissionMapper;
    @Autowired
    private MemberUserSpi memberUserSpi;
    @Autowired
    private CommentService commentService;
    @Autowired
    private FormService formService;
    @Autowired
    private QuestionnaireService questionnaireService;
    @Autowired
    private COSClientUtils cosClientUtils;
    @Resource
    private UserAttendWriteSpi userAttendWriteSpi;
    @Resource
    private ArticleInteractiveService articleInteractiveService;

    @Override
    public Map<String, Object> getCommissionList(Integer shId, Integer type, Integer auditStatus, Integer page, Integer size, Long userId, boolean isMina, Integer questionnaireId, String prizeResult) {
        // 按照点赞数排序
        if ("人气作品".equals(prizeResult)) {
            PageHelper.startPage(page, size);
            List<XhyWorksCommission> worksCommissions = worksCommissionMapper.getListOrderByLikes(shId, questionnaireId, type);
            setUserInfo(worksCommissions);
            Map<String, Object> map = new HashMap<>();
            map.put("total", ((int) PageInfo.of(worksCommissions).getTotal()));
            map.put("list", worksCommissions);
            return map;
        }
        ZPExample example = new ZPExample(XhyWorksCommission.class);
        Example.Criteria criteria = example.or().andEqualTo("shId", shId).andEqualTo("questionnaireId", questionnaireId).andEqualTo("deleted", 0);
        if (type != null) {
            criteria.andEqualTo("type", type);
        }
        if (auditStatus != null) {
            criteria.andEqualTo("auditStatus", auditStatus);
        }
        if (userId != null) {
            criteria.andEqualTo("userId", userId);
        }
        if (isMina && userId == null) {
            criteria.andGreaterThan("auditStatus", 0);
        }
        // 设置奖项筛选条件
        if (StringUtils.isNotBlank(prizeResult)) {
            if ("获奖作品".equals(prizeResult)) {
                criteria.andNotIn("prizeResult", Arrays.asList("入围作品", "人气作品"));
            } else {
                criteria.andEqualTo("prizeResult", prizeResult);
            }
        }
        // 其他的按照提交时间排序
        example.setOrderByClause("create_time desc");
        PageHelper.startPage(page, size);
        List<XhyWorksCommission> worksCommissions = worksCommissionMapper.selectByExample(example);
        setViewAndLikes(shId, worksCommissions);
        setUserInfo(worksCommissions);
        Map<String, Object> map = new HashMap<>();
        map.put("total", ((int) PageInfo.of(worksCommissions).getTotal()));
        map.put("list", worksCommissions);
        return map;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id, Long userId) {
        delete(id, userId, null);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id, Long userId, Integer shId) {
        // 管理端必须带登录租户，先按 id + sh_id 查回，避免只凭 id 删除其他协会的投稿
        XhyWorksCommission commission = shId == null ? worksCommissionMapper.selectByPrimaryKey(id) : worksCommissionMapper.selectByPrimaryKeyWithTenant(id, shId);
        AssertUtils.error(commission == null || Boolean.TRUE.equals(commission.getDeleted()), "未找到投稿记录！");
        if (userId != -1 && !Objects.equals(commission.getUserId(), userId)) {
            throw new ValidateException("无删除权限！");
        }
        worksCommissionMapper.logicDeleteById(id);
        TkQuestionnaire questionnaire = questionnaireService.getQuestionnaireDetail(commission.getQuestionnaireId());
        AssertUtils.error(questionnaire == null, "未找到问卷信息！");
        formService.deleteAnswer(id, questionnaire.getFormId());
    }

    @Override
    public void audit(Long id, Integer auditStatus, String prizeResult, String remark) {
        audit(id, auditStatus, prizeResult, remark, null);
    }

    @Override
    public void audit(Long id, Integer auditStatus, String prizeResult, String remark, Integer shId) {
        // 管理端审核前先校验投稿归属，避免通过 id 修改其他协会的审核结果
        XhyWorksCommission exist = shId == null ? worksCommissionMapper.selectByPrimaryKey(id) : worksCommissionMapper.selectByPrimaryKeyWithTenant(id, shId);
        AssertUtils.error(exist == null || Boolean.TRUE.equals(exist.getDeleted()), "未找到投稿记录！");
        XhyWorksCommission commission = new XhyWorksCommission();
        commission.setId(id);
        commission.setAuditStatus(auditStatus);
        commission.setPrizeResult(prizeResult);
        commission.setRemark(remark);
        commission.setUpdateTime(new Date());
        worksCommissionMapper.updateByPrimaryKeySelective(commission);
    }

    @Override
    public XhyWorksCommission getCommissionDetail(Integer shId, Long id) {
        // 管理端详情必须按登录租户查，公开端仍允许按主键读
        XhyWorksCommission commission = shId == null ? worksCommissionMapper.selectByPrimaryKey(id) : worksCommissionMapper.selectByPrimaryKeyWithTenant(id, shId);
        if (commission == null) {
            throw new ValidateException("未找到投稿作品！");
        }
        setViewAndLikes(shId, Collections.singletonList(commission));
        Long nextId = worksCommissionMapper.getNextIdByCreateTime(commission.getQuestionnaireId(), commission.getCreateTime());
        Long preId = worksCommissionMapper.getPreIdByCreateTime(commission.getQuestionnaireId(), commission.getCreateTime());
        commission.setNextId(nextId);
        commission.setPreId(preId);
        setUserInfo(Collections.singletonList(commission));
        // 设置作品投稿记录的大赛名称
        setQuestionTitle(commission);
        // 设置更多动态表单的内容
        setMoreDynamicField(commission);
        return commission;
    }

    /**
     * 给作品投稿设置更多动态表单的字段
     *
     * @param commission 作品投稿
     */
    private void setMoreDynamicField(XhyWorksCommission commission) {
        if (commission == null) {
            return;
        }
        Integer shId = commission.getShId();
        Integer questionnaireId = commission.getQuestionnaireId();
        Long commissionId = commission.getId();
        if (shId == null || questionnaireId == null || commissionId == null) {
            return;
        }
        TkQuestionnaire questionnaire = questionnaireService.getQuestionnaireDetail(questionnaireId);
        // 查询对应的动态字段答案
        XhyFormAnswer answer = formService.getAnsByRecordIdLimitOne(shId, questionnaire.getFormId(), commissionId);
        if (answer == null) {
            return;
        }
        List<FormFieldBo> answers = answer.getAnswers();
        if (answers == null || answers.isEmpty()) {
            return;
        }
        // 查询需要的字段
        List<String> needFieldList = Arrays.asList("title", "projectType", "mobileType", "description");
        List<String> needNamelist = Collections.singletonList("微信昵称");
        List<XhyFormField> fieldList = formService.getFields(shId, questionnaire.getFormId(), false);
        if (fieldList == null || fieldList.isEmpty()) {
            return;
        }
        List<Long> needFieldIdList = fieldList.stream().filter(e -> needFieldList.contains(e.getFieldProperty()) || needNamelist.contains(e.getFieldName())).sorted(Comparator.comparing(XhyFormField::getSortOrder)).map(XhyFormField::getId).collect(Collectors.toList());
        // 遍历所有答案 设置需要的字段
        List<FormFieldBo> theAnswers = answers.stream().filter(e -> needFieldIdList.contains(e.getId())).sorted(Comparator.comparingInt(e -> needFieldIdList.indexOf(e.getId()))).collect(Collectors.toList());
        commission.setAnswers(theAnswers);
    }

    /**
     * 设置作品投稿的大赛名称
     *
     * @param commission 作品投稿记录
     */
    private void setQuestionTitle(XhyWorksCommission commission) {
        if (commission == null || commission.getQuestionnaireId() == null) {
            return;
        }
        TkQuestionnaire questionnaireDetail = questionnaireService.getQuestionnaireDetail(commission.getQuestionnaireId());
        if (questionnaireDetail == null) {
            return;
        }
        commission.setQuestionTitle(questionnaireDetail.getTitle());
    }

    private void setUserInfo(List<XhyWorksCommission> commissions) {
        List<Long> userIds = commissions.stream().map(XhyWorksCommission::getUserId).distinct().collect(Collectors.toList());
        Map<Long, UserBo> userMap = memberUserSpi.getByIds(userIds);
        commissions.forEach(e -> {
            UserBo user = userMap.get(e.getUserId());
            if (user != null) {
                e.setUsername(user.getUsername());
                e.setMobile(user.getMobile());
            }
        });
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void commit(XhyWorksCommission worksCommission) {
        TkQuestionnaire questionnaire = questionnaireService.getQuestionnaireDetail(worksCommission.getQuestionnaireId());
        if (questionnaire == null || questionnaire.getType() != QuestionnaireTypeEnum.SUBMISSION_WORKS.getType()) {
            throw new ValidateException("未找到投稿活动信息！");
        }
        if (questionnaire.getEndTime() != null && questionnaire.getEndTime().before(new Date())) {
            throw new ValidateException("投稿活动已结束！");
        }
        if (questionnaire.getStartTime() != null && questionnaire.getStartTime().after(new Date())) {
            throw new ValidateException("投稿活动尚未开始！");
        }
        if (questionnaire.getCommitLimit() > 0) {
            int commitCount = getCommitCount(worksCommission.getQuestionnaireId());
            if (commitCount >= questionnaire.getCommitLimit()) {
                throw new ValidateException("当前投稿名额已满，无法提交");
            }
        }
        String[] arr = worksCommission.getWorks().split(",");
        worksCommission.setWorksCount(arr.length);
        Date date = new Date();
        worksCommission.setCreateTime(date);
        worksCommission.setUpdateTime(date);
        worksCommission.setId(SequenceUtils.getLongSequence());
        worksCommissionMapper.insertSelective(worksCommission);
        XhyFormAnswer answers = new XhyFormAnswer();
        answers.setDeleted(false);
        answers.setCreateTime(date);
        answers.setUpdateTime(date);
        answers.setUserId(worksCommission.getUserId());
        answers.setShId(worksCommission.getShId());
        answers.setRecordId(worksCommission.getId());
        answers.setFormId(questionnaire.getFormId());
        answers.setAnswers(worksCommission.getAnswers());
        formService.saveAnswers(answers, true);
        userAttendWriteSpi.addPublishedAttend(worksCommission.getShId(), questionnaire.getId().longValue(), UserAttendSubjectTypeEnum.WORK_COMMISSION.getType(), worksCommission.getUserId(), worksCommission.getCreateTime());
    }

    private int getCommitCount(Integer questionnaireId) {
        ZPExample example = new ZPExample(XhyWorksCommission.class);
        example.and().andEqualTo("questionnaireId", questionnaireId).andEqualTo("deleted", false);
        return worksCommissionMapper.selectCountByExample(example);
    }

    @Override
    public XhyWorksCommission getById(Long id) {
        return worksCommissionMapper.selectByPrimaryKey(id);
    }

    @Override
    public List<XhyWorksCommission> getCommissionListByUserId(Long userId, Long questionnaireId) {
        ZPExample example = new ZPExample(XhyWorksCommission.class);
        example.or().andEqualTo("questionnaireId", questionnaireId).andEqualTo("userId", userId).andEqualTo("deleted", 0);
        example.setOrderByClause("create_time desc");
        return worksCommissionMapper.selectByExample(example);
    }

    @Override
    public String exportWorkCommissions(WorkCommissionExportDto workCommissionExportDto, Long taskId) {
        Integer questionnaireId = workCommissionExportDto.getQuestionnaireId();
        Integer shId = workCommissionExportDto.getShId();
        List<Long> workCommissionIds = workCommissionExportDto.getWorkCommissionIds();
        TkQuestionnaire questionnaireDetail = questionnaireService.getQuestionnaireDetail(questionnaireId);
        if (questionnaireDetail == null) {
            throw new ValidateException("作品投稿记录不存在！");
        }
        // 查询作品投稿记录
        ZPExample example = new ZPExample(XhyWorksCommission.class);
        example.and().andEqualTo("shId", shId).andEqualTo("deleted", 0).andEqualTo("questionnaireId", questionnaireId);
        // 筛选导出
        if (workCommissionIds != null && !workCommissionIds.isEmpty()) {
            example.and().andIn("id", workCommissionIds);
        }
        example.setOrderByClause("create_time desc");
        List<XhyWorksCommission> worksCommissions = worksCommissionMapper.selectByExample(example);
        List<Long> recordIds = worksCommissions.stream().map(XhyWorksCommission::getId).collect(Collectors.toList());
        setViewAndLikes(shId, worksCommissions);
        setUserInfo(worksCommissions);
        // 查询表单字段
        List<XhyFormAnswer> formAnswers = formService.getAnsByFormId(shId, questionnaireDetail.getFormId());
        List<XhyFormField> formQuestion = formService.getFields(shId, questionnaireDetail.getFormId(), true);
        // 过滤出有对应记录的表单记录
        List<XhyFormAnswer> formAnswersList = formAnswers.stream().filter(e -> recordIds.contains(e.getRecordId())).collect(Collectors.toList());
        // 设置结果集映射
        Map<Long, Map<String, String>> recordIdMapAnswer = new HashMap<>();
        List<List<String>> headers = new ArrayList<>();
        // 超链接表头
        List<String> urlHeaders = new ArrayList<>();
        setHeadersAndMap(formQuestion, formAnswersList, headers, recordIdMapAnswer, urlHeaders);
        urlHeaders.add("作品封面");
        Map<String, String> attachments = new HashMap<>();
        // 循环构造结果集
        List<List<Object>> data = new ArrayList<>();
        setRowData(data, worksCommissions, headers, workCommissionExportDto.getNeedAttachments(), attachments, recordIdMapAnswer, urlHeaders);
        // 导出文件
        String fileName = questionnaireDetail.getTitle() + "_作品列表导出";
        return exportWithData(shId, data, headers, urlHeaders, fileName, attachments, taskId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteRecordByFormId(Integer shId, Long formId, Long recordId, Long requestUser) {
        TkQuestionnaire questionnaire = questionnaireService.getByFormId(shId, formId);
        if (questionnaire == null) {
            log.error("=====删除提交记录,shId:{},未找到问卷：{}", shId, recordId);
            return;
        }
        if (questionnaire.getType().equals(QuestionnaireTypeEnum.SUBMISSION_WORKS.getType())) {
            delete(recordId, requestUser);
        } else {
            questionnaireService.deleteRecord(recordId, requestUser);
        }
    }

    @Override
    public Map<String, Object> getFormDetail(Integer shId, Long subjectId, Integer type) {
        Map<String, Object> map = new HashMap<>(2);
        Long formId;
        Long recordId;
        // 查询 subjectType 和 recordId
        XhyWorksCommission worksCommission = worksCommissionMapper.selectByPrimaryKeyWithTenant(subjectId, shId);
        if (worksCommission == null || Boolean.TRUE.equals(worksCommission.getDeleted())) {
            throw new ValidateException("作品投稿数据异常！");
        }
        recordId = worksCommission.getId();
        formId = questionnaireService.getQuestionnaireDetail(worksCommission.getQuestionnaireId(), shId).getFormId();
        if (formId == null || recordId == null) {
            return map;
        }
        List<XhyFormField> questions = formService.getFields(shId, formId, false);
        XhyFormAnswer answer = formService.getAnsByRecordIdLimitOne(shId, formId, recordId);
        map.put("questions", questions);
        map.put("answer", answer);
        return map;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteRecord(Long recordId, Long userId, Integer questionnaireId) {
        TkQuestionnaire questionnaire = questionnaireService.getQuestionnaireDetail(questionnaireId);
        AssertUtils.error(questionnaire == null, "未找到信息");
        if (questionnaire.getType().equals(QuestionnaireTypeEnum.SUBMISSION_WORKS.getType())) {
            delete(recordId, userId);
        } else {
            questionnaireService.deleteRecord(recordId, userId);
        }
    }

    @Override
    public List<XhyWorksCommission> getByIds(List<Long> subjectIds) {
        ZPExample example = new ZPExample(XhyWorksCommission.class);
        example.and().andIn("id", subjectIds).andEqualTo("deleted", false);
        return worksCommissionMapper.selectByExample(example);
    }

    @Override
    public TkQuestionnaire questionnaireDetail(Integer questionnaireId) {
        TkQuestionnaire questionnaire = questionnaireService.getById(questionnaireId);
        if (questionnaire.getCommitLimit() > 0) {
            int commitCount = getCommitCount(questionnaireId);
            questionnaire.setCommitCount(commitCount);
        }
        return questionnaire;
    }

    /**
     * 设置每一行的数据
     *
     * @param data              每一行的数据
     * @param worksCommissions  作品投稿记录列表
     * @param headers           表头
     * @param needAttachments   是否需要附件
     * @param attachments       附件映射
     * @param recordIdMapAnswer
     * @param urlHeaders
     */
    private void setRowData(List<List<Object>> data, List<XhyWorksCommission> worksCommissions, List<List<String>> headers, Boolean needAttachments, Map<String, String> attachments, Map<Long, Map<String, String>> recordIdMapAnswer, List<String> urlHeaders) {
        for (XhyWorksCommission eachWordsCommission : worksCommissions) {
            List<Object> columnData = new ArrayList<>();
            Long recordId = eachWordsCommission.getId();
            Map<String, String> labelMapAnswer = recordIdMapAnswer.getOrDefault(recordId, new HashMap<>());
            for (List<String> eachHeader : headers) {
                String headerName = eachHeader.get(0);
                String value = labelMapAnswer.get(headerName);
                if (StringUtils.isNotBlank(value)) {
                    // 如果是超链接表头 就重新设值
                    if (needAttachments && urlHeaders.contains(headerName)) {
                        value = setAttachments(value, headerName, (data.size() + 2), attachments, eachWordsCommission.getTitle());
                    }
                    columnData.add(value);
                } else {
                    if ("作品封面".equals(headerName)) {
                        String thumbImg = eachWordsCommission.getThumbImg();
                        if (needAttachments && StringUtils.isNotBlank(thumbImg)) {
                            thumbImg = setAttachments(thumbImg, headerName, (data.size() + 2), attachments, eachWordsCommission.getTitle());
                        }
                        columnData.add(thumbImg);
                    } else if ("作品类型".equals(headerName)) {
                        columnData.add(eachWordsCommission.getType() == 1 ? "单图" : eachWordsCommission.getType() == 2 ? "组图" : "视频");
                    } else if ("作品名称".equals(headerName)) {
                        columnData.add(eachWordsCommission.getTitle());
                    } else if ("作品数".equals(headerName)) {
                        columnData.add(eachWordsCommission.getWorksCount());
                    } else if ("浏览数".equals(headerName)) {
                        columnData.add(eachWordsCommission.getView());
                    } else if ("点赞数".equals(headerName)) {
                        columnData.add(eachWordsCommission.getLikes());
                    } else if ("投稿人".equals(headerName)) {
                        columnData.add(eachWordsCommission.getUsername());
                    } else if ("投稿人手机号".equals(headerName)) {
                        columnData.add(eachWordsCommission.getMobile());
                    } else if ("投稿时间".equals(headerName)) {
                        columnData.add(eachWordsCommission.getCreateTime());
                    } else if ("状态".equals(headerName)) {
                        columnData.add(eachWordsCommission.getAuditStatus() == -1 ? "初审未通过" : eachWordsCommission.getAuditStatus() == 0 ? "待初审" : eachWordsCommission.getAuditStatus() == 1 ? "初审通过" : "已获奖");
                    } else {
                        // 为空添加站位单元格
                        columnData.add("");
                    }
                }
            }
            // 放入一行数据
            data.add(columnData);
        }
    }

    /**
     * 设值 附件 并且返回单元格内容
     *
     * @param value       原来的值
     * @param headerName  表头名称
     * @param sortOrder   序号
     * @param attachments 附件映射
     * @param title
     */
    private String setAttachments(String value, String headerName, Integer sortOrder, Map<String, String> attachments, String title) {
        if (StringUtils.isBlank(value)) {
            return "";
        }
        AtomicInteger ai = new AtomicInteger(1);
        // 转换超链接内容
        return 
        // 增加附件映射
        Arrays.stream(value.replaceAll(",", ";").split(";")).filter(CommonUtil::isNotBlank).filter(e -> e.startsWith("http")).map(e -> {
            String fileName = headerName + "-序号-" + sortOrder + "-" + title + ai.getAndIncrement() + "-" + FileUtils.getSuffix(e);
            attachments.put(fileName, e);
            return fileName;
        }).collect(Collectors.joining(";"));
    }

    /**
     * 根据行数据导出作品投稿
     *
     * @param shId        商会id
     * @param data        每一行的数据
     * @param headers     表头
     * @param urlHeaders  超链接表头
     * @param fileName    导出文件名
     * @param attachments 附件
     * @param taskId
     * @return 返回文件url
     */
    private String exportWithData(Integer shId, List<List<Object>> data, List<List<String>> headers, List<String> urlHeaders, String fileName, Map<String, String> attachments, Long taskId) {
        // 获取excel的byte
        byte[] bytes = ExcelUtils.writeExcel(data, "作品列表", headers, null, new LongestMatchColumnWidthStyleStrategy(), new CellWriteHandler() {
            @Override
            public void afterCellDispose(CellWriteHandlerContext context) {
                // 设置单元格超链接样式
                String headName = context.getHead() ? null : context.getHeadData().getHeadNameList().get(0);
                int hyperLinkIndex = urlHeaders.indexOf(headName);
                if (attachments == null || hyperLinkIndex == -1) {
                    return;
                }
                // 如果表头是超链接 且附件里有文件名映射 则添加超链接
                Cell cell = context.getCell();
                String val = attachments.get(cell.getStringCellValue());
                try {
                    // val 不合法可能导致excel损坏
                    if (CommonUtil.isBlank(val)) {
                        return;
                    }
                    CreationHelper createHelper = context.getWriteSheetHolder().getSheet().getWorkbook().getCreationHelper();
                    Hyperlink hyperlink = createHelper.createHyperlink(HyperlinkType.URL);
                    hyperlink.setAddress(val);
                    cell.setHyperlink(hyperlink);
                } catch (Exception e) {
                    log.error(e.getMessage());
                }
            }
        });
        // 构造压缩包导出实体
        List<FormExportResult> list = new ArrayList<>();
        FormExportResult zipEntity = new FormExportResult();
        zipEntity.setBytes(bytes);
        zipEntity.setTitle(fileName);
        list.add(zipEntity);
        // 添加附件
        if (attachments != null && !attachments.isEmpty()) {
            FormExportResult first = list.get(0);
            first.setAttachments(attachments);
            first.setNeedAttachments(true);
        }
        try {
            return cosClientUtils.uploadZipCos(shId, "作品列表", list, taskId);
        } catch (Exception e) {
            log.error(e.getMessage(), e);
        }
        return null;
    }

    /**
     * 设置表头和结果集映射
     *
     * @param formQuestion
     * @param formAnswersList   答案列表
     * @param headers           表头
     * @param recordIdMapAnswer 答案id 映射答案
     * @param urlHeaders
     */
    private void setHeadersAndMap(List<XhyFormField> formQuestion, List<XhyFormAnswer> formAnswersList, List<List<String>> headers, Map<Long, Map<String, String>> recordIdMapAnswer, List<String> urlHeaders) {
        // 根据这些记录制作导出数据集
        Set<String> columns = new HashSet<>();
        columns.add("作品封面");
        columns.add("作品数");
        columns.add("浏览数");
        columns.add("点赞数");
        columns.add("投稿人");
        columns.add("投稿人手机号");
        columns.add("投稿时间");
        columns.add("状态");
        for (XhyFormField question : formQuestion) {
            columns.add(question.getFieldName());
            if (FormFieldTypeEnum.needHyperlink(question.getParamType())) {
                urlHeaders.add(question.getFieldName());
            }
        }
        for (String column : columns) {
            headers.add(Collections.singletonList(column));
        }
        for (XhyFormAnswer eachFormAnswer : formAnswersList) {
            List<FormFieldBo> answers = eachFormAnswer.getAnswers();
            if (answers == null || answers.isEmpty()) {
                continue;
            }
            Long recordId = eachFormAnswer.getRecordId();
            for (FormFieldBo eachAnswer : answers) {
                if (eachAnswer == null) {
                    continue;
                }
                String answer = eachAnswer.getAnswer();
                if (StringUtils.isBlank(answer)) {
                    continue;
                }
                Map<String, String> answerMap = recordIdMapAnswer.get(recordId);
                if (answerMap == null) {
                    Map<String, String> map = new HashMap<>();
                    map.put(eachAnswer.getFieldName(), answer);
                    recordIdMapAnswer.put(recordId, map);
                } else {
                    // 往结果集中追加
                    recordIdMapAnswer.get(recordId).put(eachAnswer.getFieldName(), answer);
                }
            }
        }
    }

    private void setViewAndLikes(Integer shId, List<XhyWorksCommission> worksCommissions) {
        if (worksCommissions.isEmpty()) {
            return;
        }
        List<Long> ids = worksCommissions.stream().map(XhyWorksCommission::getId).collect(Collectors.toList());
        Map<Long, ArticleInteractiveData> dataMap = articleInteractiveService.getDataByTypeAndArticleIds(shId, 6, ids);
        Map<Long, Integer> commentMap = commentService.getCountBySubjectIds(ids, 6);
        worksCommissions.forEach(e -> {
            ArticleInteractiveData data = dataMap.get(e.getId());
            e.setView(data == null ? 0 : data.getViews());
            e.setViewDisplay(data == null ? 0 : data.getViewsDisplay());
            e.setLikes(data == null ? 0 : data.getLikes());
            e.setLikeDisplay(data == null ? 0 : data.getLikesDisplay());
            e.setCommentCount(commentMap.get(e.getId()));
        });
    }
}
