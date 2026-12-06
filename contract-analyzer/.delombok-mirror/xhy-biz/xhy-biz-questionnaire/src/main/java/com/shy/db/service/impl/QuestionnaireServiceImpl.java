package com.shy.db.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DatePattern;
import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.exceptions.ValidateException;
import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.read.builder.ExcelReaderBuilder;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.google.common.collect.Lists;
import com.shy.common.annotation.TaskExecute;
import com.shy.common.bo.FormFieldBo;
import com.shy.common.bo.FormPageBo;
import com.shy.common.dto.QuestionnaireInfoDto;
import com.shy.common.dto.export.ExportMetaDto;
import com.shy.common.dto.export.FormExportDto;
import com.shy.common.entity.FormExportResult;
import com.shy.common.enums.*;
import com.shy.common.exception.BizException;
import com.shy.common.export.excel.ExcelUtils;
import com.shy.common.export.excel.exp.QuestionnaireCommitExportBo;
import com.shy.common.itfc.SortDragEnable;
import com.shy.common.util.*;
import com.shy.db.bo.AnswerItemBo;
import com.shy.db.bo.QuestionnaireExportBo;
import com.shy.db.bo.QuestionnaireSearchBo;
import com.shy.db.bo.StatQuestionExportBo;
import com.shy.db.bo.listener.QuestionnaireImportListener;
import com.shy.db.dao.*;
import com.shy.db.entity.*;
import com.shy.db.enums.ExaminationQuestionType;
import com.shy.db.enums.QuestionnaireTypeEnum;
import com.shy.db.service.*;
import com.shy.db.util.ZPExample;
import com.shy.db.vo.*;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.util.CollectionUtils;
import org.springframework.web.multipart.MultipartFile;
import tk.mybatis.mapper.entity.Example;
import javax.annotation.Resource;
import java.io.IOException;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2020/8/20
 */
@Service
public class QuestionnaireServiceImpl implements QuestionnaireService, SortDragEnable {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(QuestionnaireServiceImpl.class);
    public static final String VOTE_ITEMS = "voteItems";
    public static final String TOTAL_VOTING = "totalVoting";
    public static final String VOTE_PEOPLES = "votePeoples";
    @Autowired
    private TkQuestionnaireMapper questionnaireMapper;
    @Autowired
    private TkQuestionnaireQuestionsMapper questionsMapper;
    @Autowired
    private XhyQuestionnaireAnswerMapper answerMapper;
    @Autowired
    private TkQuestionnaireOptionsMapper optionsMapper;
    @Autowired
    private ZpQuestionnaireVoteMapper voteMapper;
    @Resource
    private ZpQuestionnaireCommitRecordMapper commitRecordMapper;
    @Autowired
    private LoginService loginService;
    @Autowired
    private UserPointAutoGrantService userPointAutoGrantService;
    @Autowired
    private UserService userService;
    @Autowired
    private MemberUserService memberUserService;
    @Autowired
    private RedisUtil redisUtil;
    @Resource
    private FormService formService;
    @Resource
    private ListColumnConfigService listColumnConfigService;
    @Resource
    private COSClientUtils cosClientUtils;
    @Resource
    private UserPointService userPointService;
    @Resource
    private XhyQuestionnaireUserMapper questionnaireUserMapper;
    @Autowired
    private TransactionTemplate transactionTemplate;
    @Resource
    private com.shy.db.spi.attend.UserAttendWriteSpi userAttendWriteSpi;
    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @Override
    public Map<String, Object> getList(int shId, Integer publishStatus, String title, Integer type, Boolean isForWx, int page, int rows) {
        List<TkQuestionnaire> list = selectQuestionnaireList(shId, publishStatus, title, null, type, page, rows, isForWx, false);
        Map<String, Object> map = new HashMap<>();
        map.put("count", ((int) PageInfo.of(list).getTotal()));
        map.put("list", list);
        return map;
    }

    @Override
    public List<TkQuestionnaire> selectQuestionnaireList(int shId, Integer publishStatus, String title, Date publishTime, Integer type, int page, int rows, boolean isForWx, boolean isForImport) {
        PageHelper.startPage(page, rows);
        ZPExample example = new ZPExample(TkQuestionnaire.class);
        Example.Criteria criteria = example.or().andEqualTo("shId", shId).andEqualTo("type", type).andEqualTo("deleted", 0);
        if (publishStatus != null) {
            criteria.andEqualTo("publishStatus", publishStatus);
        }
        if (title != null) {
            criteria.andLike("title", "%" + title + "%");
        }
        if (publishTime != null) {
            criteria.andLessThanOrEqualTo("publishTime", publishTime);
        }
        if (isForWx && (type == 0 || type == 4 || type == 7)) {
            // 微信小程序 需要过滤 问卷或信息收集过期的记录
            example.and().andIsNull("endTime").orGreaterThanOrEqualTo("endTime", new Date());
        }
        // 给原来的排序增加新的规则
        String orderStr = "publish_status desc, create_time desc";
        if (type == 0 || type == 2 || type == 4 || type == 7) {
            // 如果是问卷 投票 或者信息收集 排序先按发布时间
            orderStr = "publish_time desc, " + orderStr;
        }
        example.setOrderByClause(orderStr);
        //获取结果
        List<TkQuestionnaire> tkQuestionnaires = questionnaireMapper.selectByExample(example);
        //如果是导入的列表，需要过滤掉有无法支持上传的必填字段的问卷
        if (CollUtil.isNotEmpty(tkQuestionnaires) && isForImport) {
            filterImportQuestionnaire(tkQuestionnaires, shId);
        }
        return tkQuestionnaires;
    }

    /**
     * 过滤掉有无法支持上传的必填字段的问卷
     */
    private void filterImportQuestionnaire(List<TkQuestionnaire> tkQuestionnaires, Integer shId) {
        if (CollUtil.isNotEmpty(tkQuestionnaires)) {
            List<Long> formIds = tkQuestionnaires.stream().map(TkQuestionnaire::getFormId).filter(id -> id != null && id != 0).distinct().collect(Collectors.toList());
            if (CollUtil.isNotEmpty(formIds)) {
                List<XhyFormField> allFields = formService.getFieldsByFormIds(shId, formIds, false);
                Map<Long, List<XhyFormField>> formIdToFields = allFields.stream().collect(Collectors.groupingBy(XhyFormField::getFormId));
                tkQuestionnaires.removeIf(questionnaire -> {
                    Long formId = questionnaire.getFormId();
                    if (formId == null || formId == 0) {
                        return false;
                    }
                    List<XhyFormField> fields = formIdToFields.get(formId);
                    if (CollUtil.isEmpty(fields)) {
                        return false;
                    }
                    return fields.stream().anyMatch(field -> FormFieldTypeEnum.needHyperlink(field.getParamType()) && Boolean.TRUE.equals(field.getRequired()));
                });
            }
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int deleteLogic(int id, int shId) {
        TkQuestionnaire dbQuestionnaire = questionnaireMapper.selectByPrimaryKeyWithTenant(id, shId);
        if (dbQuestionnaire == null) {
            throw new ValidateException("未找到问卷信息！");
        }
        userPointService.clearPointRelation((long) id, UserPointEnum.getByQuestionnaire(dbQuestionnaire.getType()));
        TkQuestionnaire questionnaire = new TkQuestionnaire();
        questionnaire.setDeleted(true);
        // 更新条件同时带 id 与 shId，避免校验后数据被改租户仍按主键删到别家
        ZPExample example = new ZPExample(TkQuestionnaire.class);
        example.or().andEqualTo("id", id).andEqualTo("shId", shId);
        return questionnaireMapper.updateByExampleSelective(questionnaire, example);
    }

    @Override
    public int updateQuestionnaire(TkQuestionnaire record) {
        return questionnaireMapper.updateByPrimaryKeySelective(record);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int updateQuestionnaireWithPointRuleId(TkQuestionnaire record) {
        TkQuestionnaire dbRecord = questionnaireMapper.selectByPrimaryKey(record.getId());
        normalizeCoverSetting(record, dbRecord);
        userPointService.addPointRelation(record.getPointRuleId(), record.getId().longValue(), UserPointEnum.getByQuestionnaire(record.getType()));
        int count = questionnaireMapper.updateByPrimaryKeySelective(record);
        if (record.getStartTime() != null || record.getEndTime() != null) {
            if (!Objects.equals(record.getStartTime(), dbRecord.getStartTime()) || !Objects.equals(record.getEndTime(), dbRecord.getEndTime())) {
                UserAttendSubjectTypeEnum subjectType = null;
                switch (dbRecord.getType()) {
                case 0: 
                    subjectType = UserAttendSubjectTypeEnum.QUESTIONNAIRE;
                    break;
                case 2: 
                    subjectType = UserAttendSubjectTypeEnum.VOTE;
                    break;
                case 4: 
                    subjectType = UserAttendSubjectTypeEnum.INFO_COLLECT;
                    break;
                case 6: 
                    subjectType = UserAttendSubjectTypeEnum.WORK_COMMISSION;
                    break;
                case 7: 
                    subjectType = UserAttendSubjectTypeEnum.DATA_REPORT;
                    break;
                }
                if (subjectType != null) {
                    userAttendWriteSpi.updateTime(dbRecord.getShId(), subjectType.getType(), record.getId().longValue(), record.getStartTime(), record.getEndTime());
                }
            }
        }
        return count;
    }

    /**
     * 修改问卷 信息收集 的截止时间
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateQuestionnaireEndTime(TkQuestionnaire record) {
        questionnaireMapper.updateQuestionnaireEndTime(record.getId(), record.getEndTime());
    }

    @Override
    public TkQuestionnaire getQuestionnaireDetail(Integer id) {
        return questionnaireMapper.selectByPrimaryKey(id);
    }

    @Override
    public TkQuestionnaire getQuestionnaireDetail(Integer id, Integer shId) {
        if (shId == null) {
            throw new ValidateException("shId不能为空");
        }
        TkQuestionnaire questionnaire = questionnaireMapper.selectByPrimaryKeyWithTenant(id, shId);
        if (questionnaire == null) {
            throw new ValidateException("未找到问卷信息！");
        }
        return questionnaire;
    }

    @Override
    public void assertQuestionnaireTenant(Integer questionnaireId, Integer shId) {
        getQuestionnaireDetail(questionnaireId, shId);
    }

    @Override
    public void assertQuestionTenant(Integer questionId, Integer shId) {
        if (shId == null) {
            throw new ValidateException("shId不能为空");
        }
        TkQuestionnaireQuestions question = questionsMapper.selectByPrimaryKeyWithTenant(questionId, shId);
        if (question == null) {
            throw new ValidateException("未找到题目信息！");
        }
    }

    @Override
    public void assertOptionTenant(Integer optionId, Integer shId) {
        if (shId == null) {
            throw new ValidateException("shId不能为空");
        }
        TkQuestionnaireOptions option = optionsMapper.selectByPrimaryKeyWithTenant(optionId, shId);
        if (option == null) {
            throw new ValidateException("未找到选项信息！");
        }
    }

    @Override
    public void assertCommitRecordTenant(Long recordId, Integer shId) {
        if (shId == null) {
            throw new ValidateException("shId不能为空");
        }
        ZpQuestionnaireCommitRecord record = commitRecordMapper.selectByPrimaryKeyWithTenant(recordId, shId);
        if (record == null) {
            throw new ValidateException("未找到提交记录！");
        }
    }

    @Override
    public void assertQuestionnaireUserTenant(Long id, Integer shId) {
        if (shId == null) {
            throw new ValidateException("shId不能为空");
        }
        XhyQuestionnaireUser user = questionnaireUserMapper.selectByPrimaryKeyWithTenant(id, shId);
        if (user == null) {
            throw new ValidateException("未找到指定人员记录！");
        }
    }

    @Override
    public List<TkQuestionnaire> getByIds(List<Integer> ids) {
        ZPExample example = new ZPExample(TkQuestionnaire.class);
        example.and().andIn("id", ids).andEqualTo("deleted", 0);
        return questionnaireMapper.selectByExample(example);
    }

    @Override
    public TkQuestionnaire getQuestionnaireDetailWithPointRule(Integer id) {
        TkQuestionnaire questionnaire = questionnaireMapper.selectByPrimaryKey(id);
        if (questionnaire != null) {
            //积分规则
            UserPointEnum userPointEnum = UserPointEnum.getByQuestionnaire(questionnaire.getType());
            if (userPointEnum != null) {
                XhyPointRelation pointRelation = userPointService.findBySubjectId(id.longValue(), userPointEnum.getAutoType());
                if (pointRelation != null) {
                    questionnaire.setPointRuleId(pointRelation.getPointRuleId());
                }
            }
        }
        return questionnaire;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int addQuestionnaire(TkQuestionnaire record) {
        if (record.getPublishStatus() != null && record.getPublishStatus() == 1) {
            if (null == record.getPublishTime()) {
                record.setPublishTime(new Date());
            }
        }
        SubjectEnum subjectEnum = QuestionnaireTypeEnum.getFormSubject(record.getType());
        if (subjectEnum != null) {
            Long formId;
            if (subjectEnum.equals(SubjectEnum.SUBMISSION_WORKS)) {
                formId = formService.initForm(record.getShId(), subjectEnum, record.getPageShowStyle());
            } else {
                //问卷调查创建默认第一页
                if (record.getType().equals(QuestionnaireTypeEnum.QUESTIONNAIRE.getType())) {
                    formId = formService.createFormWithPage(record.getShId(), record.getPageShowStyle(), record.getTitle());
                } else {
                    formId = formService.createForm(record.getShId(), record.getPageShowStyle(), record.getTitle());
                }
            }
            record.setFormId(formId);
        }
        normalizeCoverSetting(record, null);
        if (record.getAllowModify() == null) {
            record.setAllowModify(true);
        }
        questionnaireMapper.insertSelective(record);
        userPointService.addPointRelation(record.getPointRuleId(), record.getId().longValue(), UserPointEnum.getByQuestionnaire(record.getType()));
        return record.getId();
    }

    /**
     * 保存前归一化 cover：访客不允许开启只允许提交一次。
     */
    private void normalizeCoverSetting(TkQuestionnaire record, TkQuestionnaire dbRecord) {
        Integer partakeRole = record.getPartakeRole() != null ? record.getPartakeRole() : (dbRecord != null ? dbRecord.getPartakeRole() : null);
        if (partakeRole != null && partakeRole == 0) {
            record.setCover(false);
        }
    }

    /**
     * 是否启用只允许提交一次（cover），提交/导入时兜底校验，兼容历史脏数据。
     */
    private boolean isCoverEnabled(TkQuestionnaire questionnaire) {
        if (!Boolean.TRUE.equals(questionnaire.getCover())) {
            return false;
        }
        return questionnaire.getPartakeRole() == null || questionnaire.getPartakeRole() != 0;
    }

    /**
     * 是否允许修改/删除已提交记录。
     * 与「只允许提交一次」（cover）互不排斥；空值按允许处理，兼容历史数据。
     */
    private boolean isAllowModify(TkQuestionnaire questionnaire) {
        return !Boolean.FALSE.equals(questionnaire.getAllowModify());
    }

    @Override
    public Map<String, Object> getQuestionsList(Integer questionnaireId, Integer shId, String title, Integer page, Integer size) {
        PageHelper.startPage(page, size);
        List<TkQuestionnaireQuestions> list = selectQuestionsList(shId, questionnaireId, title);
        Map<String, Object> map = new HashMap<>();
        map.put("count", ((int) PageInfo.of(list).getTotal()));
        map.put("list", list);
        return map;
    }

    private List<TkQuestionnaireQuestions> selectQuestionsList(Integer shId, Integer questionnaireId, String title) {
        ZPExample example = new ZPExample(TkQuestionnaireQuestions.class);
        Example.Criteria criteria = example.or().andEqualTo("shId", shId).andEqualTo("questionnaireId", questionnaireId).andEqualTo("deleted", 0);
        if (StringUtils.isNotBlank(title)) {
            criteria.andLike("questionTitle", "%" + title + "%");
        }
        example.setOrderByClause("sort_order,create_time desc");
        return questionsMapper.selectByExample(example);
    }

    @Override
    public Map<String, Object> getQuestionDetail(Integer questionId, Integer shId, Integer page, Integer size) {
        TkQuestionnaireQuestions question = questionsMapper.selectByPrimaryKey(questionId);
        if (null == question) {
            throw new ValidateException("数据错误，未找到问卷题目！");
        }
        PageHelper.startPage(page, size);
        List<TkQuestionnaireOptions> list = selectOptionsList(shId, questionId, question.getCorrectOptions());
        Map<String, Object> map = new HashMap<>();
        map.put("detail", question);
        map.put("optionsList", list);
        map.put("total", (int) PageInfo.of(list).getTotal());
        return map;
    }

    private List<TkQuestionnaireOptions> selectOptionsList(Integer shId, Integer questionId, String correctOptions) {
        ZPExample example = new ZPExample(TkQuestionnaireOptions.class);
        example.or().andEqualTo("shId", shId).andEqualTo("questionId", questionId).andEqualTo("deleted", 0);
        example.setOrderByClause("sort_order");
        List<TkQuestionnaireOptions> options = optionsMapper.selectByExample(example);
        if (StringUtils.isNotBlank(correctOptions)) {
            List<String> co = Arrays.stream(correctOptions.split(",")).collect(Collectors.toList());
            options.forEach(e -> e.setCorrect(co.contains(e.getId().toString())));
        }
        return options;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int updateQuestionsAndOptions(TkQuestionnaireQuestions question) {
        Integer shId = question.getShId();
        Integer questionId = question.getId();
        int result = questionsMapper.updateByPrimaryKeySelective(question);
        List<TkQuestionnaireOptions> options = question.getList();
        List<Integer> existIds = selectOptionsIds(shId, questionId);
        if (null == options || options.isEmpty()) {
            if (!existIds.isEmpty()) {
                deleteOptionsByIds(existIds);
            }
            return result;
        }
        List<Integer> newIds = options.stream().map(TkQuestionnaireOptions::getId).filter(Objects::nonNull).collect(Collectors.toList());
        // 更新项必须是本问卷已有选项，防止夹带其他租户/其他题目的 optionId
        if (!existIds.containsAll(newIds)) {
            throw new ValidateException("选项不存在！");
        }
        List<Integer> deleteIds = existIds.stream().filter(e -> !newIds.contains(e)).collect(Collectors.toList());
        if (!deleteIds.isEmpty()) {
            deleteOptionsByIds(deleteIds);
        }
        List<TkQuestionnaireOptions> updateList = options.stream().filter(e -> e.getId() != null).collect(Collectors.toList());
        List<TkQuestionnaireOptions> addList = options.stream().filter(e -> e.getId() == null).collect(Collectors.toList());
        if (!updateList.isEmpty()) {
            // 租户与题目归属以服务端为准，避免客户端借更新把选项搬到其他租户/题目
            updateList.forEach(e -> {
                e.setShId(shId);
                e.setQuestionId(questionId);
            });
            optionsMapper.batchUpdateSelective(updateList);
        }
        addList.forEach(e -> {
            e.setShId(shId);
            e.setQuestionId(questionId);
            optionsMapper.insertSelective(e);
        });
        TkQuestionnaire questionnaire = questionnaireMapper.selectByPrimaryKey(question.getQuestionnaireId());
        if (questionnaire.getType() == 1) {
            setCorrectOptions(question);
        }
        return result;
    }

    private void deleteOptionsByIds(List<Integer> optionIds) {
        ZPExample example = new ZPExample(TkQuestionnaireOptions.class);
        example.or().andIn("id", optionIds);
        TkQuestionnaireOptions record = new TkQuestionnaireOptions();
        record.setDeleted(1);
        optionsMapper.updateByExampleSelective(record, example);
    }

    private List<Integer> selectOptionsIds(Integer shId, Integer questionId) {
        ZPExample example = new ZPExample(TkQuestionnaireOptions.class);
        example.or().andEqualTo("shId", shId).andEqualTo("questionId", questionId).andEqualTo("deleted", 0);
        example.selectProperties("id");
        List<TkQuestionnaireOptions> list = optionsMapper.selectByExample(example);
        if (list == null || list.isEmpty()) {
            return Lists.newArrayList();
        }
        return list.stream().map(TkQuestionnaireOptions::getId).collect(Collectors.toList());
    }

    @Override
    public int publish(TkQuestionnaire questionnaire) {
        // 只能发布一个，没有题目不能发布
        if (questionnaire.getPublishStatus() == 1) {
            TkQuestionnaire exist = questionnaireMapper.selectByPrimaryKey(questionnaire.getId());
            int questionsCount = getQuestionsCountByQuestionnaireId(exist);
            if (questionsCount < 1) {
                if (exist.getType() != QuestionnaireTypeEnum.SUBMISSION_WORKS.getType()) {
                    throw new ValidateException("发布前，请先完善表单！");
                }
            }
        }
        if (questionnaire.getPublishStatus() == 1 && null == questionnaire.getPublishTime()) {
            Date date = new Date();
            questionnaire.setPublishTime(date);
        }
        return questionnaireMapper.updateByPrimaryKeySelective(questionnaire);
    }

    private int getQuestionsCountByQuestionnaireId(TkQuestionnaire questionnaire) {
        //动态表单
        if (questionnaire.getFormId() != null && questionnaire.getFormId() > 0) {
            List<XhyFormField> questions = formService.getFields(questionnaire.getShId(), questionnaire.getFormId(), true);
            return questions != null ? questions.size() : 0;
        }
        //mysql
        ZPExample example = new ZPExample(TkQuestionnaireQuestions.class);
        example.or().andEqualTo("questionnaireId", questionnaire.getId()).andEqualTo("deleted", 0);
        return questionsMapper.selectCountByExample(example);
    }

    @Override
    public List<ZpQuestionnaireQuestionsDeatil> getListForPreview(Integer id, Integer shId) {
        return questionsMapper.selectQuestionList(shId, id);
    }

    @Override
    public Map<String, Object> getAnswerUserListV2(QuestionnaireSearchBo searchBo) {
        Integer shId = searchBo.getShId();
        Integer questionnaireId = searchBo.getQuestionnaireId();
        TkQuestionnaire questionnaire = questionnaireMapper.selectByPrimaryKey(questionnaireId);
        List<Long> userIds = new ArrayList<>();
        if (CommonUtil.isNotBlank(searchBo.getSearchVal())) {
            userIds = userService.getIdsByUsernameOrCompanyName(shId, searchBo.getSearchVal());
            if (userIds.isEmpty()) {
                return null;
            }
        }
        //查询动态表单参数
        List<Long> recordIds = new ArrayList<>();
        if (CollUtil.isNotEmpty(searchBo.getSearchCondition())) {
            try {
                recordIds = formService.searchRecord(searchBo.getShId(), questionnaire.getFormId(), searchBo.getSearchCondition(), true);
            } catch (Exception e) {
                return null;
            }
        }
        PageHelper.startPage(searchBo.getPage(), searchBo.getSize());
        List<ZpQuestionnaireCommitRecord> commitRecords = getCommitRecordByQuestionnaireId(shId, questionnaireId, userIds, recordIds, searchBo.getStartTime(), searchBo.getEndTime());
        List<QuestionnaireCommitRecordVo> list = commitRecords.stream().map(e -> {
            QuestionnaireCommitRecordVo item = new QuestionnaireCommitRecordVo();
            BeanUtils.copyProperties(e, item);
            item.setRecordId(e.getId());
            return item;
        }).collect(Collectors.toList());
        memberUserService.disposeJobName(shId, list);
        //填充表单信息
        formService.setListColumnFormAnswers(searchBo.getShId(), questionnaire.getFormId(), list, false);
        Map<String, Object> map = new HashMap<>();
        map.put("count", ((int) PageInfo.of(commitRecords).getTotal()));
        map.put("list", list);
        return map;
    }

    /**
     * 根据条件查询问卷提交记录
     * @param searchBo
     * @return
     */
    @Override
    public List<ZpQuestionnaireCommitRecord> getCommitRecordBySearchBo(QuestionnaireSearchBo searchBo) {
        Integer shId = searchBo.getShId();
        Integer questionnaireId = searchBo.getQuestionnaireId();
        //获取问卷详情
        TkQuestionnaire questionnaire = questionnaireMapper.selectByPrimaryKey(questionnaireId);
        //根据搜索条件 筛选提交用户
        List<Long> userIds = new ArrayList<>();
        if (CommonUtil.isNotBlank(searchBo.getSearchVal())) {
            userIds = userService.getIdsByUsernameOrCompanyName(shId, searchBo.getSearchVal());
            if (userIds.isEmpty()) {
                return null;
            }
        }
        //查询动态表单参数
        List<Long> recordIds = new ArrayList<>();
        if (CollUtil.isNotEmpty(searchBo.getSearchCondition())) {
            try {
                recordIds = formService.searchRecord(searchBo.getShId(), questionnaire.getFormId(), searchBo.getSearchCondition(), true);
            } catch (Exception e) {
                return null;
            }
        }
        if (searchBo.getPage() != null && searchBo.getSize() != null) {
            PageHelper.startPage(searchBo.getPage(), searchBo.getSize());
        }
        //查询问卷提交记录
        List<ZpQuestionnaireCommitRecord> commitRecords = getCommitRecordByQuestionnaireId(shId, questionnaireId, userIds, recordIds, searchBo.getStartTime(), searchBo.getEndTime());
        for (ZpQuestionnaireCommitRecord commitRecord : commitRecords) {
            commitRecord.setFormId(questionnaire.getFormId());
        }
        return commitRecords;
    }

    /**
     * 导出参与记录（带条件）
     * @return
     */
    @Override
    public String exportCommitRecordWithSearch(QuestionnaireSearchBo searchBo, Long taskId) {
        List<ZpQuestionnaireCommitRecord> commitRecords = getCommitRecordBySearchBo(searchBo);
        if (CollectionUtils.isEmpty(commitRecords)) {
            return null;
        }
        List<Long> recordIds = commitRecords.stream().map(ZpQuestionnaireCommitRecord::getId).collect(Collectors.toList());
        TkQuestionnaire questionnaire = questionnaireMapper.selectByPrimaryKey(searchBo.getQuestionnaireId());
        FormExportDto formExportDto = FormExportDto.builder().shId(searchBo.getShId()).questionnaireId(searchBo.getQuestionnaireId()).formId(questionnaire != null ? questionnaire.getFormId() : null).recordIds(recordIds).columnIds(searchBo.getColumnIds()).exportTitle(searchBo.getExportTitle()).needAttachments(searchBo.getNeedAttachments()).taskId(taskId).build();
        return exportCommitRecordByColumn(formExportDto);
    }

    @Override
    public String exportCommitRecordByColumn(FormExportDto formExportDto) {
        Integer shId = formExportDto.getShId();
        Integer questionnaireId = formExportDto.getQuestionnaireId();
        AssertUtils.error(questionnaireId == null, "questionnaireId不能为空！");
        TkQuestionnaire questionnaire = questionnaireMapper.selectByPrimaryKey(questionnaireId);
        AssertUtils.error(questionnaire == null, "问卷不存在，请检查提交信息！");
        Long formId = formExportDto.getFormId() != null ? formExportDto.getFormId() : questionnaire.getFormId();
        List<Long> recordIds = formExportDto.getRecordIds();
        if (CollUtil.isEmpty(recordIds)) {
            List<ZpQuestionnaireCommitRecord> allRecords = getCommitRecordByQuestionnaireId(shId, questionnaireId, null, null, null, null);
            if (CollUtil.isEmpty(allRecords)) {
                throw new ValidateException("暂无数据！");
            }
            recordIds = allRecords.stream().map(ZpQuestionnaireCommitRecord::getId).collect(Collectors.toList());
        }
        Integer listType = getListTypeByQuestionnaireType(questionnaire.getType());
        List<XhyListColumnConfig> columnConfigs = listColumnConfigService.getListColumns(shId, 1, listType, questionnaireId.longValue());
        if (CollUtil.isNotEmpty(formExportDto.getColumnIds())) {
            Map<Long, XhyListColumnConfig> colMap = columnConfigs.stream().collect(Collectors.toMap(XhyListColumnConfig::getFieldId, e -> e, (a, b) -> a));
            columnConfigs = formExportDto.getColumnIds().stream().map(colMap::get).filter(Objects::nonNull).collect(Collectors.toList());
        } else {
            columnConfigs = columnConfigs.stream().filter(e -> Boolean.TRUE.equals(e.getShow())).collect(Collectors.toList());
        }
        if (CollUtil.isEmpty(columnConfigs)) {
            throw new ValidateException("导出表头不能为空！");
        }
        List<FormFieldBo> showColumns = columnConfigs.stream().filter(config -> config != null && Boolean.TRUE.equals(config.getShow())).map(XhyListColumnConfig::trans2Field).collect(Collectors.toList());
        if (CollUtil.isEmpty(showColumns)) {
            throw new ValidateException("导出表头不能为空！");
        }
        List<ZpQuestionnaireCommitRecord> commitRecords = getCommitRecordByIds(shId, recordIds);
        if (CollUtil.isEmpty(commitRecords)) {
            throw new ValidateException("暂无数据！");
        }
        Map<Long, ZpQuestionnaireCommitRecord> recordMap = commitRecords.stream().collect(Collectors.toMap(ZpQuestionnaireCommitRecord::getId, e -> e, (a, b) -> a));
        List<QuestionnaireCommitRecordVo> recordVoList = recordIds.stream().map(recordMap::get).filter(Objects::nonNull).map(record -> {
            QuestionnaireCommitRecordVo recordVo = new QuestionnaireCommitRecordVo();
            BeanUtils.copyProperties(record, recordVo);
            recordVo.setRecordId(record.getId());
            return recordVo;
        }).collect(Collectors.toList());
        memberUserService.disposeJobName(shId, recordVoList);
        // 提交时间优先取 commit record 的 createTime，避免重复提交时仍用表单答案时间
        Map<Long, ExportMetaDto> commitDateMap = formExportDto.getRecordExportMetaMap();
        if (CollUtil.isEmpty(commitDateMap)) {
            commitDateMap = buildCommitDateMap(commitRecords);
        }
        Map<Long, ExportMetaDto> finalCommitDateMap = commitDateMap;
        List<QuestionnaireCommitExportBo> exportBos = recordVoList.stream().map(vo -> buildCommitExportBo(vo, finalCommitDateMap)).collect(Collectors.toList());
        FormExportDto exportDto = FormExportDto.builder().shId(shId).formId(formId).recordIds(recordIds).columnConfigs(showColumns).bizProps(exportBos).exportTitle(formExportDto.getExportTitle()).needAttachments(formExportDto.isNeedAttachments()).needCommitInfo(false).needSerialNo(true).isUpdateAttachmentSize(true).taskId(formExportDto.getTaskId()).build();
        return formService.exportByColumn(exportDto);
    }

    private Map<Long, ExportMetaDto> buildCommitDateMap(List<ZpQuestionnaireCommitRecord> commitRecords) {
        return commitRecords.stream().collect(Collectors.toMap(ZpQuestionnaireCommitRecord::getId, e -> {
            ExportMetaDto dto = new ExportMetaDto();
            dto.setSubmitTime(e.getCreateTime());
            return dto;
        }, (a, b) -> a));
    }

    private QuestionnaireCommitExportBo buildCommitExportBo(QuestionnaireCommitRecordVo recordVo, Map<Long, ExportMetaDto> commitDateMap) {
        QuestionnaireCommitExportBo exportBo = new QuestionnaireCommitExportBo();
        exportBo.setId(recordVo.getRecordId());
        /*exportBo.setUsername(recordVo.getUsername());
        exportBo.setCompanyName(recordVo.getCompanyName());
        exportBo.setMemberName(recordVo.getMemberName());
        exportBo.setJobName(recordVo.getJobName());
        exportBo.setMobile(recordVo.getMobile());
        exportBo.setIdCard("");*/
        Date submitTime = recordVo.getCreateTime();
        if (CollUtil.isNotEmpty(commitDateMap)) {
            Date declareTime = commitDateMap.getOrDefault(recordVo.getRecordId(), new ExportMetaDto()).getSubmitTime();
            if (declareTime != null) {
                submitTime = declareTime;
            }
        }
        if (submitTime != null) {
            exportBo.setCreateTime(DateUtil.format(submitTime, DatePattern.NORM_DATETIME_PATTERN));
        }
        exportBo.setTimeUsed(recordVo.getTimeUsedFormat());
        return exportBo;
    }

    /**
     * 校验前端传入的答题用时：负数或超过 30 天视为无效
     */
    private Integer sanitizeTimeUsed(Integer timeUsed) {
        if (timeUsed == null || timeUsed < 0 || timeUsed > 30 * 24 * 3600) {
            return null;
        }
        return timeUsed;
    }

    private boolean shouldTrackFillTime(TkQuestionnaire questionnaire) {
        return Objects.equals(questionnaire.getType(), QuestionnaireTypeEnum.QUESTIONNAIRE.getType());
    }

    private Integer getListTypeByQuestionnaireType(Integer questionnaireType) {
        if (Objects.equals(questionnaireType, QuestionnaireTypeEnum.INFO_COLLECT.getType())) {
            return ListColumnTypeEnum.COLLECT_INFO.getType();
        }
        if (Objects.equals(questionnaireType, QuestionnaireTypeEnum.DATA_REPORT.getType())) {
            return ListColumnTypeEnum.DATA_REPORT.getType();
        }
        return ListColumnTypeEnum.QUESTIONNAIRE.getType();
    }

    @Override
    public List<QuestionnaireUserVo> getNotCommit(QuestionnaireSearchBo searchBo) {
        //查询动态表单参数
        Integer shId = searchBo.getShId();
        Integer questionnaireId = searchBo.getQuestionnaireId();
        TkQuestionnaire questionnaire = questionnaireMapper.selectByPrimaryKey(questionnaireId);
        List<Long> recordIds = new ArrayList<>();
        boolean hasRecord = true;
        if (CollUtil.isNotEmpty(searchBo.getSearchCondition())) {
            try {
                recordIds = formService.searchRecord(questionnaire.getShId(), questionnaire.getFormId(), searchBo.getSearchCondition(), true);
            } catch (Exception e) {
                hasRecord = false;
            }
        }
        //根据指定人员配置检查未上报人员
        List<QuestionnaireUserVo> notCommitList = null;
        List<QuestionnaireUserVo> userList = questionnaireUserMapper.selectQuestionnaireUserList(shId, questionnaireId);
        if (CollUtil.isNotEmpty(userList)) {
            List<ZpQuestionnaireCommitRecord> allCommitRecords = hasRecord ? getCommitRecordByQuestionnaireId(shId, questionnaireId, null, recordIds, null, null) : new ArrayList<>();
            List<Long> allUserIds = allCommitRecords.stream().map(ZpQuestionnaireCommitRecord::getUserId).collect(Collectors.toList());
            notCommitList = userList.stream().filter(e -> !allUserIds.contains(e.getUserId())).collect(Collectors.toList());
        }
        return notCommitList;
    }

    /**
     * 获取最新一条提交记录
     * @return
     */
    public QuestionnaireCommitRecordVo getLatestCommit(QuestionnaireSearchBo searchBo) {
        Integer questionnaireId = searchBo.getQuestionnaireId();
        Long userId = searchBo.getUserId();
        TkQuestionnaire questionnaire = questionnaireMapper.selectByPrimaryKey(questionnaireId);
        Integer shId = questionnaire.getShId();
        ZpQuestionnaireCommitRecord commitRecord;
        //是否指定时间字段
        Long fieldId = searchBo.getFieldId();
        if (fieldId != null) {
            //根据指定的时间字段获取最新记录
            commitRecord = commitRecordMapper.getLatestCommitByField(shId, questionnaireId, userId, fieldId);
        } else {
            //根据用户id和问卷id查询最新的问卷提交记录
            commitRecord = getLatestCommit(shId, questionnaireId, userId);
        }
        if (commitRecord == null) {
            return null;
        }
        XhyUser user = userService.getById(userId);
        //添加用户信息
        QuestionnaireCommitRecordVo recordVo = new QuestionnaireCommitRecordVo();
        BeanUtils.copyProperties(user, recordVo);
        recordVo.setCreateTime(commitRecord.getCreateTime());
        recordVo.setRecordId(commitRecord.getId());
        recordVo.setUserId(user.getId());
        //填充职务信息
        List<QuestionnaireCommitRecordVo> list = Collections.singletonList(recordVo);
        memberUserService.disposeJobName(shId, list);
        //填充表单信息
        List<FormPageBo> pagesWithAnswer = formService.getPagesWithAnswer(shId, questionnaire.getFormId(), commitRecord.getId(), false);
        if (CollUtil.isNotEmpty(pagesWithAnswer)) {
            recordVo.setPageFieldAnswers(pagesWithAnswer.get(0).getPageFieldAnswers());
        }
        return recordVo;
    }

    public ZpQuestionnaireCommitRecord getLatestCommit(Integer shId, Integer questionnaireId, Long userId) {
        ZPExample example = new ZPExample(ZpQuestionnaireCommitRecord.class);
        example.and().andEqualTo("shId", shId).andEqualTo("questionnaireId", questionnaireId).andEqualTo("userId", userId).andEqualTo("deleted", 0);
        example.setOrderByClause("create_time desc");
        return commitRecordMapper.selectByExampleLimitOne(example);
    }

    @Override
    public String exportNotCommit(QuestionnaireSearchBo searchBo) {
        List<QuestionnaireUserVo> list = getNotCommit(searchBo);
        byte[] bytes = ExcelUtils.writeExcel(list, "未上报用户导出", null, QuestionnaireUserVo.class);
        return cosClientUtils.uploadFile(bytes, searchBo.getShId(), "未上报用户导出", CosFilePathEnum.EXCEL, FileSuffixEnum.XLSX);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void importAnswer(Integer questionnaireId, Long userId, Long memberId, MultipartFile file, boolean isAdminOpt) throws IOException {
        String lockKey = Constants.FILE_IMPORT_LOCK + userId;
        if (!redisUtil.tryLock(lockKey, 10 * 60 * 1000)) {
            throw new ValidateException("系统处理中，请勿重复提交！");
        }
        try {
            TkQuestionnaire questionnaire = questionnaireMapper.selectByPrimaryKey(questionnaireId);
            if (questionnaire == null) {
                // 问卷不存在
                throw new ValidateException("未找到记录!");
            }
            if (questionnaire.getPartakeRole() != null && questionnaire.getPartakeRole() == 1) {
                AssertUtils.error(memberId == 0, "无提交权限");
            }
            //校验指定人员
            checkCommitUser(userId, questionnaire);
            if ((questionnaire.getEndTime() != null && new Date().after(questionnaire.getEndTime())) || !isAdminOpt && questionnaire.getPublishStatus() == 0) {
                throw new ValidateException("表单已过期，无法提交");
            }
            List<XhyFormAnswer> formAnswers = formService.importAnswerByFile(questionnaire.getShId(), questionnaire.getFormId(), file.getInputStream(), userId);
            if (formAnswers.isEmpty()) {
                throw new BizException("未检测到数据");
            }
            if (isCoverEnabled(questionnaire)) {
                // 只允许提交一次 + 不允许修改：已提交后禁止覆盖（与普通提交一致）
                if (userId != null && userId > 0) {
                    ZpQuestionnaireCommitRecord exist = getRecordByUserId(questionnaire.getShId(), userId, questionnaire.getId());
                    if (exist != null) {
                        AssertUtils.error(!isAllowModify(questionnaire), "该问卷不允许修改已提交记录");
                    }
                }
                deleteRecordsAndAnswers(userId, questionnaire);
            }
            //字段唯一性校验
            formAnswers.forEach(e -> {
                boolean pass = formService.checkUniqueField(questionnaire.getShId(), questionnaire.getFormId(), userId, e.getAnswers(), null);
                AssertUtils.error(!pass, "您已提交，请勿重复提交");
            });
            List<ZpQuestionnaireCommitRecord> recordList = formAnswers.stream().collect(Collectors.groupingBy(XhyFormAnswer::getRecordId)).keySet().stream().map(e -> {
                ZpQuestionnaireCommitRecord record = new ZpQuestionnaireCommitRecord();
                record.setId(e);
                record.setShId(questionnaire.getShId());
                record.setQuestionnaireId(questionnaireId);
                record.setCreateTime(new Date());
                record.setUpdateTime(new Date());
                record.setUserId(userId);
                return record;
            }).collect(Collectors.toList());
            commitRecordMapper.batchInsertSelectiveWithoutGeneratedKeys(recordList);
            addAttendAndPoint(userId, memberId, questionnaire, questionnaire.getShId(), isCoverEnabled(questionnaire));
        } finally {
            redisUtil.del(lockKey);
        }
    }

    /**
     * 提交问卷/导入成功后：同步「我的参与」与积分。
     *
     * @param mergeIfExistingParticipation true 表示覆盖再次提交或导入覆盖等场景，应在已有参与记录时更新而非再插一条（由 {@link com.shy.db.spi.attend.UserAttendWriteSpi#upsertParticipationAttend} 内判断新增/更新）
     */
    private void addAttendAndPoint(Long userId, Long memberId, TkQuestionnaire questionnaire, Integer shId, boolean mergeIfExistingParticipation) {
        QuestionnaireTypeEnum typeEnum = QuestionnaireTypeEnum.getByType(questionnaire.getType());
        if (typeEnum != null) {
            addAttendAfterCommit(userId, questionnaire, mergeIfExistingParticipation);
        }
        if (questionnaire.getType() != QuestionnaireTypeEnum.SUBMISSION_WORKS.getType()) {
            addPointQuestionnaire(shId, questionnaire, memberId, userId, questionnaire.getId(), questionnaire.getType() == 0 ? UserPointEnum.QUESTIONNAIRE_ACTIVE : (questionnaire.getType() == 4 ? UserPointEnum.COLLECT_INFO_ACTIVE : UserPointEnum.DATA_REPORT));
        }
    }

    /**
     * 问卷提交同步「我的参与」：类型映射与过滤在问卷域完成，落库经 spi 契约（与装配层原 addOrUpdateParticipationAfterQuestionnaireCommit 语义一致）。
     */
    private void addAttendAfterCommit(Long userId, TkQuestionnaire questionnaire, boolean mergeIfExisting) {
        if (questionnaire == null || userId == null || userId == 0) {
            return;
        }
        QuestionnaireTypeEnum typeEnum = QuestionnaireTypeEnum.getByType(questionnaire.getType());
        if (typeEnum == null) {
            return;
        }
        // 仅问卷调查/信息收集/数据上报/问卷投票产生「我的参与」；作品征集与问卷考试不产生
        switch (typeEnum) {
        case QUESTIONNAIRE: 
        case INFO_COLLECT: 
        case DATA_REPORT: 
        case VOTE: 
            break;
        default: 
            return;
        }
        userAttendWriteSpi.upsertParticipationAttend(questionnaire.getShId(), userId, typeEnum.getAttendSubjectTypeEnum().getType(), questionnaire.getId().longValue(), questionnaire.getStartTime(), questionnaire.getEndTime(), mergeIfExisting);
    }

    @Override
    public String getImportTemplate(Integer questionnaireId) {
        TkQuestionnaire questionnaire = questionnaireMapper.selectByPrimaryKey(questionnaireId);
        AssertUtils.error(questionnaire == null, "未找到表单信息！");
        return formService.getImportExcelTemplate(questionnaire.getShId(), Collections.singletonList(questionnaire.getFormId()), questionnaire.getTitle(), Collections.emptyList(), true);
    }

    private void checkCommitUser(Long userId, TkQuestionnaire questionnaire) {
        //数据上报校验
        if (questionnaire.getType() == QuestionnaireTypeEnum.DATA_REPORT.getType()) {
            List<XhyQuestionnaireUser> questionnaireUsers = getQuestionnaireUsers(questionnaire.getShId(), questionnaire.getId(), null);
            if (CollUtil.isNotEmpty(questionnaireUsers)) {
                List<XhyQuestionnaireUser> list = questionnaireUsers.stream().filter(e -> Objects.equals(e.getUserId(), userId)).collect(Collectors.toList());
                AssertUtils.error(CollUtil.isEmpty(list), "您没有权限提交，请联系秘书处！");
            }
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteQuestion(Integer shId, Integer id) {
        TkQuestionnaireQuestions questions = questionsMapper.selectByPrimaryKeyWithTenant(id, shId);
        if (questions == null) {
            throw new ValidateException("未找到题目信息！");
        }
        //被关联跳转的题目无法删除
        List<Integer> jqIds = getJumpedQuestionIds(null, questions.getQuestionnaireId(), shId);
        if (jqIds.contains(id)) {
            throw new ValidateException("题目被关联跳转，无法删除！");
        }
        TkQuestionnaire questionnaire = questionnaireMapper.selectByPrimaryKeyWithTenant(questions.getQuestionnaireId(), shId);
        //删除题目
        questionsMapper.logicDeleteById(id);
        //删除题目选项
        deleteOptionsByQuestionId(shId, id);
        //维护排序号
        questionsMapper.updateQuestionSortByDelete(questionnaire.getId(), questions.getSortOrder());
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void batchDeleteQuestion(Integer shId, List<Integer> delIds, Integer questionnaireId) {
        //被关联跳转的题目无法删除
        List<Integer> jqIds = getJumpedQuestionIds(null, questionnaireId, shId);
        //筛选出能删除和不能删除的题目
        Map<Boolean, List<Integer>> delMap = delIds.stream().collect(Collectors.groupingBy(jqIds::contains));
        List<Integer> canDelIds = delMap.get(false);
        if (CollUtil.isNotEmpty(canDelIds)) {
            // 先按 shId + questionnaireId 校验所有待删题目，防止夹带他租户题目 id
            ZPExample questionExample = new ZPExample(TkQuestionnaireQuestions.class);
            questionExample.or().andIn("id", canDelIds).andEqualTo("shId", shId).andEqualTo("questionnaireId", questionnaireId);
            List<TkQuestionnaireQuestions> validQuestions = questionsMapper.selectByExample(questionExample);
            if (validQuestions.size() != canDelIds.size()) {
                throw new ValidateException("存在无效题目，请刷新后重试！");
            }
            //删除题目
            questionsMapper.batchLogicDeleteByIds(canDelIds.toArray());
            //删除题目选项
            batchDeleteOptionsByQuestionIds(shId, canDelIds);
        }
        //维护排序号
        //questionsMapper.updateQuestionSortByDelete(questionnaire.getId(), questions.getSortOrder());
        List<Integer> cantDelIds = delMap.get(true);
        if (CollUtil.isNotEmpty(cantDelIds)) {
            throw new ValidateException(cantDelIds.size() + "个题目被关联跳转无法删除！");
        }
    }

    private void deleteOptionsByQuestionId(Integer shId, Integer id) {
        ZPExample example = new ZPExample(TkQuestionnaireOptions.class);
        example.or().andEqualTo("shId", shId).andEqualTo("questionId", id);
        TkQuestionnaireOptions record = new TkQuestionnaireOptions();
        record.setDeleted(1);
        optionsMapper.updateByExampleSelective(record, example);
    }

    private void batchDeleteOptionsByQuestionIds(Integer shId, List<Integer> ids) {
        ZPExample example = new ZPExample(TkQuestionnaireOptions.class);
        example.or().andEqualTo("shId", shId).andIn("questionId", ids);
        TkQuestionnaireOptions record = new TkQuestionnaireOptions();
        record.setDeleted(1);
        optionsMapper.updateByExampleSelective(record, example);
    }

    public List<TkQuestionnaireQuestions> getQuestionIdsByQuestionnaireId(Integer questionnaireId, Integer shId) {
        ZPExample example = new ZPExample(TkQuestionnaireQuestions.class);
        example.or().andEqualTo("questionnaireId", questionnaireId).andEqualTo("shId", shId).andEqualTo("deleted", 0);
        example.selectProperties("questionTitle", "id", "questionType");
        example.setOrderByClause("sort_order");
        return questionsMapper.selectByExample(example);
    }

    public List<TkQuestionnaireOptions> getOptionsByQuestionIds(List<Integer> list, Integer shId) {
        if (list.isEmpty()) {
            return new ArrayList<>();
        }
        ZPExample example = new ZPExample(TkQuestionnaireOptions.class);
        example.or().andEqualTo("shId", shId).andEqualTo("deleted", 0).andIn("questionId", list);
        return optionsMapper.selectByExample(example);
    }

    // 批量添加题目及选项，新增选项填空类型
    @Transactional(rollbackFor = Exception.class)
    @Override
    public int addQuestionsAndOptionsList(TkQuestionnaireQuestions question) {
        Integer shId = question.getShId();
        TkQuestionnaire questionnaire = questionnaireMapper.selectByPrimaryKey(question.getQuestionnaireId());
        question.setSortOrder(getQuestionMaxSort(question.getQuestionnaireId()) + 1);
        // 添加问题
        questionsMapper.insertSelective(question);
        Integer questionId = question.getId();
        if (null == questionId) {
            throw new ValidateException("问题选项添加失败！");
        }
        if (question.getList() == null) {
            return 1;
        }
        question.getList().forEach(e -> {
            e.setShId(shId);
            e.setQuestionId(questionId);
            optionsMapper.insertSelective(e);
        });
        if (questionnaire.getType() == 1) {
            setCorrectOptions(question);
        }
        return 1;
    }

    private Integer getQuestionMaxSort(Integer questionnaireId) {
        return questionsMapper.getMaxSort(questionnaireId);
    }

    private void setCorrectOptions(TkQuestionnaireQuestions question) {
        if (question.isSelectQuestion()) {
            String correctOptions = question.getList().stream().filter(e -> e.getCorrect() != null && e.getCorrect()).map(TkQuestionnaireOptions::getId).sorted(Integer::compareTo).map(String::valueOf).collect(Collectors.joining(","));
            if (StringUtils.isBlank(correctOptions)) {
                throw new ValidateException("请设置好正确答案！");
            }
            question.setCorrectOptions(correctOptions);
        }
        questionsMapper.updateByPrimaryKeySelective(question);
    }

    public List<ZpQuestionnaireCommitRecord> getCommitRecordByQuestionnaireId(Integer shId, Integer questionnaireId, List<Long> userIds, List<Long> recordIds, Date startTime, Date endTime) {
        ZPExample example = new ZPExample(ZpQuestionnaireCommitRecord.class);
        Example.Criteria criteria = example.and().andEqualTo("shId", shId).andEqualTo("questionnaireId", questionnaireId).andEqualTo("deleted", 0);
        if (CollUtil.isNotEmpty(userIds)) {
            criteria.andIn("userId", userIds);
        }
        if (CollUtil.isNotEmpty(recordIds)) {
            criteria.andIn("id", recordIds);
        }
        if (startTime != null && endTime != null) {
            criteria.andBetween("createTime", startTime, endTime);
        }
        example.setOrderByClause("create_time desc");
        return commitRecordMapper.selectByExample(example);
    }

    @Override
    public List<TkQuestionnaireQuestions> getQuestionList(Integer shId, Integer questionnaireId, boolean needOptions, Integer sortType) {
        ZPExample example = new ZPExample(TkQuestionnaireQuestions.class);
        example.or().andEqualTo("shId", shId).andEqualTo("questionnaireId", questionnaireId).andEqualTo("deleted", 0);
        example.setOrderByClause("sort_order");
        List<TkQuestionnaireQuestions> questionsList = questionsMapper.selectByExample(example);
        if (questionsList.isEmpty()) {
            return questionsList;
        }
        if (needOptions) {
            setOptions(shId, questionsList, sortType);
        }
        return questionsList;
    }

    @Override
    public List<TkQuestionnaireQuestions> getQuestionList(Integer shId, List<Integer> questionIds, boolean needOptions) {
        ZPExample example = new ZPExample(TkQuestionnaireQuestions.class);
        example.or().andEqualTo("shId", shId).andIn("id", questionIds).andEqualTo("deleted", 0);
        List<TkQuestionnaireQuestions> questionsList = questionsMapper.selectByExample(example);
        if (questionsList.isEmpty()) {
            return questionsList;
        }
        if (needOptions) {
            setOptions(shId, questionsList, 1);
        }
        return questionsList;
    }

    /**
     * 问卷投票获取活跃度积分
     */
    private void addPointQuestionnaire(Integer shId, TkQuestionnaire questionnaire, Long memberId, Long userId, Integer id, UserPointEnum pointEnum) {
        if (questionnaire.getPointQuestionnaire() != null && questionnaire.getPointQuestionnaire() > 0) {
            userPointAutoGrantService.addUserPoint(shId, memberId, userId, id.longValue(), pointEnum);
        }
    }

    @Override
    public void insertQuestion(TkQuestionnaireQuestions questions) {
        questionsMapper.insertSelective(questions);
    }

    @Override
    public void insertOption(TkQuestionnaireOptions option) {
        optionsMapper.insertSelective(option);
    }

    @Override
    public void updateQuestionById(TkQuestionnaireQuestions questions) {
        questionsMapper.updateByPrimaryKeySelective(questions);
    }

    @Override
    public Map<Integer, Map<Integer, List<Integer>>> getQuestionsByQuestionnaireIds(Integer shId, List<Integer> questionnaireIds) {
        ZPExample example = new ZPExample(TkQuestionnaireQuestions.class);
        example.or().andIn("questionnaireId", questionnaireIds).andEqualTo("shId", shId).andEqualTo("deleted", 0);
        example.selectProperties("id", "questionnaireId", "questionType");
        return questionsMapper.selectByExample(example).stream().collect(Collectors.groupingBy(TkQuestionnaireQuestions::getQuestionType, Collectors.groupingBy(TkQuestionnaireQuestions::getQuestionnaireId, Collectors.mapping(TkQuestionnaireQuestions::getId, Collectors.toList()))));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteOption(Integer optionId) {
        TkQuestionnaireOptions options = optionsMapper.selectByPrimaryKey(optionId);
        optionsMapper.logicDeleteById(optionId);
        optionsMapper.updateSortByDelete(options.getQuestionId(), options.getSortOrder());
    }

    @Override
    public TkQuestionnaireOptions getOptionDetail(Integer optionId, Boolean needRank) {
        TkQuestionnaireOptions options = optionsMapper.selectByPrimaryKey(optionId);
        if (options == null) {
            throw new ValidateException("未找到选项！");
        }
        options.setContent(options.articleContent());
        if (needRank) {
            validQuestionnaire(options.getQuestionId());
            List<TkQuestionnaireOptions> optionsList = getOptionsByQuestionIds(Collections.singletonList(options.getQuestionId()), options.getShId());
            AtomicInteger rank = new AtomicInteger();
            optionsList.stream().map(TkQuestionnaireOptions::getSelectCount).sorted(Comparator.comparing(Integer::intValue).reversed()).filter(e -> {
                rank.incrementAndGet();
                return e.equals(options.getSelectCount());
            }).findFirst();
            options.setRank(rank.get());
        }
        return options;
    }

    private void validQuestionnaire(Integer questionId) {
        TkQuestionnaireQuestions questions = questionsMapper.selectByPrimaryKey(questionId);
        getById(questions.getQuestionnaireId());
    }

    @Override
    public Map<String, Object> getStatisticalData(Integer questionnaireId, Integer shId) {
        Map<String, Object> result = new HashMap<>(4);
        TkQuestionnaire questionnaire = getQuestionnaireDetail(questionnaireId);
        List<TkQuestionnaireQuestions> questions = getQuestionIdsByQuestionnaireId(questionnaireId, shId);
        List<Integer> questionIds = questions.stream().map(TkQuestionnaireQuestions::getId).distinct().collect(Collectors.toList());
        List<TkQuestionnaireOptions> optionsList = getOptionsByQuestionIds(questionIds, shId);
        Integer totalVoting = optionsList.stream().map(TkQuestionnaireOptions::getSelectCount).reduce(0, Integer::sum);
        //        int votePeoples = getVotePeoples(questionnaireId);
        result.put(VOTE_ITEMS, optionsList.size());
        result.put(TOTAL_VOTING, totalVoting);
        result.put(VOTE_PEOPLES, questionnaire.getVoteCount());
        return result;
    }

    private int getVotePeoples(Integer questionnaireId) {
        ZPExample example = new ZPExample(ZpQuestionnaireVote.class);
        example.or().andEqualTo("questionnaireId", questionnaireId).andEqualTo("deleted", 0);
        return voteMapper.selectCountByExample(example);
    }

    @Override
    public void commitVote(List<Integer> optionIds, Integer questionnaireId, String openId, String clientIp) {
        if (optionIds.isEmpty()) {
            throw new ValidateException("请至少选择一个投票项！");
        }
        //防止恶意刷票行为，以减少数据库查询
        //正常的openId都是28位的
        if (CommonUtil.isBlank(openId) || openId.trim().length() != Constants.WX_OPEN_ID_LENGTH) {
            throw new ValidateException("请先登录！");
        }
        openId = openId.trim();
        // 下面短事务用 lambda，而 openId 上面被重新赋值过（不是 effectively final），这里取 trim 后的值兜一份
        final String voteOpenId = openId;
        Object isExists = redisUtil.get(Constants.REDIS_KEY_PREFIX_QUEST_OPENID + openId);
        if ("0".equals(isExists)) {
            throw new ValidateException("请先登录！");
        }
        TkQuestionnaire questionnaire = questionnaireMapper.selectByPrimaryKey(questionnaireId);
        if (questionnaire == null) {
            throw new ValidateException("投票信息不存在！");
        }
        ZpLogin login = loginService.getByOpenId(questionnaire.getShId(), openId);
        if (login == null) {
            //恶意刷票的openId存入Redis，缓存10分钟
            redisUtil.set(Constants.REDIS_KEY_PREFIX_QUEST_OPENID + openId, "0", 600L);
            throw new ValidateException("请先登录！");
        }
        Date now = new Date();
        if (questionnaire.getStartTime() != null && questionnaire.getStartTime().after(now)) {
            throw new ValidateException("投票尚未开始！");
        }
        if (questionnaire.getEndTime() == null || questionnaire.getEndTime().before(now)) {
            throw new ValidateException("投票已结束！");
        }
        Long memberId = login.getMemberId();
        if (questionnaire.getPartakeRole() != null && questionnaire.getPartakeRole().equals(1) && (memberId == null || memberId == 0)) {
            //是否仅限会员参与
            throw new ValidateException("该投票仅限会员参与！");
        }
        DateTime endTime = DateUtil.endOfDay(now);
        DateTime startTime = DateUtil.beginOfDay(now);
        //校验是否还能投票 validVoteNum(startTime, endTime, questionnaire, openId);
        checkVoteNum(startTime, endTime, questionnaire, openId);
        // 校验是否只能给一个选项投票
        checkVoteSingleObj(startTime, endTime, openId, questionnaire, optionIds, login);
        // 短事务：只包本地写（投票明细 + 两条计数更新）。
        // 两条 UPDATE 刻意放在事务最末尾：select_count / vote_count 是**热行**（同一选项/同一问卷的并发投票都争同一行），
        // 取到行锁后到提交之间只剩 commit，锁窗口从"整个事务"缩到"两条 UPDATE"，排队长度随之下降。
        // 加锁顺序必须与后台「修改投票次数」updateVoteCount（先 zp_questionnaire 再 zp_questionnaire_options）一致：
        // 原实现是反的（先 options 再 questionnaire），投票高峰撞上后台改次数时会形成死锁（仓库规则 ⑤）。
        transactionTemplate.executeWithoutResult(status -> {
            insertVoteRecords(questionnaireId, voteOpenId, optionIds);
            questionnaireMapper.increaseVoteCount(questionnaireId);
            optionsMapper.updateSelectCountByIds(optionIds);
        });
        logger.info("commitVote-service,ip:{},questionnaireId:{},openId:{},optionIds:{}", clientIp, questionnaireId, openId, optionIds.toArray(new Integer[] {}));
        // 提交后副作用：积分与「我的参与」不再挂在投票事务里（否则它们会把热行锁一直持有到事务结束）。
        // 各自 try/catch：投票结果已提交，副作用失败只记日志、不回滚投票（2026-09-28 确认口径）。
        try {
            addPointQuestionnaire(questionnaire.getShId(), questionnaire, login.getMemberId(), login.getUserId(), questionnaire.getId(), UserPointEnum.VOTE_ACTIVE);
        } catch (Exception e) {
            logger.error("问卷投票加分失败，shId={}，questionnaireId={}，userId={}", questionnaire.getShId(), questionnaireId, login.getUserId(), e);
        }
        if (login.getUserId() != null) {
            try {
                addAttendAfterCommit(login.getUserId(), questionnaire, isCoverEnabled(questionnaire));
            } catch (Exception e) {
                logger.error("问卷投票写「我的参与」失败，shId={}，questionnaireId={}，userId={}", questionnaire.getShId(), questionnaireId, login.getUserId(), e);
            }
        }
    }

    /**
     * 检测能否重复投给同一个选项
     *
     * @param openId        wxOpenId
     * @param questionnaire 投票
     * @param optionIds     选项ids
     * @param login         登陆信息
     */
    private void checkVoteSingleObj(DateTime startTime, DateTime endTime, String openId, TkQuestionnaire questionnaire, List<Integer> optionIds, ZpLogin login) {
        // 如果当前投票只允许会员投票
        if (questionnaire.getPartakeRole() != null && questionnaire.getPartakeRole() == 1 && login.getMemberId() <= 0) {
            // 判断用户是否是会员
            throw new ValidateException("当前投票只允许会员参与！");
        }
        // 没有限制投票选项
        if (questionnaire.getAllowVoteOne() == null || questionnaire.getAllowVoteOne()) {
            return;
        }
        // 声明用户投票记录
        List<ZpQuestionnaireVote> voteResults;
        // 是否是每天参与
        boolean isDailyPartake = questionnaire.getPartakeType() == null || questionnaire.getPartakeType() == 0;
        // 如果是每天参与 就查询当天用户投过的记录 否则查询所有
        if (isDailyPartake) {
            voteResults = getVoteRecords(openId, questionnaire.getId(), startTime, endTime);
        } else {
            voteResults = getVoteRecords(openId, questionnaire.getId(), null, null);
        }
        // 获取用户投过的选项
        List<Integer> votedOptionIds = new ArrayList<>();
        for (ZpQuestionnaireVote eachVote : voteResults) {
            String voteOptionIds = eachVote.getOptionIds();
            if (CommonUtil.isNotBlank(voteOptionIds)) {
                votedOptionIds.addAll(Arrays.stream(voteOptionIds.split(",")).map(Integer::parseInt).collect(Collectors.toList()));
            }
        }
        // 过滤出将要投票的记录中与之前投过的选项中重复的
        List<Integer> repeatOptionIds = optionIds.stream().filter(votedOptionIds::contains).collect(Collectors.toList());
        if (!repeatOptionIds.isEmpty()) {
            // 将要投票的记录 中 以前投过相同的选项
            throw new ValidateException(isDailyPartake ? "当天不能重复投给同一个人!" : "不能重复投给同一个人!");
        }
    }

    /**
     * 检测用户是否能参与投票
     *
     * @param startTime     起始时间
     * @param endTime       结束时间
     * @param questionnaire 投票
     * @param wxOpenId      用户openId
     */
    private void checkVoteNum(DateTime startTime, DateTime endTime, TkQuestionnaire questionnaire, String wxOpenId) {
        if (questionnaire.getPartakeType() == null || questionnaire.getPartakeType() == 0) {
            // 如果投票类型为每人每天参与 根据用户微信openId和投票id查询用户当天参与记录
            List<ZpQuestionnaireVote> todayVotes = getVoteRecords(wxOpenId, questionnaire.getId(), startTime, endTime);
            // 这一天的参与次数
            if (todayVotes.size() >= questionnaire.getPartakeNum()) {
                throw new ValidateException("您今日投票次数已用完！");
            }
        } else if (questionnaire.getPartakeType() == 1) {
            // 如果投票类型为每人总共参与 根据用户微信openId和投票id查询用户所有参与记录
            List<ZpQuestionnaireVote> totalVotes = getVoteRecords(wxOpenId, questionnaire.getId(), null, null);
            // 总参与次数
            if (totalVotes.size() >= questionnaire.getPartakeNum()) {
                throw new ValidateException("投票已达最大次数！");
            }
        }
    }

    /**
     * 插入投票记录
     *
     * @param questionnaireId 投票id
     * @param openId          用户微信openId
     * @param optionIds       选项id
     */
    private void insertVoteRecords(Integer questionnaireId, String openId, List<Integer> optionIds) {
        // 参数合法性检测
        if (optionIds == null || optionIds.isEmpty() || questionnaireId == null || CommonUtil.isBlank(openId)) {
            throw new ValidateException("参数异常!");
        }
        Date time = new Date();
        // 拼接选项id
        String optionIdStr = optionIds.stream().map(Object::toString).collect(Collectors.joining(","));
        ZpQuestionnaireVote newQuestionVote = new ZpQuestionnaireVote();
        newQuestionVote.setId(SequenceUtils.getLongSequence());
        newQuestionVote.setQuestionnaireId(questionnaireId);
        newQuestionVote.setOpenId(openId);
        newQuestionVote.setOptionIds(optionIdStr);
        newQuestionVote.setCreateTime(time);
        newQuestionVote.setUpdateTime(time);
        // 插入投票记录
        voteMapper.insertSelective(newQuestionVote);
    }

    /**
     * 根据用户字段和投票id查询用户投票记录
     *
     * @param openId          用户关联字段
     * @param questionnaireId 投票id
     * @param startTime       起始时间
     * @param endTime         截止时间
     */
    public List<ZpQuestionnaireVote> getVoteRecords(String openId, Integer questionnaireId, DateTime startTime, DateTime endTime) {
        ZPExample example = new ZPExample(ZpQuestionnaireVote.class);
        example.and().andEqualTo("deleted", 0).andEqualTo("openId", openId).andEqualTo("questionnaireId", questionnaireId);
        if (startTime != null) {
            example.and().andGreaterThan("createTime", startTime);
        }
        if (endTime != null) {
            example.and().andLessThan("createTime", endTime);
        }
        return voteMapper.selectByExample(example);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveOptionSingle(TkQuestionnaireOptions options) {
        if (options.getId() == null) {
            options.setUpdateTime(new Date());
            options.setCreateTime(new Date());
            options.setSortOrder(getMaxSort(options.getQuestionId()));
            optionsMapper.insertSelective(options);
        } else {
            options.setUpdateTime(new Date());
            optionsMapper.updateByPrimaryKeySelective(options);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateOptionSort(Integer optionId, Integer sortOrder) {
        TkQuestionnaireOptions options = optionsMapper.selectByPrimaryKey(optionId);
        Integer oldSort = options.getSortOrder();
        if (oldSort.equals(sortOrder)) {
            return;
        }
        Integer maxSort = getMaxSort(options.getQuestionId()) - 1;
        if (sortOrder > maxSort || sortOrder < 1) {
            throw new ValidateException("排序号不合法，请输入数值在1-" + maxSort + "之间");
        }
        optionsMapper.updateSortByDelete(options.getQuestionId(), oldSort);
        optionsMapper.updateSortByAdd(options.getQuestionId(), sortOrder);
        options.setSortOrder(sortOrder);
        options.setUpdateTime(new Date());
        optionsMapper.updateByPrimaryKeySelective(options);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateQuestionSort(Integer questionId, Integer sort) {
        TkQuestionnaireQuestions questions = questionsMapper.selectByPrimaryKey(questionId);
        //校验题目是否有选项跳转
        checkJump(questions, sort);
        Integer maxSort = questionsMapper.getMaxSort(questions.getQuestionnaireId());
        sort = Math.min(sort, maxSort);
        questionsMapper.updateQuestionSortByDelete(questions.getQuestionnaireId(), questions.getSortOrder());
        questionsMapper.updateQuestionSortByAdd(questions.getQuestionnaireId(), sort);
        questions.setSortOrder(sort);
        questionsMapper.updateByPrimaryKeySelective(questions);
    }

    private void checkJump(TkQuestionnaireQuestions questions, Integer sort) {
        //单选题才能跳转
        if (questions.getQuestionType().equals(ExaminationQuestionType.SINGLE_CHOOSE.getQuestionType())) {
            //题目选项跳转的排序号不能小于本题目
            List<TkQuestionnaireOptions> options = selectOptionsList(questions.getShId(), questions.getId(), null);
            List<Integer> questionIds = options.stream().flatMap(e -> Arrays.stream(e.getJumpQuestion().split(",")).map(Integer::parseInt)).filter(e -> e > 0).distinct().collect(Collectors.toList());
            if (!questionIds.isEmpty()) {
                List<TkQuestionnaireQuestions> question = getQuestionList(questions.getShId(), questionIds, false);
                //找到排序号小于此题的跳转题
                TkQuestionnaireQuestions lt = question.stream().filter(e -> e.getSortOrder() < sort).findAny().orElse(null);
                if (lt != null) {
                    throw new ValidateException("排序号更新失败，选项跳转的题目排序不能小于本题目！");
                }
            }
            //如果有题目跳转到这题，则上级题目的序号不能大于此题目
            List<TkQuestionnaireQuestions> questionList = getQuestionList(questions.getShId(), questions.getQuestionnaireId(), true, 1);
            TkQuestionnaireQuestions gtParent = questionList.stream().filter(e -> {
                Integer jqId = e.getList().stream().flatMap(o -> Arrays.stream(o.getJumpQuestion().split(",")).filter(StringUtils::isNotBlank).map(Integer::parseInt).filter(i -> i.equals(questions.getId()))).findFirst().orElse(null);
                return jqId != null;
            }).filter(e -> e.getSortOrder() > sort).findFirst().orElse(null);
            if (gtParent != null) {
                throw new ValidateException("排序号更新失败，题目已被选定跳转，且序号小于跳转题目！");
            }
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteAnswer(Long recordId, Long requestUser) {
        ZpQuestionnaireCommitRecord commitRecord = commitRecordMapper.selectByPrimaryKey(recordId);
        if (commitRecord == null) {
            throw new ValidateException("未找到问卷提交记录！");
        }
        if (requestUser != null && !requestUser.equals(commitRecord.getUserId())) {
            throw new ValidateException("无操作权限！");
        }
        commitRecord.setDeleted(true);
        commitRecord.setUpdateTime(new Date());
        commitRecordMapper.updateByPrimaryKeySelective(commitRecord);
        TkQuestionnaire questionnaire = questionnaireMapper.selectByPrimaryKey(commitRecord.getQuestionnaireId());
        formService.deleteAnswer(recordId, questionnaire.getFormId());
    }

    /**
     * 根据商会id，用户id 和问卷id 问卷类型删除提交记录
     *
     * @param userId          用户id
     */
    public void deleteRecordsAndAnswers(Long userId, TkQuestionnaire questionnaire) {
        try {
            // 不是问卷调查或者信息收集则返回
            if (questionnaire.getType() != QuestionnaireTypeEnum.QUESTIONNAIRE.getType() && questionnaire.getType() != QuestionnaireTypeEnum.INFO_COLLECT.getType()) {
                return;
            }
            List<ZpQuestionnaireCommitRecord> records = getRecords(questionnaire.getShId(), userId, questionnaire.getId());
            if (!records.isEmpty()) {
                // 有提交记录
                records.forEach(e -> {
                    e.setDeleted(true);
                    e.setUpdateTime(new Date());
                });
                commitRecordMapper.batchUpdateSelective(records);
                //删除表单答案.
                List<Long> recordIds = records.stream().map(ZpQuestionnaireCommitRecord::getId).collect(Collectors.toList());
                formService.deleteAnswerByRecordIds(questionnaire.getShId(), questionnaire.getFormId(), recordIds);
            }
        } catch (Exception e) {
            logger.error("信息覆盖删除出错!{}", e.getMessage());
        }
    }

    /**
     * 根据商会id 用户id 和问卷id 查询提交记录
     *
     * @param shId            商会id
     * @param userId          用户id
     * @param questionnaireId 问卷id
     * @return 提交记录
     */
    public List<ZpQuestionnaireCommitRecord> getRecords(Integer shId, Long userId, Integer questionnaireId) {
        ZPExample example = new ZPExample(ZpQuestionnaireCommitRecord.class);
        example.and().andEqualTo("shId", shId).andEqualTo("deleted", 0).andEqualTo("userId", userId).andEqualTo("questionnaireId", questionnaireId);
        return commitRecordMapper.selectByExample(example);
    }

    public ZpQuestionnaireCommitRecord getRecordByUserId(Integer shId, Long userId, Integer questionnaireId) {
        ZPExample example = new ZPExample(ZpQuestionnaireCommitRecord.class);
        example.and().andEqualTo("shId", shId).andEqualTo("deleted", 0).andEqualTo("userId", userId).andEqualTo("questionnaireId", questionnaireId);
        return commitRecordMapper.selectByExampleLimitOne(example);
    }

    /**
     * 根据商会id 和提交记录的id 删除提交记录
     *
     * @param shId      商会id
     * @param recordIds 提交记录的id
     */
    public void deleteRecords(Integer shId, List<Long> recordIds) {
        ZPExample example = new ZPExample(ZpQuestionnaireCommitRecord.class);
        example.and().andEqualTo("shId", shId).andEqualTo("deleted", 0).andIn("id", recordIds);
        ZpQuestionnaireCommitRecord commitRecord = new ZpQuestionnaireCommitRecord();
        commitRecord.setUpdateTime(new Date());
        commitRecord.setDeleted(true);
        commitRecordMapper.updateByExampleSelective(commitRecord, example);
    }

    private Integer getMaxSort(Integer questionId) {
        return optionsMapper.getMaxSort(questionId);
    }

    private void validVoteNum(DateTime startTime, DateTime endTime, TkQuestionnaire questionnaire, String wxOpenId) {
        //如果当前投票只允许会员投票
        if (questionnaire.getPartakeRole() != null && questionnaire.getPartakeRole() == 1) {
            //判断用户是否是会员
            ZpLogin login = loginService.getByOpenId(questionnaire.getShId(), wxOpenId);
            if (login == null || login.getMemberId() <= 0) {
                throw new ValidateException("当前投票只允许会员参与！");
            }
        }
        ZPExample example = new ZPExample(ZpQuestionnaireVote.class);
        example.or().andEqualTo("openId", wxOpenId).andEqualTo("questionnaireId", questionnaire.getId()).andEqualTo("deleted", 0);
        List<ZpQuestionnaireVote> votes = voteMapper.selectByExample(example);
        ZpQuestionnaireVote todayVote = null;
        //如果投票类型为每人每天可参与
        if (votes != null && !votes.isEmpty()) {
            //今日投票次数
            todayVote = votes.stream().filter(e -> e.getCreateTime().after(startTime) && e.getCreateTime().before(endTime)).findFirst().orElse(null);
            if (questionnaire.getPartakeType() == null || questionnaire.getPartakeType() == 0) {
                if (todayVote != null && todayVote.getVoteNum() >= questionnaire.getPartakeNum()) {
                    throw new ValidateException("今日投票已达最大次数！");
                }
            } else if (questionnaire.getPartakeType() == 1) {
                //如果投票类型为每人总共参与
                //计算总投票次数
                int totalVoteNum = votes.stream().mapToInt(item -> item.getVoteNum().intValue()).sum();
                if (totalVoteNum >= questionnaire.getPartakeNum()) {
                    throw new ValidateException("投票已达最大次数！");
                }
            }
        }
        if (todayVote == null) {
            //记录今日投票
            todayVote = new ZpQuestionnaireVote();
            todayVote.setQuestionnaireId(questionnaire.getId());
            todayVote.setId(SequenceUtils.getLongSequence());
            todayVote.setOpenId(wxOpenId);
            todayVote.setCreateTime(new Date());
            todayVote.setUpdateTime(new Date());
            voteMapper.insertSelective(todayVote);
        } else {
            //更新投票次数
            todayVote.setVoteNum((short) (todayVote.getVoteNum() + 1));
            todayVote.setUpdateTime(new Date());
            voteMapper.updateByPrimaryKeySelective(todayVote);
        }
    }

    @Override
    public void setOptions(Integer shId, List<TkQuestionnaireQuestions> questions, Integer sortType) {
        List<Integer> questionIds = questions.stream().map(TkQuestionnaireQuestions::getId).collect(Collectors.toList());
        List<TkQuestionnaireOptions> optionsList = getOptionsByQuestionIds(questionIds, shId);
        Map<Integer, List<TkQuestionnaireOptions>> listMap = optionsList.stream().collect(Collectors.groupingBy(TkQuestionnaireOptions::getQuestionId));
        questions.forEach(e -> e.setList(listMap.getOrDefault(e.getId(), new ArrayList<>()).stream().sorted(sortType == 1 ? Comparator.comparing(TkQuestionnaireOptions::getSortOrder) : Comparator.comparing(TkQuestionnaireOptions::getSelectCount).reversed()).collect(Collectors.toList())));
    }

    @Override
    public int getQuestionCountByQuestionnaireIdAndQuestionType(List<Integer> qIds, Integer questionType) {
        if (qIds.isEmpty()) {
            return 0;
        }
        ZPExample example = new ZPExample(TkQuestionnaireQuestions.class);
        Example.Criteria criteria = example.or().andIn("questionnaireId", qIds).andEqualTo("deleted", 0);
        if (questionType != null) {
            criteria.andEqualTo("questionType", questionType);
        }
        return questionsMapper.selectCountByExample(example);
    }

    @Override
    public List<TkQuestionnaireQuestions> getJumpQuestions(Integer questionId, Integer questionnaireId) {
        TkQuestionnaireQuestions questions = questionsMapper.selectByPrimaryKey(questionId);
        if (questions == null) {
            throw new ValidateException("未找到题目信息！");
        }
        //已选的跳转题，需要过滤掉
        List<Integer> jqIds = getJumpedQuestionIds(questionId, questionnaireId, questions.getShId());
        ZPExample example = new ZPExample(TkQuestionnaireQuestions.class);
        Example.Criteria criteria = example.or().andEqualTo("questionnaireId", questionnaireId).andEqualTo("deleted", 0).andGreaterThan("sortOrder", questions.getSortOrder());
        //已选的跳转题，需要过滤掉
        if (!jqIds.isEmpty()) {
            criteria.andNotIn("id", jqIds);
        }
        example.setOrderByClause("sort_order");
        return questionsMapper.selectByExample(example);
    }

    private List<Integer> getJumpedQuestionIds(Integer questionId, Integer questionnaireId, Integer shId) {
        String jumpedQuestionIds = questionnaireMapper.getJumpedQuestionIds(shId, questionnaireId, questionId);
        return jumpedQuestionIds == null ? Lists.newArrayList() : Arrays.stream(jumpedQuestionIds.split(",")).filter(StringUtils::isNotBlank).map(Integer::parseInt).filter(e -> e > 0).collect(Collectors.toList());
    }

    /**
     * 后台修改投票次数
     *
     * @param questionsVo
     */
    @Override
    public void updateVoteCount(QuestionnaireQuestionsVo questionsVo) {
        if (questionsVo.getQuestionnaireId() == null) {
            throw new ValidateException("参数错误");
        }
        //修改查询次数
        if (questionsVo.getVoteCount() != null) {
            TkQuestionnaire questionnaire = new TkQuestionnaire();
            questionnaire.setId(questionsVo.getQuestionnaireId());
            questionnaire.setVoteCount(questionsVo.getVoteCount());
            questionnaireMapper.updateByPrimaryKeySelective(questionnaire);
        }
        //修改每个问题的投票次数
        List<TkQuestionnaireQuestions> questions = questionsVo.getQuestions();
        if (questions != null && !questions.isEmpty()) {
            for (TkQuestionnaireQuestions question : questions) {
                if (question.getList() != null && !question.getList().isEmpty()) {
                    for (TkQuestionnaireOptions options : question.getList()) {
                        if (options.getId() != null && options.getSelectCount() != null) {
                            TkQuestionnaireOptions updateItem = new TkQuestionnaireOptions();
                            updateItem.setId(options.getId());
                            updateItem.setSelectCount(options.getSelectCount());
                            optionsMapper.updateByPrimaryKeySelective(updateItem);
                        }
                    }
                }
            }
        }
    }

    /**
     * 根据投票问题的id和移动参数 修改sortOrder
     *
     * @param questionId 投票问题的id
     * @param sortOrder        移动参数
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void moveQuestion(Integer questionId, Integer sortOrder) {
        TkQuestionnaireQuestions question = questionsMapper.selectByPrimaryKey(questionId);
        if (question == null) {
            return;
        }
        List<TkQuestionnaireQuestions> questionList = getQuestionList(question.getShId(), question.getQuestionnaireId(), false, 1);
        arrangeSort(questionList, sortOrder, questionId);
        questionsMapper.batchUpdateSelective(questionList);
    }

    @Override
    public void changeRequireState(Integer id, Integer isRequired) {
        TkQuestionnaireQuestions questions = new TkQuestionnaireQuestions();
        questions.setId(id);
        questions.setIsRequired(isRequired.byteValue());
        questionsMapper.updateByPrimaryKeySelective(questions);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteRecord(Long recordId, Long userId) {
        ZpQuestionnaireCommitRecord commitRecord = commitRecordMapper.selectByPrimaryKey(recordId);
        AssertUtils.error(commitRecord == null, "未找到提交记录！");
        if (userId != -1 && commitRecord.getUserId() != null && !userId.equals(commitRecord.getUserId())) {
            throw new ValidateException("无删除权限！");
        }
        TkQuestionnaire questionnaire = getQuestionnaireDetail(commitRecord.getQuestionnaireId());
        AssertUtils.error(questionnaire == null, "未找到问卷信息！");
        AssertUtils.error(!isAllowModify(questionnaire), "该问卷不允许删除已提交记录");
        commitRecordMapper.logicDeleteById(recordId);
        formService.deleteAnswer(recordId, questionnaire.getFormId());
    }

    @Override
    public void checkRecordModifiable(Integer shId, Long formId, Long recordId) {
        if (formId == null || recordId == null) {
            return;
        }
        TkQuestionnaire questionnaire = getByFormId(shId, formId);
        if (questionnaire == null) {
            return;
        }
        AssertUtils.error(!isAllowModify(questionnaire), "该问卷不允许修改已提交记录");
    }

    @Override
    public void updateCommitTimeUsed(Integer shId, Long formId, Long recordId, Integer timeUsed) {
        if (formId == null || recordId == null) {
            return;
        }
        TkQuestionnaire questionnaire = getByFormId(shId, formId);
        // 非问卷或未统计用时的类型不写，未传/非法 sanitize 为 null 时也不覆盖旧值
        if (questionnaire == null || !shouldTrackFillTime(questionnaire)) {
            return;
        }
        Integer thisTimeUsed = sanitizeTimeUsed(timeUsed);
        if (thisTimeUsed == null) {
            return;
        }
        ZpQuestionnaireCommitRecord exist = commitRecordMapper.selectByPrimaryKey(recordId);
        if (exist == null || Boolean.TRUE.equals(exist.getDeleted()) || !Objects.equals(exist.getShId(), shId) || !Objects.equals(exist.getQuestionnaireId(), questionnaire.getId())) {
            return;
        }
        ZpQuestionnaireCommitRecord update = new ZpQuestionnaireCommitRecord();
        update.setId(recordId);
        update.setTimeUsed(thisTimeUsed);
        update.setUpdateTime(new Date());
        commitRecordMapper.updateByPrimaryKeySelective(update);
    }

    private void checkQuestionnaire(TkQuestionnaire questionnaire) {
        String typeName = "内容";
        if (questionnaire == null) {
            throw new ValidateException("该{}不存在", typeName);
        }
        Integer type = questionnaire.getType();
        if (type == 6) {
            typeName = "投稿";
        } else if (type == 0) {
            typeName = "问卷";
        } else if (type == 4) {
            typeName = "信息收集";
        } else {
            return;
        }
        if (questionnaire.getDeleted()) {
            throw new ValidateException("该{}不存在", typeName);
        }
        // 放开作品投稿的结束时间详情校验
        if (type == 6) {
            return;
        }
        if (questionnaire.getEndTime() != null && questionnaire.getEndTime().before(new Date())) {
            throw new ValidateException("该{}已结束", typeName);
        }
        if (questionnaire.getPublishStatus() != null && questionnaire.getPublishStatus() == 0) {
            throw new ValidateException("该{}已下线", typeName);
        }
    }

    @Override
    public void importQuestionnaire(MultipartFile file, Integer shId, Integer questionnaireId) throws IOException {
        ExcelReaderBuilder read = EasyExcel.read(file.getInputStream(), QuestionnaireImportVo.class, new QuestionnaireImportListener(shId, questionnaireId, questionsMapper, optionsMapper, cosClientUtils));
        read.headRowNumber(1);
        read.autoTrim(true);
        read.autoCloseStream(true);
        read.sheet().doReadSync();
    }

    @Override
    public List<StatSignUpUser> countByQuestionIds(Integer shId, List<Long> questionIds) {
        return questionnaireMapper.countByQuestionIds(shId, questionIds);
    }

    @Override
    public List<ZpQuestionnaireCommitRecord> getCommitRecordByQuestionnaireId(Integer shId, Integer questionnaireId, Long userId, String openId) {
        ZPExample example = new ZPExample(ZpQuestionnaireCommitRecord.class);
        Example.Criteria criteria = example.and().andEqualTo("shId", shId).andEqualTo("deleted", 0).andEqualTo("questionnaireId", questionnaireId);
        if (userId > 0) {
            criteria.andEqualTo("userId", userId);
        } else if (StringUtils.isNotBlank(openId)) {
            criteria.andEqualTo("openId", openId).andEqualTo("userId", 0);
        } else {
            return new ArrayList<>(0);
        }
        example.setOrderByClause("create_time desc");
        return commitRecordMapper.selectByExample(example);
    }

    @Override
    public List<ZpQuestionnaireCommitRecord> getCommitRecordByIds(Integer shId, List<Long> recordIds) {
        ZPExample example = new ZPExample(ZpQuestionnaireCommitRecord.class);
        Example.Criteria criteria = example.and().andEqualTo("shId", shId).andEqualTo("deleted", 0);
        if (CollUtil.isNotEmpty(recordIds)) {
            criteria.andIn("id", recordIds);
        }
        example.setOrderByClause("create_time desc");
        return commitRecordMapper.selectByExample(example);
    }

    @Override
    public Object batchAdd(BatchAddQuestionVo batchAddQuestionVo) {
        String res = "";
        try {
            Map<String, List<Map<String, Object>>> result = batchAddQuestionVo.checkQuestion(false);
            List<Map<String, Object>> questList = result.get("questList");
            if (!result.get("errorList").isEmpty()) {
                throw new ValidateException("存在异常题目，请处理完异常题目后在保存");
            }
            if (batchAddQuestionVo.getQuestionCount() != questList.size()) {
                throw new ValidateException("题目总数量对不上，请检查");
            }
            if (!questList.isEmpty()) {
                for (Map<String, Object> questMap : questList) {
                    TkQuestionnaireQuestions questions = new TkQuestionnaireQuestions();
                    questions.setShId(batchAddQuestionVo.getShId());
                    questions.setQuestionnaireId(batchAddQuestionVo.getQuestionnaireId());
                    questions.setQuestionType(batchAddQuestionVo.getQuestionType());
                    questions.setQuestionTitle(questMap.get("questTitle").toString());
                    if (batchAddQuestionVo.getQuestionType() == 0 || batchAddQuestionVo.getQuestionType() == 1) {
                        //选择题
                        List<String> options = (List<String>) questMap.get("options");
                        String answer = questMap.get("answer").toString();
                        char indexNo = 'A';
                        List<TkQuestionnaireOptions> optionsList = new ArrayList<>();
                        for (String optionItem : options) {
                            TkQuestionnaireOptions questionnaireOptions = new TkQuestionnaireOptions();
                            questionnaireOptions.setOption(optionItem);
                            questionnaireOptions.setCorrect(answer.contains(indexNo + ""));
                            optionsList.add(questionnaireOptions);
                            indexNo++;
                        }
                        questions.setList(optionsList);
                    } else if (batchAddQuestionVo.getQuestionType() == 3) {
                        //判断题
                        questions.setCorrectOptions("正确".equals(questMap.get("answer").toString()) ? "1" : "0");
                    }
                    addQuestionsAndOptionsList(questions);
                }
            }
            res = "成功新增" + questList.size() + "个题目，失败" + result.get("errorList").size() + "个";
        } catch (Exception e) {
            logger.error("batchAdd error:{}", e.getMessage());
        } finally {
            String key = "batchAdd_" + batchAddQuestionVo.getShId();
            redisUtil.del(key);
        }
        return res;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void copyQuestionnaire(Integer shId, Integer questionnaireId, Integer type, String newQuestionnaireName) {
        List<String> titleList = getQuestionnaireByType(shId, type);
        if (titleList != null && titleList.contains(newQuestionnaireName)) {
            throw new ValidateException("问卷名已存在，请重新输入");
        }
        Date now = new Date();
        TkQuestionnaire questionnaire = getQuestionnaireDetail(questionnaireId);
        if (questionnaire == null || !Objects.equals(questionnaire.getShId(), shId)) {
            throw new ValidateException("问卷不存在或无权操作");
        }
        boolean isVote = Objects.equals(questionnaire.getType(), QuestionnaireTypeEnum.VOTE.getType());
        List<TkQuestionnaireQuestions> voteQuestions = isVote ? getQuestionList(shId, questionnaireId, true, 1) : Collections.emptyList();
        questionnaire.setId(null);
        questionnaire.setTitle(newQuestionnaireName);
        questionnaire.setPublishStatus(0);
        questionnaire.setCreateTime(now);
        questionnaire.setUpdateTime(now);
        if (isVote) {
            questionnaire.setVoteCount(0);
        }
        if (questionnaire.getFormId() != null && questionnaire.getFormId() > 0) {
            questionnaire.setFormId(formService.copyForm(questionnaire.getFormId(), newQuestionnaireName));
        }
        questionnaire.setPublishTime(now);
        questionnaireMapper.insertSelective(questionnaire);
        if (isVote) {
            copyVoteQuestions(voteQuestions, questionnaire.getId(), now);
        }
    }

    private void copyVoteQuestions(List<TkQuestionnaireQuestions> sourceQuestions, Integer questionnaireId, Date now) {
        for (TkQuestionnaireQuestions question : sourceQuestions) {
            List<TkQuestionnaireOptions> sourceOptions = question.getList() == null ? Collections.emptyList() : question.getList();
            question.setId(null);
            question.setQuestionnaireId(questionnaireId);
            question.setCorrectOptions(null);
            question.setDeleted(0);
            question.setCreateTime(now);
            question.setUpdateTime(now);
            question.setIsProblem(false);
            question.setList(null);
            questionsMapper.insertSelective(question);
            for (TkQuestionnaireOptions option : sourceOptions) {
                option.setId(null);
                option.setQuestionId(question.getId());
                option.setJumpQuestion(null);
                option.setSelectCount(0);
                option.setDeleted(0);
                option.setCreateTime(now);
                option.setUpdateTime(now);
                optionsMapper.insertSelective(option);
            }
        }
    }

    @Override
    public List<Integer> findQuestionIdByQuestionnaireIds(Integer shId, List<Integer> questionnaireIds) {
        ZPExample example = new ZPExample(TkQuestionnaireQuestions.class);
        example.and().andEqualTo("shId", shId).andIn("questionnaireId", questionnaireIds).andEqualTo("deleted", false);
        example.setOrderByClause(" id ");
        example.selectProperties("id");
        List<TkQuestionnaireQuestions> list = questionsMapper.selectByExample(example);
        return list.isEmpty() ? null : list.stream().map(TkQuestionnaireQuestions::getId).collect(Collectors.toList());
    }

    @Override
    public TkQuestionnaireQuestions findQuestionById(Integer shId, Integer questionId) {
        return questionsMapper.selectByPrimaryKey(questionId);
    }

    @Override
    public String exportQuestions(Integer questionnaireId, Integer shId) {
        TkQuestionnaire questionnaire = getQuestionnaireDetail(questionnaireId);
        AssertUtils.error(questionnaire == null || !Objects.equals(questionnaire.getShId(), shId), "题库不存在");
        List<TkQuestionnaireQuestions> questions = getQuestionList(shId, questionnaireId, true, 1);
        if (CommonUtil.collectionIsNull(questions)) {
            return null;
        }
        List<Integer> questionIds = questions.stream().map(TkQuestionnaireQuestions::getId).collect(Collectors.toList());
        // Java 端聚合题目作答统计：分页拉取答卷、内存聚合，避免 JSON_TABLE 全量展开+逐行解析
        Map<Integer, StatQuestionVo> statMap = statQuestionInJava(shId, questionIds);
        List<StatQuestionExportBo> exportList = new ArrayList<>(questions.size());
        for (TkQuestionnaireQuestions question : questions) {
            List<TkQuestionnaireOptions> optionList = question.getList() == null ? Collections.emptyList() : question.getList();
            Map<String, String> optionMap = optionList.stream().collect(Collectors.toMap(e -> e.getId().toString(), TkQuestionnaireOptions::getOption, (a, b) -> a));
            StatQuestionExportBo exportBo = new StatQuestionExportBo();
            exportBo.setTitle(question.getQuestionTitle());
            exportBo.setType(ExaminationQuestionType.getDescByQuestionType(question.getQuestionType()));
            exportBo.setOptions(optionList.stream().map(TkQuestionnaireOptions::getOption).collect(Collectors.joining(",")));
            exportBo.setAnswer(resolveCorrectAnswer(question, optionMap));
            exportBo.setAnalysis(question.getAnalysis());
            StatQuestionVo stat = statMap.get(question.getId());
            exportBo.setAllAnswerNum(stat == null || stat.getNum() == null ? 0 : stat.getNum());
            exportBo.setRightAnswerNum(stat == null || stat.getRightNum() == null ? 0 : stat.getRightNum());
            exportList.add(exportBo);
        }
        byte[] bytes = ExcelUtils.writeExcel(exportList, "题目统计导出", null, StatQuestionExportBo.class);
        return cosClientUtils.uploadFile(bytes, shId, questionnaire.getTitle(), CosFilePathEnum.EXCEL, FileSuffixEnum.XLSX);
    }

    /**
     * 题目作答统计（Java 端聚合，分页版）。
     *
     * <p>背景：原 SQL 用 JSON_TABLE 把答卷 answer 数组全量展开并逐行解析 JSON，
     * 3828 行 base 也要耗时约 4.4s；且同一 sh_id 下答卷可达十几万行，一次性全量加载解析会撑爆内存。
     *
     * <p>本方法改为按主键 id keyset 分页拉取该 sh_id 下未删除、类型=记录的答卷，
     * 复用 MyBatis ListTypeHandler 已解析好的 {@code List<AnswerItemBo>}（含 questionId + score），
     * 逐行内去重后累加「作答数 num / 得分>0 的人数 rightNum」。聚合状态仅几十个计数器，
     * 每页处理完即释放，内存有界（单页 PAGE_SIZE 行）。
     */
    private Map<Integer, StatQuestionVo> statQuestionInJava(Integer shId, List<Integer> questionIds) {
        Map<Integer, StatQuestionVo> statMap = new HashMap<>();
        if (questionIds == null || questionIds.isEmpty()) {
            return statMap;
        }
        Set<Integer> targetIds = new HashSet<>(questionIds);
        // questionId -> 作答数 / 得分>0 人数（record_id 按行唯一，逐行去重等价于 COUNT(DISTINCT record_id)）
        Map<Integer, Integer> numMap = new HashMap<>();
        Map<Integer, Integer> rightNumMap = new HashMap<>();
        // keyset 按 id 翻页，单页 2000，处理完即释放，避免全量加载 JSON 解析对象撑爆内存
        final int PAGE_SIZE = 1000;
        long lastId = 0L;
        while (true) {
            ZPExample example = new ZPExample(XhyQuestionnaireAnswer.class);
            example.and().andEqualTo("shId", shId).andEqualTo("recordType", 1).andEqualTo("deleted", false).andIsNotNull("answer");
            if (lastId > 0L) {
                example.and().andGreaterThan("id", lastId);
            }
            // 只取 id/recordId/answer；answer 由 TypeHandler 自动解析成 List<AnswerItemBo>
            example.selectProperties("id", "recordId", "answer");
            example.setOrderByClause("id asc");
            example.setLimit(PAGE_SIZE);
            List<XhyQuestionnaireAnswer> page = answerMapper.selectByExampleWithLimit(example);
            if (CollUtil.isEmpty(page)) {
                break;
            }
            for (XhyQuestionnaireAnswer answer : page) {
                List<AnswerItemBo> items = answer.getAnswer();
                if (items == null || items.isEmpty()) {
                    continue;
                }
                // 行内去重：多选题同题多 option 只计一次，等价于 COUNT(DISTINCT record_id)
                Set<Integer> seen = new HashSet<>();
                for (AnswerItemBo item : items) {
                    Integer questionId = item.getQuestionId();
                    if (questionId == null || !targetIds.contains(questionId) || !seen.add(questionId)) {
                        continue;
                    }
                    numMap.merge(questionId, 1, Integer::sum);
                    if (item.getScore() != null && item.getScore() > 0) {
                        rightNumMap.merge(questionId, 1, Integer::sum);
                    }
                }
            }
            lastId = page.get(page.size() - 1).getId();
            if (page.size() < PAGE_SIZE) {
                break;
            }
        }
        for (Map.Entry<Integer, Integer> entry : numMap.entrySet()) {
            StatQuestionVo vo = new StatQuestionVo();
            vo.setQuestionId(entry.getKey());
            vo.setNum(entry.getValue());
            vo.setRightNum(rightNumMap.getOrDefault(entry.getKey(), 0));
            statMap.put(entry.getKey(), vo);
        }
        return statMap;
    }

    /**
     * 将正确答案 optionId 转为可读文本
     */
    private String resolveCorrectAnswer(TkQuestionnaireQuestions question, Map<String, String> optionMap) {
        String correctOptions = question.getCorrectOptions();
        if (question.getQuestionType() == ExaminationQuestionType.JUDGE.getQuestionType()) {
            return Objects.equals(correctOptions, "1") ? "正确" : "错误";
        }
        if (StringUtils.isBlank(correctOptions)) {
            return correctOptions;
        }
        String answer = Arrays.stream(correctOptions.split(",")).map(e -> optionMap.getOrDefault(e, "")).filter(StringUtils::isNotBlank).collect(Collectors.joining(","));
        return StringUtils.isBlank(answer) ? correctOptions : answer;
    }

    @Override
    public TkQuestionnaire getByFormId(Integer shId, Long formId) {
        ZPExample example = new ZPExample(TkQuestionnaire.class);
        example.or().andEqualTo("shId", shId).andEqualTo("formId", formId);
        return questionnaireMapper.selectByExampleLimitOne(example);
    }

    public List<XhyQuestionnaireUser> getQuestionnaireUsers(Integer shId, Integer questionnaireId, Long userId) {
        ZPExample example = new ZPExample(XhyQuestionnaireUser.class);
        Example.Criteria criteria = example.and().andEqualTo("shId", shId).andEqualTo("questionnaireId", questionnaireId).andEqualTo("deleted", false).andEqualTo("enable", true);
        if (userId != null) {
            criteria.andEqualTo("userId", userId);
        }
        return questionnaireUserMapper.selectByExample(example);
    }

    @Override
    @TaskExecute(taskType = SystemMessageTypeEnum.QUESTIONNAIRE)
    public void questionnaireCommit(ZpQuestionnaireCommitRecord record, Long userId, String wxOpenId, Long memberId) {
        TkQuestionnaire questionnaire = questionnaireMapper.selectByPrimaryKey(record.getQuestionnaireId());
        if (questionnaire == null) {
            // 问卷不存在
            throw new ValidateException("问卷不存在!");
        }
        if ((questionnaire.getEndTime() != null && new Date().after(questionnaire.getEndTime())) || questionnaire.getPublishStatus() == 0) {
            throw new ValidateException("该问卷已过期");
        }
        if (questionnaire.getPartakeRole() != null && questionnaire.getPartakeRole() == 1) {
            if (memberId == 0) {
                List<XhyMember> memberList = memberUserService.getMemberInfoByUserId(userId, null);
                memberId = memberList.isEmpty() ? 0 : memberList.get(0).getId();
            }
            AssertUtils.error(memberId == 0, "无提交权限");
        }
        if (questionnaire.getPartakeRole() != null && questionnaire.getPartakeRole() == 3) {
            AssertUtils.error(userId == 0, "请先登录！");
            XhyUser user = userService.getById(userId);
            AssertUtils.error(user == null || StringUtils.isBlank(user.getUsername()), "请先完善基本信息！");
        }
        //校验指定人员
        checkCommitUser(userId, questionnaire);
        if (record.getId() != null) {
            // 编辑提交记录时按 id + shId 校验归属，避免把本租户问卷答案写到其他租户记录上
            ZpQuestionnaireCommitRecord existRecord = commitRecordMapper.selectByPrimaryKeyWithTenant(record.getId(), questionnaire.getShId());
            AssertUtils.error(existRecord == null || !Objects.equals(existRecord.getQuestionnaireId(), questionnaire.getId()), "未找到提交记录！");
            AssertUtils.error(!isAllowModify(questionnaire), "该问卷不允许修改已提交记录");
        }
        //字段唯一性校验
        if (userId != null && userId > 0) {
            boolean pass = formService.checkUniqueField(questionnaire.getShId(), questionnaire.getFormId(), record.getUserId(), record.getAnswers(), null);
            AssertUtils.error(!pass, "您已提交，请勿重复提交");
        }
        boolean coverResubmit = false;
        if (isCoverEnabled(questionnaire) && userId != null && userId > 0) {
            // 提交前 覆盖之前的问卷或信息收集的提交记录
            ZpQuestionnaireCommitRecord exist = getRecordByUserId(record.getShId(), userId, record.getQuestionnaireId());
            if (exist != null) {
                // 只允许提交一次 + 不允许修改：已提交后禁止覆盖
                AssertUtils.error(!isAllowModify(questionnaire), "该问卷不允许修改已提交记录");
                record.setId(exist.getId());
                coverResubmit = true;
            }
        }
        record.setUserId(userId);
        // 提交体里的 timeUsed 来自前端本次打开的计时，后续可能被覆盖/置空，先取出再处理
        Integer frontendTimeUsed = record.getTimeUsed();
        boolean trackFillTime = shouldTrackFillTime(questionnaire);
        // 每次提交（首次/再次/cover 覆盖）都写本次用时；未传或非法时 sanitize 为 null，selective 不会抹掉旧值
        Integer thisTimeUsed = trackFillTime ? sanitizeTimeUsed(frontendTimeUsed) : null;
        transactionTemplate.execute(t -> {
            if (record.getId() == null) {
                record.setId(SequenceUtils.getLongSequence());
                record.setCreateTime(new Date());
                record.setUpdateTime(new Date());
                record.setOpenId(wxOpenId);
                record.setTimeUsed(thisTimeUsed);
                commitRecordMapper.insertSelective(record);
            } else {
                record.setCreateTime(new Date());
                record.setUpdateTime(new Date());
                record.setTimeUsed(thisTimeUsed);
                commitRecordMapper.updateByPrimaryKeySelective(record);
            }
            XhyFormAnswer answer = new XhyFormAnswer();
            answer.setRecordId(record.getId());
            answer.setUserId(record.getUserId());
            answer.setShId(record.getShId());
            answer.setFormId(questionnaire.getFormId());
            answer.setAnswers(record.getAnswers());
            formService.saveAnswers(answer, false);
            return null;
        });
        addAttendAndPoint(userId, memberId, questionnaire, record.getShId(), coverResubmit);
    }

    @Override
    public List<TkQuestionnaire> getByTitle(Integer shId, List<String> titles) {
        ZPExample example = new ZPExample(TkQuestionnaire.class);
        example.or().andEqualTo("shId", shId).andIn("title", titles).andEqualTo("deleted", 0);
        example.selectProperties("title");
        return questionnaireMapper.selectByExample(example);
    }

    @Override
    public void addQuestionnaireUser(Integer shId, Integer questionnaireId, Long userId) {
        XhyQuestionnaireUser questionnaireUser = findByQuestionnaireIdAndUserId(shId, questionnaireId, userId);
        if (questionnaireUser == null) {
            questionnaireUser = new XhyQuestionnaireUser();
            questionnaireUser.setShId(shId);
            questionnaireUser.setUserId(userId);
            questionnaireUser.setQuestionnaireId(questionnaireId);
            questionnaireUser.setId(SequenceUtils.getLongSequence());
            questionnaireUserMapper.insertSelective(questionnaireUser);
        }
    }

    @Override
    public void removeQuestionnaireUser(Long id) {
        questionnaireUserMapper.logicDeleteById(id);
    }

    @Override
    public Map<String, Object> questionnaireUserList(Integer shId, Integer questionnaireId, Integer page, Integer limit) {
        PageHelper.startPage(page, limit);
        //获取指定人员列表 包括禁用的人员
        List<QuestionnaireUserVo> list = questionnaireUserMapper.selectQuestionnaireUserListWithDisable(shId, questionnaireId);
        Map<String, Object> map = new HashMap<>();
        map.put("count", ((int) PageInfo.of(list).getTotal()));
        map.put("list", list);
        return map;
    }

    public XhyQuestionnaireUser findByQuestionnaireIdAndUserId(Integer shId, Integer questionnaireId, Long userId) {
        ZPExample example = new ZPExample(XhyQuestionnaireUser.class);
        example.and().andEqualTo("shId", shId).andEqualTo("questionnaireId", questionnaireId).andEqualTo("userId", userId).andEqualTo("deleted", false).andEqualTo("enable", true);
        return questionnaireUserMapper.selectByExampleLimitOne(example);
    }

    private List<String> getQuestionnaireByType(Integer shId, Integer type) {
        ZPExample example = new ZPExample(TkQuestionnaire.class);
        example.or().andEqualTo("shId", shId).andEqualTo("type", type).andEqualTo("deleted", 0);
        example.selectProperties("title");
        List<TkQuestionnaire> questionnaireList = questionnaireMapper.selectByExample(example);
        if (questionnaireList == null || questionnaireList.isEmpty()) {
            return null;
        }
        return questionnaireList.stream().map(TkQuestionnaire::getTitle).distinct().collect(Collectors.toList());
    }

    /**
     * 根据时间范围、问卷类型查询
     * @param shId
     * @param type
     * @return
     */
    @Override
    public Map<Long, List<QuestionnaireInfoDto>> getByTypeAndPublishTime(Integer shId, Integer type, Date startTime, Date endTime) {
        List<QuestionnaireInfoDto> questionnaireList = questionnaireMapper.getByTypeAndPublishTime(shId, type, startTime, endTime);
        return questionnaireList.stream().collect(Collectors.groupingBy(QuestionnaireInfoDto::getFormId));
    }

    /**
     * 根据时间范围、问卷类型计数
     * @param shId
     * @param type
     * @return
     */
    @Override
    public int countByTypeAndPublishTime(Integer shId, Integer type, Date startTime, Date endTime) {
        return questionnaireMapper.countByTypeAndPublishTime(shId, type, startTime, endTime);
    }

    /**
     * 批量导出问卷数据 不带压缩包 直接将数据导出到目标路径
     * @param shId 协会id
     * @param startTime 时间范围
     * @param endTime 时间范围
     * @param taskId 任务id
     * @param saveKey 保存路径
     * @param type 问卷类型
     */
    @Override
    public void exportWithNoZip(Integer shId, Date startTime, Date endTime, Long taskId, String saveKey, QuestionnaireTypeEnum type) {
        //获取所有待导出的数据
        Map<Long, List<QuestionnaireInfoDto>> questionnaireMap = getByTypeAndPublishTime(shId, type.getType(), startTime, endTime);
        if (CollectionUtils.isEmpty(questionnaireMap)) {
            return;
        }
        //导出问卷列表excel
        List<QuestionnaireExportBo> list = questionnaireMap.values().stream().map(e -> {
            QuestionnaireInfoDto dto = e.get(0);
            QuestionnaireExportBo exportBo = new QuestionnaireExportBo();
            QuestionnaireTypeEnum questionnaireType = QuestionnaireTypeEnum.getByType(dto.getType());
            exportBo.setType(questionnaireType == null ? null : questionnaireType.getAttendSubjectTypeEnum().getTypeName());
            exportBo.setTitle(dto.getTitle());
            exportBo.setPublishTime(dto.getPublishTime());
            exportBo.setStartTime(dto.getStartTime());
            exportBo.setEndTime(dto.getEndTime());
            return exportBo;
        }).collect(Collectors.toList());
        byte[] bytes = ExcelUtils.writeExcel(list, "问卷列表", null, QuestionnaireExportBo.class);
        cosClientUtils.uploadFile(bytes, saveKey + "问卷列表.xlsx");
        //构造表单导出对象 并导出数据
        for (Map.Entry<Long, List<QuestionnaireInfoDto>> entry : questionnaireMap.entrySet()) {
            Long formId = entry.getKey();
            if (formId == 0) {
                //过滤没有表单的数据
                continue;
            }
            List<QuestionnaireInfoDto> recordList = entry.getValue();
            String title = recordList.get(0).getTitle();
            List<Long> recordIds = recordList.stream().map(QuestionnaireInfoDto::getRecordId).collect(Collectors.toList());
            FormExportDto requestDto = FormExportDto.builder().formId(formId).taskId(taskId).shId(shId).exportTitle(title).needAttachments(true).isUpdateAttachmentSize(false).recordIds(recordIds).build();
            FormExportResult exportData;
            try {
                exportData = formService.formExportDataByPage(requestDto);
            } catch (ValidateException e) {
                log.error("批量导出表单:当前无提交记录,导出失败！taskId:{}, formId:{}", taskId, formId, e);
                continue;
            }
            if (exportData == null) {
                log.error("批量导出表单:当前无提交记录,导出失败！taskId:{}, formId:{}", taskId, formId);
                continue;
            }
            cosClientUtils.uploadFile(exportData, saveKey + title + "/");
        }
    }

    /**
     * 标识题目是否有问题
     * @param id 题目id
     * @param isProblem
     */
    @Override
    public void markProblem(Integer id, Boolean isProblem) {
        TkQuestionnaireQuestions questions = new TkQuestionnaireQuestions();
        questions.setId(id);
        questions.setIsProblem(isProblem != null && isProblem);
        questionsMapper.updateByPrimaryKeySelective(questions);
    }

    @Override
    public TkQuestionnaire getById(Integer id) {
        TkQuestionnaire questionnaire = questionnaireMapper.selectByPrimaryKey(id);
        if (questionnaire == null || questionnaire.getDeleted() || questionnaire.getPublishStatus() == 0) {
            throw new ValidateException("已下线!");
        }
        checkQuestionnaire(questionnaire);
        return questionnaire;
    }

    @Override
    public TkQuestionnaire getByIdWithoutCheck(Integer id) {
        return questionnaireMapper.selectByPrimaryKey(id);
    }

    /**
     * 更新指定人员状态（启用/禁用、备注）
     */
    @Override
    public void updateQuestionnaireUser(Integer shId, Integer questionnaireId, Long userId, Boolean enable, String remark) {
        ZPExample example = new ZPExample(XhyQuestionnaireUser.class);
        example.and().andEqualTo("shId", shId).andEqualTo("questionnaireId", questionnaireId).andEqualTo("userId", userId).andEqualTo("deleted", false);
        XhyQuestionnaireUser questionnaireUser = new XhyQuestionnaireUser();
        if (enable != null) {
            questionnaireUser.setEnable(enable);
        }
        if (StringUtils.isNotBlank(remark)) {
            questionnaireUser.setRemark(remark);
        }
        questionnaireUserMapper.updateByExampleSelective(questionnaireUser, example);
    }

    @Override
    public void bindingForm(TkQuestionnaire questionnaireDb) {
        TkQuestionnaire existing = getQuestionnaireDetail(questionnaireDb.getId());
        if (existing == null || Boolean.TRUE.equals(existing.getDeleted())) {
            throw new BizException("问卷不存在或已删除！");
        }
        if (!Objects.equals(existing.getShId(), questionnaireDb.getShId())) {
            throw new BizException("无权操作该问卷！");
        }
        XhyForm form = formService.getForm(questionnaireDb.getFormId());
        if (form == null) {
            throw new BizException("表单不存在！");
        }
        if (!Objects.equals(form.getShId(), questionnaireDb.getShId())) {
            throw new BizException("无权绑定该表单！");
        }
        List<XhyFormField> fields = formService.getFields(questionnaireDb.getShId(), existing.getFormId(), false);
        if (CollUtil.isNotEmpty(fields)) {
            throw new BizException("绑定失败，被替换的表单已有字段，请清空后再行绑定！");
        }
        updateQuestionnaire(questionnaireDb);
    }

    @Override
    public void batchAddQuestion(List<TkQuestionnaireQuestions> questionsList) {
        if (CollUtil.isEmpty(questionsList)) {
            return;
        }
        questionsMapper.batchInsertSelectiveWithReturnId(questionsList);
    }

    @Override
    public void batchAddOptions(List<TkQuestionnaireOptions> options) {
        if (CollUtil.isEmpty(options)) {
            return;
        }
        optionsMapper.batchInsertSelectiveWithReturnId(options);
    }

    @Override
    public void batchUpdateQuestion(List<TkQuestionnaireQuestions> needUpdate) {
        if (CollUtil.isEmpty(needUpdate)) {
            return;
        }
        questionsMapper.batchUpdateSelective(needUpdate);
    }
}
