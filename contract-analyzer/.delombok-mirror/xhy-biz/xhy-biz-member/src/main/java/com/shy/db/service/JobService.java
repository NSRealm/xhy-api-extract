package com.shy.db.service;

import com.shy.common.auth.entity.XhyPrincipal;
import com.shy.common.enums.StaticFieldPool;
import com.shy.common.itfc.JobNameExternalDisplay;
import com.shy.db.entity.TKJob;
import com.shy.db.spi.order.OrderTitleService;
import com.shy.db.vo.JobMemberList;

import javax.annotation.Nullable;
import java.util.List;
import java.util.Map;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2020/8/6
 */
public interface JobService extends OrderTitleService {

    void addJobNew(TKJob job);


    Map<String, Object> getJobList(Integer shId, Integer roleCode, Integer branchId, Integer type, Integer branchType);

    /**
     * 职务列表（可带会员类型过滤）
     *
     * @param memberType    适用会员类型：1个人 2单位；仅 type=1 时生效，返回该类型 + 共用
     * @param includeJobIds 额外保留的职务 id（用于回显存量不一致等级）
     */
    Map<String, Object> getJobList(Integer shId, Integer roleCode, Integer branchId, Integer type, Integer branchType,
                                   Integer memberType, List<Integer> includeJobIds);

    /**
     * 企业入驻可选会员等级：单位 + 共用，且已开放申请
     */
    List<TKJob> getSettleJobs(Integer shId, Integer branchId);

    TKJob findById(Integer jobId);

    Integer updateJobForbidden(Integer shId, Integer id, Integer isForbid);

    void updateJob(Integer jobId, TKJob job, XhyPrincipal userId);

    /**
     * 管理端修改职务时按登录租户校验归属
     */
    void updateJob(Integer jobId, TKJob job, XhyPrincipal userId, Integer shId);


    List<JobMemberList> getJobMembers(Integer shId, Integer branchId, String keyword, Integer memberType, Long memberId);

    void move(Integer jobId, Integer sortOrder);

    /**
     * 管理端职务排序时按登录租户校验归属
     */
    void move(Integer jobId, Integer sortOrder, Integer shId);

    List<TKJob> findByShId(Integer shId, @Nullable Integer branchId, Integer type);

    List<TKJob> findByIds(List<Integer> jobIds);

    TKJob getIdByShIdAndJobName(Integer shId, String jobName, Integer branchId, Integer type, Integer branchType);

    /**
     * @param shId     shId
     * @param branchId 分支机构id
     * @param showType 申请类型 1个人 2 单位会员 4 任职
     * @param type
     * @return 可申请职务
     */
    List<TKJob> getApplyJobs(Integer shId, Integer branchId, Integer showType, Integer type);

    List<TKJob> getNeedPayJobs(Integer shId, Integer branchId);

    List<Integer> getJobIdsByLessRoleCode(Integer roleCode, Integer shId, Integer branchId);

    List<Integer> getJobIdsByRoleCode(Integer shId, Integer roleCode, Integer branchId);

    List<TKJob> getMemberGuideJobList(Integer shId, Integer branchId);

    void updateApplyJobs(List<Integer> jobIds, Integer showType);

    /**
     * 管理端批量开放申请时按登录租户过滤职务
     */
    void updateApplyJobs(List<Integer> jobIds, Integer showType, Integer shId);

    void deleteApplyJob(Integer jobId, Integer showType);

    /**
     * 管理端关闭申请时按登录租户校验职务归属
     */
    void deleteApplyJob(Integer jobId, Integer showType, Integer shId);

    List<TKJob> getJobsWithUsed(Integer shId, Integer branchId, Boolean isOffer);

    /**
     * 通讯录（会员等级/任职）职务下拉：仅保留通讯录允许对外展示的职务；会员等级场景已设对外显示名称的职务用其对外名称展示。
     * 供小程序通讯录筛选下拉 wx/my/jobList 使用，避免在该 controller 内做数据组装
     *
     * @param shId     商会id
     * @param branchId 分支机构id
     * @param isOffer  true=任职职务，false=会员等级职务
     * @return 通讯录可展示职务列表
     */
    List<TKJob> getAddressBookDisplayJobs(Integer shId, Integer branchId, Boolean isOffer);

    void deleteJob(Integer shId, Integer id);

    List<TKJob> getLevelUpJobs(Integer shId, Integer branchId, Long memberId);

    List<TKJob> findNeedFee(Integer shId);

    /**
     * 获取比当前职务排序靠前的所有职务id
     *
     * @param shId       shId
     * @param branchId   branchId
     * @param sortOrder  sortOrder
     * @param type
     * @param branchType
     * @return 职务id
     */
    List<Integer> getJobIdsByLessOrEqSort(Integer shId, Integer branchId, Integer sortOrder, Integer type, Integer branchType);

    List<Integer> filterNotDisplayMember(Integer shId, Integer branchId);

    TKJob getMaxJob(List<Integer> jobIds);

    Map<Integer, TKJob> getByIds(List<Integer> jobIds);

    void resetJobSort(Integer shId, Integer branchId);

    List<TKJob> findJobWithDeleted(Integer shId, Integer branchId, Integer type);

    List<TKJob> branchAllJob(Integer shId, Integer branchId);

    List<TKJob> getOfferApplyJobs(Integer shId, Integer jobId, Integer branchId);

    /**
     * 处理职务对外展示名称 需要实现JobNameExternalDisplay接口
     * @param list
     */
    void dealExternalJobName(List<? extends JobNameExternalDisplay> list);

    /**
     * 职务列表的对外展示名称：已设置对外显示名称(externalDisplayName)的职务，用其 jobName 对外展示。
     * 供会员风采 tab / 官网会员风采目录等"按职务分组"的对外场景使用
     *
     * @param jobs 职务列表
     * @return 原地替换后的列表
     */
    List<TKJob> fillExternalDisplayJobName(List<TKJob> jobs);

    /**
     * 处理职务对外展示名称 直接返回职务名称
     * @param memberId
     */
    String dealExternalJobName(Long memberId);

    /**
     * 处理动态表单里会员职务字段（{@link StaticFieldPool#JOB_ID}），答案改写为对外展示职务名称。 需要实现JobNameExternalDisplay接口
     */
    void dealExternalJobNameForm(List<? extends JobNameExternalDisplay> list);
}
