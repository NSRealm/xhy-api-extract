package com.info.service;

import com.info.entity.bo.XhyNewsTemplateBo;
import com.info.entity.common.XhyPage;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2020/8/20
 */
public interface NewsTemplateService {

    XhyPage<XhyNewsTemplateBo> findByShIdAndType(Integer shId, Integer type, Integer useType, Integer isCustom, Integer page, Integer size);

    void insert(XhyNewsTemplateBo zpNewsTemplate);

    void update(XhyNewsTemplateBo zpNewsTemplate);

    /**
     * 仅超管跨租户删除模板时使用；管理端必须使用带 shId 的重载
     */
    void logicDelete(Integer id);

    void logicDelete(Integer shId, Integer id);

    XhyNewsTemplateBo findById(Integer id);
}
