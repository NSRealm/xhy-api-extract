package com.shy.db.enums;

import com.alibaba.fastjson.JSONArray;

import java.util.ArrayList;
import java.util.List;

public enum PermissionEnum {

    CHAMBER_ACTIVITY_DELETE("chamberActivity.delete"),
    MEMBER_LIST_IMPORT("memberList.import"),
    MEMBER_LIST_ASSIGN_ADMIN("memberList.assignAdmin"),
    TRAN_BUSS_DELETE("tranBuss.delete"),
    IMPORT_PERSONNEL_IMPORT("importPersonnel.import"),
    ACTIVITY_AUDIT_AUDIT("activityAudit.audit"),
    SIGN_UP_AUDIT_CANCEL_SIGN_UP("signUpAudit.cancelSignUp"),
    ACTIVITY_GIVEN_DELETE("activityGiven.delete"),
    COMPANY_LIST_INITIAL_PASSWORD("companyList.initialPassword"),
    COMPANY_LIST_IMPORT_COMPANY("companyList.importCompany"),
    COMPANY_LIST_DELETE("companyList.delete"),
    USER_LIST_DELETE("userList.delete"),
    USER_LIST_IMPORT_USER("userList.importUser"),
    USER_LIST_INITIAL_PASSWORD("userList.initialPassword"),
    EXPERT_LIST_EDIT("expertList.edit"),
    // 列表页基础权限：编辑控制添加、编辑表单及其字段。
    MEMBER_LIST_EDIT("memberList.edit"),
    MEMBER_OFFER_LIST_EDIT("memberOfferList.edit"),
    COMPANY_LIST_EDIT("companyList.edit"),
    USER_LIST_EDIT("userList.edit"),
    ORG_SETTING_EDIT("orgSetting.edit"),
    QUESTION_LIST_DELETE("questionList.delete"),
    QUESTION_LIST_DELETE_RECORD("questionList.deleteRecord"),
    COLLECT_INFO_LIST_DELETE("collectInfoList.delete"),
    COLLECT_INFO_LIST_DELETE_RECORD("collectInfoList.deleteRecord"),
    JOB_SETTING_MEMBER_NUMBER("jobSetting.memberNumber"),
    JOB_SETTING_MEMBER_FIELD("jobSetting.memberField"),
    JOB_SETTING_LEVEL_SETTING("jobSetting.levelSetting"),
    JOB_SETTING_RESET_SORT("jobSetting.resetSort"),
    PROCESS_LIST_CREATE_PROCESS("processList.createProcess"),
    PROCESS_LIST_USER_GROUP_SETTING("processList.userGroupSetting"),
    PROCESS_LIST_SETTINGS("processList.settings"),
    PROCESS_LIST_PROCESS_NODE("processList.processNode"),
    PROCESS_LIST_DELETE("processList.delete"),
    USER_GROUP_ADD_USER_GROUP("userGroup.addUserGroup"),
    USER_GROUP_EDIT_USER_GROUP("userGroup.editUserGroup"),
    USER_GROUP_SET_MEMBERS("userGroup.setMembers"),
    RESOLVE_RES_ADD_VOTE("resolveRes.addVote"),
    TRAINING_SIGN_LIST_DELETE("trainingSignList.delete"),
    EXAM_SIGN_LIST_DELETE("examSignList.delete"),
    TRAN_BUSS_AUDIT("tranBuss.audit"),
    SIGN_UP_PAY_REFUND("signUpPay.refund"),
    SIGN_UP_PAY_REFUSE_REFUND("signUpPay.refuseRefund"),
    SIGN_UP_AUDIT_CANCEL_AUDIT("signUpAudit.cancelAudit"),
    SIGN_UP_LIST_EXPORT("activitySignList.export"),
    SIGN_UP_LIST_DELETE("activitySignList.delete"),
    SIGN_UP_AUDIT_CORPORATE_AUDIT("signUpAudit.corporateAudit"),
    MEMBER_LIST_EXPORT("memberList.export"),
    EXPIRE_REMIND_ASSIGN_ADMIN("expireRemind.assignAdmin"),
    DECLARATION_RECORD_DELETE("declarationRecord.delete"),
    DECLARATION_RECORD_UPDATE("declarationRecord.update"),
    JOIN_REVIEW_END_PROCESS("joinReview.endProcess"),
    JOIN_REVIEW_EDIT_FIELD("joinReview.editField"),
    CREDENTIALS_ADD("credentials.add"),
    CREDENTIALS_DELETE("credentials.delete"),
    // 在线培训模块的成绩查看入口：课程列表「考试结果」、报名列表「分数」列、学员详情「考试结果」列共用一个码，
    // 避免同一个成绩数据在不同页面各配一套权限、出现「这里能看那里不能看」的割裂
    TRAINING_EXAM_RESULT("training.examResult"),
    // 在线考试自己的「结果」入口：与在线课程的考试结果页面相同，但按入口来源分开授权
    EXAM_RESULT("exam.result"),
    // 职业技能认定「成绩」页入口
    SKILL_EXAM_SCORE("skillExam.score"),
    // 职业技能认定「考评记录」页入口：与「成绩」分开，便于只放开其一
    SKILL_EXAM_SCORE_LOG("skillExam.scoreLog");




    private final String permission;

    PermissionEnum(String permission) {
        this.permission = permission;
    }

    public String getPermission() {
        return permission;
    }

    public static JSONArray getAllPermissions() {
        JSONArray jsonArray = new JSONArray();
        for (PermissionEnum p : PermissionEnum.values()) {
            jsonArray.add(p.getPermission());
        }
        return jsonArray;
    }

    /**
     * 高级管理员默认权限
     */
    public static List<String> getSeniorSpecificPermissions() {
        List<String> permissions = new ArrayList<>();
        for (PermissionEnum p : PermissionEnum.values()) {
            // 高级管理员默认关闭结束流程和表决加票权限
            if(JOIN_REVIEW_END_PROCESS.equals(p) || RESOLVE_RES_ADD_VOTE.equals(p)) {
                continue;
            }
            permissions.add(p.getPermission());
        }
        return permissions;
    }

    /**
     * 普通管理员默认权限
     */
    public static List<String> getNormalSpecificPermissions() {
        List<String> permissions = new ArrayList<>();
        permissions.add(TRAN_BUSS_AUDIT.getPermission());
        permissions.add(SIGN_UP_PAY_REFUND.getPermission());
        permissions.add(SIGN_UP_PAY_REFUSE_REFUND.getPermission());
        permissions.add(SIGN_UP_AUDIT_CANCEL_AUDIT.getPermission());
        permissions.add(SIGN_UP_AUDIT_CORPORATE_AUDIT.getPermission());
        permissions.add(JOIN_REVIEW_EDIT_FIELD.getPermission());
        permissions.add(CREDENTIALS_ADD.getPermission());
        permissions.add(CREDENTIALS_DELETE.getPermission());
        permissions.add(EXPERT_LIST_EDIT.getPermission());
        // 编辑基础权限：普通管理员默认全开，协会可在角色管理中取消勾选
        permissions.add(MEMBER_LIST_EDIT.getPermission());
        permissions.add(MEMBER_OFFER_LIST_EDIT.getPermission());
        permissions.add(COMPANY_LIST_EDIT.getPermission());
        permissions.add(USER_LIST_EDIT.getPermission());
        permissions.add(ORG_SETTING_EDIT.getPermission());
        permissions.add(QUESTION_LIST_DELETE.getPermission());
        permissions.add(QUESTION_LIST_DELETE_RECORD.getPermission());
        permissions.add(COLLECT_INFO_LIST_DELETE.getPermission());
        permissions.add(COLLECT_INFO_LIST_DELETE_RECORD.getPermission());
        // 成绩/考评结果查看：普通管理员默认也放开，保持升级前后行为一致；
        // 各协会若要执行「只有专门管理员能看」，在角色管理里取消勾选这 4 项即可
        permissions.add(TRAINING_EXAM_RESULT.getPermission());
        permissions.add(EXAM_RESULT.getPermission());
        permissions.add(SKILL_EXAM_SCORE.getPermission());
        permissions.add(SKILL_EXAM_SCORE_LOG.getPermission());
        return permissions;
    }
}
