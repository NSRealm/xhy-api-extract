package com.shy.db.service;

import com.shy.common.auth.entity.XhyPrincipal;
import com.shy.db.entity.XhyApplyTemplate;

import java.util.List;
import java.util.Map;

public interface ApplyTemplateService {

    /**
     * 分页列表（含关联业务名称回填）
     */
    Map<String, Object> pageList(Integer shId, Integer page, Integer limit, Integer applyRole);

    List<XhyApplyTemplate> getList(Integer shId);

    void addOrUpdate(XhyApplyTemplate template);

    /**
     * 管理端保存模板：按登录协会校验编辑对象归属，并覆盖请求体 shId。
     */
    void addOrUpdate(XhyApplyTemplate template, Integer shId);

    void online(Long id, Boolean online);

    /**
     * 管理端上下线：先按 id + sh_id 校验模板归属。
     */
    void online(Long id, Boolean online, Integer shId);

    void delete(Integer shId, Long id);

    void move(Long id, Integer sortOrder);

    /**
     * 管理端排序：先按 id + sh_id 校验模板归属。
     */
    void move(Long id, Integer sortOrder, Integer shId);

    List<XhyApplyTemplate> applyEnableTemplates(Integer shId, XhyPrincipal principal);

    XhyApplyTemplate getById(Long id);

    XhyApplyTemplate getEnabledTemplate(Integer shId, Long applyTemplateId, XhyPrincipal principal);
}
