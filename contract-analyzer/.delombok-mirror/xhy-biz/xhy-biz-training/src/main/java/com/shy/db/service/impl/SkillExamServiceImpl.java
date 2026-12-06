package com.shy.db.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DatePattern;
import cn.hutool.core.date.DateUtil;
import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.exception.ExcelAnalysisException;
import com.alibaba.excel.read.builder.ExcelReaderBuilder;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.shy.common.bo.FormAnswerItem;
import com.shy.common.bo.FormBo;
import com.shy.common.bo.FormFieldBo;
import com.shy.common.bo.FormPageBo;
import com.shy.common.bo.PageFieldBo;
import com.shy.common.dto.bizForm.UserFormDto;
import com.shy.common.enums.CosFilePathEnum;
import com.shy.common.enums.FormFieldTypeEnum;
import com.shy.common.enums.FileSuffixEnum;
import com.shy.common.enums.StaticFieldPool;
import com.shy.common.enums.SubjectEnum;
import com.shy.common.export.excel.ExcelUtils;
import com.shy.common.util.AssertUtils;
import com.shy.common.util.BatchExecutor;
import com.shy.common.util.COSClientUtils;
import com.shy.common.util.SequenceUtils;
import com.shy.db.bo.listener.SkillExamExaminerImportListener;
import com.shy.db.dao.XhySkillExamMapper;
import com.shy.db.dao.XhySkillExamPaperMapper;
import com.shy.db.dao.XhySkillExamScoreLogMapper;
import com.shy.db.dao.XhySkillExamScoreMapper;
import com.shy.db.dao.XhySkillExamUserMapper;
import com.shy.db.dao.XhySkillExaminerMapper;
import com.shy.db.dao.XhySignUpInfoMapper;
import com.shy.db.dao.XhySignUpUserMapper;
import com.shy.db.entity.XhyForm;
import com.shy.db.entity.XhyFormAnswer;
import com.shy.db.entity.XhyFormField;
import com.shy.db.entity.XhyFormPage;
import com.shy.db.entity.XhySignUpInfo;
import com.shy.db.entity.XhySignUpUser;
import com.shy.db.entity.XhySkillExam;
import com.shy.db.entity.XhySkillExamPaper;
import com.shy.db.entity.XhySkillExamScore;
import com.shy.db.entity.XhySkillExamScoreLog;
import com.shy.db.entity.XhySkillExamUser;
import com.shy.db.entity.XhySkillExaminer;
import com.shy.db.entity.XhyUser;
import com.shy.db.dto.SkillExamExaminerImportRow;
import com.shy.db.enums.SignUpTypeEnum;
import com.shy.db.service.FormService;
import com.shy.db.service.MemberUserService;
import com.shy.db.service.SignUpInfoService;
import com.shy.db.service.SignUpUserService;
import com.shy.db.service.SkillExamService;
import com.shy.db.service.UserService;
import com.shy.db.util.ZPExample;
import com.shy.db.vo.SignUpByAdminVo;
import com.shy.db.vo.SignUpUserImportVo;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.multipart.MultipartFile;
import javax.annotation.Resource;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 职业技能认定
 */
@Service
public class SkillExamServiceImpl implements SkillExamService {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(SkillExamServiceImpl.class);
    /**
     * 单次导入考评员上限
     */
    private static final int EXAMINER_IMPORT_MAX_ROWS = 1000;
    @Resource
    private XhySkillExamMapper skillExamMapper;
    @Resource
    private XhySkillExamPaperMapper skillExamPaperMapper;
    @Resource
    private XhySkillExaminerMapper skillExaminerMapper;
    @Resource
    private XhySkillExamUserMapper skillExamUserMapper;
    @Resource
    private XhySkillExamScoreMapper skillExamScoreMapper;
    @Resource
    private XhySkillExamScoreLogMapper skillExamScoreLogMapper;
    @Resource
    private XhySignUpUserMapper signUpUserMapper;
    @Resource
    private SignUpInfoService signUpInfoService;
    @Resource
    private XhySignUpInfoMapper signUpInfoMapper;
    @Resource
    private SignUpUserService signUpUserService;
    @Resource
    private FormService formService;
    @Resource
    private MemberUserService memberUserService;
    @Resource
    private UserService userService;
    @Resource
    private COSClientUtils cosClientUtils;
    /**
     * 事务外编排、只把写库段包进短事务（Excel 解析等 IO 不占事务）
     */
    @Resource
    private TransactionTemplate transactionTemplate;

    @Override
    public Map<String, Object> getExamList(Integer shId, Integer page, Integer size, String title) {
        return getExamList(shId, page, size, title, null, null);
    }

    @Override
    public Map<String, Object> getExamList(Integer shId, Integer page, Integer size, String title, Boolean publishedOnly, Long examinerUserId) {
        PageHelper.startPage(page, size);
        ZPExample example = new ZPExample(XhySkillExam.class);
        ZPExample.Criteria criteria = example.and().andEqualTo("shId", shId).andEqualTo("deleted", false);
        if (StringUtils.isNotBlank(title)) {
            criteria.andLike("title", "%" + title + "%");
        }
        if (Boolean.TRUE.equals(publishedOnly)) {
            criteria.andEqualTo("publishStatus", true);
            // MMS 考评员端：严格按考试时间显示；时间为空则不限制
            criteria.andCondition("(exam_start_time is null or exam_start_time <= now())");
            criteria.andCondition("(exam_end_time is null or exam_end_time >= now())");
            // 考评员仅能查看自己关联的批次
            if (examinerUserId != null) {
                List<Long> examIds = loadExaminerExamIds(shId, examinerUserId);
                if (CollUtil.isEmpty(examIds)) {
                    Map<String, Object> empty = new HashMap<>(2);
                    empty.put("list", Collections.emptyList());
                    empty.put("total", 0);
                    return empty;
                }
                criteria.andIn("id", examIds);
            }
        }
        example.setOrderByClause("create_time desc");
        List<XhySkillExam> list = skillExamMapper.selectByExample(example);
        Map<String, Object> map = new HashMap<>(2);
        map.put("list", list);
        map.put("total", (int) PageInfo.of(list).getTotal());
        return map;
    }

    /**
     * 考评员关联的批次 id（examId 非空）
     */
    private List<Long> loadExaminerExamIds(Integer shId, Long userId) {
        ZPExample example = new ZPExample(XhySkillExaminer.class);
        example.and().andEqualTo("shId", shId).andEqualTo("userId", userId).andEqualTo("deleted", false).andIsNotNull("examId");
        List<XhySkillExaminer> examiners = skillExaminerMapper.selectByExample(example);
        return examiners.stream().map(XhySkillExaminer::getExamId).filter(Objects::nonNull).distinct().collect(Collectors.toList());
    }

    @Override
    public XhySkillExam getExamDetail(Long id, Integer shId) {
        ZPExample example = new ZPExample(XhySkillExam.class);
        example.and().andEqualTo("id", id).andEqualTo("shId", shId).andEqualTo("deleted", false);
        XhySkillExam exam = skillExamMapper.selectByExampleLimitOne(example);
        AssertUtils.error(exam == null, "未找到考试批次！");
        XhySignUpInfo signUpInfo = signUpInfoService.getSignUpInfoBySubjectIdAndType(id, SignUpTypeEnum.SKILL_CERTIFICATION.getType());
        AssertUtils.error(signUpInfo == null, "未找到报名配置！");
        exam.setSignUpInfo(signUpInfo);
        return exam;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long addExam(XhySkillExam exam) {
        exam.setId(SequenceUtils.getLongSequence());
        exam.setDeleted(false);
        exam.setPublishStatus(exam.getPublishStatus() == null ? Boolean.FALSE : exam.getPublishStatus());
        Date now = new Date();
        exam.setCreateTime(now);
        exam.setUpdateTime(now);
        skillExamMapper.insertSelective(exam);
        addSignUpInfo(exam);
        // Bug7820：新增批次时自动创建唯一考卷，名称取批次名
        XhySkillExamPaper paper = new XhySkillExamPaper();
        paper.setShId(exam.getShId());
        paper.setExamId(exam.getId());
        paper.setTitle(exam.getTitle());
        paper.setFullScore(BigDecimal.ZERO);
        addPaper(paper);
        return exam.getId();
    }

    /**
     * 复制批次：读与校验在事务外，写库段用 TransactionTemplate 开短事务保证整体原子
     */
    @Override
    public Long copyExam(Long id, Integer shId) {
        // 源批次校验（同时取出报名配置，缺配置会在此报错）与待复制考卷，放事务外
        XhySkillExam source = getExamDetail(id, shId);
        XhySignUpInfo sourceSignUpInfo = source.getSignUpInfo();
        List<XhySkillExamPaper> sourcePapers = getPaperList(id, shId);
        String newTitle = buildCopyTitle(source.getTitle());
        return transactionTemplate.execute(status -> doCopyExam(shId, source, sourceSignUpInfo, sourcePapers, newTitle));
    }

    /**
     * 复制批次落库：新批次 + 报名配置（含报名表单）+ 考卷（含打分表单）
     */
    private Long doCopyExam(Integer shId, XhySkillExam source, XhySignUpInfo sourceSignUpInfo, List<XhySkillExamPaper> sourcePapers, String newTitle) {
        Date now = new Date();
        // 1. 新批次：内容与考试时间原样复制，副本一律为下线状态
        XhySkillExam copy = new XhySkillExam();
        copy.setId(SequenceUtils.getLongSequence());
        copy.setShId(shId);
        copy.setTitle(newTitle);
        copy.setExamContent(source.getExamContent());
        copy.setExamStartTime(source.getExamStartTime());
        copy.setExamEndTime(source.getExamEndTime());
        copy.setPublishStatus(Boolean.FALSE);
        copy.setDeleted(false);
        copy.setCreateTime(now);
        copy.setUpdateTime(now);
        skillExamMapper.insertSelective(copy);
        // 2. 报名配置：复用 signup 域复制（含报名表单与费用），再回写批次新名称
        Long newSuId = signUpInfoService.copySignUpInfo(sourceSignUpInfo.getId(), copy.getId());
        // 不能走 signUpInfoService.updateById：它对空入参会触发 setNullField 清空限额/报名时间，这里只选择性更新标题
        XhySignUpInfo signUpInfoUpdate = new XhySignUpInfo();
        signUpInfoUpdate.setId(newSuId);
        signUpInfoUpdate.setTitle(newTitle);
        signUpInfoUpdate.setUpdateTime(now);
        signUpInfoMapper.updateByPrimaryKeySelective(signUpInfoUpdate);
        // 3. 考卷 + 打分表单：表单整体复制（页/字段/评分配置），并回写 use_to=3 保持「打分表单」语义
        for (XhySkillExamPaper sourcePaper : sourcePapers) {
            XhySkillExamPaper paper = new XhySkillExamPaper();
            paper.setId(SequenceUtils.getLongSequence());
            paper.setShId(shId);
            paper.setExamId(copy.getId());
            paper.setTitle(newTitle);
            paper.setFullScore(sourcePaper.getFullScore());
            paper.setPassScore(sourcePaper.getPassScore());
            paper.setSortOrder(sourcePaper.getSortOrder());
            paper.setDeleted(false);
            paper.setCreateTime(now);
            paper.setUpdateTime(now);
            if (sourcePaper.getFormId() != null) {
                Long newFormId = formService.copyForm(sourcePaper.getFormId(), newTitle);
                paper.setFormId(newFormId);
                // formService.copyForm 内部 createForm 固定写 use_to=1，这里回写为打分表单
                XhyForm formUpdate = new XhyForm();
                formUpdate.setId(newFormId);
                formUpdate.setUseTo(3);
                formService.updateForm(formUpdate);
            }
            skillExamPaperMapper.insertSelective(paper);
        }
        return copy.getId();
    }

    /**
     * 副本名称：源名称 + "-副本"；超出 title varchar(128) 时截断源名称部分
     */
    private String buildCopyTitle(String sourceTitle) {
        String base = StringUtils.isBlank(sourceTitle) ? "考试批次" : sourceTitle;
        String suffix = "-副本";
        int maxLength = 128;
        if (base.length() + suffix.length() > maxLength) {
            base = base.substring(0, maxLength - suffix.length());
        }
        return base + suffix;
    }

    /**
     * 技能考试保存时创建报名配置（上提自 SignUpInfoService，避免 signup 域引用上游实体）。
     */
    public void addSignUpInfo(XhySkillExam skillExam) {
        XhySignUpInfo signUpInfo = skillExam.getSignUpInfo();
        if (signUpInfo == null) {
            signUpInfo = new XhySignUpInfo();
            skillExam.setSignUpInfo(signUpInfo);
        }
        signUpInfo.setShId(skillExam.getShId());
        signUpInfo.setSubjectId(skillExam.getId());
        signUpInfo.setType(SignUpTypeEnum.SKILL_CERTIFICATION.getType());
        signUpInfo.setTitle(skillExam.getTitle());
        signUpInfo.setId(SequenceUtils.getLongSequence());
        signUpInfo.setCreateTime(new Date());
        signUpInfo.setStartTime(skillExam.getExamStartTime());
        signUpInfo.setEndTime(skillExam.getExamEndTime());
        Long formId = formService.initForm(skillExam.getShId(), SubjectEnum.SKILL_CERTIFICATION, 1);
        signUpInfo.setFormId(formId);
        signUpInfoMapper.insertSelective(signUpInfo);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateExam(XhySkillExam exam) {
        XhySkillExam db = getExamDetail(exam.getId(), exam.getShId());
        exam.setUpdateTime(new Date());
        skillExamMapper.updateByPrimaryKeySelective(exam);
        XhySignUpInfo signUpInfo = exam.getSignUpInfo();
        if (signUpInfo != null && signUpInfo.getId() != null) {
            signUpInfo.setTitle(exam.getTitle());
            signUpInfo.setStartTime(exam.getExamStartTime());
            signUpInfo.setEndTime(exam.getExamEndTime());
            signUpInfoService.updateById(signUpInfo);
            signUpInfoService.updateTime(signUpInfo.getId(), signUpInfo.getStartTime(), signUpInfo.getEndTime());
        } else if (db.getSignUpInfo() != null) {
            XhySignUpInfo exist = db.getSignUpInfo();
            exist.setTitle(exam.getTitle());
            exist.setStartTime(exam.getExamStartTime());
            exist.setEndTime(exam.getExamEndTime());
            signUpInfoService.updateById(exist);
            signUpInfoService.updateTime(exist.getId(), exist.getStartTime(), exist.getEndTime());
        }
        // 批次标题变更时同步唯一考卷名称（多卷历史取第一套）
        if (StringUtils.isNotBlank(exam.getTitle()) && !Objects.equals(exam.getTitle(), db.getTitle())) {
            List<XhySkillExamPaper> papers = getPaperList(exam.getId(), exam.getShId());
            if (CollUtil.isNotEmpty(papers)) {
                XhySkillExamPaper paperUpdate = new XhySkillExamPaper();
                paperUpdate.setId(papers.get(0).getId());
                paperUpdate.setTitle(exam.getTitle());
                paperUpdate.setUpdateTime(new Date());
                skillExamPaperMapper.updateByPrimaryKeySelective(paperUpdate);
            }
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteExam(Integer shId, Long id) {
        getExamDetail(id, shId);
        skillExamMapper.logicDeleteById(id);
        signUpInfoService.deleteBySubjectId(id, shId);
        ZPExample paperExample = new ZPExample(XhySkillExamPaper.class);
        paperExample.and().andEqualTo("examId", id).andEqualTo("shId", shId).andEqualTo("deleted", false);
        List<XhySkillExamPaper> papers = skillExamPaperMapper.selectByExample(paperExample);
        for (XhySkillExamPaper paper : papers) {
            skillExamPaperMapper.logicDeleteById(paper.getId());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void online(Long id, Boolean publishStatus) {
        online(null, id, publishStatus);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void online(Integer shId, Long id, Boolean publishStatus) {
        if (shId != null) {
            // 管理端上下线是写操作，先按登录租户校验批次归属，避免仅凭 id 跨租户改状态
            getExamDetail(id, shId);
        }
        XhySkillExam update = new XhySkillExam();
        update.setId(id);
        update.setPublishStatus(publishStatus);
        update.setUpdateTime(new Date());
        skillExamMapper.updateByPrimaryKeySelective(update);
    }

    @Override
    public List<XhySkillExamPaper> getPaperList(Long examId, Integer shId) {
        ZPExample example = new ZPExample(XhySkillExamPaper.class);
        example.and().andEqualTo("examId", examId).andEqualTo("shId", shId).andEqualTo("deleted", false);
        example.setOrderByClause("sort_order, create_time");
        return skillExamPaperMapper.selectByExample(example);
    }

    @Override
    public XhySkillExamPaper getPaperDetail(Long paperId, Integer shId) {
        ZPExample example = new ZPExample(XhySkillExamPaper.class);
        example.and().andEqualTo("id", paperId).andEqualTo("shId", shId).andEqualTo("deleted", false);
        XhySkillExamPaper paper = skillExamPaperMapper.selectByExampleLimitOne(example);
        AssertUtils.error(paper == null, "未找到考卷！");
        return paper;
    }

    /**
     * 考评时间校验：考评员仅能在考试时间范围内、且批次上线时提交评分
     */
    private void assertInExamTime(Integer shId, Long examId) {
        ZPExample example = new ZPExample(XhySkillExam.class);
        example.and().andEqualTo("id", examId).andEqualTo("shId", shId).andEqualTo("deleted", false);
        XhySkillExam exam = skillExamMapper.selectByExampleLimitOne(example);
        AssertUtils.error(exam == null, "未找到考试批次！");
        Date now = new Date();
        AssertUtils.error(exam.getExamStartTime() != null && now.before(exam.getExamStartTime()), "考试尚未开始，暂不能考评！");
        AssertUtils.error(exam.getExamEndTime() != null && now.after(exam.getExamEndTime()), "考试已结束，不能再考评！");
        AssertUtils.error(!Boolean.TRUE.equals(exam.getPublishStatus()), "考试批次已下线，不能再考评！");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long addPaper(XhySkillExamPaper paper) {
        getExamDetail(paper.getExamId(), paper.getShId());
        List<XhySkillExamPaper> existPapers = getPaperList(paper.getExamId(), paper.getShId());
        AssertUtils.error(CollUtil.isNotEmpty(existPapers), "每个认定批次仅支持一套考卷！");
        paper.setId(SequenceUtils.getLongSequence());
        paper.setDeleted(false);
        Date now = new Date();
        paper.setCreateTime(now);
        paper.setUpdateTime(now);
        // 排序追加到当前最大值之后，暂不支持前端调整
        paper.setSortOrder(nextPaperSortOrder(paper.getExamId(), paper.getShId()));
        Long formId = formService.createProcessForm(paper.getShId(), 3, paper.getTitle());
        paper.setFormId(formId);
        skillExamPaperMapper.insertSelective(paper);
        return paper.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updatePaper(XhySkillExamPaper paper) {
        // 支持局部更新：仅传 id + 待改字段（如满分同步只传 fullScore）
        ZPExample example = new ZPExample(XhySkillExamPaper.class);
        example.and().andEqualTo("id", paper.getId()).andEqualTo("deleted", false);
        if (paper.getShId() != null) {
            example.and().andEqualTo("shId", paper.getShId());
        }
        XhySkillExamPaper db = skillExamPaperMapper.selectByExampleLimitOne(example);
        AssertUtils.error(db == null, "未找到考卷！");
        // 一期不支持调整排序；避免空字段误覆盖关键属性
        paper.setSortOrder(null);
        paper.setFormId(null);
        paper.setExamId(null);
        paper.setShId(null);
        paper.setUpdateTime(new Date());
        skillExamPaperMapper.updateByPrimaryKeySelective(paper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void bindingPaperForm(Integer shId, Long examId, Long formId) {
        AssertUtils.error(examId == null || formId == null, "examId 与 formId 不能为空");
        // 1. 校验认定批次存在（getExamDetail 内部按 shId + id 归属校验）
        getExamDetail(examId, shId);
        // 2. 校验表单存在且为打分表单（useTo=3），避免误绑普通登记表单
        XhyForm form = formService.getForm(formId);
        AssertUtils.error(form == null, "表单不存在");
        AssertUtils.error(form.getUseTo() == null || form.getUseTo() != 3, "只能绑定打分表单（useTo=3）");
        // 3. 取该批次唯一考卷并写入 form_id（updatePaper 明确禁止改 formId，故绑定走独立方法）
        List<XhySkillExamPaper> papers = getPaperList(examId, shId);
        AssertUtils.error(CollUtil.isEmpty(papers), "该认定批次暂无考卷");
        XhySkillExamPaper paper = new XhySkillExamPaper();
        paper.setId(papers.get(0).getId());
        paper.setFormId(formId);
        paper.setUpdateTime(new Date());
        skillExamPaperMapper.updateByPrimaryKeySelective(paper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deletePaper(Integer shId, Long paperId) {
        getPaperDetail(paperId, shId);
        skillExamPaperMapper.logicDeleteById(paperId);
    }

    @Override
    public Map<String, Object> getExaminerList(Integer shId, Long examId, Integer page, Integer size) {
        PageHelper.startPage(page, size);
        List<XhySkillExaminer> list = selectExaminerPageList(shId, examId);
        fillExaminerUserDisplay(list);
        Map<String, Object> map = new HashMap<>(2);
        map.put("list", list);
        map.put("total", (int) PageInfo.of(list).getTotal());
        return map;
    }

    /**
     * 批次考评员分页查询（协会 + 批次 + 未删除）
     */
    private List<XhySkillExaminer> selectExaminerPageList(Integer shId, Long examId) {
        ZPExample example = new ZPExample(XhySkillExaminer.class);
        example.and().andEqualTo("shId", shId).andEqualTo("examId", examId).andEqualTo("deleted", false);
        example.setOrderByClause("sort_order, create_time desc");
        return skillExaminerMapper.selectByExample(example);
    }

    /**
     * 考评员姓名/手机号按 user_id 批量回显（需求 F：不再依赖专家库）
     */
    private void fillExaminerUserDisplay(List<XhySkillExaminer> list) {
        if (CollUtil.isEmpty(list)) {
            return;
        }
        List<Long> userIds = list.stream().map(XhySkillExaminer::getUserId).filter(Objects::nonNull).distinct().collect(Collectors.toList());
        if (CollUtil.isEmpty(userIds)) {
            return;
        }
        // 只要姓名/手机号，用轻量 getByIds（getByIdsWithMemberInfo 会额外补会员信息）
        Map<Long, XhyUser> userMap = userService.getByIds(userIds);
        for (XhySkillExaminer examiner : list) {
            XhyUser user = userMap.get(examiner.getUserId());
            if (user != null) {
                examiner.setUsername(user.getUsername());
                examiner.setMobile(user.getMobile());
            }
        }
    }

    /**
     * 添加批次考评员：校验与查库在事务外，只有写库段用 TransactionTemplate 开短事务
     */
    @Override
    public void addExaminers(Integer shId, Long examId, List<Long> userIds) {
        AssertUtils.error(examId == null, "请先保存批次信息！");
        AssertUtils.error(CollUtil.isEmpty(userIds), "请选择考评员！");
        // 先校验批次归属，避免把考评员挂到其他协会的批次上
        XhySkillExam exam = skillExamMapper.selectByPrimaryKeyWithTenant(examId, shId);
        AssertUtils.error(exam == null, "批次不存在！");
        List<Long> validUserIds = filterValidExaminerUserIds(shId, userIds);
        AssertUtils.error(CollUtil.isEmpty(validUserIds), "未找到有效用户！");
        transactionTemplate.executeWithoutResult(status -> insertExaminers(shId, examId, validUserIds, nextExaminerSortOrder(shId)));
    }

    /**
     * 过滤出属于本协会、未删除且尚未加入该批次的用户；入参去重
     *
     * @return 可直接落库的 userId 列表（保持入参顺序）
     */
    private List<Long> filterValidExaminerUserIds(Integer shId, List<Long> userIds) {
        List<Long> distinctIds = userIds.stream().filter(Objects::nonNull).distinct().collect(Collectors.toList());
        if (CollUtil.isEmpty(distinctIds)) {
            return Collections.emptyList();
        }
        // 按 id 批量查用户（只要 shId / 是否删除判断，用轻量 getByIds），过滤协会与软删防越权
        Map<Long, XhyUser> userMap = userService.getByIds(distinctIds);
        return distinctIds.stream().filter(userId -> {
            XhyUser user = userMap.get(userId);
            return user != null && Objects.equals(user.getShId(), shId) && !Boolean.TRUE.equals(user.getDeleted());
        }).collect(Collectors.toList());
    }

    /**
     * 批量写考评员行：已在本批次的用户跳过，其余按 sortOrder 追加
     *
     * @return 实际写入条数
     */
    private int insertExaminers(Integer shId, Long examId, List<Long> userIds, int startSort) {
        if (CollUtil.isEmpty(userIds)) {
            return 0;
        }
        Set<Long> existUserIds = selectExaminerUserIds(shId, examId, userIds);
        Date now = new Date();
        int sort = startSort;
        int inserted = 0;
        for (Long userId : userIds) {
            if (existUserIds.contains(userId)) {
                continue;
            }
            XhySkillExaminer examiner = new XhySkillExaminer();
            examiner.setId(SequenceUtils.getLongSequence());
            examiner.setShId(shId);
            examiner.setExamId(examId);
            examiner.setUserId(userId);
            examiner.setSortOrder(sort++);
            examiner.setDeleted(false);
            examiner.setCreateTime(now);
            examiner.setUpdateTime(now);
            skillExaminerMapper.insertSelective(examiner);
            // 同一次入参内去重后的列表不会重复，但仍加入集合，防止调用方传入重复项
            existUserIds.add(userId);
            inserted++;
        }
        return inserted;
    }

    /**
     * 该批次已存在的考评员 userId（仅查入参涉及的用户）
     */
    private Set<Long> selectExaminerUserIds(Integer shId, Long examId, List<Long> userIds) {
        ZPExample existExample = new ZPExample(XhySkillExaminer.class);
        existExample.and().andEqualTo("shId", shId).andEqualTo("examId", examId).andEqualTo("deleted", false).andIn("userId", userIds);
        return skillExaminerMapper.selectByExample(existExample).stream().map(XhySkillExaminer::getUserId).filter(Objects::nonNull).collect(Collectors.toSet());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteExaminer(Integer shId, Long id) {
        ZPExample example = new ZPExample(XhySkillExaminer.class);
        example.and().andEqualTo("id", id).andEqualTo("shId", shId).andEqualTo("deleted", false);
        XhySkillExaminer examiner = skillExaminerMapper.selectByExampleLimitOne(example);
        AssertUtils.error(examiner == null, "考评员不存在！");
        skillExaminerMapper.logicDeleteById(id);
    }

    @Override
    public String getExaminerImportTemplate(Integer shId) {
        // 固定两列表头（姓名、手机号），不依赖表单配置
        List<List<String>> headers = new ArrayList<>(2);
        headers.add(Collections.singletonList("姓名"));
        headers.add(Collections.singletonList("手机号"));
        byte[] bytes = ExcelUtils.writeExcel(Collections.emptyList(), "考评员导入模板", headers, null);
        return cosClientUtils.uploadTmpFile(bytes, CosFilePathEnum.EXCEL, FileSuffixEnum.XLSX);
    }

    /**
     * 导入考评员：Excel 解析、批量查用户/查已有考评员都在事务外，只有落库段开短事务
     */
    @Override
    public Map<String, Object> importExaminers(Integer shId, Long examId, MultipartFile file) throws IOException {
        AssertUtils.error(examId == null, "请先保存批次信息！");
        AssertUtils.error(file == null || file.isEmpty(), "请上传文件！");
        getExamDetail(examId, shId);
        List<SkillExamExaminerImportRow> rows = readExaminerImportRows(file);
        AssertUtils.error(CollUtil.isEmpty(rows), "未解析到有效数据！");
        // 第一轮：空值、文件内手机号重复先判掉，其余按手机号收集待匹配
        List<String> emptyNames = new ArrayList<>();
        List<String> duplicateNames = new ArrayList<>();
        List<String> notFoundNames = new ArrayList<>();
        List<String> existsNames = new ArrayList<>();
        Map<String, String> nameByMobile = new LinkedHashMap<>();
        Set<String> seenMobiles = new HashSet<>();
        for (SkillExamExaminerImportRow row : rows) {
            String username = row == null ? null : StringUtils.trimToNull(row.getUsername());
            String mobile = row == null ? null : StringUtils.trimToNull(row.getMobile());
            if (username == null || mobile == null) {
                emptyNames.add(username != null ? username : (mobile != null ? mobile : "未填写姓名/手机号"));
                continue;
            }
            if (!seenMobiles.add(mobile)) {
                duplicateNames.add(username);
                continue;
            }
            nameByMobile.put(mobile, username);
        }
        // 第二轮：一次批量按手机号查本协会用户（需求 F：不再校验专家库）
        List<String> mobiles = new ArrayList<>(nameByMobile.keySet());
        Map<String, XhyUser> mobileUserMap = CollUtil.isEmpty(mobiles) ? Collections.emptyMap() : userService.getByMobiles(shId, mobiles);
        Map<String, Long> importUserIdByMobile = new LinkedHashMap<>();
        for (Map.Entry<String, String> entry : nameByMobile.entrySet()) {
            XhyUser user = mobileUserMap.get(entry.getKey());
            if (user == null || !Objects.equals(user.getShId(), shId)) {
                notFoundNames.add(entry.getValue());
                continue;
            }
            importUserIdByMobile.put(entry.getKey(), user.getId());
        }
        // 第三轮：一次批量查本批次已有考评员，已在名单的计入失败
        if (!importUserIdByMobile.isEmpty()) {
            Set<Long> existUserIds = selectExaminerUserIds(shId, examId, new ArrayList<>(importUserIdByMobile.values()));
            Iterator<Map.Entry<String, Long>> iterator = importUserIdByMobile.entrySet().iterator();
            while (iterator.hasNext()) {
                Map.Entry<String, Long> entry = iterator.next();
                if (existUserIds.contains(entry.getValue())) {
                    existsNames.add(nameByMobile.get(entry.getKey()));
                    iterator.remove();
                }
            }
        }
        // 落库是本方法唯一的写库段，单独开短事务（事务内不持任何 IO/外部调用）
        Integer insertedCount = transactionTemplate.execute(status -> insertExaminers(shId, examId, new ArrayList<>(importUserIdByMobile.values()), nextExaminerSortOrder(shId)));
        int successCount = insertedCount == null ? 0 : insertedCount;
        Map<String, Object> result = new HashMap<>(4);
        result.put("successCount", successCount);
        result.put("failCount", emptyNames.size() + duplicateNames.size() + notFoundNames.size() + existsNames.size());
        List<String> failReasons = new ArrayList<>(4);
        addExaminerFailReason(failReasons, emptyNames, "姓名或手机号为空");
        addExaminerFailReason(failReasons, duplicateNames, "文件中手机号重复");
        addExaminerFailReason(failReasons, notFoundNames, "不在系统中");
        addExaminerFailReason(failReasons, existsNames, "已是该批次考评员");
        result.put("failReasons", failReasons);
        return result;
    }

    /**
     * 解析考评员导入 Excel（一行表头：姓名、手机号）
     * 行数在监听器里实时判断，超过上限立即中断解析，不等整个文件读完
     */
    private List<SkillExamExaminerImportRow> readExaminerImportRows(MultipartFile file) throws IOException {
        SkillExamExaminerImportListener listener = new SkillExamExaminerImportListener(EXAMINER_IMPORT_MAX_ROWS);
        ExcelReaderBuilder read = EasyExcel.read(file.getInputStream(), SkillExamExaminerImportRow.class, listener);
        read.headRowNumber(1);
        read.autoTrim(true);
        read.autoCloseStream(true);
        try {
            read.sheet().doRead();
        } catch (ExcelAnalysisException e) {
            // 只有「行数超限的主动中断」才吞掉，其它解析异常照常抛出
            if (!listener.isOverLimit()) {
                throw e;
            }
            log.info("考评员导入行数超过 {}，已提前结束解析", EXAMINER_IMPORT_MAX_ROWS);
        }
        AssertUtils.error(listener.isOverLimit(), "单次导入数据建议不超过 " + EXAMINER_IMPORT_MAX_ROWS + " 条");
        return listener.getRows();
    }

    /**
     * 按原因分组拼接失败提示：同一原因的姓名顿号连接
     */
    private void addExaminerFailReason(List<String> target, List<String> names, String reason) {
        if (CollUtil.isEmpty(names)) {
            return;
        }
        target.add(names.stream().filter(Objects::nonNull).distinct().collect(Collectors.joining("、")) + reason);
    }

    @Override
    public boolean isExaminer(Integer shId, Long userId) {
        if (shId == null || userId == null) {
            return false;
        }
        // 仅关联了批次（examId 非空）的考评员才有效；旧全局数据视为无效
        ZPExample example = new ZPExample(XhySkillExaminer.class);
        example.and().andEqualTo("shId", shId).andEqualTo("userId", userId).andEqualTo("deleted", false).andIsNotNull("examId");
        return skillExaminerMapper.selectCountByExample(example) > 0;
    }

    @Override
    public boolean isExamExaminer(Integer shId, Long examId, Long userId) {
        if (shId == null || examId == null || userId == null) {
            return false;
        }
        ZPExample example = new ZPExample(XhySkillExaminer.class);
        example.and().andEqualTo("shId", shId).andEqualTo("examId", examId).andEqualTo("userId", userId).andEqualTo("deleted", false);
        return skillExaminerMapper.selectCountByExample(example) > 0;
    }

    @Override
    public boolean isPaperExaminer(Integer shId, Long paperId, Long userId) {
        if (shId == null || paperId == null || userId == null) {
            return false;
        }
        XhySkillExamPaper paper = getPaperDetail(paperId, shId);
        return isExamExaminer(shId, paper.getExamId(), userId);
    }

    @Override
    public Map<String, Object> getCandidateList(Integer shId, Long examId, String keyword, Integer page, Integer size) {
        XhySignUpInfo signUpInfo = signUpInfoService.getSignUpInfoBySubjectIdAndType(examId, SignUpTypeEnum.SKILL_CERTIFICATION.getType());
        AssertUtils.error(signUpInfo == null, "未找到报名配置！");
        int pageNum = page == null || page < 1 ? 1 : page;
        int pageSize = size == null || size < 1 ? 10 : size;
        ZPExample example = buildRegisteredSignUserExample(shId, signUpInfo.getId(), examId, keyword);
        if (example == null) {
            Map<String, Object> empty = new HashMap<>(4);
            empty.put("list", Collections.emptyList());
            empty.put("total", 0);
            empty.put("suId", signUpInfo.getId());
            empty.put("formId", signUpInfo.getFormId());
            return empty;
        }
        example.setOrderByClause("create_time desc");
        PageHelper.startPage(pageNum, pageSize);
        List<XhySignUpUser> signUsers = signUpUserMapper.selectByExample(example);
        int total = (int) PageInfo.of(signUsers).getTotal();
        fillSignUserDisplay(shId, examId, signUpInfo.getFormId(), signUsers);
        Map<String, Object> map = new HashMap<>(4);
        map.put("list", signUsers);
        map.put("total", total);
        map.put("suId", signUpInfo.getId());
        map.put("formId", signUpInfo.getFormId());
        return map;
    }

    @Override
    public Map<String, Object> getExamUserCandidateList(Integer shId, Long examId, Long paperId, String keyword, Integer evaluateStatus, Integer page, Integer size) {
        XhySignUpInfo signUpInfo = signUpInfoService.getSignUpInfoBySubjectIdAndType(examId, SignUpTypeEnum.SKILL_CERTIFICATION.getType());
        AssertUtils.error(signUpInfo == null, "未找到报名配置！");
        int pageNum = page == null || page < 1 ? 1 : page;
        int pageSize = size == null || size < 1 ? 10 : size;
        return buildExamUserCandidateList(shId, examId, paperId, keyword, evaluateStatus, pageNum, pageSize, signUpInfo);
    }

    /**
     * 已报名人员查询条件；关键字无匹配时返回 null
     */
    private ZPExample buildRegisteredSignUserExample(Integer shId, Long suId, Long examId, String keyword) {
        ZPExample example = new ZPExample(XhySignUpUser.class);
        if (StringUtils.isBlank(keyword)) {
            example.or().andEqualTo("shId", shId).andEqualTo("suId", suId).andGreaterThanOrEqualTo("registrationStatus", 1).andEqualTo("deleted", 0);
            return example;
        }
        String kw = keyword.trim();
        List<Long> matchedSignUserIds = skillExamUserMapper.findSignUserIdsByKeyword(shId, examId, kw, StaticFieldPool.ID_CARD.getId());
        List<Long> signUserIds = findSignUserIdsByAdmission(examId, kw);
        if (CollUtil.isEmpty(matchedSignUserIds) && CollUtil.isEmpty(signUserIds)) {
            return null;
        }
        if (CollUtil.isNotEmpty(matchedSignUserIds)) {
            example.or().andEqualTo("shId", shId).andEqualTo("suId", suId).andGreaterThanOrEqualTo("registrationStatus", 1).andEqualTo("deleted", 0).andIn("id", matchedSignUserIds);
        }
        if (CollUtil.isNotEmpty(signUserIds)) {
            example.or().andEqualTo("shId", shId).andEqualTo("suId", suId).andGreaterThanOrEqualTo("registrationStatus", 1).andEqualTo("deleted", 0).andIn("id", signUserIds);
        }
        return example;
    }

    private List<Long> findSignUserIdsByAdmission(Long examId, String keyword) {
        ZPExample example = new ZPExample(XhySkillExamUser.class);
        example.and().andEqualTo("examId", examId).andEqualTo("deleted", false).andLike("admissionNo", "%" + keyword + "%");
        List<XhySkillExamUser> list = skillExamUserMapper.selectByExample(example);
        if (CollUtil.isEmpty(list)) {
            return Collections.emptyList();
        }
        return list.stream().map(XhySkillExamUser::getSignUserId).filter(Objects::nonNull).distinct().collect(Collectors.toList());
    }

    /**
     * 身份证读取本场报名答案，避免编辑报名资料后仍展示账号档案的旧值。
     */
    private void fillSignUserDisplay(Integer shId, Long examId, Long formId, List<XhySignUpUser> list) {
        if (CollUtil.isEmpty(list)) {
            return;
        }
        List<Long> signUserIds = list.stream().map(XhySignUpUser::getId).filter(Objects::nonNull).collect(Collectors.toList());
        Map<Long, String> idCardMap = loadRegistrationIdCards(shId, formId, signUserIds);
        Map<Long, String> admissionMap = loadAdmissionNoBySignUserIds(examId, signUserIds);
        for (XhySignUpUser signUser : list) {
            signUser.setIdCard(idCardMap.getOrDefault(signUser.getId(), ""));
            String admissionNo = admissionMap.get(signUser.getId());
            if (StringUtils.isBlank(admissionNo) && formId != null) {
                admissionNo = resolveAdmissionNo(shId, formId, signUser.getId());
            }
            signUser.setAdmissionNo(admissionNo);
        }
    }

    private Map<Long, String> loadRegistrationIdCards(Integer shId, Long formId, List<Long> signUserIds) {
        Map<Long, String> idCardMap = new HashMap<>();
        if (formId == null || CollUtil.isEmpty(signUserIds)) {
            return idCardMap;
        }
        // 复用表单的答案键解析；缺失或显式清空均不回退到用户档案。
        for (XhyFormAnswer answer : formService.getAnsByRecordIds(shId, formId, signUserIds)) {
            if (answer.getAnswers() == null) {
                continue;
            }
            for (FormFieldBo field : answer.getAnswers()) {
                if (StaticFieldPool.ID_CARD.getFieldProperty().equals(field.getFieldProperty())) {
                    idCardMap.putIfAbsent(answer.getRecordId(), StringUtils.defaultString(field.getAnswer()));
                }
            }
        }
        return idCardMap;
    }

    /**
     * 从考生拓展表批量取准考证号（同一报名可能对应多卷，取非空第一条）
     */
    private Map<Long, String> loadAdmissionNoBySignUserIds(Long examId, List<Long> signUserIds) {
        if (examId == null || CollUtil.isEmpty(signUserIds)) {
            return Collections.emptyMap();
        }
        ZPExample example = new ZPExample(XhySkillExamUser.class);
        example.and().andEqualTo("examId", examId).andEqualTo("deleted", false).andIn("signUserId", signUserIds);
        List<XhySkillExamUser> examUsers = skillExamUserMapper.selectByExample(example);
        if (CollUtil.isEmpty(examUsers)) {
            return Collections.emptyMap();
        }
        Map<Long, String> map = new HashMap<>();
        for (XhySkillExamUser examUser : examUsers) {
            if (examUser.getSignUserId() == null || StringUtils.isBlank(examUser.getAdmissionNo())) {
                continue;
            }
            map.putIfAbsent(examUser.getSignUserId(), examUser.getAdmissionNo());
        }
        return map;
    }

    /**
     * 按批次查考生拓展记录；paperId 仅用于校验考卷归属
     * evaluateStatus：null全部，0待考评，2已考评，3已弃考
     */
    private Map<String, Object> buildExamUserCandidateList(Integer shId, Long examId, Long paperId, String keyword, Integer evaluateStatus, int pageNum, int pageSize, XhySignUpInfo signUpInfo) {
        if (paperId != null) {
            getPaperDetail(paperId, shId);
        }
        ZPExample example = buildExamUserCandidateExample(shId, examId, keyword, evaluateStatus);
        example.setOrderByClause("create_time desc");
        PageHelper.startPage(pageNum, pageSize);
        List<XhySkillExamUser> pageList = skillExamUserMapper.selectByExample(example);
        int total = (int) PageInfo.of(pageList).getTotal();
        fillExamUserDisplay(shId, examId, pageList);
        Map<String, Object> map = new HashMap<>(4);
        map.put("list", pageList);
        map.put("total", total);
        map.put("suId", signUpInfo.getId());
        map.put("formId", signUpInfo.getFormId());
        if (paperId != null) {
            map.put("paperId", paperId);
        }
        return map;
    }

    /**
     * 姓名、手机和身份证按本场报名匹配，准考证号使用考生拓展资料。
     */
    private ZPExample buildExamUserCandidateExample(Integer shId, Long examId, String keyword, Integer evaluateStatus) {
        ZPExample example = new ZPExample(XhySkillExamUser.class);
        if (StringUtils.isBlank(keyword)) {
            ZPExample.Criteria criteria = example.and().andEqualTo("shId", shId).andEqualTo("examId", examId).andEqualTo("deleted", false);
            appendEvaluateStatus(criteria, evaluateStatus);
            return example;
        }
        String kw = keyword.trim();
        List<Long> matchedSignUserIds = skillExamUserMapper.findSignUserIdsByKeyword(shId, examId, kw, StaticFieldPool.ID_CARD.getId());
        String admissionLike = "%" + kw + "%";
        if (CollUtil.isNotEmpty(matchedSignUserIds)) {
            ZPExample.Criteria byUser = example.or().andEqualTo("shId", shId).andEqualTo("examId", examId).andEqualTo("deleted", false).andIn("signUserId", matchedSignUserIds);
            appendEvaluateStatus(byUser, evaluateStatus);
        }
        ZPExample.Criteria byAdmission = example.or().andEqualTo("shId", shId).andEqualTo("examId", examId).andEqualTo("deleted", false).andLike("admissionNo", admissionLike);
        appendEvaluateStatus(byAdmission, evaluateStatus);
        return example;
    }

    private void appendEvaluateStatus(ZPExample.Criteria criteria, Integer evaluateStatus) {
        if (evaluateStatus == null) {
            return;
        }
        if (Objects.equals(evaluateStatus, 2)) {
            criteria.andEqualTo("scoreStatus", 2);
        } else if (Objects.equals(evaluateStatus, 3)) {
            criteria.andEqualTo("scoreStatus", 3);
        } else if (Objects.equals(evaluateStatus, 0)) {
            // 待考评：未开始/评分中（含 null）
            criteria.andCondition("(score_status is null or score_status in (0, 1))");
        }
    }

    // 大批量导入不要整体包一个长事务（否则整个导入期间长时间占连接、持锁，拖慢并发的 UPDATE/INSERT）：
    // 代报名 batchSignUpByAdmin 已自带事务；考生拓展记录 ensureExamUsersForSignUsers 改为批量、语句自动提交。
    /**
     * 导入考生：解析 Excel → 代报名并同步创建考生拓展记录
     */
    @Override
    public int importCandidates(Integer shId, Long examId, MultipartFile file) throws IOException {
        XhySkillExam examDetail = getExamDetail(examId, shId);
        XhySignUpInfo signUpInfo = examDetail.getSignUpInfo();
        List<SignUpUserImportVo> importVos = signUpUserService.importSignUpInfo(shId, examId, SignUpTypeEnum.SKILL_CERTIFICATION.getType(), file);
        AssertUtils.error(CollUtil.isEmpty(importVos), "未解析到有效考生数据！");
        List<XhySignUpUser> signUpUsers = convertImportVosToSignUpUsers(shId, importVos);
        SignUpByAdminVo vo = new SignUpByAdminVo();
        vo.setShId(shId);
        vo.setSuId(signUpInfo.getId());
        vo.setSignUpUserList(signUpUsers);
        vo.setHasPayed(true);
        vo.setRecoverExist(true);
        // 一期免费导入，不合并订单，避免走 doMergeOrder → genActOrder
        vo.setMergeOrder(false);
        vo.setCost(BigDecimal.ZERO);
        vo.setNotifyAttendees(false);
        batchSignUpAndEnsureExamUsers(shId, examId, vo);
        return signUpUsers.size();
    }

    /**
     * 删除报名考生：软删拓展记录与评分后，再走报名侧删除
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteCandidate(Integer shId, Long examId, Long signUserId, Long optUserId) {
        AssertUtils.error(shId == null || examId == null || signUserId == null, "参数错误！");
        getExamDetail(examId, shId);
        XhySignUpUser signUpUser = signUpUserService.getById(signUserId);
        AssertUtils.error(signUpUser == null || !Objects.equals(signUpUser.getShId(), shId), "考生报名记录不存在！");
        XhySignUpInfo signUpInfo = signUpInfoService.getSignUpInfoById(signUpUser.getSuId());
        AssertUtils.error(signUpInfo == null || !Objects.equals(signUpInfo.getType(), SignUpTypeEnum.SKILL_CERTIFICATION.getType()) || !Objects.equals(signUpInfo.getSubjectId(), examId), "考生不属于当前技能认定批次！");
        softDeleteExamUserAndScores(shId, examId, signUserId);
        signUpUserService.deleteUser(signUserId, optUserId);
    }

    /**
     * 软删该报名对应的考生拓展及评分记录
     */
    private void softDeleteExamUserAndScores(Integer shId, Long examId, Long signUserId) {
        ZPExample examUserExample = new ZPExample(XhySkillExamUser.class);
        examUserExample.and().andEqualTo("shId", shId).andEqualTo("examId", examId).andEqualTo("signUserId", signUserId).andEqualTo("deleted", false);
        List<XhySkillExamUser> examUsers = skillExamUserMapper.selectByExample(examUserExample);
        if (CollUtil.isEmpty(examUsers)) {
            return;
        }
        Date now = new Date();
        List<Long> examUserIds = examUsers.stream().map(XhySkillExamUser::getId).collect(Collectors.toList());
        ZPExample scoreExample = new ZPExample(XhySkillExamScore.class);
        scoreExample.and().andEqualTo("shId", shId).andIn("examUserId", examUserIds).andEqualTo("deleted", false);
        XhySkillExamScore scoreUpdate = new XhySkillExamScore();
        scoreUpdate.setDeleted(true);
        scoreUpdate.setUpdateTime(now);
        skillExamScoreMapper.updateByExampleSelective(scoreUpdate, scoreExample);
        for (XhySkillExamUser examUser : examUsers) {
            skillExamUserMapper.logicDeleteById(examUser.getId());
        }
    }

    /**
     * 调用报名侧代报名，成功后同步创建考生拓展记录（一人一条）
     */
    private void batchSignUpAndEnsureExamUsers(Integer shId, Long examId, SignUpByAdminVo vo) {
        signUpUserService.batchSignUpByAdmin(vo);
        if (CollUtil.isEmpty(vo.getSignUpUserList())) {
            return;
        }
        List<XhySignUpUser> registered = vo.getSignUpUserList().stream().filter(e -> e != null && Objects.equals(e.getRegistrationStatus(), 1)).collect(Collectors.toList());
        ensureExamUsersForSignUsers(shId, examId, registered);
    }

    /**
     * 将 Excel 解析结果转为代报名所需的报名人员结构
     */
    private List<XhySignUpUser> convertImportVosToSignUpUsers(Integer shId, List<SignUpUserImportVo> importVos) {
        List<XhySignUpUser> list = new ArrayList<>(importVos.size());
        for (SignUpUserImportVo importVo : importVos) {
            UserFormDto user = importVo.getUser();
            AssertUtils.error(user == null, "导入数据缺少用户信息！");
            XhySignUpUser signUpUser = new XhySignUpUser();
            BeanUtils.copyProperties(user, signUpUser);
            signUpUser.setShId(shId);
            signUpUser.setUserId(user.getUserId());
            signUpUser.setMemberId(importVo.getMemberId());
            signUpUser.setMultiFees(Collections.emptyList());
            signUpUser.setCost(BigDecimal.ZERO);
            XhyFormAnswer formAnswer = new XhyFormAnswer();
            List<FormFieldBo> answers = CollUtil.isNotEmpty(importVo.getConfigList()) ? importVo.getConfigList() : user.getFormAnswers();
            formAnswer.setAnswers(answers == null ? Collections.emptyList() : answers);
            signUpUser.setFormAnswers(formAnswer);
            // 准考证号直接取解析出的答案（field_property=admissionNo），无需再回查 xhy_form_answer
            signUpUser.setAdmissionNo(extractAdmissionNo(answers));
            list.add(signUpUser);
        }
        return list;
    }

    /**
     * 从表单答案里抽取准考证号（field_property=admissionNo），无则返回 null。
     */
    private String extractAdmissionNo(List<FormFieldBo> answers) {
        if (answers == null) {
            return null;
        }
        for (FormFieldBo field : answers) {
            if ("admissionNo".equals(field.getFieldProperty()) && StringUtils.isNotBlank(field.getAnswer())) {
                return field.getAnswer();
            }
        }
        return null;
    }

    @Override
    public Map<String, Object> getScoreResultList(Integer shId, Long examId, Long paperId, String keyword, Integer scoreStatus, Integer passStatus, Integer page, Integer size) {
        int pageNum = page == null || page < 1 ? 1 : page;
        int pageSize = size == null || size < 1 ? 10 : size;
        // 一人一行：用 exam_user 上已落库的总分/状态分页；指定考卷时只保留该卷有分的考生
        ZPExample example = buildExamUserCandidateExample(shId, examId, keyword, null);
        XhySkillExamPaper resultPaper = resolvePaper(shId, examId, paperId);
        BigDecimal passScore = passStatus == null ? null : (resultPaper != null ? resultPaper.getPassScore() : null);
        appendScoreResultFilter(example, shId, examId, paperId, scoreStatus, passStatus, passScore, resultPaper);
        if (example.getOredCriteria().isEmpty()) {
            Map<String, Object> empty = new HashMap<>(2);
            empty.put("list", Collections.emptyList());
            empty.put("total", 0);
            return empty;
        }
        example.setOrderByClause("create_time desc");
        PageHelper.startPage(pageNum, pageSize);
        List<XhySkillExamUser> examUsers = skillExamUserMapper.selectByExample(example);
        int total = (int) PageInfo.of(examUsers).getTotal();
        fillExamUserDisplay(shId, examId, examUsers);
        if (CollUtil.isNotEmpty(examUsers)) {
            if (resultPaper != null && (paperId != null || passStatus != null)) {
                // 指定考卷，或按通过/未通过筛选时，现算该卷总分与通过状态（与前端显示一致）
                Map<Long, List<XhySkillExamScore>> scoresByUser = loadScoresByExamUsers(shId, examId, resultPaper.getId(), examUsers);
                for (XhySkillExamUser examUser : examUsers) {
                    List<XhySkillExamScore> paperScores = scoresByUser.getOrDefault(examUser.getId(), Collections.emptyList());
                    fillPaperScoreResult(examUser, resultPaper, paperScores);
                }
            } else {
                // 未选考卷：按全部评分字段重算展示状态，并回写纠正历史误判的「已完成」
                for (XhySkillExamUser examUser : examUsers) {
                    refreshExamUserScoreStatus(examUser);
                }
            }
        }
        Map<String, Object> map = new HashMap<>(2);
        map.put("list", examUsers);
        map.put("total", total);
        return map;
    }

    /**
     * 成绩列表附加条件：已开评；可选评分状态、考卷
     */
    private void appendScoreResultFilter(ZPExample example, Integer shId, Long examId, Long paperId, Integer scoreStatus, Integer passStatus, BigDecimal passScore, XhySkillExamPaper resultPaper) {
        List<ZPExample.Criteria> criteriaList = example.getOredCriteria();
        if (CollUtil.isEmpty(criteriaList)) {
            return;
        }
        List<Long> paperExamUserIds = null;
        if (paperId != null && passStatus == null) {
            // 未按通过/未通过筛选时，仅保留该卷有评分的考生；
            // 按通过/未通过筛选时由 finishedExamUserIds 覆盖（其必然有该卷评分），无需重复查询
            ZPExample scoreExample = new ZPExample(XhySkillExamScore.class);
            scoreExample.and().andEqualTo("shId", shId).andEqualTo("examId", examId).andEqualTo("paperId", paperId).andEqualTo("deleted", false);
            paperExamUserIds = skillExamScoreMapper.selectByExample(scoreExample).stream().map(XhySkillExamScore::getExamUserId).filter(Objects::nonNull).distinct().collect(Collectors.toList());
            if (CollUtil.isEmpty(paperExamUserIds)) {
                criteriaList.clear();
                return;
            }
        }
        // 通过/未通过筛选需要明确结果：无及格分、或该卷没有已完成评分的考生时，直接返回空
        List<Long> finishedExamUserIds = null;
        if (passStatus != null) {
            if (resultPaper == null || (passScore == null && !Objects.equals(passStatus, 0))) {
                criteriaList.clear();
                return;
            }
            // 没填及格分时，只有已弃考算未通过
            if (passScore == null) {
                for (ZPExample.Criteria criteria : criteriaList) {
                    criteria.andEqualTo("scoreStatus", 3);
                }
                return;
            }
            finishedExamUserIds = loadFinishedExamUserIds(shId, resultPaper.getId(), resultPaper.getFormId());
            if (CollUtil.isEmpty(finishedExamUserIds)) {
                criteriaList.clear();
                return;
            }
        }
        for (ZPExample.Criteria criteria : criteriaList) {
            if (passStatus != null) {
                // 通过/未通过：仅「所有评分字段均有评分」的考生，按落库总分 vs 及格分判定（与现算 finished 一致）
                criteria.andIn("id", finishedExamUserIds);
                if (passStatus == 1) {
                    criteria.andGreaterThanOrEqualTo("totalScore", passScore);
                    // 已弃考固定未通过，及格分为 0 时 0>=0 不能把弃考算进通过
                    criteria.andCondition("(score_status is null or score_status <> 3)");
                } else if (passStatus == 0) {
                    // 已弃考总分是 0，及格分也是 0 时不能靠小于号筛出来
                    criteria.andCondition("(total_score < " + passScore.toPlainString() + " or score_status = 3)");
                }
            } else if (scoreStatus != null) {
                criteria.andEqualTo("scoreStatus", scoreStatus);
            } else {
                // 仅展示已开评
                criteria.andGreaterThanOrEqualTo("scoreStatus", 1);
            }
            if (paperExamUserIds != null) {
                criteria.andIn("id", paperExamUserIds);
            }
        }
    }

    /**
     * 该卷「已完成评分」的考生：distinct field_id 覆盖该表单全部评分字段（与 isPaperFieldsAllScored 口径一致）
     */
    private List<Long> loadFinishedExamUserIds(Integer shId, Long paperId, Long formId) {
        Set<Long> scoreFieldIds = formService.getFields(shId, formId, false).stream().filter(f -> "score".equals(f.getBzType())).map(XhyFormField::getId).collect(Collectors.toSet());
        if (CollUtil.isEmpty(scoreFieldIds)) {
            return Collections.emptyList();
        }
        ZPExample scoreExample = new ZPExample(XhySkillExamScore.class);
        scoreExample.and().andEqualTo("shId", shId).andEqualTo("paperId", paperId).andEqualTo("deleted", false);
        List<XhySkillExamScore> scores = skillExamScoreMapper.selectByExample(scoreExample);
        if (CollUtil.isEmpty(scores)) {
            return Collections.emptyList();
        }
        Map<Long, Set<Long>> fieldIdsByUser = new HashMap<>();
        for (XhySkillExamScore score : scores) {
            if (score.getExamUserId() == null || score.getFieldId() == null) {
                continue;
            }
            fieldIdsByUser.computeIfAbsent(score.getExamUserId(), k -> new HashSet<>()).add(score.getFieldId());
        }
        return fieldIdsByUser.entrySet().stream().filter(e -> e.getValue().containsAll(scoreFieldIds)).map(Map.Entry::getKey).collect(Collectors.toList());
    }

    /**
     * 通过/未通过筛选时取及格分：指定考卷用该卷及格分，否则用批次唯一考卷的及格分
     */
    /**
     * 取成绩列表对应考卷：指定 paperId 用该卷，否则用批次唯一考卷
     */
    private XhySkillExamPaper resolvePaper(Integer shId, Long examId, Long paperId) {
        if (paperId != null) {
            return getPaperDetail(paperId, shId);
        }
        List<XhySkillExamPaper> papers = getPaperList(examId, shId);
        return CollUtil.isNotEmpty(papers) ? papers.get(0) : null;
    }

    @Override
    public String exportScoreResult(Integer shId, Long examId, Long paperId, String keyword, Integer scoreStatus, Integer passStatus) {
        ZPExample example = buildExamUserCandidateExample(shId, examId, keyword, null);
        XhySkillExamPaper resultPaper = resolvePaper(shId, examId, paperId);
        BigDecimal passScore = passStatus == null ? null : (resultPaper != null ? resultPaper.getPassScore() : null);
        appendScoreResultFilter(example, shId, examId, paperId, scoreStatus, passStatus, passScore, resultPaper);
        if (example.getOredCriteria().isEmpty()) {
            AssertUtils.error(true, "暂无数据可导出！");
        }
        example.setOrderByClause("create_time desc");
        List<XhySkillExamUser> examUsers = skillExamUserMapper.selectByExample(example);
        fillExamUserDisplay(shId, examId, examUsers);
        if (CollUtil.isNotEmpty(examUsers) && resultPaper != null && (paperId != null || passStatus != null)) {
            // 指定考卷，或按通过/未通过筛选时，现算该卷总分与通过状态（与前端列表一致）
            Map<Long, List<XhySkillExamScore>> scoresByUser = loadScoresByExamUsers(shId, examId, resultPaper.getId(), examUsers);
            for (XhySkillExamUser examUser : examUsers) {
                fillPaperScoreResult(examUser, resultPaper, scoresByUser.getOrDefault(examUser.getId(), Collections.emptyList()));
            }
        }
        AssertUtils.error(CollUtil.isEmpty(examUsers), "暂无数据可导出！");
        List<List<String>> headers = new ArrayList<>();
        headers.add(Collections.singletonList("姓名"));
        headers.add(Collections.singletonList("身份证"));
        headers.add(Collections.singletonList("准考证号"));
        headers.add(Collections.singletonList("考卷"));
        headers.add(Collections.singletonList("总分"));
        headers.add(Collections.singletonList("通过"));
        headers.add(Collections.singletonList("评分状态"));
        headers.add(Collections.singletonList("完成时间"));
        List<List<String>> data = new ArrayList<>();
        for (XhySkillExamUser e : examUsers) {
            List<String> row = new ArrayList<>();
            row.add(e.getUsername() == null ? "" : e.getUsername());
            row.add(e.getIdCard() == null ? "" : e.getIdCard());
            row.add(e.getAdmissionNo() == null ? "" : e.getAdmissionNo());
            row.add(e.getPaperTitle() == null ? "" : e.getPaperTitle());
            row.add(e.getTotalScore() == null ? "" : e.getTotalScore().toString());
            row.add(passStatusText(e.getPassStatus()));
            row.add(scoreStatusText(e.getScoreStatus()));
            row.add(e.getFinishTime() == null ? "" : DateUtil.format(e.getFinishTime(), DatePattern.NORM_DATETIME_PATTERN));
            data.add(row);
        }
        byte[] bytes = ExcelUtils.writeExcel(data, "成绩导出", headers, null);
        return cosClientUtils.uploadFile(bytes, shId, CosFilePathEnum.EXCEL, FileSuffixEnum.XLSX);
    }

    private String passStatusText(Integer passStatus) {
        if (passStatus == null || passStatus == -1) {
            return "";
        }
        return passStatus == 1 ? "通过" : "未通过";
    }

    private String scoreStatusText(Integer scoreStatus) {
        if (scoreStatus == null || scoreStatus == 0) {
            return "未开始";
        }
        if (Objects.equals(scoreStatus, 3)) {
            return "已弃考";
        }
        return scoreStatus == 2 ? "已完成" : "评分中";
    }

    private Map<Long, List<XhySkillExamScore>> loadScoresByExamUsers(Integer shId, Long examId, Long paperId, List<XhySkillExamUser> examUsers) {
        List<Long> examUserIds = examUsers.stream().map(XhySkillExamUser::getId).collect(Collectors.toList());
        ZPExample scoreExample = new ZPExample(XhySkillExamScore.class);
        scoreExample.and().andEqualTo("shId", shId).andEqualTo("examId", examId).andEqualTo("paperId", paperId).andEqualTo("deleted", false).andIn("examUserId", examUserIds);
        List<XhySkillExamScore> scores = skillExamScoreMapper.selectByExample(scoreExample);
        if (CollUtil.isEmpty(scores)) {
            return Collections.emptyMap();
        }
        return scores.stream().collect(Collectors.groupingBy(XhySkillExamScore::getExamUserId));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public XhySkillExamUser getOrCreateExamUser(Integer shId, Long paperId, Long signUserId, Long examinerUserId) {
        AssertUtils.error(!isExaminer(shId, examinerUserId), "无考评权限！");
        XhySkillExamPaper paper = getPaperDetail(paperId, shId);
        XhySignUpUser signUpUser = signUpUserService.getById(signUserId);
        AssertUtils.error(signUpUser == null || !Objects.equals(signUpUser.getShId(), shId), "考生报名记录不存在！");
        // 正常应在报名成功时已创建；此处兜底
        return createExamUserIfAbsent(shId, paper.getExamId(), signUpUser);
    }

    @Override
    public List<XhySkillExamScore> getScoresByExamUser(Long examUserId, Integer shId) {
        return getScoresByExamUser(examUserId, shId, null);
    }

    @Override
    public List<XhySkillExamScore> getScoresByExamUser(Long examUserId, Integer shId, Long paperId) {
        ZPExample example = new ZPExample(XhySkillExamScore.class);
        ZPExample.Criteria criteria = example.and().andEqualTo("examUserId", examUserId).andEqualTo("shId", shId).andEqualTo("deleted", false);
        if (paperId != null) {
            criteria.andEqualTo("paperId", paperId);
        }
        List<XhySkillExamScore> list = skillExamScoreMapper.selectByExample(example);
        if (CollUtil.isEmpty(list)) {
            return list;
        }
        fillScoreFieldDisplay(list);
        return list;
    }

    @Override
    public List<FormFieldBo> getPaperPageFieldsForScore(Integer shId, Long paperId, Long signUserId, Long pageId, Long examinerUserId) {
        XhySkillExamPaper paper = getPaperDetail(paperId, shId);
        AssertUtils.error(paper.getFormId() == null, "考卷未配置打分表单！");
        XhySkillExamUser examUser = getOrCreateExamUser(shId, paperId, signUserId, examinerUserId);
        return loadPageFieldsWithLock(shId, paper, examUser, pageId, examinerUserId);
    }

    @Override
    public Map<String, Object> getPaperPagesForScore(Integer shId, Long paperId, Long signUserId, Long examinerUserId) {
        AssertUtils.error(!isExaminer(shId, examinerUserId), "无考评权限！");
        XhySkillExamPaper paper = getPaperDetail(paperId, shId);
        AssertUtils.error(paper.getFormId() == null, "考卷未配置打分表单！");
        XhySkillExamUser examUser = getOrCreateExamUser(shId, paperId, signUserId, examinerUserId);
        List<XhyFormPage> pages = formService.getPageList(shId, paper.getFormId());
        List<Map<String, Object>> pageList = new ArrayList<>();
        if (CollUtil.isNotEmpty(pages)) {
            for (XhyFormPage page : pages) {
                Map<String, Object> pageMap = new HashMap<>(8);
                pageMap.put("id", page.getId());
                pageMap.put("pageName", page.getPageName());
                pageMap.put("scoreLimit", page.getScoreLimit());
                pageMap.put("scoreMin", page.getScoreMin());
                pageMap.put("sortOrder", page.getSortOrder());
                pageMap.put("flag", page.getFlag());
                pageMap.put("fields", loadPageFieldsWithLock(shId, paper, examUser, page.getId(), examinerUserId));
                pageList.add(pageMap);
            }
        }
        Map<String, Object> result = new HashMap<>(4);
        result.put("formId", paper.getFormId());
        result.put("paperId", paper.getId());
        result.put("paperTitle", paper.getTitle());
        result.put("passScore", paper.getPassScore());
        result.put("fullScore", paper.getFullScore());
        result.put("scoreStatus", examUser.getScoreStatus());
        result.put("pages", pageList);
        return result;
    }

    @Override
    public Map<String, Object> getPaperPagesForView(Integer shId, Long paperId, Long examUserId) {
        XhySkillExamPaper paper = getPaperDetail(paperId, shId);
        AssertUtils.error(paper.getFormId() == null, "考卷未配置打分表单！");
        XhySkillExamUser examUser = getExamUserById(examUserId, shId);
        AssertUtils.error(!Objects.equals(examUser.getExamId(), paper.getExamId()), "考生与考卷不匹配！");
        List<XhyFormPage> pages = formService.getPageList(shId, paper.getFormId());
        List<Map<String, Object>> pageList = new ArrayList<>();
        if (CollUtil.isNotEmpty(pages)) {
            for (XhyFormPage page : pages) {
                Map<String, Object> pageMap = new HashMap<>(8);
                pageMap.put("id", page.getId());
                pageMap.put("pageName", page.getPageName());
                pageMap.put("scoreLimit", page.getScoreLimit());
                pageMap.put("scoreMin", page.getScoreMin());
                pageMap.put("sortOrder", page.getSortOrder());
                pageMap.put("flag", page.getFlag());
                pageMap.put("fields", loadPageFieldsForView(shId, paper, examUser, page.getId()));
                pageList.add(pageMap);
            }
        }
        Map<String, Object> result = new HashMap<>(8);
        result.put("formId", paper.getFormId());
        result.put("paperId", paper.getId());
        result.put("paperTitle", paper.getTitle());
        result.put("passScore", paper.getPassScore());
        result.put("fullScore", paper.getFullScore());
        result.put("scoreStatus", examUser.getScoreStatus());
        result.put("pages", pageList);
        return result;
    }

    /**
     * 管理端只读：加载答案并将全部字段置为不可编辑
     */
    private List<FormFieldBo> loadPageFieldsForView(Integer shId, XhySkillExamPaper paper, XhySkillExamUser examUser, Long pageId) {
        Map<Long, List<List<FormFieldBo>>> withAnswer = formService.getFieldsWithAnswer(shId, paper.getFormId(), examUser.getId(), false);
        List<FormFieldBo> fields = new ArrayList<>();
        if (withAnswer != null && withAnswer.containsKey(pageId) && CollUtil.isNotEmpty(withAnswer.get(pageId))) {
            fields.addAll(withAnswer.get(pageId).get(0));
        }
        for (FormFieldBo field : fields) {
            field.setEditable(false);
        }
        return fields;
    }

    private XhySkillExamUser getExamUserById(Long examUserId, Integer shId) {
        ZPExample example = new ZPExample(XhySkillExamUser.class);
        example.and().andEqualTo("id", examUserId).andEqualTo("shId", shId).andEqualTo("deleted", false);
        XhySkillExamUser examUser = skillExamUserMapper.selectByExampleLimitOne(example);
        AssertUtils.error(examUser == null, "考生记录不存在！");
        return examUser;
    }

    /**
     * 加载某页打分字段，并标记已评字段只读（合评占坑后不可再改）
     */
    private List<FormFieldBo> loadPageFieldsWithLock(Integer shId, XhySkillExamPaper paper, XhySkillExamUser examUser, Long pageId, Long examinerUserId) {
        Map<Long, List<List<FormFieldBo>>> withAnswer = formService.getFieldsWithAnswer(shId, paper.getFormId(), examUser.getId(), false);
        List<FormFieldBo> fields = new ArrayList<>();
        if (withAnswer != null && withAnswer.containsKey(pageId) && CollUtil.isNotEmpty(withAnswer.get(pageId))) {
            fields.addAll(withAnswer.get(pageId).get(0));
        }
        ZPExample scoreExample = new ZPExample(XhySkillExamScore.class);
        scoreExample.and().andEqualTo("examUserId", examUser.getId()).andEqualTo("paperId", paper.getId()).andEqualTo("pageId", pageId).andEqualTo("deleted", false);
        Map<Long, XhySkillExamScore> scoreByField = skillExamScoreMapper.selectByExample(scoreExample).stream().filter(s -> s.getFieldId() != null).collect(Collectors.toMap(XhySkillExamScore::getFieldId, s -> s, (a, b) -> a));
        for (FormFieldBo field : fields) {
            // 字段一旦有评分记录即锁定（含本人），选项只读回显，不可再次提交
            if (scoreByField.containsKey(field.getId())) {
                field.setEditable(false);
            }
        }
        return fields;
    }

    /**
     * 提交某试题页评分：校验、取配置/旧态、组装提交内容都在事务外；只有写库段开短事务
     */
    @Override
    public Long submitPageScore(Integer shId, Long paperId, Long signUserId, Long pageId, Long examinerUserId, List<FormFieldBo> answers) {
        // ===== 事务外：权限/时间/试题校验 + 取配置与旧态 + 组装提交内容（只有 DB 读与内存计算） =====
        XhySkillExamPaper paper = getPaperDetail(paperId, shId);
        AssertUtils.error(!isExamExaminer(shId, paper.getExamId(), examinerUserId), "无考评权限！");
        assertInExamTime(shId, paper.getExamId());
        XhyFormPage page = formService.getPageById(pageId);
        AssertUtils.error(page == null || !Objects.equals(page.getFormId(), paper.getFormId()), "试题不存在！");
        // 考生拓展记录由报名链路保证已创建；提交时取不到属数据异常，直接报错不兜底
        XhySkillExamUser examUser = selectExamUserBySignUser(paper.getExamId(), signUserId);
        AssertUtils.error(examUser == null, "考生记录不存在！");
        AssertUtils.error(Objects.equals(examUser.getScoreStatus(), 3), "该考生已弃考，不能修改评分");
        Map<Long, FormFieldBo> answerByFieldId = toAnswerMap(answers);
        Map<Long, XhyFormField> fieldConfigMap = selectPageFieldConfigMap(shId, paper.getFormId(), pageId);
        List<XhyFormField> pageScoreFields = fieldConfigMap.values().stream().filter(f -> "score".equals(f.getBzType())).collect(Collectors.toList());
        AssertUtils.error(CollUtil.isEmpty(pageScoreFields), "该试题暂无评分项！");
        Map<Long, XhySkillExamScore> existByFieldId = selectPageScores(examUser.getId(), paperId, pageId);
        List<XhyFormField> toClaim = pageScoreFields.stream().filter(f -> !existByFieldId.containsKey(f.getId())).collect(Collectors.toList());
        AssertUtils.error(CollUtil.isEmpty(toClaim), "该试题已评价完成，请勿重复提交！");
        // 跳题未显示的字段不校验必填，与通用表单提交（show===false 跳过）一致
        Set<Long> hiddenJumpFieldIds = formService.getUntriggeredJumpFieldIds(fieldConfigMap.values(), answerByFieldId);
        for (XhyFormField config : toClaim) {
            assertRequiredIfShown(config, answerByFieldId.get(config.getId()), hiddenJumpFieldIds);
        }
        Map<Long, FormFieldBo> mergedFieldMap = loadMergedPageFields(shId, paper.getFormId(), examUser.getId(), pageId);
        // 需求 E：变更前快照必须在 saveAnswer 覆盖旧答案之前生成（此刻 mergedFieldMap 里还是库里的旧答案）
        String beforeSnapshot = buildScoreSnapshot(page, orderPageSnapshotFields(pageScoreFields, fieldConfigMap, mergedFieldMap), collectFieldScores(existByFieldId));
        mergeNonScoreFields(fieldConfigMap, answerByFieldId, mergedFieldMap, hiddenJumpFieldIds);
        mergeScoreFields(toClaim, answerByFieldId, mergedFieldMap);
        // 变更后得分：已评字段保留原分，本次提交的字段按提交答案算分
        Map<Long, BigDecimal> afterScoreMap = collectFieldScores(existByFieldId);
        for (XhyFormField config : toClaim) {
            afterScoreMap.put(config.getId(), calcMergedFieldScore(mergedFieldMap.get(config.getId())));
        }
        String afterSnapshot = buildScoreSnapshot(page, orderPageSnapshotFields(pageScoreFields, fieldConfigMap, mergedFieldMap), afterScoreMap);
        // ===== 事务内：只做原子写（答案落库 + 评分补写 + 日志 + 合计重算） =====
        return transactionTemplate.execute(status -> doSubmitScore(shId, paper, page, examUser, examinerUserId, mergedFieldMap, toClaim, afterScoreMap, 1, true, beforeSnapshot, afterSnapshot));
    }

    /**
     * 评分的写库段（事务内）：整页答案落库 → 评分落库 → 写日志 → 重算合计
     *
     * @param scoreFields   本次处理的评分项：考评员首次提交＝本页待占坑项，秘书处修改＝本页全部评分项
     * @param afterScoreMap fieldId -> 本次落库后的字段得分
     * @param sourceType    1 考评员提交 2 秘书处修改
     * @param onlyUnscored  true 时事务内复核后只补写仍未落库的评分项，且全部已评时报「已评价完成」
     * @return 考生拓展记录 id
     */
    private Long doSubmitScore(Integer shId, XhySkillExamPaper paper, XhyFormPage page, XhySkillExamUser examUser, Long operatorUserId, Map<Long, FormFieldBo> mergedFieldMap, List<XhyFormField> scoreFields, Map<Long, BigDecimal> afterScoreMap, Integer sourceType, boolean onlyUnscored, String beforeSnapshot, String afterSnapshot) {
        lockAndAssertNotAbandoned(examUser.getId());
        savePageAnswers(shId, paper, page, examUser.getId(), operatorUserId, mergedFieldMap);
        Map<Long, XhySkillExamScore> existByFieldId = selectPageScores(examUser.getId(), paper.getId(), page.getId());
        List<XhyFormField> toWrite = scoreFields;
        if (onlyUnscored) {
            // 考评员首次提交：只补写仍未落库的评分项，避免并发下同一评分项写多条
            toWrite = scoreFields.stream().filter(f -> !existByFieldId.containsKey(f.getId())).collect(Collectors.toList());
            AssertUtils.error(CollUtil.isEmpty(toWrite), "该试题已评价完成，请勿重复提交！");
        }
        Date now = new Date();
        for (XhyFormField config : toWrite) {
            BigDecimal fieldScore = afterScoreMap.get(config.getId());
            BigDecimal maxScore = maxScoreOf(config);
            XhySkillExamScore exist = existByFieldId.get(config.getId());
            if (exist != null) {
                XhySkillExamScore update = new XhySkillExamScore();
                update.setId(exist.getId());
                update.setFieldScore(fieldScore);
                update.setMaxScore(maxScore);
                update.setUpdateTime(now);
                skillExamScoreMapper.updateByPrimaryKeySelective(update);
            } else {
                XhySkillExamScore score = new XhySkillExamScore();
                score.setId(SequenceUtils.getLongSequence());
                score.setShId(shId);
                score.setExamUserId(examUser.getId());
                score.setExamId(paper.getExamId());
                score.setPaperId(paper.getId());
                score.setPageId(page.getId());
                score.setFieldId(config.getId());
                score.setExaminerUserId(operatorUserId);
                score.setMaxScore(maxScore);
                score.setFieldScore(fieldScore);
                score.setDeleted(false);
                score.setCreateTime(now);
                score.setUpdateTime(now);
                skillExamScoreMapper.insertSelective(score);
            }
        }
        writeScoreLog(examUser, paper, page, operatorUserId, sourceType, beforeSnapshot, afterSnapshot);
        recalcExamUser(examUser);
        return examUser.getId();
    }

    /**
     * 秘书处修改某试题页评分：校验、取配置/旧态、组装提交内容都在事务外；只有写库段开短事务
     */
    @Override
    public Long submitScoreModify(Integer shId, Long paperId, Long examUserId, Long pageId, Long operatorUserId, List<FormFieldBo> answers) {
        // ===== 事务外：校验 + 取配置与旧态 + 组装提交内容（只有 DB 读与内存计算） =====
        XhySkillExamPaper paper = getPaperDetail(paperId, shId);
        XhyFormPage page = formService.getPageById(pageId);
        AssertUtils.error(page == null || !Objects.equals(page.getFormId(), paper.getFormId()), "试题不存在！");
        XhySkillExamUser examUser = getExamUserById(examUserId, shId);
        AssertUtils.error(!Objects.equals(examUser.getExamId(), paper.getExamId()), "考生与考卷不匹配！");
        AssertUtils.error(Objects.equals(examUser.getScoreStatus(), 3), "该考生已弃考，不能修改评分");
        Map<Long, FormFieldBo> answerByFieldId = toAnswerMap(answers);
        // 本页全部字段配置
        Map<Long, XhyFormField> fieldConfigMap = selectPageFieldConfigMap(shId, paper.getFormId(), pageId);
        List<XhyFormField> pageScoreFields = fieldConfigMap.values().stream().filter(f -> "score".equals(f.getBzType())).collect(Collectors.toList());
        AssertUtils.error(CollUtil.isEmpty(pageScoreFields), "该试题暂无评分项！");
        // 跳题未触发的字段前端不展示，与其它表单一致不做必填拦截
        Set<Long> hiddenJumpFieldIds = formService.getUntriggeredJumpFieldIds(fieldConfigMap.values(), answerByFieldId);
        for (XhyFormField config : pageScoreFields) {
            assertRequiredIfShown(config, answerByFieldId.get(config.getId()), hiddenJumpFieldIds);
        }
        Map<Long, FormFieldBo> mergedFieldMap = loadMergedPageFields(shId, paper.getFormId(), examUser.getId(), pageId);
        Map<Long, XhySkillExamScore> existByFieldId = selectPageScores(examUser.getId(), paperId, pageId);
        // 需求 E：变更前快照必须在 saveAnswer 覆盖旧答案之前生成（旧答案 + 变更前得分）
        String beforeSnapshot = buildScoreSnapshot(page, orderPageSnapshotFields(pageScoreFields, fieldConfigMap, mergedFieldMap), collectFieldScores(existByFieldId));
        mergeNonScoreFields(fieldConfigMap, answerByFieldId, mergedFieldMap, hiddenJumpFieldIds);
        // 评分字段：全部按提交答案重算分（已评字段也覆盖）
        mergeScoreFields(pageScoreFields, answerByFieldId, mergedFieldMap);
        Map<Long, BigDecimal> afterScoreMap = new HashMap<>();
        for (XhyFormField config : pageScoreFields) {
            afterScoreMap.put(config.getId(), calcMergedFieldScore(mergedFieldMap.get(config.getId())));
        }
        String afterSnapshot = buildScoreSnapshot(page, orderPageSnapshotFields(pageScoreFields, fieldConfigMap, mergedFieldMap), afterScoreMap);
        // ===== 事务内：只做原子写（答案落库 + 评分 UPDATE/INSERT + 日志 + 合计重算） =====
        return transactionTemplate.execute(status -> doSubmitScore(shId, paper, page, examUser, operatorUserId, mergedFieldMap, pageScoreFields, afterScoreMap, 2, false, beforeSnapshot, afterSnapshot));
    }

    /**
     * 弃考：校验在事务外；事务内先抢状态，再把本卷得分写成 0，并按题记考评记录（来源为弃考）
     */
    @Override
    public Long abandonScore(Integer shId, Long paperId, Long signUserId, Long examinerUserId, String signUrl) {
        AssertUtils.error(shId == null || paperId == null || signUserId == null, "参数错误！");
        XhySkillExamPaper paper = getPaperDetail(paperId, shId);
        AssertUtils.error(!isExamExaminer(shId, paper.getExamId(), examinerUserId), "无考评权限！");
        assertInExamTime(shId, paper.getExamId());
        AssertUtils.error(paper.getFormId() == null, "考卷未配置打分表单！");
        XhySkillExamUser examUser = selectExamUserBySignUser(paper.getExamId(), signUserId);
        AssertUtils.error(examUser == null, "考生记录不存在！");
        assertAbandonable(examUser.getScoreStatus());
        List<XhyFormField> fields = formService.getFields(shId, paper.getFormId(), false);
        boolean needSign = fields.stream().anyMatch(this::isHandSignField);
        AssertUtils.error(needSign && StringUtils.isBlank(signUrl), "请先完成签名");
        String signUrlToSave = needSign ? signUrl.trim() : null;
        List<XhyFormPage> pages = formService.getPageList(shId, paper.getFormId());
        AssertUtils.error(CollUtil.isEmpty(pages), "暂无考卷试题！");
        List<AbandonPage> pageWrites = buildAbandonPages(shId, paper, examUser, pages, fields, signUrlToSave);
        return transactionTemplate.execute(status -> doAbandonScore(shId, paper, examUser, examinerUserId, pageWrites));
    }

    private void assertAbandonable(Integer scoreStatus) {
        AssertUtils.error(Objects.equals(scoreStatus, 3), "该考生已弃考，请勿重复操作");
        AssertUtils.error(Objects.equals(scoreStatus, 2), "该考生已完成考评，不能弃考");
    }

    private boolean isHandSignField(XhyFormField field) {
        return field != null && FormFieldTypeEnum.HAND_SIGN.getCode().equals(field.getParamType());
    }

    /**
     * 事务外组装每题的弃考快照和待落库答案。页得分固定 0，不走页下限抬分。
     */
    private List<AbandonPage> buildAbandonPages(Integer shId, XhySkillExamPaper paper, XhySkillExamUser examUser, List<XhyFormPage> pages, List<XhyFormField> fields, String signUrl) {
        Map<Long, List<XhyFormField>> fieldsByPage = fields.stream().filter(f -> f.getPageId() != null).collect(Collectors.groupingBy(XhyFormField::getPageId));
        Map<Long, Map<Long, XhySkillExamScore>> scoresByPage = loadScoresByPage(examUser.getId(), paper.getId());
        Map<Long, List<List<FormFieldBo>>> withAnswer = formService.getFieldsWithAnswer(shId, paper.getFormId(), examUser.getId(), false);
        List<AbandonPage> result = new ArrayList<>(pages.size());
        for (XhyFormPage page : pages) {
            List<XhyFormField> pageFields = fieldsByPage.getOrDefault(page.getId(), Collections.emptyList());
            List<XhyFormField> scoreFields = pageFields.stream().filter(f -> "score".equals(f.getBzType())).collect(Collectors.toList());
            List<XhyFormField> signFields = pageFields.stream().filter(this::isHandSignField).collect(Collectors.toList());
            Map<Long, XhySkillExamScore> existScores = scoresByPage.getOrDefault(page.getId(), Collections.emptyMap());
            Map<Long, FormFieldBo> merged = copyPageFieldMap(withAnswer == null ? null : withAnswer.get(page.getId()));
            String beforeSnapshot = buildScoreSnapshot(page, orderPageScoreFields(scoreFields, merged), collectFieldScores(existScores));
            applyAbandonAnswers(merged, signFields, signUrl);
            String afterSnapshot = buildAbandonSnapshot(scoreFields, merged, signFields, signUrl);
            result.add(new AbandonPage(page, scoreFields, merged, beforeSnapshot, afterSnapshot));
        }
        return result;
    }

    private Map<Long, Map<Long, XhySkillExamScore>> loadScoresByPage(Long examUserId, Long paperId) {
        ZPExample example = new ZPExample(XhySkillExamScore.class);
        example.and().andEqualTo("examUserId", examUserId).andEqualTo("paperId", paperId).andEqualTo("deleted", false);
        Map<Long, Map<Long, XhySkillExamScore>> byPage = new HashMap<>();
        for (XhySkillExamScore score : skillExamScoreMapper.selectByExample(example)) {
            if (score.getPageId() == null || score.getFieldId() == null) {
                continue;
            }
            byPage.computeIfAbsent(score.getPageId(), key -> new HashMap<>()).putIfAbsent(score.getFieldId(), score);
        }
        return byPage;
    }

    /**
     * 弃考不改评分项答案，只在有手写签名时写入签名图
     */
    private void applyAbandonAnswers(Map<Long, FormFieldBo> merged, List<XhyFormField> signFields, String signUrl) {
        if (StringUtils.isBlank(signUrl)) {
            return;
        }
        for (XhyFormField field : signFields) {
            putFixedAnswer(merged, field, signUrl);
        }
    }

    private void putFixedAnswer(Map<Long, FormFieldBo> merged, XhyFormField config, String answerText) {
        FormFieldBo field = new FormFieldBo();
        BeanUtils.copyProperties(config, field, "answerItems");
        field.setId(config.getId());
        field.setIdx(1);
        field.setAnswerItems(Collections.singletonList(new FormAnswerItem(answerText)));
        merged.put(config.getId(), field);
    }

    /**
     * 弃考后快照：评分项答案保持原样，得分记 0，页分固定 0。手写签名只记图片地址。
     */
    private String buildAbandonSnapshot(List<XhyFormField> scoreFields, Map<Long, FormFieldBo> merged, List<XhyFormField> signFields, String signUrl) {
        List<Map<String, Object>> items = new ArrayList<>();
        for (FormFieldBo field : orderPageScoreFields(scoreFields, merged)) {
            items.add(snapshotItem(field.getId(), field.getFieldName(), field.getSortOrder(), joinAnswerText(field.getAnswerItems()), BigDecimal.ZERO));
        }
        if (StringUtils.isNotBlank(signUrl)) {
            List<XhyFormField> orderedSigns = signFields.stream().sorted(Comparator.comparingInt(f -> f.getSortOrder() == null ? 0 : f.getSortOrder())).collect(Collectors.toList());
            for (XhyFormField field : orderedSigns) {
                items.add(snapshotItem(field.getId(), field.getFieldName(), field.getSortOrder(), signUrl, null));
            }
        }
        Map<String, Object> snapshot = new LinkedHashMap<>(2);
        snapshot.put("pageScore", BigDecimal.ZERO);
        snapshot.put("fields", items);
        return JSON.toJSONString(snapshot);
    }

    private Map<String, Object> snapshotItem(Long fieldId, String fieldName, Integer sortOrder, String answer, BigDecimal score) {
        Map<String, Object> item = new LinkedHashMap<>(5);
        item.put("fieldId", fieldId);
        item.put("fieldName", fieldName);
        item.put("sortOrder", sortOrder);
        item.put("answer", answer);
        item.put("score", score);
        return item;
    }

    private Long doAbandonScore(Integer shId, XhySkillExamPaper paper, XhySkillExamUser examUser, Long examinerUserId, List<AbandonPage> pageWrites) {
        Date now = new Date();
        ZPExample example = new ZPExample(XhySkillExamUser.class);
        example.and().andEqualTo("id", examUser.getId()).andEqualTo("shId", shId).andEqualTo("deleted", false).andCondition("(score_status is null or score_status in (0, 1))");
        XhySkillExamUser update = new XhySkillExamUser();
        update.setScoreStatus(3);
        update.setTotalScore(BigDecimal.ZERO);
        update.setFinishTime(now);
        update.setUpdateTime(now);
        int rows = skillExamUserMapper.updateByExampleSelective(update, example);
        if (rows == 0) {
            rejectAbandonConflict(examUser.getId());
        }
        saveAbandonAnswers(shId, paper, examUser.getId(), examinerUserId, pageWrites);
        persistAbandonScores(shId, paper, examUser, examinerUserId, pageWrites, now);
        persistAbandonLogs(examUser, paper, examinerUserId, pageWrites);
        return examUser.getId();
    }

    private void rejectAbandonConflict(Long examUserId) {
        XhySkillExamUser latest = skillExamUserMapper.selectByPrimaryKey(examUserId);
        AssertUtils.error(latest != null && Objects.equals(latest.getScoreStatus(), 3), "该考生已弃考，请勿重复操作");
        AssertUtils.error(true, "该考生已完成考评，不能弃考");
    }

    /**
     * 整卷答案一次提交，避免按题重复读表单
     */
    private void saveAbandonAnswers(Integer shId, XhySkillExamPaper paper, Long examUserId, Long operatorUserId, List<AbandonPage> pageWrites) {
        List<FormPageBo> pageAnswers = new ArrayList<>();
        for (AbandonPage pageWrite : pageWrites) {
            if (CollUtil.isEmpty(pageWrite.mergedFields)) {
                continue;
            }
            PageFieldBo pageFieldBo = new PageFieldBo();
            pageFieldBo.setFields(new ArrayList<>(pageWrite.mergedFields.values()));
            pageFieldBo.setIdx(1);
            FormPageBo pageBo = new FormPageBo();
            pageBo.setId(pageWrite.page.getId());
            pageBo.setScoreLimit(pageWrite.page.getScoreLimit());
            pageBo.setScoreMin(pageWrite.page.getScoreMin());
            pageBo.setPageFieldAnswers(Collections.singletonList(pageFieldBo));
            pageAnswers.add(pageBo);
        }
        if (pageAnswers.isEmpty()) {
            return;
        }
        FormBo formBo = new FormBo(pageAnswers, paper.getFormId(), examUserId, operatorUserId);
        formBo.setShId(shId);
        formService.saveAnswer(formBo);
    }

    /**
     * 抢到考生行后再查已有分数，批量把评分项写成 0
     */
    private void persistAbandonScores(Integer shId, XhySkillExamPaper paper, XhySkillExamUser examUser, Long examinerUserId, List<AbandonPage> pageWrites, Date now) {
        Map<Long, Map<Long, XhySkillExamScore>> scoresByPage = loadScoresByPage(examUser.getId(), paper.getId());
        List<XhySkillExamScore> toUpdate = new ArrayList<>();
        List<XhySkillExamScore> toInsert = new ArrayList<>();
        for (AbandonPage pageWrite : pageWrites) {
            Map<Long, XhySkillExamScore> existByFieldId = scoresByPage.getOrDefault(pageWrite.page.getId(), Collections.emptyMap());
            for (XhyFormField config : pageWrite.scoreFields) {
                collectZeroScore(shId, paper, examUser, examinerUserId, pageWrite.page, config, existByFieldId.get(config.getId()), now, toUpdate, toInsert);
            }
        }
        if (CollUtil.isNotEmpty(toUpdate)) {
            skillExamScoreMapper.batchUpdateSelective(toUpdate);
        }
        if (CollUtil.isNotEmpty(toInsert)) {
            skillExamScoreMapper.batchInsertSelectiveWithoutGeneratedKeys(toInsert);
        }
    }

    private void collectZeroScore(Integer shId, XhySkillExamPaper paper, XhySkillExamUser examUser, Long examinerUserId, XhyFormPage page, XhyFormField config, XhySkillExamScore exist, Date now, List<XhySkillExamScore> toUpdate, List<XhySkillExamScore> toInsert) {
        BigDecimal maxScore = maxScoreOf(config);
        if (exist != null) {
            XhySkillExamScore update = new XhySkillExamScore();
            update.setId(exist.getId());
            update.setFieldScore(BigDecimal.ZERO);
            update.setMaxScore(maxScore);
            update.setExaminerUserId(examinerUserId);
            update.setUpdateTime(now);
            toUpdate.add(update);
            return;
        }
        XhySkillExamScore score = new XhySkillExamScore();
        score.setId(SequenceUtils.getLongSequence());
        score.setShId(shId);
        score.setExamUserId(examUser.getId());
        score.setExamId(paper.getExamId());
        score.setPaperId(paper.getId());
        score.setPageId(page.getId());
        score.setFieldId(config.getId());
        score.setExaminerUserId(examinerUserId);
        score.setMaxScore(maxScore);
        score.setFieldScore(BigDecimal.ZERO);
        score.setDeleted(false);
        score.setCreateTime(now);
        score.setUpdateTime(now);
        toInsert.add(score);
    }

    private void persistAbandonLogs(XhySkillExamUser examUser, XhySkillExamPaper paper, Long examinerUserId, List<AbandonPage> pageWrites) {
        Map<Long, String> names = loadScoreLogNames(examUser.getUserId(), examinerUserId);
        List<XhySkillExamScoreLog> logs = new ArrayList<>(pageWrites.size());
        for (AbandonPage pageWrite : pageWrites) {
            logs.add(buildScoreLog(examUser, paper, pageWrite.page, examinerUserId, 3, pageWrite.beforeSnapshot, pageWrite.afterSnapshot, names));
        }
        if (CollUtil.isNotEmpty(logs)) {
            skillExamScoreLogMapper.batchInsertSelectiveWithoutGeneratedKeys(logs);
        }
    }

    /**
     * 和弃考抢同一考生行，避免弃考把 0 分写完后，逐题提交又把分数盖回去
     */
    private void lockAndAssertNotAbandoned(Long examUserId) {
        XhySkillExamUser touch = new XhySkillExamUser();
        touch.setId(examUserId);
        touch.setUpdateTime(new Date());
        skillExamUserMapper.updateByPrimaryKeySelective(touch);
        XhySkillExamUser latest = skillExamUserMapper.selectByPrimaryKey(examUserId);
        AssertUtils.error(latest != null && Objects.equals(latest.getScoreStatus(), 3), "该考生已弃考，不能修改评分");
    }

    /**
     * 某试题页字段配置（fieldId -> 配置）
     */
    private Map<Long, XhyFormField> selectPageFieldConfigMap(Integer shId, Long formId, Long pageId) {
        return formService.getFields(shId, formId, false).stream().filter(f -> pageId.equals(f.getPageId())).collect(Collectors.toMap(XhyFormField::getId, f -> f, (a, b) -> a));
    }

    /**
     * 某试题页已落库的评分（fieldId -> 评分行）
     */
    private Map<Long, XhySkillExamScore> selectPageScores(Long examUserId, Long paperId, Long pageId) {
        ZPExample example = new ZPExample(XhySkillExamScore.class);
        example.and().andEqualTo("examUserId", examUserId).andEqualTo("paperId", paperId).andEqualTo("pageId", pageId).andEqualTo("deleted", false);
        return skillExamScoreMapper.selectByExample(example).stream().filter(s -> s.getFieldId() != null).collect(Collectors.toMap(XhySkillExamScore::getFieldId, s -> s, (a, b) -> a));
    }

    /**
     * 按批次 + 报名记录查考生拓展记录（只读，不创建）
     */
    private XhySkillExamUser selectExamUserBySignUser(Long examId, Long signUserId) {
        ZPExample example = new ZPExample(XhySkillExamUser.class);
        example.and().andEqualTo("examId", examId).andEqualTo("signUserId", signUserId).andEqualTo("deleted", false);
        return skillExamUserMapper.selectByExampleLimitOne(example);
    }

    /**
     * 提交答案按 fieldId 建索引
     */
    private Map<Long, FormFieldBo> toAnswerMap(List<FormFieldBo> answers) {
        List<FormFieldBo> answerList = answers == null ? Collections.emptyList() : answers;
        return answerList.stream().filter(f -> f != null && f.getId() != null).collect(Collectors.toMap(FormFieldBo::getId, f -> f, (a, b) -> a));
    }

    /**
     * 合并本页非评分字段（如手签）并校验必填
     */
    private void mergeNonScoreFields(Map<Long, XhyFormField> fieldConfigMap, Map<Long, FormFieldBo> answerByFieldId, Map<Long, FormFieldBo> mergedFieldMap, Set<Long> hiddenJumpFieldIds) {
        for (Map.Entry<Long, FormFieldBo> entry : answerByFieldId.entrySet()) {
            XhyFormField config = fieldConfigMap.get(entry.getKey());
            if (config == null || "score".equals(config.getBzType())) {
                continue;
            }
            FormFieldBo fromClient = entry.getValue();
            assertRequiredIfShown(config, fromClient, hiddenJumpFieldIds);
            FormFieldBo merged = new FormFieldBo();
            BeanUtils.copyProperties(config, merged, "answerItems");
            merged.setId(config.getId());
            merged.setIdx(1);
            merged.setAnswerItems(fromClient.getAnswerItems() == null ? Collections.emptyList() : fromClient.getAnswerItems());
            mergedFieldMap.put(config.getId(), merged);
        }
    }

    /**
     * 合并评分类字段的提交答案：有选项用提交答案，未选则空答案（calcFieldScore 按加分下限/减分上限计）
     */
    private void mergeScoreFields(List<XhyFormField> fields, Map<Long, FormFieldBo> answerByFieldId, Map<Long, FormFieldBo> mergedFieldMap) {
        for (XhyFormField config : fields) {
            FormFieldBo fromClient = answerByFieldId.get(config.getId());
            FormFieldBo merged = new FormFieldBo();
            BeanUtils.copyProperties(config, merged, "answerItems");
            merged.setId(config.getId());
            merged.setIdx(1);
            merged.setAnswerItems(fromClient != null && CollUtil.isNotEmpty(fromClient.getAnswerItems()) ? fromClient.getAnswerItems() : Collections.emptyList());
            mergedFieldMap.put(config.getId(), merged);
        }
    }

    /**
     * 整页答案落库（页得分上下限取自试题页配置）
     */
    private void savePageAnswers(Integer shId, XhySkillExamPaper paper, XhyFormPage page, Long examUserId, Long operatorUserId, Map<Long, FormFieldBo> mergedFieldMap) {
        PageFieldBo pageFieldBo = new PageFieldBo();
        pageFieldBo.setFields(new ArrayList<>(mergedFieldMap.values()));
        pageFieldBo.setIdx(1);
        FormPageBo pageBo = new FormPageBo();
        pageBo.setId(page.getId());
        pageBo.setScoreLimit(page.getScoreLimit());
        pageBo.setScoreMin(page.getScoreMin());
        pageBo.setPageFieldAnswers(Collections.singletonList(pageFieldBo));
        FormBo formBo = new FormBo(Collections.singletonList(pageBo), paper.getFormId(), examUserId, operatorUserId);
        formBo.setShId(shId);
        formService.saveAnswer(formBo);
    }

    /**
     * 合并后字段的得分（空值按 0），与落库口径一致
     */
    private BigDecimal calcMergedFieldScore(FormFieldBo field) {
        Double scoreVal = formService.calcFieldScore(field);
        return BigDecimal.valueOf(scoreVal == null ? 0.0 : scoreVal);
    }

    /**
     * 字段满分（取字段配置的 scoreLimit）
     */
    private BigDecimal maxScoreOf(XhyFormField config) {
        return config.getScoreLimit() == null ? null : BigDecimal.valueOf(config.getScoreLimit());
    }

    /**
     * 必填校验：跳题未触发（前端不展示）的字段直接放行。
     */
    private void assertRequiredIfShown(XhyFormField config, FormFieldBo clientAnswer, Set<Long> hiddenJumpFieldIds) {
        if (config == null || hiddenJumpFieldIds.contains(config.getId())) {
            return;
        }
        if (!Boolean.TRUE.equals(config.getRequired())) {
            return;
        }
        if (clientAnswer == null || CollUtil.isEmpty(clientAnswer.getAnswerItems())) {
            AssertUtils.error(true, "[" + (config.getFieldName() != null ? config.getFieldName() : "未命名字段") + "] 为必填项！");
        }
    }

    /**
     * 写一条试题（page）级评分提交/修改日志（append-only）
     *
     * @param beforeSnapshot 变更前快照（该页总分 + 各评分项答案与得分），首次评分时为空页快照
     * @param afterSnapshot  变更后快照，结构同 beforeSnapshot
     */
    private void writeScoreLog(XhySkillExamUser examUser, XhySkillExamPaper paper, XhyFormPage page, Long operatorUserId, Integer sourceType, String beforeSnapshot, String afterSnapshot) {
        Map<Long, String> names = loadScoreLogNames(examUser.getUserId(), operatorUserId);
        skillExamScoreLogMapper.insertSelective(buildScoreLog(examUser, paper, page, operatorUserId, sourceType, beforeSnapshot, afterSnapshot, names));
    }

    private Map<Long, String> loadScoreLogNames(Long candidateUserId, Long operatorUserId) {
        List<Long> userIds = new ArrayList<>(2);
        if (candidateUserId != null) {
            userIds.add(candidateUserId);
        }
        if (operatorUserId != null && !userIds.contains(operatorUserId)) {
            userIds.add(operatorUserId);
        }
        if (userIds.isEmpty()) {
            return Collections.emptyMap();
        }
        Map<Long, XhyUser> userMap = memberUserService.getByIdsWithMemberInfo(userIds);
        Map<Long, String> names = new HashMap<>();
        if (userMap == null) {
            return names;
        }
        for (Long userId : userIds) {
            XhyUser user = userMap.get(userId);
            if (user != null) {
                names.put(userId, user.getUsername());
            }
        }
        return names;
    }

    private XhySkillExamScoreLog buildScoreLog(XhySkillExamUser examUser, XhySkillExamPaper paper, XhyFormPage page, Long operatorUserId, Integer sourceType, String beforeSnapshot, String afterSnapshot, Map<Long, String> names) {
        XhySkillExamScoreLog scoreLog = new XhySkillExamScoreLog();
        scoreLog.setId(SequenceUtils.getLongSequence());
        scoreLog.setShId(examUser.getShId());
        scoreLog.setExamId(paper.getExamId());
        scoreLog.setExamUserId(examUser.getId());
        scoreLog.setPaperId(paper.getId());
        scoreLog.setPageId(page.getId());
        scoreLog.setOperatorId(operatorUserId);
        scoreLog.setAdmissionNo(examUser.getAdmissionNo());
        scoreLog.setCandidateName(names.get(examUser.getUserId()));
        scoreLog.setPaperTitle(paper.getTitle());
        scoreLog.setPageName(page.getPageName());
        scoreLog.setOperatorName(names.get(operatorUserId));
        scoreLog.setSourceType(sourceType);
        scoreLog.setBeforeSnapshot(beforeSnapshot);
        scoreLog.setAfterSnapshot(afterSnapshot);
        scoreLog.setCreateTime(new Date());
        return scoreLog;
    }

    /**
     * 生成试题页评分快照 JSON：页总分（按页上下限裁剪）+ 各字段答案与得分
     * （评分项带得分；手写签名字段只记图片地址，得分为空、不参与页分）
     *
     * @param page           试题页（提供页得分上下限）
     * @param orderedFields  该页快照字段（评分项 + 手写签名，已按页内顺序排序，答案取变更前/后的那份）
     * @param scoreByFieldId fieldId -> 该评分项得分
     */
    private String buildScoreSnapshot(XhyFormPage page, List<FormFieldBo> orderedFields, Map<Long, BigDecimal> scoreByFieldId) {
        List<Map<String, Object>> items = new ArrayList<>(orderedFields.size());
        double rawPageScore = 0.0;
        for (FormFieldBo field : orderedFields) {
            BigDecimal fieldScore = scoreByFieldId == null ? null : scoreByFieldId.get(field.getId());
            Map<String, Object> item = new LinkedHashMap<>(5);
            item.put("fieldId", field.getId());
            item.put("fieldName", field.getFieldName());
            item.put("sortOrder", field.getSortOrder());
            item.put("answer", joinAnswerText(field.getAnswerItems()));
            item.put("score", fieldScore);
            items.add(item);
            if (fieldScore != null) {
                rawPageScore += fieldScore.doubleValue();
            }
        }
        // 页总分与成绩展示口径一致：字段分累加后裁剪到 [scoreMin, scoreLimit]
        FormPageBo pageBo = new FormPageBo();
        pageBo.setId(page.getId());
        pageBo.setScoreLimit(page.getScoreLimit());
        pageBo.setScoreMin(page.getScoreMin());
        Map<String, Object> snapshot = new LinkedHashMap<>(2);
        snapshot.put("pageScore", pageBo.clampPageScore(rawPageScore));
        snapshot.put("fields", items);
        return JSON.toJSONString(snapshot);
    }

    /**
     * 按页内 sort_order 顺序取评分项：答案优先取已有 map，取不到则用字段配置占位
     */
    private List<FormFieldBo> orderPageScoreFields(List<XhyFormField> pageScoreFields, Map<Long, FormFieldBo> answerMap) {
        return orderPageFields(pageScoreFields, answerMap);
    }

    /**
     * 提交/修改快照字段：本页评分项 + 手写签名（签名得分恒为空，不参与页分），按页内 sort_order 排序
     *
     * @param pageScoreFields 本页评分项配置
     * @param fieldConfigMap  本页全部字段配置（用于取手写签名）
     * @param answerMap       变更前/后的答案，键为字段 id
     */
    private List<FormFieldBo> orderPageSnapshotFields(List<XhyFormField> pageScoreFields, Map<Long, XhyFormField> fieldConfigMap, Map<Long, FormFieldBo> answerMap) {
        List<XhyFormField> fields = new ArrayList<>(pageScoreFields);
        fieldConfigMap.values().stream().filter(this::isHandSignField).forEach(fields::add);
        return orderPageFields(fields, answerMap);
    }

    /**
     * 按页内 sort_order 顺序取字段：答案优先取已有 map，取不到则用字段配置占位
     */
    private List<FormFieldBo> orderPageFields(List<XhyFormField> fields, Map<Long, FormFieldBo> answerMap) {
        List<XhyFormField> ordered = fields.stream().sorted(Comparator.comparingInt(f -> f.getSortOrder() == null ? 0 : f.getSortOrder())).collect(Collectors.toList());
        List<FormFieldBo> result = new ArrayList<>(ordered.size());
        for (XhyFormField config : ordered) {
            FormFieldBo answered = answerMap == null ? null : answerMap.get(config.getId());
            if (answered != null) {
                result.add(answered);
                continue;
            }
            FormFieldBo field = new FormFieldBo();
            BeanUtils.copyProperties(config, field, "answerItems");
            field.setId(config.getId());
            result.add(field);
        }
        return result;
    }

    /**
     * fieldId -> 字段得分（评分表已落库的那份）
     */
    private Map<Long, BigDecimal> collectFieldScores(Map<Long, XhySkillExamScore> scoreByFieldId) {
        Map<Long, BigDecimal> map = new HashMap<>();
        if (scoreByFieldId == null) {
            return map;
        }
        scoreByFieldId.forEach((fieldId, score) -> {
            if (fieldId != null && score != null) {
                map.put(fieldId, score.getFieldScore());
            }
        });
        return map;
    }

    /**
     * 多选项答案文本（顿号连接）；无答案返回空串
     */
    private String joinAnswerText(List<FormAnswerItem> answerItems) {
        if (CollUtil.isEmpty(answerItems)) {
            return "";
        }
        return answerItems.stream().map(FormAnswerItem::getAnswer).filter(StringUtils::isNotBlank).collect(Collectors.joining("、"));
    }

    @Override
    public Map<String, Object> getScoreLogList(Integer shId, Long examId, Long paperId, String keyword, Integer page, Integer size) {
        int pageNum = page == null || page < 1 ? 1 : page;
        int pageSize = size == null || size < 1 ? 10 : size;
        ZPExample example = new ZPExample(XhySkillExamScoreLog.class);
        if (StringUtils.isBlank(keyword)) {
            ZPExample.Criteria criteria = example.and().andEqualTo("shId", shId).andEqualTo("examId", examId);
            if (paperId != null) {
                criteria.andEqualTo("paperId", paperId);
            }
        } else {
            String like = "%" + keyword.trim() + "%";
            ZPExample.Criteria byName = example.or().andEqualTo("shId", shId).andEqualTo("examId", examId).andLike("candidateName", like);
            ZPExample.Criteria byAdmission = example.or().andEqualTo("shId", shId).andEqualTo("examId", examId).andLike("admissionNo", like);
            if (paperId != null) {
                byName.andEqualTo("paperId", paperId);
                byAdmission.andEqualTo("paperId", paperId);
            }
        }
        example.setOrderByClause("create_time desc, id desc");
        PageHelper.startPage(pageNum, pageSize);
        List<XhySkillExamScoreLog> list = skillExamScoreLogMapper.selectByExample(example);
        Map<String, Object> map = new HashMap<>(2);
        map.put("list", list);
        map.put("total", (int) PageInfo.of(list).getTotal());
        return map;
    }

    @Override
    public Map<String, Object> getScoreLogDetail(Integer shId, Long id) {
        ZPExample example = new ZPExample(XhySkillExamScoreLog.class);
        example.and().andEqualTo("id", id).andEqualTo("shId", shId);
        XhySkillExamScoreLog scoreLog = skillExamScoreLogMapper.selectByExampleLimitOne(example);
        AssertUtils.error(scoreLog == null, "考评记录不存在！");
        Map<String, Object> result = new LinkedHashMap<>(14);
        result.put("id", scoreLog.getId());
        result.put("createTime", scoreLog.getCreateTime() == null ? null : DateUtil.format(scoreLog.getCreateTime(), DatePattern.NORM_DATETIME_PATTERN));
        result.put("sourceType", scoreLog.getSourceType());
        result.put("operatorName", scoreLog.getOperatorName());
        result.put("candidateName", scoreLog.getCandidateName());
        result.put("admissionNo", scoreLog.getAdmissionNo());
        result.put("paperTitle", scoreLog.getPaperTitle());
        result.put("pageName", scoreLog.getPageName());
        JSONObject before = parseScoreSnapshot(scoreLog.getBeforeSnapshot());
        JSONObject after = parseScoreSnapshot(scoreLog.getAfterSnapshot());
        result.put("hasSnapshot", before != null || after != null);
        result.put("pageScoreBefore", before == null ? null : before.getDouble("pageScore"));
        result.put("pageScoreAfter", after == null ? null : after.getDouble("pageScore"));
        result.put("changes", buildScoreLogChanges(before, after));
        return result;
    }

    /**
     * 日志快照解析；脏数据按「无快照」处理，避免打挂详情页
     */
    private JSONObject parseScoreSnapshot(String snapshotJson) {
        if (StringUtils.isBlank(snapshotJson)) {
            return null;
        }
        try {
            return JSON.parseObject(snapshotJson);
        } catch (Exception e) {
            log.warn("评分日志快照解析失败，按无快照处理：{}", snapshotJson, e);
            return null;
        }
    }

    /**
     * 组装变更明细：只列发生变化的评分项；fieldOrder 为该页全部评分项的顺序号（未变更项也占号）
     */
    private List<Map<String, Object>> buildScoreLogChanges(JSONObject before, JSONObject after) {
        JSONArray afterFields = after == null ? null : after.getJSONArray("fields");
        if (afterFields == null || afterFields.isEmpty()) {
            return Collections.emptyList();
        }
        Map<String, JSONObject> beforeFieldMap = new LinkedHashMap<>();
        JSONArray beforeFields = before == null ? null : before.getJSONArray("fields");
        if (beforeFields != null) {
            for (int i = 0; i < beforeFields.size(); i++) {
                JSONObject item = beforeFields.getJSONObject(i);
                if (item != null && item.get("fieldId") != null) {
                    beforeFieldMap.put(String.valueOf(item.get("fieldId")), item);
                }
            }
        }
        List<Map<String, Object>> changes = new ArrayList<>();
        for (int i = 0; i < afterFields.size(); i++) {
            JSONObject afterField = afterFields.getJSONObject(i);
            if (afterField == null) {
                continue;
            }
            Object fieldId = afterField.get("fieldId");
            JSONObject beforeField = fieldId == null ? null : beforeFieldMap.get(String.valueOf(fieldId));
            String beforeAnswer = beforeField == null ? "" : StringUtils.trimToEmpty(beforeField.getString("answer"));
            String afterAnswer = StringUtils.trimToEmpty(afterField.getString("answer"));
            BigDecimal beforeScore = beforeField == null ? null : beforeField.getBigDecimal("score");
            BigDecimal afterScore = afterField.getBigDecimal("score");
            boolean answerChanged = !StringUtils.equals(beforeAnswer, afterAnswer);
            boolean scoreChanged = !isSameScore(beforeScore, afterScore);
            if (!answerChanged && !scoreChanged) {
                continue;
            }
            Map<String, Object> change = new LinkedHashMap<>(8);
            change.put("fieldId", fieldId);
            change.put("fieldOrder", i + 1);
            change.put("fieldName", afterField.getString("fieldName"));
            change.put("beforeAnswer", beforeAnswer);
            change.put("afterAnswer", afterAnswer);
            change.put("beforeScore", beforeScore);
            change.put("afterScore", afterScore);
            // 变更前既无答案也无得分 → 该项为首次评分（手写签名这类无得分字段不算首次评分）
            change.put("firstScore", StringUtils.isBlank(beforeAnswer) && beforeScore == null && afterScore != null);
            changes.add(change);
        }
        return changes;
    }

    /**
     * 分数是否相同（null 安全，忽略 BigDecimal scale 差异）
     */
    private boolean isSameScore(BigDecimal left, BigDecimal right) {
        if (left == null || right == null) {
            return left == null && right == null;
        }
        return left.compareTo(right) == 0;
    }

    @Override
    public XhySkillExamScore getScoreDetail(Long scoreId, Integer shId) {
        ZPExample example = new ZPExample(XhySkillExamScore.class);
        example.and().andEqualTo("id", scoreId).andEqualTo("shId", shId).andEqualTo("deleted", false);
        XhySkillExamScore score = skillExamScoreMapper.selectByExampleLimitOne(example);
        AssertUtils.error(score == null, "评分记录不存在！");
        fillScoreFieldDisplay(Collections.singletonList(score));
        XhySkillExamPaper paper = getPaperDetail(score.getPaperId(), shId);
        // 表单答案按 examUserId 存
        Map<Long, List<List<FormFieldBo>>> fields = formService.getFieldsWithAnswer(shId, paper.getFormId(), score.getExamUserId(), false);
        if (fields != null && fields.containsKey(score.getPageId())) {
            score.setFormAnswers(fields.get(score.getPageId()));
        }
        return score;
    }

    /**
     * 加载某大题页已有答案并转为 fieldId -> FormFieldBo
     */
    private Map<Long, FormFieldBo> loadMergedPageFields(Integer shId, Long formId, Long examUserId, Long pageId) {
        Map<Long, List<List<FormFieldBo>>> withAnswer = formService.getFieldsWithAnswer(shId, formId, examUserId, false);
        if (withAnswer == null) {
            return new HashMap<>();
        }
        return copyPageFieldMap(withAnswer.get(pageId));
    }

    private Map<Long, FormFieldBo> copyPageFieldMap(List<List<FormFieldBo>> rows) {
        Map<Long, FormFieldBo> map = new HashMap<>();
        if (CollUtil.isEmpty(rows)) {
            return map;
        }
        for (List<FormFieldBo> row : rows) {
            if (row == null) {
                continue;
            }
            for (FormFieldBo field : row) {
                if (field != null && field.getId() != null) {
                    map.put(field.getId(), field);
                }
            }
        }
        return map;
    }

    private void fillScoreFieldDisplay(List<XhySkillExamScore> list) {
        List<Long> pageIds = list.stream().map(XhySkillExamScore::getPageId).filter(Objects::nonNull).distinct().collect(Collectors.toList());
        Map<Long, XhyFormPage> pageMap = CollUtil.isEmpty(pageIds) ? Collections.emptyMap() : formService.getPageByIds(pageIds).stream().collect(Collectors.toMap(XhyFormPage::getId, p -> p, (a, b) -> a));
        List<Long> fieldIds = list.stream().map(XhySkillExamScore::getFieldId).filter(Objects::nonNull).distinct().collect(Collectors.toList());
        Map<Long, XhyFormField> fieldMap = new HashMap<>();
        if (CollUtil.isNotEmpty(fieldIds)) {
            Map<Long, List<XhySkillExamScore>> byPaper = list.stream().filter(s -> s.getPaperId() != null).collect(Collectors.groupingBy(XhySkillExamScore::getPaperId));
            for (Map.Entry<Long, List<XhySkillExamScore>> entry : byPaper.entrySet()) {
                XhySkillExamPaper paper = getPaperDetail(entry.getKey(), entry.getValue().get(0).getShId());
                formService.getFields(paper.getShId(), paper.getFormId(), false).stream().filter(f -> fieldIds.contains(f.getId())).forEach(f -> fieldMap.put(f.getId(), f));
            }
        }
        for (XhySkillExamScore score : list) {
            XhyFormPage page = pageMap.get(score.getPageId());
            if (page != null) {
                score.setPageName(page.getPageName());
            }
            XhyFormField field = fieldMap.get(score.getFieldId());
            if (field != null) {
                score.setFieldName(field.getFieldName());
            }
            score.setPageScore(score.getFieldScore());
        }
    }

    private String resolveAdmissionNo(Integer shId, XhySignUpUser signUpUser) {
        XhySignUpInfo signUpInfo = signUpInfoService.getSignUpInfoById(signUpUser.getSuId());
        if (signUpInfo == null || signUpInfo.getFormId() == null) {
            return null;
        }
        return resolveAdmissionNo(shId, signUpInfo.getFormId(), signUpUser.getId());
    }

    private String resolveAdmissionNo(Integer shId, Long formId, Long signUserId) {
        if (formId == null || signUserId == null) {
            return null;
        }
        Map<Long, List<List<FormFieldBo>>> fields = formService.getFieldsWithAnswer(shId, formId, signUserId, false);
        if (fields == null) {
            return null;
        }
        for (List<List<FormFieldBo>> pages : fields.values()) {
            for (List<FormFieldBo> row : pages) {
                for (FormFieldBo field : row) {
                    if ("admissionNo".equals(field.getFieldProperty()) && StringUtils.isNotBlank(field.getAnswer())) {
                        return field.getAnswer();
                    }
                }
            }
        }
        return null;
    }

    /**
     * 报名成功后：每人一条考生拓展记录。批量查重 + 批量解析准考证号 + 批量 INSERT，
     * 避免逐用户 SELECT/读 form/INSERT 造成的大量语句与锁竞争。
     */
    private void ensureExamUsersForSignUsers(Integer shId, Long examId, List<XhySignUpUser> signUsers) {
        if (shId == null || examId == null || CollUtil.isEmpty(signUsers)) {
            return;
        }
        // 1) 一次性查出该考试下已存在的考生拓展记录（examId + signUserId 维度），供幂等判重
        List<Long> signUserIds = signUsers.stream().filter(Objects::nonNull).map(XhySignUpUser::getId).filter(Objects::nonNull).distinct().collect(Collectors.toList());
        if (CollUtil.isEmpty(signUserIds)) {
            return;
        }
        ZPExample existExample = new ZPExample(XhySkillExamUser.class);
        existExample.and().andEqualTo("examId", examId).andIn("signUserId", signUserIds).andEqualTo("deleted", false);
        Set<Long> existSignUserIds = skillExamUserMapper.selectByExample(existExample).stream().map(XhySkillExamUser::getSignUserId).filter(Objects::nonNull).collect(Collectors.toSet());
        // 2) 仅对不存在的考生构建记录（准考证号已在解析 Excel 时填入 signUpUser.admissionNo），最后一次性批量 INSERT
        Date now = new Date();
        List<XhySkillExamUser> toInsert = new ArrayList<>(signUserIds.size());
        for (XhySignUpUser signUser : signUsers) {
            if (signUser == null || signUser.getId() == null || existSignUserIds.contains(signUser.getId())) {
                continue;
            }
            XhySkillExamUser examUser = new XhySkillExamUser();
            examUser.setId(SequenceUtils.getLongSequence());
            examUser.setShId(shId);
            examUser.setExamId(examId);
            examUser.setSignUserId(signUser.getId());
            examUser.setUserId(signUser.getUserId());
            examUser.setAdmissionNo(signUser.getAdmissionNo());
            examUser.setScoreStatus(0);
            examUser.setDeleted(false);
            examUser.setCreateTime(now);
            examUser.setUpdateTime(now);
            toInsert.add(examUser);
        }
        if (CollUtil.isNotEmpty(toInsert)) {
            skillExamUserMapper.batchInsertSelectiveWithoutGeneratedKeys(toInsert);
        }
    }

    /**
     * 幂等创建考生拓展记录（exam + signUser 维度）
     */
    private XhySkillExamUser createExamUserIfAbsent(Integer shId, Long examId, XhySignUpUser signUpUser) {
        ZPExample example = new ZPExample(XhySkillExamUser.class);
        example.and().andEqualTo("examId", examId).andEqualTo("signUserId", signUpUser.getId()).andEqualTo("deleted", false);
        XhySkillExamUser examUser = skillExamUserMapper.selectByExampleLimitOne(example);
        if (examUser != null) {
            return examUser;
        }
        examUser = new XhySkillExamUser();
        examUser.setId(SequenceUtils.getLongSequence());
        examUser.setShId(shId);
        examUser.setExamId(examId);
        examUser.setSignUserId(signUpUser.getId());
        examUser.setUserId(signUpUser.getUserId());
        examUser.setAdmissionNo(resolveAdmissionNo(shId, signUpUser));
        examUser.setScoreStatus(0);
        examUser.setDeleted(false);
        Date now = new Date();
        examUser.setCreateTime(now);
        examUser.setUpdateTime(now);
        skillExamUserMapper.insertSelective(examUser);
        return examUser;
    }

    /**
     * 回写考生总分与评分状态（汇总全部字段得分；完成=各卷所有评分字段均已落库）
     */
    private void recalcExamUser(XhySkillExamUser examUser) {
        refreshExamUserScoreStatus(examUser);
    }

    /**
     * 按考卷全部 score 字段重算并回写 scoreStatus / totalScore，同时刷新入参对象便于列表展示
     */
    private void refreshExamUserScoreStatus(XhySkillExamUser examUser) {
        if (Objects.equals(examUser.getScoreStatus(), 3)) {
            examUser.setTotalScore(BigDecimal.ZERO);
            return;
        }
        ZPExample scoreExample = new ZPExample(XhySkillExamScore.class);
        scoreExample.and().andEqualTo("examUserId", examUser.getId()).andEqualTo("deleted", false);
        List<XhySkillExamScore> scores = skillExamScoreMapper.selectByExample(scoreExample);
        // 按页汇总后再裁剪到页上下限，再累加总分
        BigDecimal total = sumScoresWithPageClamp(examUser.getShId(), scores);
        List<XhySkillExamPaper> papers = getPaperList(examUser.getExamId(), examUser.getShId());
        boolean finished = CollUtil.isNotEmpty(papers);
        Map<Long, List<XhySkillExamScore>> scoresByPaper = scores.stream().collect(Collectors.groupingBy(XhySkillExamScore::getPaperId));
        for (XhySkillExamPaper paper : papers) {
            if (!isPaperFieldsAllScored(examUser.getShId(), paper, scoresByPaper.getOrDefault(paper.getId(), Collections.emptyList()))) {
                finished = false;
                break;
            }
        }
        Integer scoreStatus = finished ? 2 : (CollUtil.isEmpty(scores) ? 0 : 1);
        Date finishTime = finished ? scores.stream().map(XhySkillExamScore::getUpdateTime).filter(Objects::nonNull).max(Date::compareTo).orElse(new Date()) : null;
        XhySkillExamUser update = new XhySkillExamUser();
        update.setId(examUser.getId());
        update.setTotalScore(total);
        update.setScoreStatus(scoreStatus);
        update.setUpdateTime(new Date());
        update.setFinishTime(finishTime);
        skillExamUserMapper.updateByPrimaryKeySelective(update);
        examUser.setTotalScore(total);
        examUser.setScoreStatus(scoreStatus);
        examUser.setFinishTime(finishTime);
    }

    /**
     * 字段得分按页汇总后裁剪到 [scoreMin, scoreLimit]，再求总分
     */
    private BigDecimal sumScoresWithPageClamp(Integer shId, List<XhySkillExamScore> scores) {
        if (CollUtil.isEmpty(scores)) {
            return BigDecimal.ZERO;
        }
        Map<Long, List<XhySkillExamScore>> byPage = scores.stream().filter(s -> s.getPageId() != null).collect(Collectors.groupingBy(XhySkillExamScore::getPageId));
        List<Long> pageIds = new ArrayList<>(byPage.keySet());
        Map<Long, XhyFormPage> pageMap = formService.getPageByIds(pageIds).stream().collect(Collectors.toMap(XhyFormPage::getId, p -> p, (a, b) -> a));
        BigDecimal total = BigDecimal.ZERO;
        for (Map.Entry<Long, List<XhySkillExamScore>> entry : byPage.entrySet()) {
            BigDecimal pageSum = entry.getValue().stream().map(XhySkillExamScore::getFieldScore).filter(Objects::nonNull).reduce(BigDecimal.ZERO, BigDecimal::add);
            XhyFormPage page = pageMap.get(entry.getKey());
            if (page != null) {
                FormPageBo pageBo = new FormPageBo();
                pageBo.setScoreMin(page.getScoreMin());
                pageBo.setScoreLimit(page.getScoreLimit());
                pageSum = BigDecimal.valueOf(pageBo.clampPageScore(pageSum.doubleValue()));
            } else if (pageSum.compareTo(BigDecimal.ZERO) < 0) {
                pageSum = BigDecimal.ZERO;
            }
            total = total.add(pageSum);
        }
        return total;
    }

    /**
     * 考卷下所有 bzType=score 的字段是否都已有评分记录（与打分页一致，不过滤 page.flag）
     */
    private boolean isPaperFieldsAllScored(Integer shId, XhySkillExamPaper paper, List<XhySkillExamScore> paperScores) {
        if (paper == null || paper.getFormId() == null) {
            return false;
        }
        Set<Long> scoredFieldIds = paperScores.stream().map(XhySkillExamScore::getFieldId).filter(Objects::nonNull).collect(Collectors.toSet());
        List<XhyFormField> scoreFields = formService.getFields(shId, paper.getFormId(), false).stream().filter(f -> "score".equals(f.getBzType())).collect(Collectors.toList());
        // 未配置评分项：不算评价完成
        if (scoreFields.isEmpty()) {
            return false;
        }
        return scoredFieldIds.containsAll(scoreFields.stream().map(XhyFormField::getId).collect(Collectors.toSet()));
    }

    /**
     * 按考卷从字段 score 汇总总分、评分状态、通过状态（列表展示用）
     */
    private void fillPaperScoreResult(XhySkillExamUser row, XhySkillExamPaper paper, List<XhySkillExamScore> paperScores) {
        row.setPaperId(paper.getId());
        row.setPaperTitle(paper.getTitle());
        if (Objects.equals(row.getScoreStatus(), 3)) {
            row.setTotalScore(BigDecimal.ZERO);
            row.setPassStatus(0);
            return;
        }
        BigDecimal total = sumScoresWithPageClamp(row.getShId(), paperScores);
        row.setTotalScore(total);
        boolean finished = isPaperFieldsAllScored(row.getShId(), paper, paperScores);
        if (finished) {
            row.setScoreStatus(2);
            Date finishTime = paperScores.stream().map(XhySkillExamScore::getUpdateTime).filter(Objects::nonNull).max(Date::compareTo).orElse(null);
            row.setFinishTime(finishTime);
            if (paper.getPassScore() != null) {
                row.setPassStatus(total.compareTo(paper.getPassScore()) >= 0 ? 1 : 0);
            } else {
                row.setPassStatus(-1);
            }
        } else if (CollUtil.isNotEmpty(paperScores)) {
            row.setScoreStatus(1);
            row.setPassStatus(-1);
            row.setFinishTime(null);
        } else {
            row.setScoreStatus(0);
            row.setPassStatus(-1);
            row.setFinishTime(null);
        }
    }

    /**
     * 新增考卷排序：取同批次未删除考卷的最大 sort_order + 1；无记录则从 1 起。
     */
    private int nextPaperSortOrder(Long examId, Integer shId) {
        ZPExample example = new ZPExample(XhySkillExamPaper.class);
        example.and().andEqualTo("examId", examId).andEqualTo("shId", shId).andEqualTo("deleted", false);
        example.setOrderByClause("sort_order desc");
        XhySkillExamPaper maxPaper = skillExamPaperMapper.selectByExampleLimitOne(example);
        if (maxPaper == null || maxPaper.getSortOrder() == null) {
            return 1;
        }
        return maxPaper.getSortOrder() + 1;
    }

    /**
     * 新增考评员排序：取本商会未删除考评员的最大 sort_order + 1；无记录则从 1 起。
     */
    private int nextExaminerSortOrder(Integer shId) {
        ZPExample example = new ZPExample(XhySkillExaminer.class);
        example.and().andEqualTo("shId", shId).andEqualTo("deleted", false);
        example.setOrderByClause("sort_order desc");
        XhySkillExaminer maxExaminer = skillExaminerMapper.selectByExampleLimitOne(example);
        if (maxExaminer == null || maxExaminer.getSortOrder() == null) {
            return 1;
        }
        return maxExaminer.getSortOrder() + 1;
    }

    private void fillExamUserDisplay(Integer shId, Long examId, List<XhySkillExamUser> list) {
        if (CollUtil.isEmpty(list)) {
            return;
        }
        XhySignUpInfo signUpInfo = signUpInfoService.getSignUpInfoBySubjectIdAndType(examId, SignUpTypeEnum.SKILL_CERTIFICATION.getType());
        AssertUtils.error(signUpInfo == null || !Objects.equals(signUpInfo.getShId(), shId), "未找到报名配置！");
        List<Long> signUserIds = list.stream().map(XhySkillExamUser::getSignUserId).filter(Objects::nonNull).distinct().collect(Collectors.toList());
        Map<Long, XhySignUpUser> signUserMap = new HashMap<>();
        if (CollUtil.isNotEmpty(signUserIds)) {
            List<XhySignUpUser> signUsers = BatchExecutor.batch(signUserIds, batch -> {
                ZPExample example = new ZPExample(XhySignUpUser.class);
                example.and().andEqualTo("shId", shId).andEqualTo("suId", signUpInfo.getId()).andEqualTo("deleted", 0).andIn("id", batch);
                return signUpUserMapper.selectByExample(example);
            });
            for (XhySignUpUser signUpUser : signUsers) {
                signUserMap.put(signUpUser.getId(), signUpUser);
            }
        }
        Map<Long, String> idCardMap = loadRegistrationIdCards(shId, signUpInfo.getFormId(), new ArrayList<>(signUserMap.keySet()));
        for (XhySkillExamUser examUser : list) {
            XhySignUpUser signUpUser = signUserMap.get(examUser.getSignUserId());
            examUser.setUsername(signUpUser == null ? null : signUpUser.getUsername());
            examUser.setMobile(signUpUser == null ? null : signUpUser.getMobile());
            examUser.setIdCard(idCardMap.getOrDefault(examUser.getSignUserId(), ""));
        }
    }


    /**
     * 弃考时一题的待写内容。事务外组装，事务内只落库。
     */
    private static class AbandonPage {
        private final XhyFormPage page;
        private final List<XhyFormField> scoreFields;
        private final Map<Long, FormFieldBo> mergedFields;
        private final String beforeSnapshot;
        private final String afterSnapshot;

        private AbandonPage(XhyFormPage page, List<XhyFormField> scoreFields, Map<Long, FormFieldBo> mergedFields, String beforeSnapshot, String afterSnapshot) {
            this.page = page;
            this.scoreFields = scoreFields;
            this.mergedFields = mergedFields;
            this.beforeSnapshot = beforeSnapshot;
            this.afterSnapshot = afterSnapshot;
        }
    }
}
