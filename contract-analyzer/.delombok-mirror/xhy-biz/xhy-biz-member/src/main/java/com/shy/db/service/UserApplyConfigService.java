package com.shy.db.service;

import com.shy.common.bo.FormFieldBo;
import com.shy.common.bo.FormPageBo;
import com.shy.db.bo.MemberApplySetting;
import com.shy.db.entity.*;

import java.util.List;
import java.util.Map;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2020/8/21
 */
public interface UserApplyConfigService {

    void addApplyDescribe(TkApplyDescribe desc);

    void updateApplyDescribe(TkApplyDescribe desc);

    TkApplyDescribe getApplyDescribeByShId(Integer shId);

    /**
     * 按协会和前言类型查询，未配置时返回 null。
     */
    TkApplyDescribe getApplyDescribeByShId(Integer shId, Integer describeType);

    MemberApplySetting getMemberApplySetting(Integer shId);

    String exportUserInfoToWordNew(Integer shId, Long applyId);

    String genApplyDoc(Integer shId, Integer memberType, Long practitionerType, String applySubject, List<FormFieldBo> answers);

    TkApplyDescribe getUserApplyDesc(Integer shId);

    List<XhyMemberApplyType> getApplyTypes(Integer shId, Boolean enable);

    void addApplyType(XhyMemberApplyType applyType);

    /**
     * 调整入会申请类型的排序号（同一商会内独立序列）
     *
     * @param id        申请类型主键
     * @param sortOrder 目标排序号（从 1 开始）
     */
    void moveApplyType(Integer id, Integer sortOrder);

    /**
     * 管理端调整申请类型排序：按 id + shId 校验归属。
     */
    void moveApplyType(Integer id, Integer sortOrder, Integer shId);

    Long getMemberApplyFormId(Integer shId, Integer memberType, Long practitionerType);

    void updateApplyType(XhyMemberApplyType applyType);

    /**
     * 管理端修改申请类型：按 id + shId 校验归属。
     */
    void updateApplyType(XhyMemberApplyType applyType, Integer shId);

    void updateApplyEnable(Integer id);

    /**
     * 管理端启停申请类型：按 id + shId 校验归属。
     */
    void updateApplyEnable(Integer id, Integer shId);

    void updateApplyConfig(Integer shId, MemberApplySetting applySetting);

    String getApplyDocByApplyId(Integer shId, Long applyId);

    Map<Long, List<List<FormFieldBo>>> getApplyFields(Integer shId, Long myUserId, Long formId, Long applyId);

    List<FormPageBo> getApplyPageFields(Integer shId, Long myUserId, Long formId, Long applyId, Long practitionerType);

}
