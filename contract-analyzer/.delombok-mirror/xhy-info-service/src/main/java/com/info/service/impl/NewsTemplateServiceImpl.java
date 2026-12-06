package com.info.service.impl;

import com.info.dao.XhyNewsTemplateDao;
import com.info.entity.bo.XhyNewsTemplateBo;
import com.info.entity.common.XhyPage;
import com.info.service.NewsTemplateService;
import com.shy.common.util.AssertUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.Objects;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2020/8/20
 */
@Service
public class NewsTemplateServiceImpl implements NewsTemplateService {

    @Autowired
    private XhyNewsTemplateDao newsTemplateDao;

    @Override
    public XhyPage<XhyNewsTemplateBo> findByShIdAndType(Integer shId, Integer type, Integer useType, Integer isCustom, Integer page, Integer size) {
        return newsTemplateDao.findPage(shId, type, useType, isCustom, page, size);
    }

    @Override
    public void insert(XhyNewsTemplateBo zpNewsTemplate) {
        Date date = new Date();
        zpNewsTemplate.setCreateTime(date);
        zpNewsTemplate.setDeleted(false);
        zpNewsTemplate.setUpdateTime(date);
        newsTemplateDao.save(zpNewsTemplate);
    }

    @Override
    public void update(XhyNewsTemplateBo zpNewsTemplate) {
        // 只允许修改本协会模板，避免仅凭 id 越权
        XhyNewsTemplateBo existing = newsTemplateDao.findById(zpNewsTemplate.getId());
        AssertUtils.error(existing == null || !Objects.equals(existing.getShId(), zpNewsTemplate.getShId()),
                "模板不存在或无操作权限");
        zpNewsTemplate.setUpdateTime(new Date());
        newsTemplateDao.updateById(zpNewsTemplate);
    }

    @Override
    public void logicDelete(Integer id) {
        newsTemplateDao.removeById(id);
    }

    @Override
    public void logicDelete(Integer shId, Integer id) {
        XhyNewsTemplateBo existing = newsTemplateDao.findById(id);
        // 只允许删除本协会模板
        AssertUtils.error(existing == null || !Objects.equals(existing.getShId(), shId),
                "模板不存在或无操作权限");
        newsTemplateDao.removeById(id);
    }

    @Override
    public XhyNewsTemplateBo findById(Integer id) {
        return newsTemplateDao.findById(id);
    }
}
