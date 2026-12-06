package com.shy.db.service;

import com.alibaba.fastjson.JSONObject;
import com.shy.common.auth.entity.XhyPrincipal;
import com.shy.db.dto.ActivitySettingTemplateAddDto;
import com.shy.db.dto.ActivitySettingTemplateSaveDto;
import com.shy.db.dto.ActivitySettingTemplateUpdateDto;
import com.shy.db.entity.XhyActivity;
import com.shy.db.vo.ActivitySettingTemplateVo;

import java.util.List;

/**
 * 活动设置模板：列表/CRUD，创建活动时按登录身份套用设置。
 * 表单母本不在本服务 copy，由创建活动与复制活动共用 copyForm。
 */
public interface ActivitySettingTemplateService {

    /**
     * 平台默认设置（空模板初始值、不选模板创建活动都读这份）。
     */
    JSONObject getDefaults();

    /**
     * 模板列表。不返回 settings，避免把富文本快照打到列表。
     *
     * @param forAdd true 时按登录身份所属列出可用模板（创建活动选模板）
     */
    List<ActivitySettingTemplateVo> getList(Integer shId, Integer activityType, Integer belongType, Boolean forAdd,
                                            XhyPrincipal principal);

    /**
     * 模板详情，settings 会叠平台默认后再回给编辑页。
     */
    ActivitySettingTemplateVo getDetail(Integer id, Integer shId, XhyPrincipal principal);

    /**
     * 按 id 取模板快照（同协会、未删除），不做登录身份可见性校验。
     * <p>
     * 供活动台账的申报主题挂模板时校验/回显，以及从主题发起活动时取活动类别与设置快照。
     * 与 {@link #getDetail} 的区别：模板被删时返回 null 交给调用方给业务提示（如"模板已失效"），
     * 不抛"模板不存在或无权查看"——两者语义不同，混用会把"被删"报成"越权"。
     *
     * @return null 表示模板不存在/已删除/入参为空
     */
    ActivitySettingTemplateVo getTemplateSnapshot(Integer id, Integer shId);

    /**
     * 新建模板。选了来源活动则复制设置、表单母本，以及该活动的活动工具栏（location 3 → 8）；
     * 否则平台默认 + initForm，工具栏为空。
     *
     * @return 仅填充新模板 id，供前端跳转编辑页
     */
    ActivitySettingTemplateVo add(ActivitySettingTemplateAddDto dto, Long userId, XhyPrincipal principal);

    /**
     * 只改名称/所属，不改 formId 和设置快照。
     */
    void update(Integer id, Integer shId, ActivitySettingTemplateUpdateDto dto, Long userId, XhyPrincipal principal);

    /**
     * 保存设置快照。只收平台默认里的顶层字段和支付/通行证白名单。
     */
    void saveSettings(Integer id, Integer shId, ActivitySettingTemplateSaveDto dto, Long userId, XhyPrincipal principal);

    /**
     * 软删模板及其活动工具栏行（location=8），不删模板表单。
     */
    void delete(Integer id, Integer shId, Long userId, XhyPrincipal principal);

    /**
     * 把模板或平台默认写入新活动（报名/签到/界面/支付快照），并把模板的活动工具栏
     * 复制成新活动的活动工具栏（location 8 → 3）。仅由新建活动路径调用，编辑/复制活动不调用。
     * 所属按登录身份，不看活动 branchId。忽略客户端 pendingFormId；
     * 选了模板只记下母本 formId，copyForm 由创建活动按复制活动同一路径执行。
     */
    void saveNewActivitySettings(XhyActivity activity, XhyPrincipal principal);
}
