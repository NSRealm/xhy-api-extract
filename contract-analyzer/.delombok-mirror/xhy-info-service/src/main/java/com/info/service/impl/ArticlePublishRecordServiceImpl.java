package com.info.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.exceptions.ValidateException;
import com.info.dao.XhyArticleCategoryDao;
import com.info.dao.XhyArticleDao;
import com.info.dao.XhyArticlePublishRecordDao;
import com.info.dao.XhyCategoryDao;
import com.info.entity.bo.XhyArticleBo;
import com.info.entity.bo.XhyArticleCategoryBo;
import com.info.entity.bo.XhyArticlePublishRecordBo;
import com.info.entity.bo.XhyCategoryBo;
import com.info.entity.common.XhyPage;
import com.info.entity.po.XhyArticlePublishRecord;
import com.info.service.ArticlePublishRecordService;
import com.shy.common.client.ApiClient;
import com.shy.common.enums.CosFilePathEnum;
import com.shy.common.enums.FileSuffixEnum;
import com.shy.common.export.excel.ExcelUtils;
import com.shy.common.util.COSClientUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class ArticlePublishRecordServiceImpl implements ArticlePublishRecordService {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(ArticlePublishRecordServiceImpl.class);
    @Resource
    private XhyArticlePublishRecordDao articlePublishRecordDao;
    @Resource
    private XhyArticleDao articleDao;
    @Resource
    private XhyCategoryDao categoryDao;
    @Resource
    private COSClientUtils cosClientUtils;
    @Resource
    private XhyArticleCategoryDao articleCategoryDao;
    @Resource
    private ApiClient apiClient;

    @Override
    public void addOrUpdatePublishRecord(XhyArticlePublishRecordBo record) {
        if (record.getShId() == null || record.getArticleId() == null) {
            throw new IllegalArgumentException("参数错误");
        }
        record.setSource(record.getSource() == null ? "" : record.getSource());
        XhyArticlePublishRecordBo exist = articlePublishRecordDao.getByArticleId(record.getArticleId());
        Date now = new Date();
        if (exist == null) {
            record.setCreateTime(now);
            record.setUpdateTime(now);
            record.setDeleted(false);
            articlePublishRecordDao.save(record);
        } else {
            //不更新发布人
            record.setPublishUser(null);
            record.setId(exist.getId());
            record.setUpdateTime(now);
            articlePublishRecordDao.updateById(record);
            if (record.getTagId() == null) {
                articlePublishRecordDao.clearTagIdByArticleId(record.getArticleId());
            }
        }
    }

    @Override
    public XhyPage<XhyArticlePublishRecordBo> getList(Integer shId, Integer page, Integer size, Integer year, Integer month, String title, Date startTime, Date endTime) {
        //组装时间信息
        if (year != null) {
            year = year - 1900;
            if (month == null) {
                startTime = new Date(year, Calendar.FEBRUARY, 1);
                endTime = new Date(year + 1, Calendar.FEBRUARY, 1);
            } else {
                month = month < 1 ? 1 : month;
                startTime = new Date(year, month - 1, 1);
                endTime = new Date(year, month, 1);
            }
        }
        //根据标题查询文章id
        List<Integer> searchArticleIds = null;
        if (StringUtils.isNotBlank(title)) {
            XhyPage<XhyArticleBo> xhyPage = articleDao.getPage(shId, title, 1, 0, 1, 10);
            if (CollUtil.isEmpty(xhyPage.getList())) {
                return new XhyPage<>();
            }
            searchArticleIds = xhyPage.getList().stream().map(XhyArticleBo::getId).collect(Collectors.toList());
            if (searchArticleIds.isEmpty()) {
                return new XhyPage<>();
            }
        }
        //查询文章记录
        XhyPage<XhyArticlePublishRecordBo> recordPage = articlePublishRecordDao.getList(shId, searchArticleIds, startTime, endTime, page, size);
        if (CollUtil.isEmpty(recordPage.getRecords())) {
            return new XhyPage<>();
        }
        //获取文章信息
        List<Integer> articleIds = recordPage.getRecords().stream().map(XhyArticlePublishRecord::getArticleId).filter(e -> e != null && e > 0).collect(Collectors.toList());
        List<XhyArticleBo> articleBos = articleDao.findByIds(articleIds);
        Map<Integer, XhyArticleBo> articleMap = articleBos.stream().collect(Collectors.toMap(XhyArticleBo::getId, e -> e));
        //获取文章分类信息
        List<XhyArticleCategoryBo> articleCategoryList = articleCategoryDao.getByArticleIds(shId, articleIds);
        Map<Integer, List<XhyArticleCategoryBo>> articleCategoryMap = articleCategoryList.stream().filter(e -> e.getCategoryId() != null && e.getArticleId() != null).collect(Collectors.groupingBy(XhyArticleCategoryBo::getArticleId));
        List<Integer> categoryIds = articleCategoryList.stream().map(XhyArticleCategoryBo::getCategoryId).filter(Objects::nonNull).distinct().collect(Collectors.toList());
        List<XhyCategoryBo> categoryList = categoryDao.findByIds(categoryIds);
        Map<Integer, String> categoryMap = categoryList.stream().filter(e -> StringUtils.isNotBlank(e.getCategoryName())).collect(Collectors.toMap(XhyCategoryBo::getId, XhyCategoryBo::getCategoryName));
        //获取发布记录标签信息
        List<Integer> tagIds = recordPage.getRecords().stream().map(XhyArticlePublishRecordBo::getTagId).filter(Objects::nonNull).collect(Collectors.toList());
        Map<Integer, String> tagMap = CollUtil.isNotEmpty(tagIds) ? apiClient.getTagNameByIds(shId, tagIds) : new HashMap<>();
        //根据上述查询结果填充信息
        for (XhyArticlePublishRecordBo record : recordPage.getRecords()) {
            Integer articleId = record.getArticleId();
            if (articleId == null) {
                continue;
            }
            XhyArticleBo article = articleMap.get(articleId);
            if (article == null) {
                log.error("=====文章发布记录未找到文章信息，id：{}", articleId);
                continue;
            }
            record.setTitle(article.getTitle());
            List<XhyArticleCategoryBo> categories = articleCategoryMap.get(articleId);
            if (categories == null) {
                log.error("=====文章发布记录未找到栏目信息，id：{}", articleId);
                continue;
            }
            StringJoiner sj = new StringJoiner(",");
            for (XhyArticleCategoryBo category : categories) {
                String categoryName = categoryMap.get(category.getCategoryId());
                if (StringUtils.isNotBlank(categoryName)) {
                    sj.add(categoryName);
                }
            }
            record.setCategory(sj.toString());
            if (!tagMap.isEmpty() && record.getTagId() != null) {
                record.setTagName(tagMap.get(record.getTagId()));
            }
        }
        return recordPage;
    }

    @Override
    public String export(Integer shId, Integer page, Integer size, Integer year, Integer month, String title, Date startTime, Date endTime) {
        if ((year == null || month == null) && (startTime == null || endTime == null)) {
            throw new ValidateException("导出需精确到月");
        }
        XhyPage<XhyArticlePublishRecordBo> recordPage = getList(shId, page, size, year, month, title, startTime, endTime);
        if (recordPage.getRecords().isEmpty()) {
            throw new ValidateException("暂无文章发布记录");
        }
        String sheetName = "文章发布记录";
        byte[] bytes = ExcelUtils.writeExcel(recordPage.getRecords(), sheetName, null, XhyArticlePublishRecordBo.class);
        return cosClientUtils.uploadFile(bytes, shId, CosFilePathEnum.EXCEL, FileSuffixEnum.XLSX);
    }
}
