package com.shy.db.service;

import com.shy.common.dto.bizForm.UserFormDto;
import com.shy.db.entity.XhyChangeApply;
import com.shy.db.entity.XhyChangeApplyConfig;
import com.shy.db.spi.order.OrderTitleService;
import com.shy.db.vo.ChangeApplyTodoStatusVo;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * @author : zhaoli
 * @version : 1.0
 * @apiNote :
 * @since : 2023/12/29
 */
public interface ChangeApplyService extends OrderTitleService {

    /**
     * 单位会员代表人变更申请
     */
    /**
     * @param applyScanResource 申请表扫描件（非必填，多文件逗号分隔）
     */
    void applyDelegateUser(Integer shId, UserFormDto userFormDto, Long memberId, Long applyUserId, String attachUrl, String applyScanResource);

    /**
     * 单位会员联络人变更申请
     *
     * @param applyScanResource 申请表扫描件（非必填，多文件逗号分隔）
     */
    void applyChangeContactUsers(Integer shId, List<UserFormDto> contactUsers, Long memberId, Long applyUserId, String attachUrl, String applyScanResource);

    /**
     * 分支机构变更申请
     */
    void applyChangeBranch(Integer shId, Integer branchId, Integer jobId, Long memberId, Long userId, String attachUrl);

    Map<String, Object> getList(Integer shId, Integer page, Integer size, Integer auditStatus);

    void audit(Integer shId, Integer id, Integer auditStatus, String auditRemark);

    /**
     * 会员等级变更申请
     *
     * @param applyScanResource 申请表扫描件（非必填）
     */
    void applyChangeJob(Integer shId, Integer jobId, Long memberId, Long applyUserId, String attachUrl, String applyScanResource);

    /**
     * 生成会员等级变更申请表（复用入会申请表模板，会员信息 + 目标等级）
     */
    String genJobChangeApplyDoc(Integer shId, Long memberId, Integer jobId);

    /**
     * 生成更换代表人申请表：已入库会员资料盖上本次填写的代表人，套入会申请表模板
     */
    String genDelegateApplyDoc(Integer shId, Long memberId, Long applyUserId, UserFormDto delegateUser);

    /**
     * 生成更换联络人申请表：已入库会员资料盖上本次填写的联络人，套入会申请表模板
     */
    String genContactApplyDoc(Integer shId, Long memberId, Long applyUserId, List<UserFormDto> contactUsers);

    /**
     * 单位名称变更申请
     */
    void applyChangeCompanyName(Integer shId, Long memberId, String newCompanyName, Long applyUserId, String attachUrl);

    void config(XhyChangeApplyConfig config);

    XhyChangeApplyConfig getConfig(Integer shId, Integer changeType);

    XhyChangeApply getById(Integer id);

    List<XhyChangeApply> getByIds(List<Integer> ids);

    Map<Long, String> getApplySubject(Integer shId, List<Long> subjectIds);

    List<Long> searchApplySubject(Integer shId, String applySubject);

    /**
     * 变更申请详情（不校验协会，仅按申请 id 查询）
     *
     * @param applyId 申请 id
     */
    XhyChangeApply detail(Integer applyId);

    /**
     * 指定协会下的变更申请详情
     *
     * @param shId    协会 id，非空时校验申请归属
     * @param applyId 申请 id
     */
    XhyChangeApply detail(Integer shId, Integer applyId);

    /**
     * 我的变更申请记录列表（小程序端）
     *
     * @param shId       协会id
     * @param applyUserId 申请人id
     * @param page       页码
     * @param size       每页数量
     */
    Map<String, Object> getMyApplyList(Integer shId, Long applyUserId, Integer page, Integer size);

    /**
     * 当前用户是否存在待缴费的变更申请节点（仅查审核中记录，不拉列表）
     */
    ChangeApplyTodoStatusVo getMyTodoStatus(Integer shId, Long applyUserId);

    /**
     * 取消变更申请（仅审核中且未发生支付时允许）
     */
    void cancelApply(Integer shId, Integer applyId, Long userId);

    /**
     * 获取会员等级变更申请的缴费节点信息（动态金额）
     */
    com.shy.common.process.ProcessUserBo getJobChangePayInfo(Integer shId, Integer applyId, Long userId);

    /**
     * 计算会员等级变更补差价应缴金额。非 JOB 类型或无正差价时返回 0。
     * 取不到当前职务时旧标准按 0 计。数据不完整等无法可靠计算时抛出业务异常，勿用 0 代替。
     */
    BigDecimal calcJobChangePayFee(Integer shId, Integer applyId);

    /**
     * 会员变更缴费预下单落库后，将 {@code xhy_change_apply.py_id} 关联为 {@code zp_pay_notify.id}
     */
    void updateChangeApplyPyId(Integer applyId, Integer payNotifyId);
}
