package com.shy.db.entity;

import com.shy.common.itfc.ExerciseEnable;
import com.shy.common.dto.TenantShIdBody;
import com.shy.common.mybatis.annotation.JavaType;
import com.shy.common.mybatis.typeHandler.ListTypeHandler;
import com.shy.common.util.Valid;
import com.shy.db.vo.ExamPaperListVo;
import org.apache.commons.lang3.StringUtils;
import tk.mybatis.mapper.annotation.ColumnType;
import javax.persistence.Column;
import javax.persistence.Id;
import javax.persistence.Table;
import javax.persistence.Transient;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

@Table(name = "`zp_examination`")
public class ZpExamination implements Serializable, ExerciseEnable, TenantShIdBody {
    @Id
    @Column(name = "`id`")
    @NotNull(groups = Valid.Update.class, message = "id can\'t be null!")
    private Long id;
    @Column(name = "`sh_id`")
    private Integer shId;
    /**
     * 考试类型 1 正常考试  2 知识竞赛的考试 3每日答题 4 培训的考试 5 继续教育考试
     */
    @Column(name = "`type`")
    private Integer type;
    @Column(name = "`title`")
    @NotBlank(groups = Valid.Create.class, message = "title can\'t be null!")
    private String title;
    /**
     * 考试配图（列表展示）
     */
    @Column(name = "`thumb_img`")
    private String thumbImg;
    @Column(name = "`description`")
    private String description;
    /**
     * 正式考试抽题的题库id，多个题库逗号分隔
     */
    @Column(name = "`questionnaire_id`")
    private String questionnaireId;
    /**
     * 正式考试抽题方式：0 不限题库统一抽题（默认），1 各题库分开抽题
     */
    @Column(name = "`formal_bank_mode`")
    private Integer formalBankMode;
    /**
     * 模拟考试抽题的题库id，多个题库逗号分隔
     */
    @Column(name = "`simulation_questionnaire`")
    private String simulationQuestionnaire;
    /**
     * 模拟考试抽题方式：0 不限题库统一抽题（默认），1 各题库分开抽题
     */
    @Column(name = "`simulation_bank_mode`")
    private Integer simulationBankMode;
    /**
     * 题目来源：0 题库（每位考生考试时随机抽题，默认），1 试卷（固定题目，所有考生一致）
     */
    @Column(name = "`source_type`")
    private Integer sourceType;
    /**
     * 正式考试关联的试卷id（source_type=1 时生效）
     */
    @Column(name = "`paper_id`")
    private Long paperId;
    /**
     * 模拟考试关联的试卷id（source_type=1 时生效）
     */
    @Column(name = "`simulation_paper_id`")
    private Long simulationPaperId;
    /**
     * 模拟考试可选试卷，按配置顺序保存；旧数据为空时沿用单卷配置。
     */
    @Column(name = "`simulation_paper_ids`")
    @ColumnType(typeHandler = ListTypeHandler.class)
    @JavaType(Long.class)
    private List<Long> simulationPaperIds;
    /**
     * 统计排行区域，类型为每日答题时使用
     */
    @Column(name = "`rank_region`")
    private Integer rankRegion;
    /**
     * 练习id
     */
    @Column(name = "`exercise_id`")
    private Long exerciseId;
    /**
     * 是否允许补考
     */
    @Column(name = "`resit_enable`")
    private Boolean resitEnable;
    @Column(name = "`full_credit`")
    @NotNull(groups = Valid.Create.class, message = "fullCredit can\'t be null!")
    private Integer fullCredit;
    @Column(name = "`pass_credit`")
    private Integer passCredit;
    /**
     * 模拟考试限制
     */
    @Column(name = "`simulation_limit`")
    private Integer simulationLimit;
    /**
     * 正式考试限制
     */
    @Column(name = "`formal_limit`")
    private Integer formalLimit;
    /**
     * 考试限时，分钟
     */
    @Column(name = "`time_limit`")
    private Integer timeLimit;
    /**
     * 防切屏，默认关闭。开启后正式考试切屏或接听电话将自动交卷
     */
    @Column(name = "`prevent_leave`")
    private Boolean preventLeave;
    /**
     * 正式考试成绩是否需要考生签名确认
     */
    @Column(name = "`sign_confirm`")
    private Boolean signConfirm;
    /**
     * 考试开关 低1位模拟考 低2位正式考
     */
    @Column(name = "`bit_switch`")
    private Integer bitSwitch;
    /**
     * 正式考试结果发布方式:
     * -1: 永不发布
     * 0: 考完立即发布
     * 1: 考试时间为空 或者考试结束后发布
     */
    @Column(name = "deploy_type")
    private Integer deployType;
    /**
     * 是否公布答案
     */
    @Column(name = "deploy_answer")
    private Integer deployAnswer;
    @Column(name = "`create_time`")
    private Date createTime;
    @Column(name = "`start_time`")
    private Date startTime;
    @Column(name = "`end_time`")
    private Date endTime;
    @Column(name = "`update_time`")
    private Date updateTime;
    @Column(name = "`deleted`")
    private Boolean deleted;
    @Column(name = "`publish_status`")
    private Boolean publishStatus;
    /**
     * 分类id，关联classification表
     */
    @Column(name = "`category_id`")
    private Long categoryId;
    /**
     * true 有考试结果或者有人报名 不能删除
     */
    @Transient
    private Boolean examDelete;
    @Transient
    private Boolean registerStatus;
    @Transient
    private Long courseId;
    @Transient
    private Integer partakeNum;
    @Transient
    private Integer questionNum;
    @Transient
    private Integer registerCount;
    @Transient
    private Integer passNum;
    /**
     * 证书id
     */
    @Transient
    private Integer certId;
    /**
     * 考试费用，只用于小程序考试列表展示是否收费
     */
    @Transient
    private BigDecimal memberFee;
    @Transient
    private BigDecimal noMemberFee;
    @Transient
    private XhySignUpInfo signUpInfo;
    /**
     * 补考费用
     */
    @Transient
    private XhySignUpFee resitFee;
    /**
     * 报名费用
     */
    @Transient
    private List<XhySignUpFee> feeList;
    @Transient
    private Long suId;
    @Transient
    private Long raceId;
    @Transient
    private List<ZpExaminationSetting> formalSettings;
    @Transient
    private List<ZpExaminationSetting> simulationSettings;
    @Transient
    private String exerciseQuestionnaire;
    @Transient
    private Boolean openExercise;
    /**
     * 练习题目来源：0 题库，1 试卷。落在 xhy_exercise.source_type，与考试自己的 sourceType 无关
     */
    @Transient
    private Integer exerciseSourceType;
    /**
     * 练习试卷 id，按选择顺序。落在 xhy_exercise.paper_ids
     */
    @Transient
    private List<Long> exercisePaperIds;
    /**
     * 练习可选试卷，仅试卷来源返回名称供学员选卷。只含未删除的试卷。
     */
    @Transient
    private List<ExamPaperListVo> exercisePapers;
    @Transient
    private Boolean hasUnCommitedResult;
    @Transient
    private Boolean hasUnCommitedSimulationResult;
    @Transient
    private List<ExamPaperListVo> simulationPapers;
    @Transient
    private Integer pointRuleId;
    @Transient
    private Long examResultId;
    /**
     * MMS 当前报名人是否已通过正式考试，仅用于考试说明页展示。
     */
    @Transient
    private Boolean mmsPassed;
    /**
     * MMS 最新正式答卷是否待批改，仅用于考试说明页展示。
     */
    @Transient
    private Boolean mmsNeedCorrect;
    /**
     * 报名二维码
     */
    @Transient
    private String signUpCode;
    private static final long serialVersionUID = 1L;

    public String getQuestionnaire() {
        return StringUtils.isNotBlank(this.getQuestionnaireId()) ? this.questionnaireId : this.simulationQuestionnaire;
    }

    public ZpExamination() {
    }

    public Long getId() {
        return this.id;
    }

    public Integer getShId() {
        return this.shId;
    }

    /**
     * 考试类型 1 正常考试  2 知识竞赛的考试 3每日答题 4 培训的考试 5 继续教育考试
     */
    public Integer getType() {
        return this.type;
    }

    public String getTitle() {
        return this.title;
    }

    /**
     * 考试配图（列表展示）
     */
    public String getThumbImg() {
        return this.thumbImg;
    }

    public String getDescription() {
        return this.description;
    }

    /**
     * 正式考试抽题的题库id，多个题库逗号分隔
     */
    public String getQuestionnaireId() {
        return this.questionnaireId;
    }

    /**
     * 正式考试抽题方式：0 不限题库统一抽题（默认），1 各题库分开抽题
     */
    public Integer getFormalBankMode() {
        return this.formalBankMode;
    }

    /**
     * 模拟考试抽题的题库id，多个题库逗号分隔
     */
    public String getSimulationQuestionnaire() {
        return this.simulationQuestionnaire;
    }

    /**
     * 模拟考试抽题方式：0 不限题库统一抽题（默认），1 各题库分开抽题
     */
    public Integer getSimulationBankMode() {
        return this.simulationBankMode;
    }

    /**
     * 题目来源：0 题库（每位考生考试时随机抽题，默认），1 试卷（固定题目，所有考生一致）
     */
    public Integer getSourceType() {
        return this.sourceType;
    }

    /**
     * 正式考试关联的试卷id（source_type=1 时生效）
     */
    public Long getPaperId() {
        return this.paperId;
    }

    /**
     * 模拟考试关联的试卷id（source_type=1 时生效）
     */
    public Long getSimulationPaperId() {
        return this.simulationPaperId;
    }

    /**
     * 模拟考试可选试卷，按配置顺序保存；旧数据为空时沿用单卷配置。
     */
    public List<Long> getSimulationPaperIds() {
        return this.simulationPaperIds;
    }

    /**
     * 统计排行区域，类型为每日答题时使用
     */
    public Integer getRankRegion() {
        return this.rankRegion;
    }

    /**
     * 练习id
     */
    public Long getExerciseId() {
        return this.exerciseId;
    }

    /**
     * 是否允许补考
     */
    public Boolean getResitEnable() {
        return this.resitEnable;
    }

    public Integer getFullCredit() {
        return this.fullCredit;
    }

    public Integer getPassCredit() {
        return this.passCredit;
    }

    /**
     * 模拟考试限制
     */
    public Integer getSimulationLimit() {
        return this.simulationLimit;
    }

    /**
     * 正式考试限制
     */
    public Integer getFormalLimit() {
        return this.formalLimit;
    }

    /**
     * 考试限时，分钟
     */
    public Integer getTimeLimit() {
        return this.timeLimit;
    }

    /**
     * 防切屏，默认关闭。开启后正式考试切屏或接听电话将自动交卷
     */
    public Boolean getPreventLeave() {
        return this.preventLeave;
    }

    /**
     * 正式考试成绩是否需要考生签名确认
     */
    public Boolean getSignConfirm() {
        return this.signConfirm;
    }

    /**
     * 考试开关 低1位模拟考 低2位正式考
     */
    public Integer getBitSwitch() {
        return this.bitSwitch;
    }

    /**
     * 正式考试结果发布方式:
     * -1: 永不发布
     * 0: 考完立即发布
     * 1: 考试时间为空 或者考试结束后发布
     */
    public Integer getDeployType() {
        return this.deployType;
    }

    /**
     * 是否公布答案
     */
    public Integer getDeployAnswer() {
        return this.deployAnswer;
    }

    public Date getCreateTime() {
        return this.createTime;
    }

    public Date getStartTime() {
        return this.startTime;
    }

    public Date getEndTime() {
        return this.endTime;
    }

    public Date getUpdateTime() {
        return this.updateTime;
    }

    public Boolean getDeleted() {
        return this.deleted;
    }

    public Boolean getPublishStatus() {
        return this.publishStatus;
    }

    /**
     * 分类id，关联classification表
     */
    public Long getCategoryId() {
        return this.categoryId;
    }

    /**
     * true 有考试结果或者有人报名 不能删除
     */
    public Boolean getExamDelete() {
        return this.examDelete;
    }

    public Boolean getRegisterStatus() {
        return this.registerStatus;
    }

    public Long getCourseId() {
        return this.courseId;
    }

    public Integer getPartakeNum() {
        return this.partakeNum;
    }

    public Integer getQuestionNum() {
        return this.questionNum;
    }

    public Integer getRegisterCount() {
        return this.registerCount;
    }

    public Integer getPassNum() {
        return this.passNum;
    }

    /**
     * 证书id
     */
    public Integer getCertId() {
        return this.certId;
    }

    /**
     * 考试费用，只用于小程序考试列表展示是否收费
     */
    public BigDecimal getMemberFee() {
        return this.memberFee;
    }

    public BigDecimal getNoMemberFee() {
        return this.noMemberFee;
    }

    public XhySignUpInfo getSignUpInfo() {
        return this.signUpInfo;
    }

    /**
     * 补考费用
     */
    public XhySignUpFee getResitFee() {
        return this.resitFee;
    }

    /**
     * 报名费用
     */
    public List<XhySignUpFee> getFeeList() {
        return this.feeList;
    }

    public Long getSuId() {
        return this.suId;
    }

    public Long getRaceId() {
        return this.raceId;
    }

    public List<ZpExaminationSetting> getFormalSettings() {
        return this.formalSettings;
    }

    public List<ZpExaminationSetting> getSimulationSettings() {
        return this.simulationSettings;
    }

    public String getExerciseQuestionnaire() {
        return this.exerciseQuestionnaire;
    }

    public Boolean getOpenExercise() {
        return this.openExercise;
    }

    /**
     * 练习题目来源：0 题库，1 试卷。落在 xhy_exercise.source_type，与考试自己的 sourceType 无关
     */
    public Integer getExerciseSourceType() {
        return this.exerciseSourceType;
    }

    /**
     * 练习试卷 id，按选择顺序。落在 xhy_exercise.paper_ids
     */
    public List<Long> getExercisePaperIds() {
        return this.exercisePaperIds;
    }

    /**
     * 练习可选试卷，仅试卷来源返回名称供学员选卷。只含未删除的试卷。
     */
    public List<ExamPaperListVo> getExercisePapers() {
        return this.exercisePapers;
    }

    public Boolean getHasUnCommitedResult() {
        return this.hasUnCommitedResult;
    }

    public Boolean getHasUnCommitedSimulationResult() {
        return this.hasUnCommitedSimulationResult;
    }

    public List<ExamPaperListVo> getSimulationPapers() {
        return this.simulationPapers;
    }

    public Integer getPointRuleId() {
        return this.pointRuleId;
    }

    public Long getExamResultId() {
        return this.examResultId;
    }

    /**
     * MMS 当前报名人是否已通过正式考试，仅用于考试说明页展示。
     */
    public Boolean getMmsPassed() {
        return this.mmsPassed;
    }

    /**
     * MMS 最新正式答卷是否待批改，仅用于考试说明页展示。
     */
    public Boolean getMmsNeedCorrect() {
        return this.mmsNeedCorrect;
    }

    /**
     * 报名二维码
     */
    public String getSignUpCode() {
        return this.signUpCode;
    }

    public void setId(final Long id) {
        this.id = id;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    /**
     * 考试类型 1 正常考试  2 知识竞赛的考试 3每日答题 4 培训的考试 5 继续教育考试
     */
    public void setType(final Integer type) {
        this.type = type;
    }

    public void setTitle(final String title) {
        this.title = title;
    }

    /**
     * 考试配图（列表展示）
     */
    public void setThumbImg(final String thumbImg) {
        this.thumbImg = thumbImg;
    }

    public void setDescription(final String description) {
        this.description = description;
    }

    /**
     * 正式考试抽题的题库id，多个题库逗号分隔
     */
    public void setQuestionnaireId(final String questionnaireId) {
        this.questionnaireId = questionnaireId;
    }

    /**
     * 正式考试抽题方式：0 不限题库统一抽题（默认），1 各题库分开抽题
     */
    public void setFormalBankMode(final Integer formalBankMode) {
        this.formalBankMode = formalBankMode;
    }

    /**
     * 模拟考试抽题的题库id，多个题库逗号分隔
     */
    public void setSimulationQuestionnaire(final String simulationQuestionnaire) {
        this.simulationQuestionnaire = simulationQuestionnaire;
    }

    /**
     * 模拟考试抽题方式：0 不限题库统一抽题（默认），1 各题库分开抽题
     */
    public void setSimulationBankMode(final Integer simulationBankMode) {
        this.simulationBankMode = simulationBankMode;
    }

    /**
     * 题目来源：0 题库（每位考生考试时随机抽题，默认），1 试卷（固定题目，所有考生一致）
     */
    public void setSourceType(final Integer sourceType) {
        this.sourceType = sourceType;
    }

    /**
     * 正式考试关联的试卷id（source_type=1 时生效）
     */
    public void setPaperId(final Long paperId) {
        this.paperId = paperId;
    }

    /**
     * 模拟考试关联的试卷id（source_type=1 时生效）
     */
    public void setSimulationPaperId(final Long simulationPaperId) {
        this.simulationPaperId = simulationPaperId;
    }

    /**
     * 模拟考试可选试卷，按配置顺序保存；旧数据为空时沿用单卷配置。
     */
    public void setSimulationPaperIds(final List<Long> simulationPaperIds) {
        this.simulationPaperIds = simulationPaperIds;
    }

    /**
     * 统计排行区域，类型为每日答题时使用
     */
    public void setRankRegion(final Integer rankRegion) {
        this.rankRegion = rankRegion;
    }

    /**
     * 练习id
     */
    public void setExerciseId(final Long exerciseId) {
        this.exerciseId = exerciseId;
    }

    /**
     * 是否允许补考
     */
    public void setResitEnable(final Boolean resitEnable) {
        this.resitEnable = resitEnable;
    }

    public void setFullCredit(final Integer fullCredit) {
        this.fullCredit = fullCredit;
    }

    public void setPassCredit(final Integer passCredit) {
        this.passCredit = passCredit;
    }

    /**
     * 模拟考试限制
     */
    public void setSimulationLimit(final Integer simulationLimit) {
        this.simulationLimit = simulationLimit;
    }

    /**
     * 正式考试限制
     */
    public void setFormalLimit(final Integer formalLimit) {
        this.formalLimit = formalLimit;
    }

    /**
     * 考试限时，分钟
     */
    public void setTimeLimit(final Integer timeLimit) {
        this.timeLimit = timeLimit;
    }

    /**
     * 防切屏，默认关闭。开启后正式考试切屏或接听电话将自动交卷
     */
    public void setPreventLeave(final Boolean preventLeave) {
        this.preventLeave = preventLeave;
    }

    /**
     * 正式考试成绩是否需要考生签名确认
     */
    public void setSignConfirm(final Boolean signConfirm) {
        this.signConfirm = signConfirm;
    }

    /**
     * 考试开关 低1位模拟考 低2位正式考
     */
    public void setBitSwitch(final Integer bitSwitch) {
        this.bitSwitch = bitSwitch;
    }

    /**
     * 正式考试结果发布方式:
     * -1: 永不发布
     * 0: 考完立即发布
     * 1: 考试时间为空 或者考试结束后发布
     */
    public void setDeployType(final Integer deployType) {
        this.deployType = deployType;
    }

    /**
     * 是否公布答案
     */
    public void setDeployAnswer(final Integer deployAnswer) {
        this.deployAnswer = deployAnswer;
    }

    public void setCreateTime(final Date createTime) {
        this.createTime = createTime;
    }

    public void setStartTime(final Date startTime) {
        this.startTime = startTime;
    }

    public void setEndTime(final Date endTime) {
        this.endTime = endTime;
    }

    public void setUpdateTime(final Date updateTime) {
        this.updateTime = updateTime;
    }

    public void setDeleted(final Boolean deleted) {
        this.deleted = deleted;
    }

    public void setPublishStatus(final Boolean publishStatus) {
        this.publishStatus = publishStatus;
    }

    /**
     * 分类id，关联classification表
     */
    public void setCategoryId(final Long categoryId) {
        this.categoryId = categoryId;
    }

    /**
     * true 有考试结果或者有人报名 不能删除
     */
    public void setExamDelete(final Boolean examDelete) {
        this.examDelete = examDelete;
    }

    public void setRegisterStatus(final Boolean registerStatus) {
        this.registerStatus = registerStatus;
    }

    public void setCourseId(final Long courseId) {
        this.courseId = courseId;
    }

    public void setPartakeNum(final Integer partakeNum) {
        this.partakeNum = partakeNum;
    }

    public void setQuestionNum(final Integer questionNum) {
        this.questionNum = questionNum;
    }

    public void setRegisterCount(final Integer registerCount) {
        this.registerCount = registerCount;
    }

    public void setPassNum(final Integer passNum) {
        this.passNum = passNum;
    }

    /**
     * 证书id
     */
    public void setCertId(final Integer certId) {
        this.certId = certId;
    }

    /**
     * 考试费用，只用于小程序考试列表展示是否收费
     */
    public void setMemberFee(final BigDecimal memberFee) {
        this.memberFee = memberFee;
    }

    public void setNoMemberFee(final BigDecimal noMemberFee) {
        this.noMemberFee = noMemberFee;
    }

    public void setSignUpInfo(final XhySignUpInfo signUpInfo) {
        this.signUpInfo = signUpInfo;
    }

    /**
     * 补考费用
     */
    public void setResitFee(final XhySignUpFee resitFee) {
        this.resitFee = resitFee;
    }

    /**
     * 报名费用
     */
    public void setFeeList(final List<XhySignUpFee> feeList) {
        this.feeList = feeList;
    }

    public void setSuId(final Long suId) {
        this.suId = suId;
    }

    public void setRaceId(final Long raceId) {
        this.raceId = raceId;
    }

    public void setFormalSettings(final List<ZpExaminationSetting> formalSettings) {
        this.formalSettings = formalSettings;
    }

    public void setSimulationSettings(final List<ZpExaminationSetting> simulationSettings) {
        this.simulationSettings = simulationSettings;
    }

    public void setExerciseQuestionnaire(final String exerciseQuestionnaire) {
        this.exerciseQuestionnaire = exerciseQuestionnaire;
    }

    public void setOpenExercise(final Boolean openExercise) {
        this.openExercise = openExercise;
    }

    /**
     * 练习题目来源：0 题库，1 试卷。落在 xhy_exercise.source_type，与考试自己的 sourceType 无关
     */
    public void setExerciseSourceType(final Integer exerciseSourceType) {
        this.exerciseSourceType = exerciseSourceType;
    }

    /**
     * 练习试卷 id，按选择顺序。落在 xhy_exercise.paper_ids
     */
    public void setExercisePaperIds(final List<Long> exercisePaperIds) {
        this.exercisePaperIds = exercisePaperIds;
    }

    /**
     * 练习可选试卷，仅试卷来源返回名称供学员选卷。只含未删除的试卷。
     */
    public void setExercisePapers(final List<ExamPaperListVo> exercisePapers) {
        this.exercisePapers = exercisePapers;
    }

    public void setHasUnCommitedResult(final Boolean hasUnCommitedResult) {
        this.hasUnCommitedResult = hasUnCommitedResult;
    }

    public void setHasUnCommitedSimulationResult(final Boolean hasUnCommitedSimulationResult) {
        this.hasUnCommitedSimulationResult = hasUnCommitedSimulationResult;
    }

    public void setSimulationPapers(final List<ExamPaperListVo> simulationPapers) {
        this.simulationPapers = simulationPapers;
    }

    public void setPointRuleId(final Integer pointRuleId) {
        this.pointRuleId = pointRuleId;
    }

    public void setExamResultId(final Long examResultId) {
        this.examResultId = examResultId;
    }

    /**
     * MMS 当前报名人是否已通过正式考试，仅用于考试说明页展示。
     */
    public void setMmsPassed(final Boolean mmsPassed) {
        this.mmsPassed = mmsPassed;
    }

    /**
     * MMS 最新正式答卷是否待批改，仅用于考试说明页展示。
     */
    public void setMmsNeedCorrect(final Boolean mmsNeedCorrect) {
        this.mmsNeedCorrect = mmsNeedCorrect;
    }

    /**
     * 报名二维码
     */
    public void setSignUpCode(final String signUpCode) {
        this.signUpCode = signUpCode;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ZpExamination)) return false;
        final ZpExamination other = (ZpExamination) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$type = this.getType();
        final Object other$type = other.getType();
        if (this$type == null ? other$type != null : !this$type.equals(other$type)) return false;
        final Object this$formalBankMode = this.getFormalBankMode();
        final Object other$formalBankMode = other.getFormalBankMode();
        if (this$formalBankMode == null ? other$formalBankMode != null : !this$formalBankMode.equals(other$formalBankMode)) return false;
        final Object this$simulationBankMode = this.getSimulationBankMode();
        final Object other$simulationBankMode = other.getSimulationBankMode();
        if (this$simulationBankMode == null ? other$simulationBankMode != null : !this$simulationBankMode.equals(other$simulationBankMode)) return false;
        final Object this$sourceType = this.getSourceType();
        final Object other$sourceType = other.getSourceType();
        if (this$sourceType == null ? other$sourceType != null : !this$sourceType.equals(other$sourceType)) return false;
        final Object this$paperId = this.getPaperId();
        final Object other$paperId = other.getPaperId();
        if (this$paperId == null ? other$paperId != null : !this$paperId.equals(other$paperId)) return false;
        final Object this$simulationPaperId = this.getSimulationPaperId();
        final Object other$simulationPaperId = other.getSimulationPaperId();
        if (this$simulationPaperId == null ? other$simulationPaperId != null : !this$simulationPaperId.equals(other$simulationPaperId)) return false;
        final Object this$rankRegion = this.getRankRegion();
        final Object other$rankRegion = other.getRankRegion();
        if (this$rankRegion == null ? other$rankRegion != null : !this$rankRegion.equals(other$rankRegion)) return false;
        final Object this$exerciseId = this.getExerciseId();
        final Object other$exerciseId = other.getExerciseId();
        if (this$exerciseId == null ? other$exerciseId != null : !this$exerciseId.equals(other$exerciseId)) return false;
        final Object this$resitEnable = this.getResitEnable();
        final Object other$resitEnable = other.getResitEnable();
        if (this$resitEnable == null ? other$resitEnable != null : !this$resitEnable.equals(other$resitEnable)) return false;
        final Object this$fullCredit = this.getFullCredit();
        final Object other$fullCredit = other.getFullCredit();
        if (this$fullCredit == null ? other$fullCredit != null : !this$fullCredit.equals(other$fullCredit)) return false;
        final Object this$passCredit = this.getPassCredit();
        final Object other$passCredit = other.getPassCredit();
        if (this$passCredit == null ? other$passCredit != null : !this$passCredit.equals(other$passCredit)) return false;
        final Object this$simulationLimit = this.getSimulationLimit();
        final Object other$simulationLimit = other.getSimulationLimit();
        if (this$simulationLimit == null ? other$simulationLimit != null : !this$simulationLimit.equals(other$simulationLimit)) return false;
        final Object this$formalLimit = this.getFormalLimit();
        final Object other$formalLimit = other.getFormalLimit();
        if (this$formalLimit == null ? other$formalLimit != null : !this$formalLimit.equals(other$formalLimit)) return false;
        final Object this$timeLimit = this.getTimeLimit();
        final Object other$timeLimit = other.getTimeLimit();
        if (this$timeLimit == null ? other$timeLimit != null : !this$timeLimit.equals(other$timeLimit)) return false;
        final Object this$preventLeave = this.getPreventLeave();
        final Object other$preventLeave = other.getPreventLeave();
        if (this$preventLeave == null ? other$preventLeave != null : !this$preventLeave.equals(other$preventLeave)) return false;
        final Object this$signConfirm = this.getSignConfirm();
        final Object other$signConfirm = other.getSignConfirm();
        if (this$signConfirm == null ? other$signConfirm != null : !this$signConfirm.equals(other$signConfirm)) return false;
        final Object this$bitSwitch = this.getBitSwitch();
        final Object other$bitSwitch = other.getBitSwitch();
        if (this$bitSwitch == null ? other$bitSwitch != null : !this$bitSwitch.equals(other$bitSwitch)) return false;
        final Object this$deployType = this.getDeployType();
        final Object other$deployType = other.getDeployType();
        if (this$deployType == null ? other$deployType != null : !this$deployType.equals(other$deployType)) return false;
        final Object this$deployAnswer = this.getDeployAnswer();
        final Object other$deployAnswer = other.getDeployAnswer();
        if (this$deployAnswer == null ? other$deployAnswer != null : !this$deployAnswer.equals(other$deployAnswer)) return false;
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
        final Object this$publishStatus = this.getPublishStatus();
        final Object other$publishStatus = other.getPublishStatus();
        if (this$publishStatus == null ? other$publishStatus != null : !this$publishStatus.equals(other$publishStatus)) return false;
        final Object this$categoryId = this.getCategoryId();
        final Object other$categoryId = other.getCategoryId();
        if (this$categoryId == null ? other$categoryId != null : !this$categoryId.equals(other$categoryId)) return false;
        final Object this$examDelete = this.getExamDelete();
        final Object other$examDelete = other.getExamDelete();
        if (this$examDelete == null ? other$examDelete != null : !this$examDelete.equals(other$examDelete)) return false;
        final Object this$registerStatus = this.getRegisterStatus();
        final Object other$registerStatus = other.getRegisterStatus();
        if (this$registerStatus == null ? other$registerStatus != null : !this$registerStatus.equals(other$registerStatus)) return false;
        final Object this$courseId = this.getCourseId();
        final Object other$courseId = other.getCourseId();
        if (this$courseId == null ? other$courseId != null : !this$courseId.equals(other$courseId)) return false;
        final Object this$partakeNum = this.getPartakeNum();
        final Object other$partakeNum = other.getPartakeNum();
        if (this$partakeNum == null ? other$partakeNum != null : !this$partakeNum.equals(other$partakeNum)) return false;
        final Object this$questionNum = this.getQuestionNum();
        final Object other$questionNum = other.getQuestionNum();
        if (this$questionNum == null ? other$questionNum != null : !this$questionNum.equals(other$questionNum)) return false;
        final Object this$registerCount = this.getRegisterCount();
        final Object other$registerCount = other.getRegisterCount();
        if (this$registerCount == null ? other$registerCount != null : !this$registerCount.equals(other$registerCount)) return false;
        final Object this$passNum = this.getPassNum();
        final Object other$passNum = other.getPassNum();
        if (this$passNum == null ? other$passNum != null : !this$passNum.equals(other$passNum)) return false;
        final Object this$certId = this.getCertId();
        final Object other$certId = other.getCertId();
        if (this$certId == null ? other$certId != null : !this$certId.equals(other$certId)) return false;
        final Object this$suId = this.getSuId();
        final Object other$suId = other.getSuId();
        if (this$suId == null ? other$suId != null : !this$suId.equals(other$suId)) return false;
        final Object this$raceId = this.getRaceId();
        final Object other$raceId = other.getRaceId();
        if (this$raceId == null ? other$raceId != null : !this$raceId.equals(other$raceId)) return false;
        final Object this$openExercise = this.getOpenExercise();
        final Object other$openExercise = other.getOpenExercise();
        if (this$openExercise == null ? other$openExercise != null : !this$openExercise.equals(other$openExercise)) return false;
        final Object this$exerciseSourceType = this.getExerciseSourceType();
        final Object other$exerciseSourceType = other.getExerciseSourceType();
        if (this$exerciseSourceType == null ? other$exerciseSourceType != null : !this$exerciseSourceType.equals(other$exerciseSourceType)) return false;
        final Object this$hasUnCommitedResult = this.getHasUnCommitedResult();
        final Object other$hasUnCommitedResult = other.getHasUnCommitedResult();
        if (this$hasUnCommitedResult == null ? other$hasUnCommitedResult != null : !this$hasUnCommitedResult.equals(other$hasUnCommitedResult)) return false;
        final Object this$hasUnCommitedSimulationResult = this.getHasUnCommitedSimulationResult();
        final Object other$hasUnCommitedSimulationResult = other.getHasUnCommitedSimulationResult();
        if (this$hasUnCommitedSimulationResult == null ? other$hasUnCommitedSimulationResult != null : !this$hasUnCommitedSimulationResult.equals(other$hasUnCommitedSimulationResult)) return false;
        final Object this$pointRuleId = this.getPointRuleId();
        final Object other$pointRuleId = other.getPointRuleId();
        if (this$pointRuleId == null ? other$pointRuleId != null : !this$pointRuleId.equals(other$pointRuleId)) return false;
        final Object this$examResultId = this.getExamResultId();
        final Object other$examResultId = other.getExamResultId();
        if (this$examResultId == null ? other$examResultId != null : !this$examResultId.equals(other$examResultId)) return false;
        final Object this$mmsPassed = this.getMmsPassed();
        final Object other$mmsPassed = other.getMmsPassed();
        if (this$mmsPassed == null ? other$mmsPassed != null : !this$mmsPassed.equals(other$mmsPassed)) return false;
        final Object this$mmsNeedCorrect = this.getMmsNeedCorrect();
        final Object other$mmsNeedCorrect = other.getMmsNeedCorrect();
        if (this$mmsNeedCorrect == null ? other$mmsNeedCorrect != null : !this$mmsNeedCorrect.equals(other$mmsNeedCorrect)) return false;
        final Object this$title = this.getTitle();
        final Object other$title = other.getTitle();
        if (this$title == null ? other$title != null : !this$title.equals(other$title)) return false;
        final Object this$thumbImg = this.getThumbImg();
        final Object other$thumbImg = other.getThumbImg();
        if (this$thumbImg == null ? other$thumbImg != null : !this$thumbImg.equals(other$thumbImg)) return false;
        final Object this$description = this.getDescription();
        final Object other$description = other.getDescription();
        if (this$description == null ? other$description != null : !this$description.equals(other$description)) return false;
        final Object this$questionnaireId = this.getQuestionnaireId();
        final Object other$questionnaireId = other.getQuestionnaireId();
        if (this$questionnaireId == null ? other$questionnaireId != null : !this$questionnaireId.equals(other$questionnaireId)) return false;
        final Object this$simulationQuestionnaire = this.getSimulationQuestionnaire();
        final Object other$simulationQuestionnaire = other.getSimulationQuestionnaire();
        if (this$simulationQuestionnaire == null ? other$simulationQuestionnaire != null : !this$simulationQuestionnaire.equals(other$simulationQuestionnaire)) return false;
        final Object this$simulationPaperIds = this.getSimulationPaperIds();
        final Object other$simulationPaperIds = other.getSimulationPaperIds();
        if (this$simulationPaperIds == null ? other$simulationPaperIds != null : !this$simulationPaperIds.equals(other$simulationPaperIds)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$startTime = this.getStartTime();
        final Object other$startTime = other.getStartTime();
        if (this$startTime == null ? other$startTime != null : !this$startTime.equals(other$startTime)) return false;
        final Object this$endTime = this.getEndTime();
        final Object other$endTime = other.getEndTime();
        if (this$endTime == null ? other$endTime != null : !this$endTime.equals(other$endTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        final Object this$memberFee = this.getMemberFee();
        final Object other$memberFee = other.getMemberFee();
        if (this$memberFee == null ? other$memberFee != null : !this$memberFee.equals(other$memberFee)) return false;
        final Object this$noMemberFee = this.getNoMemberFee();
        final Object other$noMemberFee = other.getNoMemberFee();
        if (this$noMemberFee == null ? other$noMemberFee != null : !this$noMemberFee.equals(other$noMemberFee)) return false;
        final Object this$signUpInfo = this.getSignUpInfo();
        final Object other$signUpInfo = other.getSignUpInfo();
        if (this$signUpInfo == null ? other$signUpInfo != null : !this$signUpInfo.equals(other$signUpInfo)) return false;
        final Object this$resitFee = this.getResitFee();
        final Object other$resitFee = other.getResitFee();
        if (this$resitFee == null ? other$resitFee != null : !this$resitFee.equals(other$resitFee)) return false;
        final Object this$feeList = this.getFeeList();
        final Object other$feeList = other.getFeeList();
        if (this$feeList == null ? other$feeList != null : !this$feeList.equals(other$feeList)) return false;
        final Object this$formalSettings = this.getFormalSettings();
        final Object other$formalSettings = other.getFormalSettings();
        if (this$formalSettings == null ? other$formalSettings != null : !this$formalSettings.equals(other$formalSettings)) return false;
        final Object this$simulationSettings = this.getSimulationSettings();
        final Object other$simulationSettings = other.getSimulationSettings();
        if (this$simulationSettings == null ? other$simulationSettings != null : !this$simulationSettings.equals(other$simulationSettings)) return false;
        final Object this$exerciseQuestionnaire = this.getExerciseQuestionnaire();
        final Object other$exerciseQuestionnaire = other.getExerciseQuestionnaire();
        if (this$exerciseQuestionnaire == null ? other$exerciseQuestionnaire != null : !this$exerciseQuestionnaire.equals(other$exerciseQuestionnaire)) return false;
        final Object this$exercisePaperIds = this.getExercisePaperIds();
        final Object other$exercisePaperIds = other.getExercisePaperIds();
        if (this$exercisePaperIds == null ? other$exercisePaperIds != null : !this$exercisePaperIds.equals(other$exercisePaperIds)) return false;
        final Object this$exercisePapers = this.getExercisePapers();
        final Object other$exercisePapers = other.getExercisePapers();
        if (this$exercisePapers == null ? other$exercisePapers != null : !this$exercisePapers.equals(other$exercisePapers)) return false;
        final Object this$simulationPapers = this.getSimulationPapers();
        final Object other$simulationPapers = other.getSimulationPapers();
        if (this$simulationPapers == null ? other$simulationPapers != null : !this$simulationPapers.equals(other$simulationPapers)) return false;
        final Object this$signUpCode = this.getSignUpCode();
        final Object other$signUpCode = other.getSignUpCode();
        if (this$signUpCode == null ? other$signUpCode != null : !this$signUpCode.equals(other$signUpCode)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ZpExamination;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $type = this.getType();
        result = result * PRIME + ($type == null ? 43 : $type.hashCode());
        final Object $formalBankMode = this.getFormalBankMode();
        result = result * PRIME + ($formalBankMode == null ? 43 : $formalBankMode.hashCode());
        final Object $simulationBankMode = this.getSimulationBankMode();
        result = result * PRIME + ($simulationBankMode == null ? 43 : $simulationBankMode.hashCode());
        final Object $sourceType = this.getSourceType();
        result = result * PRIME + ($sourceType == null ? 43 : $sourceType.hashCode());
        final Object $paperId = this.getPaperId();
        result = result * PRIME + ($paperId == null ? 43 : $paperId.hashCode());
        final Object $simulationPaperId = this.getSimulationPaperId();
        result = result * PRIME + ($simulationPaperId == null ? 43 : $simulationPaperId.hashCode());
        final Object $rankRegion = this.getRankRegion();
        result = result * PRIME + ($rankRegion == null ? 43 : $rankRegion.hashCode());
        final Object $exerciseId = this.getExerciseId();
        result = result * PRIME + ($exerciseId == null ? 43 : $exerciseId.hashCode());
        final Object $resitEnable = this.getResitEnable();
        result = result * PRIME + ($resitEnable == null ? 43 : $resitEnable.hashCode());
        final Object $fullCredit = this.getFullCredit();
        result = result * PRIME + ($fullCredit == null ? 43 : $fullCredit.hashCode());
        final Object $passCredit = this.getPassCredit();
        result = result * PRIME + ($passCredit == null ? 43 : $passCredit.hashCode());
        final Object $simulationLimit = this.getSimulationLimit();
        result = result * PRIME + ($simulationLimit == null ? 43 : $simulationLimit.hashCode());
        final Object $formalLimit = this.getFormalLimit();
        result = result * PRIME + ($formalLimit == null ? 43 : $formalLimit.hashCode());
        final Object $timeLimit = this.getTimeLimit();
        result = result * PRIME + ($timeLimit == null ? 43 : $timeLimit.hashCode());
        final Object $preventLeave = this.getPreventLeave();
        result = result * PRIME + ($preventLeave == null ? 43 : $preventLeave.hashCode());
        final Object $signConfirm = this.getSignConfirm();
        result = result * PRIME + ($signConfirm == null ? 43 : $signConfirm.hashCode());
        final Object $bitSwitch = this.getBitSwitch();
        result = result * PRIME + ($bitSwitch == null ? 43 : $bitSwitch.hashCode());
        final Object $deployType = this.getDeployType();
        result = result * PRIME + ($deployType == null ? 43 : $deployType.hashCode());
        final Object $deployAnswer = this.getDeployAnswer();
        result = result * PRIME + ($deployAnswer == null ? 43 : $deployAnswer.hashCode());
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $publishStatus = this.getPublishStatus();
        result = result * PRIME + ($publishStatus == null ? 43 : $publishStatus.hashCode());
        final Object $categoryId = this.getCategoryId();
        result = result * PRIME + ($categoryId == null ? 43 : $categoryId.hashCode());
        final Object $examDelete = this.getExamDelete();
        result = result * PRIME + ($examDelete == null ? 43 : $examDelete.hashCode());
        final Object $registerStatus = this.getRegisterStatus();
        result = result * PRIME + ($registerStatus == null ? 43 : $registerStatus.hashCode());
        final Object $courseId = this.getCourseId();
        result = result * PRIME + ($courseId == null ? 43 : $courseId.hashCode());
        final Object $partakeNum = this.getPartakeNum();
        result = result * PRIME + ($partakeNum == null ? 43 : $partakeNum.hashCode());
        final Object $questionNum = this.getQuestionNum();
        result = result * PRIME + ($questionNum == null ? 43 : $questionNum.hashCode());
        final Object $registerCount = this.getRegisterCount();
        result = result * PRIME + ($registerCount == null ? 43 : $registerCount.hashCode());
        final Object $passNum = this.getPassNum();
        result = result * PRIME + ($passNum == null ? 43 : $passNum.hashCode());
        final Object $certId = this.getCertId();
        result = result * PRIME + ($certId == null ? 43 : $certId.hashCode());
        final Object $suId = this.getSuId();
        result = result * PRIME + ($suId == null ? 43 : $suId.hashCode());
        final Object $raceId = this.getRaceId();
        result = result * PRIME + ($raceId == null ? 43 : $raceId.hashCode());
        final Object $openExercise = this.getOpenExercise();
        result = result * PRIME + ($openExercise == null ? 43 : $openExercise.hashCode());
        final Object $exerciseSourceType = this.getExerciseSourceType();
        result = result * PRIME + ($exerciseSourceType == null ? 43 : $exerciseSourceType.hashCode());
        final Object $hasUnCommitedResult = this.getHasUnCommitedResult();
        result = result * PRIME + ($hasUnCommitedResult == null ? 43 : $hasUnCommitedResult.hashCode());
        final Object $hasUnCommitedSimulationResult = this.getHasUnCommitedSimulationResult();
        result = result * PRIME + ($hasUnCommitedSimulationResult == null ? 43 : $hasUnCommitedSimulationResult.hashCode());
        final Object $pointRuleId = this.getPointRuleId();
        result = result * PRIME + ($pointRuleId == null ? 43 : $pointRuleId.hashCode());
        final Object $examResultId = this.getExamResultId();
        result = result * PRIME + ($examResultId == null ? 43 : $examResultId.hashCode());
        final Object $mmsPassed = this.getMmsPassed();
        result = result * PRIME + ($mmsPassed == null ? 43 : $mmsPassed.hashCode());
        final Object $mmsNeedCorrect = this.getMmsNeedCorrect();
        result = result * PRIME + ($mmsNeedCorrect == null ? 43 : $mmsNeedCorrect.hashCode());
        final Object $title = this.getTitle();
        result = result * PRIME + ($title == null ? 43 : $title.hashCode());
        final Object $thumbImg = this.getThumbImg();
        result = result * PRIME + ($thumbImg == null ? 43 : $thumbImg.hashCode());
        final Object $description = this.getDescription();
        result = result * PRIME + ($description == null ? 43 : $description.hashCode());
        final Object $questionnaireId = this.getQuestionnaireId();
        result = result * PRIME + ($questionnaireId == null ? 43 : $questionnaireId.hashCode());
        final Object $simulationQuestionnaire = this.getSimulationQuestionnaire();
        result = result * PRIME + ($simulationQuestionnaire == null ? 43 : $simulationQuestionnaire.hashCode());
        final Object $simulationPaperIds = this.getSimulationPaperIds();
        result = result * PRIME + ($simulationPaperIds == null ? 43 : $simulationPaperIds.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $startTime = this.getStartTime();
        result = result * PRIME + ($startTime == null ? 43 : $startTime.hashCode());
        final Object $endTime = this.getEndTime();
        result = result * PRIME + ($endTime == null ? 43 : $endTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        final Object $memberFee = this.getMemberFee();
        result = result * PRIME + ($memberFee == null ? 43 : $memberFee.hashCode());
        final Object $noMemberFee = this.getNoMemberFee();
        result = result * PRIME + ($noMemberFee == null ? 43 : $noMemberFee.hashCode());
        final Object $signUpInfo = this.getSignUpInfo();
        result = result * PRIME + ($signUpInfo == null ? 43 : $signUpInfo.hashCode());
        final Object $resitFee = this.getResitFee();
        result = result * PRIME + ($resitFee == null ? 43 : $resitFee.hashCode());
        final Object $feeList = this.getFeeList();
        result = result * PRIME + ($feeList == null ? 43 : $feeList.hashCode());
        final Object $formalSettings = this.getFormalSettings();
        result = result * PRIME + ($formalSettings == null ? 43 : $formalSettings.hashCode());
        final Object $simulationSettings = this.getSimulationSettings();
        result = result * PRIME + ($simulationSettings == null ? 43 : $simulationSettings.hashCode());
        final Object $exerciseQuestionnaire = this.getExerciseQuestionnaire();
        result = result * PRIME + ($exerciseQuestionnaire == null ? 43 : $exerciseQuestionnaire.hashCode());
        final Object $exercisePaperIds = this.getExercisePaperIds();
        result = result * PRIME + ($exercisePaperIds == null ? 43 : $exercisePaperIds.hashCode());
        final Object $exercisePapers = this.getExercisePapers();
        result = result * PRIME + ($exercisePapers == null ? 43 : $exercisePapers.hashCode());
        final Object $simulationPapers = this.getSimulationPapers();
        result = result * PRIME + ($simulationPapers == null ? 43 : $simulationPapers.hashCode());
        final Object $signUpCode = this.getSignUpCode();
        result = result * PRIME + ($signUpCode == null ? 43 : $signUpCode.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ZpExamination(id=" + this.getId() + ", shId=" + this.getShId() + ", type=" + this.getType() + ", title=" + this.getTitle() + ", thumbImg=" + this.getThumbImg() + ", description=" + this.getDescription() + ", questionnaireId=" + this.getQuestionnaireId() + ", formalBankMode=" + this.getFormalBankMode() + ", simulationQuestionnaire=" + this.getSimulationQuestionnaire() + ", simulationBankMode=" + this.getSimulationBankMode() + ", sourceType=" + this.getSourceType() + ", paperId=" + this.getPaperId() + ", simulationPaperId=" + this.getSimulationPaperId() + ", simulationPaperIds=" + this.getSimulationPaperIds() + ", rankRegion=" + this.getRankRegion() + ", exerciseId=" + this.getExerciseId() + ", resitEnable=" + this.getResitEnable() + ", fullCredit=" + this.getFullCredit() + ", passCredit=" + this.getPassCredit() + ", simulationLimit=" + this.getSimulationLimit() + ", formalLimit=" + this.getFormalLimit() + ", timeLimit=" + this.getTimeLimit() + ", preventLeave=" + this.getPreventLeave() + ", signConfirm=" + this.getSignConfirm() + ", bitSwitch=" + this.getBitSwitch() + ", deployType=" + this.getDeployType() + ", deployAnswer=" + this.getDeployAnswer() + ", createTime=" + this.getCreateTime() + ", startTime=" + this.getStartTime() + ", endTime=" + this.getEndTime() + ", updateTime=" + this.getUpdateTime() + ", deleted=" + this.getDeleted() + ", publishStatus=" + this.getPublishStatus() + ", categoryId=" + this.getCategoryId() + ", examDelete=" + this.getExamDelete() + ", registerStatus=" + this.getRegisterStatus() + ", courseId=" + this.getCourseId() + ", partakeNum=" + this.getPartakeNum() + ", questionNum=" + this.getQuestionNum() + ", registerCount=" + this.getRegisterCount() + ", passNum=" + this.getPassNum() + ", certId=" + this.getCertId() + ", memberFee=" + this.getMemberFee() + ", noMemberFee=" + this.getNoMemberFee() + ", signUpInfo=" + this.getSignUpInfo() + ", resitFee=" + this.getResitFee() + ", feeList=" + this.getFeeList() + ", suId=" + this.getSuId() + ", raceId=" + this.getRaceId() + ", formalSettings=" + this.getFormalSettings() + ", simulationSettings=" + this.getSimulationSettings() + ", exerciseQuestionnaire=" + this.getExerciseQuestionnaire() + ", openExercise=" + this.getOpenExercise() + ", exerciseSourceType=" + this.getExerciseSourceType() + ", exercisePaperIds=" + this.getExercisePaperIds() + ", exercisePapers=" + this.getExercisePapers() + ", hasUnCommitedResult=" + this.getHasUnCommitedResult() + ", hasUnCommitedSimulationResult=" + this.getHasUnCommitedSimulationResult() + ", simulationPapers=" + this.getSimulationPapers() + ", pointRuleId=" + this.getPointRuleId() + ", examResultId=" + this.getExamResultId() + ", mmsPassed=" + this.getMmsPassed() + ", mmsNeedCorrect=" + this.getMmsNeedCorrect() + ", signUpCode=" + this.getSignUpCode() + ")";
    }
}
