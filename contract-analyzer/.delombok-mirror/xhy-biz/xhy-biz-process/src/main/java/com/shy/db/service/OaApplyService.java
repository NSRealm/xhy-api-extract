package com.shy.db.service;

import com.shy.common.auth.entity.XhyPrincipal;
import com.shy.db.entity.XhyOaTemplate;
import com.shy.db.entity.xhyOaApply;
import com.shy.db.vo.OaTodoListMeta;
import com.shy.db.vo.ProcessFormSubmitVo;
import com.shy.db.vo.XhyOaApplyVo;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author : zhaoli
 * @version : 1.0
 * @apiNote :
 * @since : 2023/9/27
 */
public interface OaApplyService {

    List<XhyOaTemplate> getFormList(Integer shId);

    void upsertTemplate(XhyOaTemplate oaTemplate);

    /**
     * 管理端保存表单：按登录租户校验/覆盖归属。
     */
    void upsertTemplate(XhyOaTemplate oaTemplate, Integer shId);

    void online(Long id, Boolean online);

    /**
     * 管理端上下线表单：先按 id + sh_id 校验归属。
     */
    void online(Long id, Boolean online, Integer shId);

    void bindProcessTemplate(Long id, Integer templateId);

    /**
     * 管理端绑定流程模板：先校验表单和流程模板均属于当前租户。
     */
    void bindProcessTemplate(Long id, Integer templateId, Integer shId);

    HashMap<String, Object> getMyApply(Integer shId, Long userId, Integer page, Integer limit);

    HashMap<String, Object> getMyApply(Integer shId, Long userId, Integer page, Integer limit, Long templateId);

    List<XhyOaApplyVo> getMyTodo(Integer shId, Long userId);

    void submit(ProcessFormSubmitVo processFormSubmitVo);

    /**
     * OA 申请列表（管理端）。
     *
     * @param applyTemplateId OA 模板筛选，可空
     * @param branchId        分会筛选，null 表示不限（分会管理员身份由 Controller 强制传本分会）
     */
    List<XhyOaApplyVo> getApplyList(Integer shId, Long applyTemplateId, Integer branchId);

    XhyOaApplyVo applyDetail(Integer shId, Long id);

    void cancel(Long formApplyId, Long userId);

    /**
     * 管理端撤销申请：先按登录租户校验申请归属，避免仅凭申请 ID 跨协会撤销。
     */
    void cancel(Long formApplyId, Long userId, Integer shId);

    int countMyTodo(Integer shId, Long userId);

    void deleteProcessForm(Integer shId, Long id);

    Map<Long, String> getApplySubject(Integer shId, List<Long> ids);

    /**
     * 待办列表用：一次查出申请行，同时给出申请主题和 OA 模板标题。
     */
    OaTodoListMeta getTodoListMeta(Integer shId, List<Long> applyIds);

    List<Long> searchApplySubject(Integer shId, String applySubject);

    List<xhyOaApply> getByIds(Integer shId, List<Long> ids);

    void reSubmit(ProcessFormSubmitVo processFormSubmitVo);

    List<XhyOaTemplate> getEnableTemplate(Integer shId, XhyPrincipal principal);

    List<XhyOaTemplate> getTemplateByIds(Integer shId, List<Long> templateIds);

    XhyOaApplyVo getLastApply(Integer shId, Long userId, Long templateId);
}
