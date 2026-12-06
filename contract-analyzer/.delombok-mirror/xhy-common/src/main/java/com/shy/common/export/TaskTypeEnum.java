package com.shy.common.export;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author zhaoli
 * @Description 任务类型
 */
public enum TaskTypeEnum {

    MEMBER_EXPORT("api","memberExport", "会员列表"),
    MEMBER_PROFILE_EXPORT("api","memberProfileExport", "会员信息表"),
    MEMBER_PROFILE_BATCH_EXPORT("api","memberProfileBatchExport", "会员信息表（批量）"),
    MEMBER_ATTEND_EXPORT("api","memberAttendExport", "会员动态"),
    OFFER_EXPORT("api","offerExport", "任职列表"),
    QUESTION_EXPORT("api","questionExport", "问卷调查"),
    QUESTION_SEARCH_EXPORT("api","questionSearchExport", "问卷调查（带条件查询）"),
    QUESTION_LIST_EXPORT("api","questionListExport", "题目导出"),
    COLLECT_INFO_EXPORT("api","collectInfoExport", "信息收集"),
    COLLECT_INFO_SEARCH_EXPORT("api","collectInfoSearchExport", "信息收集（带条件查询）"),
    DATA_REPORT_EXPORT("api","dataReportExport", "数据上报"),
    DATA_REPORT_SEARCH_EXPORT("api","dataReportSearchExport", "数据上报（带条件查询）"),
    WORK_COMMISSION_EXPORT("api","workCommissionExport", "作品投稿"),
    ACTIVITY_MEMBER_EXPORT("api","activityMemberExport", "活动会员报名统计"),
    ACTIVITY_COMPANY_STAT_EXPORT("api","activityCompanyStatExport", "单位报名统计"),
    ACTIVITY_USER_EXPORT("api","activityUserExport", "活动报名"),
    CONTINUE_EDUCATION_SIGN_EXPORT("api","continueEducationSignExport", "继续教育报名"),
    TRAINING_SIGN_EXPORT("api","trainingSignExport", "在线课程报名"),
    EXAMINATION_SIGN_EXPORT("api","examinationSignExport", "在线考试报名"),
    PROCESS_LOG_EXPORT("api","processLogExport", "审核记录"),
    USER_EXPORT("api","userExport", "用户列表"),
    COMPANY_EXPORT("api","companyExport", "单位列表"),
    VOTE_EXPORT("api","voteExport", "议事表决"),
    KNOWLEDGE_RACE_EXPORT("api","knowledgeRaceExport", "知识竞赛"),
    BATCH_EXAM_RESULT_EXPORT("api","batchExamResultExport", "批量导出考试结果"),
    ALL_DATA_BACKUP("api","allDataBackup", "全量数据备份"),
    CERT_PICTURE_EXPORT("api","certPictureExport", "证书图片导出"),
    EXPERT_EXPORT("api","expertExport", "专家导出"),
    EXPERT_EXTRACT_EXPORT("api","expertExtractExport", "专家抽签"),
    SMS_RECORD_EXPORT("api","smsRecordExport", "短信发送记录导出"),
    MEMBER_FEE_YEAR_EXPORT("api","memberFeeYearExport", "会费缴纳统计（按年）"),
    MEMBER_FEE_SESSION_EXPORT("api","memberFeeSessionExport", "会费缴纳统计（按届）"),
    OFFER_PAY_STAT_EXPORT("api","offerPayStatExport", "任职缴费统计"),
    CLASS_HOUR_EXPORT("api","classHourExport", "学时统计"),

    DECLARE_EXPERT_COMMENT("declare","declareExpertComment", "申报记录导出"),
    DECLARE_ATTACHMENT("declare","declareAttachment", "项目申报附件导出"),
    DECLARE_PROCESS_RECORD_EXPORT("declare","declareProcessRecordExport", "项目申报审批记录导出"),
    DECLARE_EXPERT_STAT_EXPORT("declare", "declareExpertStatExport", "专家评审工作汇总导出"),
    DECLARE_EXPERT_SCORE_EXPORT("declare", "declareExpertScoreExport", "专家评分导出"),
    DECLARE_EXPERT_REVIEW_APPLY_EXPORT("declare","declareExpertReviewApplyExport", "专家评审申报表导出"),
    DECLARE_COMPANY_AUDIT_EXPORT("declare","declareCompanyAuditExport", "单位审核申报导出"),
    DECLARE_MMS_RECORD_EXPORT("declare", "declareMmsRecordExport", "MMS申报记录导出"),
    DECLARE_COMPANY_SUMMARY_EXPORT("declare", "declareCompanySummaryExport", "单位审核汇总表下载"),

    ARTICLE_EXPORT("info","articleExport", "文章导出");


    private String project;

    private String type;

    private String typeName;

    TaskTypeEnum(String project, String type, String typeName) {
        this.project = project;
        this.type = type;
        this.typeName = typeName;
    }

    public static TaskTypeEnum getByType(String type) {
        for (TaskTypeEnum item : TaskTypeEnum.values()) {
            if (item.getType().equals(type)) {
                return item;
            }
        }
        return null;
    }

    public static List<String> getTypes(String project){
        List<String> types = new ArrayList<>();
        for (TaskTypeEnum item : TaskTypeEnum.values()) {
            if (item.getProject().equals(project)) {
                types.add(item.getType());
            }
        }
        return types;
    }

    /**
     * 获取可以立即处理的任务类型 当前全量导出任务由定时任务执行
     */
    public static List<String> getImmediateTypes(String project){
        return Arrays.stream(TaskTypeEnum.values())
                .filter(t -> t.getProject().equals(project) && !isScheduled(t))
                .map(TaskTypeEnum::getType)
                .collect(Collectors.toList());
    }

    /**
     * 是否由定时任务在夜间窗口领取执行（即时处理器不碰）。
     * <p>全量数据备份、会员信息表批量导出都是「提交后排队、凌晨跑」的场景：白天的即时导出线程只有 2 个核，
     * 大批量任务放进去会和其它导出抢资源，也容易超过即时任务的处理锁时长。</p>
     */
    public static boolean isScheduled(TaskTypeEnum type) {
        return ALL_DATA_BACKUP == type || MEMBER_PROFILE_BATCH_EXPORT == type;
    }

    public static boolean isDeclare(TaskTypeEnum type){
        return type.getProject().equals("declare");
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getTypeName() {
        return typeName;
    }

    public void setTypeName(String typeName) {
        this.typeName = typeName;
    }

    public String getProject() {
        return project;
    }

    public void setProject(String project) {
        this.project = project;
    }
}
