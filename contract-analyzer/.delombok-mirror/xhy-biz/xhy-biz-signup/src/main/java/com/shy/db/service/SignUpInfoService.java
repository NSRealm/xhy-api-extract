package com.shy.db.service;

import com.shy.db.entity.*;

import java.util.*;

/**
 * @author lxl
 * @Description 统一报名api
 * @createTime 2023年02月03日 10:35:00
 */
public interface SignUpInfoService {

    XhySignUpInfo getSignUpInfoById(Long id);

    XhySignUpInfo getSignUpInfoByIdAndShId(Long id, Integer shId);

    /**
     * @param type  1 活动 2 培训  3 考试 4 展会 5 继续教育
     */
    XhySignUpInfo getSignUpInfoBySubjectIdAndType(Long subjectId, Integer type);

    /**
     * 活动保存时仅同步报名事项标题（与活动标题一致），报名规则请走 updateById / updateSignInfo。
     */
    void syncActivitySignUpTitle(Integer activityId, Integer shId, String title);

    Map<Long, XhySignUpInfo> getByIds(List<Long> suIds);

    List<XhySignUpInfo> getListBySubjectIds(List<?> subjectIds, int type);

    XhySignUpFee getSignUpFeeBySubjectIdAndType(Long subjectId, int type);

    Boolean getNeedAudit(Long suId, Long userId, Boolean isLive);

    Long copySignUpInfo(Long suId, Long subjectId);

    void updateById(XhySignUpInfo signUpInfo);

    /**
     * 按登录协会更新报名配置，更新前校验配置主键、类型和事项归属。
     */
    void updateById(XhySignUpInfo signUpInfo, Integer shId);

    /**
     * 按登录协会局部更新报名配置；未传字段保持原值，不执行空值清理。
     */
    void updateByIdSelective(XhySignUpInfo signUpInfo, Integer shId);

    List<XhySignUpFee> getFeeList(Long suId, Integer shId);

    /**
     * 查询已上线的报名费用（含历史 online 为空的数据，按上线处理）
     */
    List<XhySignUpFee> getOnlineFeeList(Long suId, Integer shId);

    void createFee(XhySignUpFee fee);

    void updateFee(XhySignUpFee fee);

    XhySignUpFee getFeeById(Long feeId);

    Map<Long, XhySignUpFee> getFeeBySubjectIds(List<Long> subjectIds, int type);

    List<XhySignUpInfo> lastSignInfos(Integer shId, Integer type, String title);

    /**
     * startTime and endTime may be null, modify here
     */
    void updateTime(Long subjectId, Date startTime, Date endTime);

    void delete(Long id);

    XhySignUpFee getResitFee(Long suId);

    XhySignUpInfo getSignUpInfoBySubjectIdAndShId(Integer shId, Long subjectId);

    /**
     * 活动报名配置（type=1，NULL 安全）。
     * <p>与 {@link #getSignUpInfoBySubjectIdAndShId} 的区别：只认活动类型、查不到返回 null 不抛异常，
     * 供"是否配置报名 / 活动表决名单"这类允许为空的场景使用。</p>
     */
    XhySignUpInfo getActivitySignUpInfo(Integer shId, Long activityId);

    /**
     * 按协会 + 业务主体 + 报名类型查询未删除配置；无配置返回 null。
     * 供考试目录详情等允许“未配置报名”的场景使用，区别于按 type 查询的历史方法会抛异常。
     */
    XhySignUpInfo getSignUpInfoBySubjectIdAndTypeAndShId(Integer shId, Long subjectId, Integer type);

    void deleteBySubjectId(Long id, Integer shId);

    /**
     * 修改是否必选附加费用配置
     * @param suId 报名id
     * @param isRequired 是否必选
     */
    int updateAddFeeRequiredConfig(Long suId, Boolean isRequired);

    /**
     * 获取是否必选附加费用配置
     * @param suId 报名id
     * @return 是否必选附加费用
     */
    Boolean getAddFeeRequiredConfig(Long suId);
}
