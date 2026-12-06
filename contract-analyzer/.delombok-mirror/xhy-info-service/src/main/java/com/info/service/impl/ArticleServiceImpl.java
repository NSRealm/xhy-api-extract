package com.info.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.exceptions.ValidateException;
import cn.hutool.core.util.StrUtil;
import cn.hutool.core.util.URLUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.info.bo.ArticleCategoryInfo;
import com.info.dao.*;
import com.info.entity.bo.*;
import com.info.entity.common.XhyPage;
import com.info.entity.dto.ArticleUpdateDto;
import com.info.entity.po.XhyArticle;
import com.info.entity.vo.CategoryArticleVo;
import com.info.entity.vo.HomeModuleItem;
import com.info.entity.vo.WxHomeArticle;
import com.info.enums.ArticleResourceTypeEnum;
import com.info.service.ArticleService;
import com.info.service.WxMaterialService;
import com.shy.common.auth.entity.XhyPrincipal;
import com.shy.common.bo.*;
import com.shy.common.client.*;
import com.shy.common.dto.ArticleSearchDto;
import com.shy.common.dto.export.ArticleExportDto;
import com.shy.common.enums.Constants;
import com.shy.common.enums.HomeIconEnum;
import com.shy.common.enums.UserPointEnum;
import com.shy.common.exception.BizException;
import com.shy.common.exception.NoAuthorityException;
import com.shy.common.export.excel.ExcelUtils;
import com.shy.common.process.ProcessBo;
import com.shy.common.process.ProcessUserBo;
import com.shy.common.process.dto.ProcessIdsQueryDto;
import com.shy.common.process.dto.ProcessAuditDto;
import com.shy.common.process.dto.StartProcessRequest;
import com.shy.common.process.enums.ProcessNodeTypeEnum;
import com.shy.common.process.enums.ProcessTypeEnum;
import com.shy.common.util.*;
import com.shy.common.vo.SearchResultVO;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.atomic.AtomicReference;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import static com.shy.common.itfc.BizFormDtoToFieldAnswer.logger;

@Service
public class ArticleServiceImpl implements ArticleService {

    @Resource
    private XhyArticleDao articleDao;
    @Resource
    private XhyCategoryDao categoryDao;
    @Resource
    private XhyArticleCategoryDao articleCategoryDao;
    @Resource
    private RedisUtil redisUtil;
    @Resource
    private XhyHomeSlideDao homeSlideDao;
    @Resource
    private XhyHomeHeadlineDao homeHeadlineDao;
    @Resource
    private XhyWxMpMaterialDao wxMpMaterialDao;
    @Resource
    private COSClientUtils cosClientUtils;
    @Resource
    private TokenUtils tokenUtils;
    @Resource
    private ProcessClient processClient;
    @Resource
    private MemberClient memberClient;
    @Resource
    private ChamberClient chamberClient;
    @Resource
    private EsClient esClient;
    @Resource
    private ApiClient apiClient;
    @Resource
    private XhyArticlePublishRecordDao articlePublishRecordDao;
    @Resource
    private WxQrCodeUtil wxQrCodeUtil;
    @Resource
    private WxArticleUtil wxArticleUtil;
    @Resource
    private WxMaterialService wxMaterialService;
    @Resource
    private TransactionTemplate transactionTemplate;

    @Override
    public Map<String, Object> getListByTitle(ArticleSearchDto articleSearchDto) {
        Map<String, Object> map = new HashMap<>(2);
        Integer categorySn = articleSearchDto.getCategorySn();
        Integer shId = articleSearchDto.getShId();
        if (categorySn != null && categorySn != 0) {
            XhyCategoryBo category = categoryDao.getCategoryByCategorySn(shId, categorySn, articleSearchDto.getBranchId(), 1);
            if (category == null) {
                return map;
            }
            if (category.getIsList() == 2) {
                throw new ValidateException("该栏目为栏目列表，请先前往添加子栏目！");
            }
        }
        // 主搜索框只按标题搜索，条件交给 XML 的 title like，不再进 ES：ES 有同步延时，且外链文章没有正文收录
        // 更多搜索的「文章内容」沿用原行为走 ES，两种条件可叠加（标题 like + ES 命中 ID 过滤）
        List<Integer> esArticleIds = null;
        if (StringUtils.isNotBlank(articleSearchDto.getContentKeyword())) {
            try {
                esArticleIds = esClient.searchArticleByEs(shId, articleSearchDto.getContentKeyword(), null);
            } catch (Exception e) {
                logger.error("=====es搜索新闻失败,{}", e.getMessage());
            }
            // 内容搜索完全依赖 ES：异常或零命中直接返回空结果，避免退化成“不过滤”把全部文章返回给用户
            if (esArticleIds == null || esArticleIds.isEmpty()) {
                return map;
            }
            articleSearchDto.setArticleIds(esArticleIds);
        }
        //未分类的文章
        if (categorySn != null && categorySn == 0) {
            // 未分类文章没有栏目关联，标题条件由本 SQL 单独透传（keyword 在 XML 里做 title like）
            XhyPage<XhyArticleBo> page = articleDao.getNoCategoryArticle(shId, esArticleIds, articleSearchDto.getBranchId(),
                    articleSearchDto.getKeyword(), articleSearchDto.getPage(), articleSearchDto.getSize());
            map.put("list", page.getRecords());
            map.put("count", page.getCount());
            return map;
        }

        List<Integer> leaveList;
        if (categorySn != null && shId != 0) {
            //获取所有叶子结点的categorySn
            leaveList = categoryDao.getLeaveList(shId, Constants.PUBLISH_TERM_ALL, categorySn, 1);
            if (leaveList.isEmpty()) {
                return null;
            }
            articleSearchDto.setLeaveList(leaveList);
        }
        XhyPage<XhyArticleBo> page = articleDao.getByTitleForAdmin(articleSearchDto);
        if (page.getRecords().isEmpty()) {
            return null;
        }
        //设置浏览数量
        setViewDisplay(shId, page.getRecords());

        setProcessUser(shId, page.getRecords());

        Long onlineCount = articleDao.getOnlineCount(shId, categorySn, articleSearchDto.getBranchId());
        map.put("onlineCount", onlineCount);
        map.put("list", page.getRecords());
        map.put("count", page.getCount());

        return map;
    }

    private void setProcessUser(Integer shId, List<XhyArticleBo> articleBos) {
        List<Long> processIds = articleBos.stream().map(XhyArticleBo::getProcessId).filter(Objects::nonNull).collect(Collectors.toList());
        if (CommonUtil.collectionIsNotNull(processIds)) {
            Map<Long, ProcessUserBo> processUserBoMap = processClient.getCurOperateUserInfo(ProcessIdsQueryDto.builder()
                    .shId(shId).processIds(processIds).processType(ProcessTypeEnum.ARTICLE_AUDIT.getType()).build());
            if (processUserBoMap != null) {
                for (XhyArticleBo item : articleBos) {
                    item.setProcessUserBo(processUserBoMap.get(item.getProcessId()));
                }
            }
        }
    }

    private void setProcessUser(XhyArticleBo articleBo) {
        if (articleBo.getProcessId() != null) {
            ProcessUserBo processUser = processClient.getCurOperateUserInfoByProcessId(articleBo.getShId(), articleBo.getProcessId(), ProcessTypeEnum.ARTICLE_AUDIT.getType());
            articleBo.setProcessUserBo(processUser);
        }
    }

    private void setViewDisplay(Integer shId, List<XhyArticleBo> list) {
        if (shId == null || list == null || list.isEmpty()) {
            return;
        }
        List<Long> ids = list.stream().map(e -> e.getId().longValue()).collect(Collectors.toList());
        Map<Long, ArticleInteractiveData> dataMap = apiClient.getDataByTypeAndArticleIds(shId, 1, ids);
        list.forEach(e -> {
            ArticleInteractiveData data = dataMap.get(e.getId().longValue());
            if (data != null) {
                e.setViewCount(data.getViews());
                e.setViewDisplay(data.getViewsDisplay());
            }
        });
    }

    @Override
    public XhyArticleBo getDetail(Integer shId, Integer id, boolean withCategoryInfo, boolean withContent, boolean withProcessUser, boolean withTag) {
        XhyArticleBo articleBo = getDetail(shId, id, null, false, false, withCategoryInfo, false, false, withProcessUser, withTag);
        if (CollUtil.isNotEmpty(articleBo.getCategoryIds())) {
            Integer categoryId = articleBo.getCategoryIds().get(0);
            XhyCategoryBo category = categoryDao.findById(categoryId);
            articleBo.setSortOrder(category.getOrderSort());
        }
        articleBo.setArticle(articleBo.articleContent());
        return articleBo;
    }

    @Override
    public XhyArticleBo getDetail(Integer shId, Integer id, Long userId, boolean checkAuth,
                                  boolean withBranchName, boolean withCategoryInfo, boolean withContent,
                                  boolean withCollectionInfo, boolean withProcessUser, boolean withTag) {
        XhyArticleBo article = articleDao.findById(id);
        if (article == null) {
            throw new ValidateException("文章不存在!");
        }
        // 登录租户只能读取本协会文章；shId=0 的全局文章仍允许按域名/公开链路访问
        if (shId != null && shId > 0 && article.getShId() != null && article.getShId() != 0
                && !Objects.equals(article.getShId(), shId)) {
            throw new ValidateException("文章不存在!");
        }
        if(checkAuth && article.getPublicStatus() == 2){
            if(userId == null || userId <= 0){
                throw new NoAuthorityException();
            }
            boolean isMember = memberClient.checkUserIdIsMember(shId, userId);
            if(!isMember){
                throw new NoAuthorityException();
            }
        }
        shId = article.getShId();
        if(withBranchName){
            setBranchName(shId, Collections.singletonList(article));
        }
        if(withCategoryInfo){
            setCategoryInfo(Collections.singletonList(article));
        }

        //信息收集配图
        if (withCollectionInfo && article.getQuestionnaireId() != null && article.getQuestionnaireId() > 0) {
            QuestionnaireBo questionnaire = apiClient.getQuestionnaireDetail(article.getQuestionnaireId());
            article.setCollectInfoThumbImg(questionnaire == null ? null : questionnaire.getThumbImg());
        }

        if (withProcessUser) {
            setProcessUser(article);
        }

        if(withTag){
            XhyArticlePublishRecordBo publishRecordBo = articlePublishRecordDao.getByArticleId(id);
            if (publishRecordBo != null) {
                article.setTagId(publishRecordBo.getTagId());
            }
        }
        if (withContent) {
            article.setArticle(article.articleContent());
        }

        return article;
    }

    private void setBranchName(Integer shId, List<XhyArticleBo> articles) {
        Integer articleNewFlag = getArticleNewFlag(shId);
        Map<Integer, String> branchMap = chamberClient.getBranchName(shId);

        List<Integer> articleIds = articles.stream().map(XhyArticleBo::getId).filter(Objects::nonNull).collect(Collectors.toList());
        List<XhyArticlePublishRecordBo> records = articlePublishRecordDao.getByArticleIds(shId, articleIds);
        Map<Integer, Integer> articleTagMap = records.stream().filter(e -> e.getTagId() != null).collect(Collectors
                .toMap(XhyArticlePublishRecordBo::getArticleId, XhyArticlePublishRecordBo::getTagId, (a, b) -> a));

        Map<Integer, String> tagMap = CollUtil.isNotEmpty(articleTagMap.values()) ? apiClient.getTagNameByIds(shId, new ArrayList<>(articleTagMap.values())) : new HashMap<>();
        articles.forEach(e -> {
            if (e.getPublishTime() != null) {
                e.setIsNew(DateUtil.offsetDay(e.getPublishTime(), articleNewFlag).compareTo(new Date()) > 0 ? 1 : 0);
            }
            Integer tagId = articleTagMap.getOrDefault(e.getId(), 0);
            e.setTag(tagMap.get(tagId));
            if (tagId != 0) {
                e.setTagId(tagId);
            }
            e.setBranchName(branchMap.get(e.getBranchId()));
        });
    }

    private Integer getArticleNewFlag(Integer shId) {
        String key = Constants.ARTICLE_NEW_FLAG + shId;
        if (redisUtil.hasKey(key)) {
            return ((Integer) redisUtil.get(key));
        }
        GlobalConfigBo globalConfig = chamberClient.getGlobalConfig(shId);
        Integer newFlag = 7;
        if (globalConfig != null && globalConfig.getArticleNewFlag() != null) {
            newFlag = globalConfig.getArticleNewFlag();
        }
        redisUtil.set(key, newFlag);
        return newFlag;
    }

    private void setCategoryInfo(List<XhyArticleBo> articles) {
        List<Integer> articleIds = articles.stream().map(XhyArticleBo::getId).collect(Collectors.toList());

        if(CollUtil.isEmpty(articleIds)){
            return ;
        }
        List<ArticleCategoryInfo> articleCategoryInfos = articleCategoryDao.getCategoryInfoByArticleId(articleIds);
        Map<Integer, ArticleCategoryInfo> infoMap = articleCategoryInfos.stream().collect(Collectors.toMap(ArticleCategoryInfo::getArticleId, e -> e));
        articles.forEach(e -> {
            ArticleCategoryInfo articleCategoryInfo = infoMap.get(e.getId());
            if (articleCategoryInfo != null) {
                e.setCategoryIds(articleCategoryInfo.getCategoryIds());
                e.setCategoryName(articleCategoryInfo.getCategoryName());
                e.setCategorySn(articleCategoryInfo.getCategorySns().isEmpty() ? null : articleCategoryInfo.getCategorySns().get(0));
            }
        });
    }

    @Override
    public int add(XhyArticleBo article, HttpServletRequest request, boolean mmsCommit) {

        XhyPrincipal principal = tokenUtils.getPrincipal(request);

        article.initArticle();
        article.setCommitUser(principal.getUserId());
        Integer articleId = transactionTemplate.execute(e -> {
            articleDao.save(article);

            //保存文章栏目
            addArticleCategory(article.getShId(), article.getId(), article.getCategoryIds());
            return article.getId();
        });
        article.setId(articleId);

        //启动流程
        startProcess(article, principal, mmsCommit);

        redisUtil.batchDel(Constants.PC_ARTICLE_IDS + article.getShId());
        redisUtil.del(Constants.WX_HOME_NEWS + article.getShId());

        return article.getId();
    }

    private void addArticleCategory(Integer shId, Integer articleId, List<Integer> categoryIds) {
        if (CollUtil.isEmpty(categoryIds)) {
            return;
        }
        categoryDao.checkCategory(categoryIds);

        //查出已经存在的categoryIds,过滤掉
        List<Integer> dbCategoryIds = articleCategoryDao.getCategoryIdsByArticleId(shId, articleId);
        if(CollUtil.isNotEmpty(dbCategoryIds)){
            categoryIds.removeAll(dbCategoryIds);
        }

        List<XhyArticleCategoryBo> articleCategoryList = new XhyArticleCategoryBo().genArticleCategoryList(shId, articleId, categoryIds);
        if(articleCategoryList != null){
            articleCategoryDao.batchInsert(articleCategoryList);
        }
    }

    private void startProcess(XhyArticleBo article, XhyPrincipal principal, boolean mmsCommit) {
        Integer publishStatus = article.getPublishStatus();
        int processTemplateId = 0;
        if(principal.getShId() > 0){
            //根据审核配置判断文章是否需要审核
            ProcessConfigBo processConfig = chamberClient.getProcessConfig(principal.getShId());
            if (mmsCommit) {
                // 会员投稿流程
                processTemplateId = processConfig.getArticleMember();
            } else if (principal.getAdminBranch() > 0) {
                //分支机构发文流程
                processTemplateId = processConfig.getArticleBranch();
            } else {
                //秘书处发文流程
                processTemplateId = processConfig.getArticleSecret();
            }
        }
        boolean needAudit = processTemplateId != 0 && principal.getIsAdmin() <= 1;

        article.setAuditStatus(needAudit ? 0 : 1);
        // 不需要审核的话 保存操作 应该是保持文章 发布或保存的 状态
        article.setPublishStatus(needAudit ? 0 : article.getPublishStatus());
        articleDao.updateById(article);

        //保存不启动流程
        if (needAudit && publishStatus == 1 && processTemplateId > 0) {
            StartProcessRequest request = StartProcessRequest.builder()
                    .shId(principal.getShId()).subjectId(article.getId().longValue())
                    .processType(ProcessTypeEnum.ARTICLE_AUDIT.getType())
                    .processTemplateId(processTemplateId).applyUserId(principal.getUserId())
                    .build();
            //启动流程
            ProcessBo process = processClient.start(request);
            //更新文章流程id
            XhyArticleBo updateItem = new XhyArticleBo();
            updateItem.setId(article.getId());
            updateItem.setProcessId(process.getId());
            articleDao.updateById(updateItem);
        }
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public int delete(Integer shId, Integer articleId) {
        //删除文章（SQL 带 sh_id 条件，别家文章删不动）
        int result = articleDao.deleteWithEs(articleId, shId);
        // 未命中说明文章不属于当前租户，必须提前返回：下面的级联清理没有租户条件，继续执行会误删别家文章的关联数据
        if (result == 0) {
            return 0;
        }
        articleCategoryDao.deleteByArticleId(articleId);
        //删除对应的轮播
        homeSlideDao.deleteByArticleId(articleId);
        homeHeadlineDao.deleteByLinkId(articleId.toString(), 2, shId);

        redisUtil.batchDel(Constants.PC_ARTICLE_IDS + shId);
        redisUtil.del(Constants.WX_HOME_NEWS + shId);
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void batchDelete(Integer shId, List<Integer> ids) {
        if(CollUtil.isEmpty(ids)){
            return;
        }
        // 批量删除前先校验所有文章归属，避免跨协会 id 混入后被级联删除
        List<XhyArticleBo> articleList = articleDao.findByIds(ids);
        AssertUtils.error(articleList.size() != ids.size()
                || articleList.stream().anyMatch(a -> !Objects.equals(a.getShId(), shId)),
                "文章不存在或无操作权限");
        articleDao.bathDeletedByIds(shId, ids);
        articleCategoryDao.deleteArticleCategoryByArticleIds(shId, ids);
        homeSlideDao.batchDeleteByArticleId(ids);
        List<String> linkIds = ids.stream().map(Object::toString).collect(Collectors.toList());
        homeHeadlineDao.batchDeleteByLinkId(linkIds, 2, shId);

        redisUtil.batchDel(Constants.PC_ARTICLE_IDS + shId);
        redisUtil.del(Constants.WX_HOME_NEWS + shId);
    }

    @Override
    public void update(XhyArticleBo articleBo, HttpServletRequest request, boolean mmsCommit) {

        XhyPrincipal principal = tokenUtils.getPrincipal(request);

        // 只允许修改本协会文章，避免仅凭 id 越权
        XhyArticleBo existing = articleDao.findById(articleBo.getId());
        AssertUtils.error(existing == null || !Objects.equals(existing.getShId(), articleBo.getShId()),
                "文章不存在或无操作权限");

        XhyArticleBo finalArticleBo = articleBo;
        //手动控制事务，进入流程后，如果提交人在审核组，文章审核会自动通过，这个时候如果用声明式事务可能产生锁竞争，流程那一部分代码先不加事务
        // 统一锁顺序：先锁 xhy_article，再锁 xhy_article_category，避免死锁
        transactionTemplate.execute(t -> {
            finalArticleBo.initArticle();
            //先更新文章对象，获取 xhy_article 表的锁
            articleDao.updateByIdSupportNull(finalArticleBo);
            Integer questionnaireId = finalArticleBo.getQuestionnaireId();
            if (questionnaireId == null) {
                articleDao.clearQuestionnaire(finalArticleBo.getId());
            }

            if (!finalArticleBo.isOpenOuterLink() && !finalArticleBo.isOpenAudioLink()) {
                articleDao.updateArticleOuterLinkToNull(finalArticleBo.getShId(), finalArticleBo.getId());
            }
            //再更新文章分类，获取 xhy_article_category 表的锁
            updateCategorySn(finalArticleBo.getShId(), Collections.singletonList(finalArticleBo.getId()), finalArticleBo.getCategoryIds());
            return true;
        });


        redisUtil.batchDel(Constants.PC_ARTICLE_IDS + articleBo.getShId());
        redisUtil.del(Constants.WX_HOME_NEWS + articleBo.getShId());

        //高管以上修改无需进入流程
        if (principal.getIsAdmin() >= 2) {
            //如果发布 需要同时更新状态为已审核
            if (finalArticleBo.getPublishStatus() != null && finalArticleBo.getPublishStatus() == 1
                    && finalArticleBo.getAuditStatus() != null && finalArticleBo.getAuditStatus() == 0) {
                finalArticleBo.setAuditStatus(1);
                articleDao.updateById(finalArticleBo);
            }
            return;
        }
        articleBo = articleDao.findById(articleBo.getId());
        //设置流程信息
        setProcessUser(articleBo);
        //未开启流程，或者流程已结束，都开启新流程
        if(articleBo.getProcessId() == null || articleBo.processEnd()){
            startProcess(articleBo, principal, mmsCommit);
            //判断当前审批人和提交人是否一致，如果一致则继续流程
        } else if (articleBo.getProcessUserBo() != null) {
            ProcessAuditDto auditDto = new ProcessAuditDto();
            auditDto.setProcessId(articleBo.getProcessId());
            auditDto.setAuditStatus(1);
            auditDto.setShId(articleBo.getShId());
            auditDto.setAuditRemark("修改内容，重新提交");
            auditDto.setUserId(principal.getUserId());
            //驳回修改
            if (Objects.equals(articleBo.getProcessUserBo().getNodeType(), ProcessNodeTypeEnum.START.getCode())) {
                processClient.audit(auditDto);
            }
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateCategorySn(Integer shId, List<Integer> articleIds, List<Integer> categoryIds) {
        categoryDao.checkCategory(categoryIds);

        articleCategoryDao.deleteArticleCategoryByArticleIds(shId, articleIds);
        List<XhyArticleCategoryBo> articleCategoryList = new XhyArticleCategoryBo().genArticleCategoryList(shId, articleIds, categoryIds);
        if (!articleCategoryList.isEmpty()) {
            articleCategoryDao.batchInsert(articleCategoryList);
        }
        redisUtil.batchDel(Constants.PC_ARTICLE_IDS + shId);
    }

    @Override
    public int setIsTop(Integer top, Integer id) {
        XhyArticle article = articleDao.findById(id);
        article.setIsTop(top);
        articleDao.updateById(article);

        redisUtil.batchDel(Constants.PC_ARTICLE_IDS + article.getShId());
        redisUtil.del(Constants.WX_HOME_NEWS + article.getShId());

        return 1;
    }

    @Override
    public int setIsTop(Integer shId, Integer top, Integer id) {
        XhyArticle article = articleDao.findById(id);
        // 管理端只允许置顶本协会文章
        AssertUtils.error(article == null || !Objects.equals(article.getShId(), shId),
                "文章不存在或无操作权限");
        article.setIsTop(top);
        articleDao.updateById(article);

        redisUtil.batchDel(Constants.PC_ARTICLE_IDS + article.getShId());
        redisUtil.del(Constants.WX_HOME_NEWS + article.getShId());

        return 1;
    }

    @Override
    public List<XhyArticleBo> getByCategorySnForHomeSlide(Integer shId, Integer categorySn) {
        XhyCategoryBo category = categoryDao.getCategoryByCategorySn(shId, categorySn, 0, 1);
        AssertUtils.error(category == null, "未找到栏目信息！");
        return articleDao.getArticleByCategoryId(shId, category.getId(), 80);
    }

    @Override
    public int updatePublishTerm(Integer shId, Integer id, Integer visible) {
        XhyArticleBo article = articleDao.findById(id);
        // 先校验文章归属，再做业务校验与更新
        AssertUtils.error(article == null || !Objects.equals(article.getShId(), shId),
                "文章不存在或无操作权限");
        AssertUtils.error(Objects.equals(article.getResourceType(), ArticleResourceTypeEnum.AUDIO.getResourceType())
                        && !Objects.equals(visible, 2),
                "直达音频文章仅可发布到小程序");

        articleDao.updatePublishTerm(shId, visible, id);

        redisUtil.batchDel(Constants.PC_ARTICLE_IDS + shId);
        redisUtil.del(Constants.WX_HOME_NEWS + shId);

        return 1;
    }

    @Override
    public int updateOuterLink(Integer shId, Integer id, String remoteUrl) {
        XhyArticleBo article = articleDao.findById(id);
        // 先校验文章归属，避免仅凭 id 修改其他协会文章的外链
        AssertUtils.error(article == null || !Objects.equals(article.getShId(), shId),
                "文章不存在或无操作权限");
        if (CommonUtil.isNotBlank(remoteUrl)) {
            Integer resourceType = XhyArticleBo.getResourceType(remoteUrl);
            return articleDao.updateArticleOuterLink(shId, id, resourceType, remoteUrl);
        } else {
            return articleDao.updateArticleOuterLinkToNull(shId, id);
        }
    }

    @Override
    @Async
    public void genQrCode(XhyArticleBo articleBo) {
        //生成新闻小程序码
        String path = "pages/news/article/article?id=";
        ChamberBo chamber = chamberClient.getById(articleBo.getShId());

        String qrCode = wxQrCodeUtil.getWxaCodeUnLimit(chamber.getAppid(), chamber.getSecret(), path,
                chamber.getId(), articleBo.getId().toString(), false);
        XhyArticleBo newsEvents = new XhyArticleBo();
        newsEvents.setId(articleBo.getId());
        newsEvents.setWxCode(qrCode);
        articleDao.updateById(newsEvents);
    }

    @Override
    public XhyArticleBo getDetailWithBranch(Integer shId, Integer id, Long memberId, Long userId) {
        XhyArticleBo newsEvents = articleDao.findById(id);
        if (newsEvents == null || (!newsEvents.getShId().equals(shId) && newsEvents.getShId() != 0)) {
            logger.error("getDetailWithBranch:{},{},{}", shId, id, memberId);
            throw new ValidateException("分享链接已失效！");
        }
        newsEvents = getDetail(shId, id, null, false, true, true, true, true, false, false);
        apiClient.addUserPoint(shId, memberId, userId, id.longValue(), UserPointEnum.VIEW.getAutoType());

        return newsEvents;
    }

    @Override
    public List<Integer> getNoAccessNews(List<Integer> newsIds) {
        return articleDao.getNoAccessNews(newsIds);
    }

    @Override
    public Map<String, Object> getArticleNew(Integer shId, String url, String content) {
        return wxArticleUtil.getArticleNew(shId, url, content);
    }

    @Override
    @Async("heavyTaskExecutor")
    @Transactional(rollbackFor = Exception.class)
    public void batchGetArticle(List<Long> materialIds, Integer shId, Integer online, List<Integer> categoryIds, Integer branchId, String appId) {
        List<XhyWxMpMaterialBo> materialList = wxMpMaterialDao.findByIds(materialIds);
        if (materialList.isEmpty()) {
            return;
        }
        List<String> titles = materialList.stream().map(XhyWxMpMaterialBo::getTitle).collect(Collectors.toList());
        List<XhyArticleBo> articleList = articleDao.getArticleByTitles(shId, titles);
        Map<String, XhyArticleBo> newsEventsMap = articleList.stream().collect(Collectors.toMap(e -> e.getTitle() + DateUtil.formatDateTime(e.getPublishTime()), e -> e, (a,b) -> a));

        for (XhyWxMpMaterialBo mpMaterial : materialList) {
            Date createTime = mpMaterial.getCreateTime();
            Date updateTime = mpMaterial.getUpdateTime();
            XhyArticleBo events = newsEventsMap.get(mpMaterial.getTitle() + DateUtil.formatDateTime(createTime));
            if (events != null || mpMaterial.getHasSync()) {
                continue;
            }

            XhyArticleBo newsEvents = new XhyArticleBo();
            newsEvents.setBranchId(branchId);
            newsEvents.setTitle(mpMaterial.getTitle());
            newsEvents.setCreateTime(createTime);
            newsEvents.setUpdateTime(updateTime);
            newsEvents.setPublishStatus(online);
            newsEvents.setPublishTime(createTime);
            newsEvents.setShId(shId);
            newsEvents.setThumbImg(mpMaterial.getThumbUrl());
            newsEvents.setVisible(3);
            Map<String, Object> articleNew;
            if (StringUtils.isNotBlank(mpMaterial.getUrl())) {
                articleNew = getArticleNew(shId, mpMaterial.getUrl(), null);
            } else {
                String content = wxMaterialService.getNewsByMediaId(appId, mpMaterial.getMediaId(), mpMaterial.getTitle());
                if (content == null) {
                    logger.error("公众号草稿同步未获取到文章内容，title：{}", mpMaterial.getTitle());
                    continue;
                }
                articleNew = getArticleNew(shId, mpMaterial.getUrl(), content);
            }
            if (articleNew == null) {
                logger.error("公众号草稿同步未获取到文章内容，title：{}", mpMaterial.getTitle());
                continue;
            }
            String content = articleNew.get("content").toString();
            String url = cosClientUtils.uploadContent(content, shId);
            newsEvents.setContentUrl(url);
            newsEvents.setForeword(mpMaterial.getTitle());
            articleDao.save(newsEvents);

            addArticleCategory(shId, newsEvents.getId(), categoryIds);
        }
        materialList.forEach(e -> e.setHasSync(true));
        wxMpMaterialDao.batchUpdate(materialList);

        redisUtil.del(Constants.BATCH_GET_ARTICLE + shId);
    }

    @Override
    public List<SearchResultVO> searchTitle(Integer shId, String keyword, Integer roleCode, Integer requestType, Integer parentSn) {
        List<XhyArticleBo> events = articleDao.searchTitle(shId, keyword, requestType, parentSn);
        return events.stream().map(e -> {
            SearchResultVO resultVO = new SearchResultVO();
            BeanUtils.copyProperties(e, resultVO);
            resultVO.setId(e.getId());
            resultVO.setResultType(1);
            return resultVO;
        }).collect(Collectors.toList());
    }

    @Override
    public List<XhyArticleBo> getWxHomeNewsWithRoleCode(Integer shId) {
        Object cache = redisUtil.get(Constants.WX_HOME_NEWS + shId);
        if (cache != null && CommonUtil.isNotBlank(cache.toString())) {
            List<Integer> articleIds = Arrays.stream(cache.toString().split(",")).map(Integer::parseInt).collect(Collectors.toList());
            Map<Integer, Integer> sortMap = new HashMap<>(16);
            for (int i = 0; i < articleIds.size(); i++) {
                sortMap.put(articleIds.get(i), i);
            }
            List<XhyArticleBo> articleList = articleDao.findByIds(articleIds);
            articleList = articleList.stream().sorted(Comparator.comparingInt(e -> sortMap.get(e.getId()))).collect(Collectors.toList());
            setBranchName(shId, articleList);
            return articleList;
        }
        List<XhyCategoryBo> categories = categoryDao.getCategoryList(shId, 13, 1, null, 1);
        if (categories.isEmpty()) {
            return new ArrayList<>(0);
        }
        List<Integer> categoryIds = categories.stream().map(XhyCategoryBo::getId).collect(Collectors.toList());
        List<Integer> articleIds = articleCategoryDao.getArticleIdsByCategoryIds(shId, categoryIds);
        if (articleIds.isEmpty()) {
            return new ArrayList<>(0);
        }
        List<XhyArticleBo> articles = articleDao.getHomeNews(shId, articleIds, 10);

        setBranchName(shId,  articles);

        redisUtil.set(Constants.WX_HOME_NEWS + shId, articles.stream().map(e -> e.getId().toString())
                .collect(Collectors.joining(",")), 12 * 3600);

        return articles;
    }

    @Override
    public XhyPage<XhyArticleBo> getListByCategorySn(Integer shId, Integer categorySn, Integer page, Integer size,
                                                   Integer branchId, String title, Integer tagId, Integer type) {
        List<Integer> leaveList = categoryDao.getLeaveList(shId, Constants.PUBLISH_TERM_MNP, categorySn, 1);

        // leaveList 这里需要过滤某些栏目 三级文章列表的工具栏搜索的文章的栏目只能是6位数的 categorySn
        if (Objects.equals(HomeIconEnum.CATEGORY_LIST_THIRD.getType(), type)) {
            leaveList.removeIf(e -> e <= 99999);
        }

        XhyPage<XhyArticleBo> articles = articleDao.getByTitle(shId, title, 1, leaveList, branchId, false,
                Constants.MNP_VISIBLE_LIST, false, tagId, page, size);

        setBranchName(shId, articles.getRecords());

        return articles;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int online(Integer shId, Integer id, Integer publishStatus) {
        XhyArticleBo article = articleDao.findById(id);
        // 先校验文章归属，再级联更新首页模块与文章状态
        AssertUtils.error(article == null || !Objects.equals(article.getShId(), shId),
                "文章不存在或无操作权限");
        homeSlideDao.updatePublishStatusByArticleId(id, publishStatus);
        homeHeadlineDao.updatePublishStatusByLinkId(shId, id, 2, publishStatus);

        articleDao.updatePublishStatus(shId, id, publishStatus);

        redisUtil.batchDel(Constants.PC_ARTICLE_IDS + shId);
        redisUtil.del(Constants.WX_HOME_NEWS + shId);

        return 1;
    }

    @Override
    public void batchOnline(List<Integer> ids, Integer publishStatus, Integer shId) {
        if (ids.isEmpty()) {
            return;
        }
        // 批量上线前校验所有文章归属，避免跨协会 id 混入后被级联更新
        List<XhyArticleBo> ownedList = articleDao.findByIds(ids);
        AssertUtils.error(ownedList.size() != ids.size()
                || ownedList.stream().anyMatch(a -> !Objects.equals(a.getShId(), shId)),
                "文章不存在或无操作权限");
        homeSlideDao.batchUpdatePublishStatusByArticleIds(ids, publishStatus);
        homeHeadlineDao.batchUpdatePublishStatusByLinkId(ids, 2, publishStatus);
        List<XhyArticleBo> articleList = new ArrayList<>();
        for (Integer id : ids) {
            XhyArticleBo newsEvents = new XhyArticleBo();
            newsEvents.setId(id);
            newsEvents.setPublishStatus(publishStatus);
            articleList.add(newsEvents);
        }
        articleDao.batchUpdate(articleList);

        redisUtil.batchDel(Constants.PC_ARTICLE_IDS + shId);
        redisUtil.del(Constants.WX_HOME_NEWS + shId);
    }

    @Override
    public XhyPage<XhyArticleBo> getRecentNews(Integer shId, String title, Integer otherShId, Integer page, Integer size) {
        // 该列表是给客户浏览其他协会公开文章用的，目标协会必须是有效且非当前协会
        if (otherShId != null && (otherShId <= 0 || otherShId.equals(shId))) {
            throw new BizException("协会参数不正确");
        }
        XhyPage<XhyArticleBo> rsPage = articleDao.getOtherChamberRecentNews(shId, title, otherShId, DateUtil.offsetMonth(new Date(), -3), page, size);
        if(CollUtil.isNotEmpty(rsPage.getRecords())){
            List<Integer> shIds = rsPage.getRecords().stream().map(XhyArticleBo::getShId).collect(Collectors.toList());
            Map<Integer, ChamberBo> chamberMap = chamberClient.getChamberByIds(shIds);
            rsPage.getRecords().forEach(e -> e.setChamberName(chamberMap.getOrDefault(e.getShId(), new ChamberBo()).getName()));
        }
        return rsPage;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void copyNews(Integer shId, Integer articleId, List<Integer> categoryIds, Integer publishStatus) {
        XhyArticleBo article = articleDao.findById(articleId);
        // 只能引用其他协会已公开的近三个月文章，避免通过任意 articleId 复制草稿/私有/历史文章
        if (article == null
                || article.getShId() == null
                || article.getShId() < 0
                || article.getShId().equals(shId)
                || Boolean.TRUE.equals(article.getDeleted())
                || !Integer.valueOf(0).equals(article.getBranchId())
                || !Integer.valueOf(1).equals(article.getPublishStatus())
                || !Integer.valueOf(1).equals(article.getPublicStatus())
                || article.getPublishTime() == null
                || article.getPublishTime().before(DateUtil.offsetMonth(new Date(), -3))
                || article.getPublishTime().after(new Date())) {
            throw new BizException("只能引用其他协会已公开的近三个月文章");
        }
        XhyArticleBo copy = article.toCopy(shId, publishStatus);
        String content = article.articleContent();
        String url = cosClientUtils.uploadContent(content, shId);
        copy.setContentUrl(url);
        articleDao.save(copy);

        addArticleCategory(shId, copy.getId(), categoryIds);
        redisUtil.batchDel(Constants.PC_ARTICLE_IDS + shId);
        redisUtil.del(Constants.WX_HOME_NEWS + shId);
    }

    @Override
    public XhyArticleBo getSingleArticleByCategorySn(Integer shId, Integer categorySn, Integer branchId) {
        Integer articleId = getSingleArticleIdByCategorySn(shId, categorySn, branchId);
        if (articleId == null) {
            return null;
        }
        return getDetail(shId, articleId, false, true, false, false);
    }

    @Override
    public XhyArticleBo getPcWebDetail(Integer shId, Integer id, Long userId) {
        XhyArticleBo detail = getDetail(shId, id, userId, true, true, true, false, true, true, false);
        fillPcWebArticleBody(detail);
        return detail;
    }

    @Override
    public XhyArticleBo getPcWebDetailByCategorySn(Integer shId, Integer categorySn, Integer branchId) {
        Integer articleId = getSingleArticleIdByCategorySn(shId, categorySn, branchId);
        if (articleId == null) {
            return null;
        }
        XhyArticleBo detail = getDetail(shId, articleId, null, false, false, false, false, false, false, false);
        fillPcWebArticleBody(detail);
        return detail;
    }

    private Integer getSingleArticleIdByCategorySn(Integer shId, Integer categorySn, Integer branchId) {
        XhyCategoryBo category = categoryDao.getCategoryByCategorySn(shId, categorySn, branchId, 1);
        if (category == null) {
            throw new ValidateException("未找到新闻栏目！");
        }
        if (category.getIsList() != 0) {
            throw new ValidateException("新闻栏目类型错误！");
        }
        List<Integer> articleIds = articleCategoryDao.getArticleIdsByCategoryId(shId, category.getId());
        if (CollUtil.isEmpty(articleIds)) {
            return null;
        }
        return articleIds.get(0);
    }

    /**
     * PC 官网有 contentUrl 时由前端拉 CDN，不再内嵌正文；无 contentUrl 的旧数据仍回填 article。
     */
    private void fillPcWebArticleBody(XhyArticleBo article) {
        if (article == null) {
            return;
        }
        if (StringUtils.isNotBlank(article.getContentUrl())) {
            article.setArticle(null);
            return;
        }
        article.setArticle(article.articleContent());
    }

    @Override
    public List<SearchResultVO> searchAssociationTitle(Integer shId, String keyword, Integer roleCode, Integer requestType) {
        return searchTitle(shId, keyword, roleCode, requestType, 13);
    }

    @Override
    public List<Integer> checkSyncArticle(Integer shId, List<Integer> articleIds) {
        if (articleIds.isEmpty()) {
            throw new ValidateException("请选择需要预览或同步的新闻！");
        }
        if (articleIds.size() > 8) {
            throw new ValidateException("多图文不能超过8篇！");
        }
        List<XhyArticleBo> articleList = articleDao.findByIds(articleIds);
        // 预览/同步只允许使用本协会文章
        AssertUtils.error(articleList.size() != articleIds.size()
                || articleList.stream().anyMatch(a -> !Objects.equals(a.getShId(), shId)),
                "文章不存在或无操作权限");
        for (XhyArticleBo article : articleList) {
            int index = articleIds.indexOf(article.getId()) + 1;

            if (article.getTitle().length() > 64) {
                throw new ValidateException("第" + index + "篇文章标题过长，不能超过64个字符！");
            }
        }
        Map<Integer, XhyArticleBo> articleBoMap = articleList.stream().collect(Collectors.toMap(XhyArticle::getId, e -> e));
        List<Integer> contentList = new ArrayList<>();
        for (Integer id : articleIds) {
            XhyArticleBo articleBo = articleBoMap.get(id);
            String content = articleBo.articleContent();
            int index = articleIds.indexOf(id) + 1;

            byte[] bytes = content.getBytes(StandardCharsets.UTF_8);
            if (bytes.length > 1024 * 1024) {
                throw new ValidateException("第" + index + "篇文章内容太多，大小超过1M！");
            }
            String text = HtmlUtils.html2Text(content);
            if (text.length() > 20000) {
                throw new ValidateException("第" + index + "篇文章字符太多，不能超过2万！");
            }
            List<String> images = HtmlUtils.getSrcByTag(content, "img");
            List<String> list = HtmlUtils.getBackImg(content);
            images.addAll(list);
            if (HtmlUtils.checkVideoOrRadio(content)) {
                contentList.add(articleIds.indexOf(id) + 1);
            }
        }
        //返回有视频的文章序号
        return contentList;
    }

    @Override
    public int clearArticlesImg(Integer shId, List<Integer> articleIdList) {
        return articleDao.clearArticlesImg(shId, articleIdList);
    }

    @Override
    public void auditArticle(Integer articleId, Integer auditStatus, String rejectReason) {
        XhyArticleBo article = articleDao.findById(articleId);
        article.setAuditStatus(auditStatus);
        article.setPublishStatus(auditStatus == 1 ? 1 : 0);
        article.setRejectReason(rejectReason);

        article.setSyncEs(false);
        articleDao.updateById(article);
        if (auditStatus == 1) {
            redisUtil.batchDel(Constants.PC_ARTICLE_IDS + article.getShId());
            redisUtil.del(Constants.WX_HOME_NEWS + article.getShId());

            if (article.getCommitMember() != null && article.getCommitMember() > 0) {
                apiClient.addUserPoint(article.getShId(), article.getCommitMember(), article.getCommitUser(),
                        articleId.longValue(), UserPointEnum.ARTICLE_COMMIT.getAutoType());
            }
        }
    }

    @Override
    public XhyPage<HomeModuleItem> getArticleByCategorySnsWithCache(Integer shId, List<Integer> categorySns, Integer branchId, Integer page, Integer size) {
        XhyPage<HomeModuleItem> result = new XhyPage<>(page, size);
        // 参数合法性检测
        // 处理栏目级别 选中了某个子栏目 就移除父级 处理父级和子级同时存在的问题
        XhyCategoryBo.handleCategorySns(categorySns);
        if (categorySns.isEmpty()) {
            return result;
        }

        String categorySnStr = categorySns.stream().map(String::valueOf).collect(Collectors.joining(","));
        // 取缓存数据 根据文章 id 查询结果
        String cacheKey = Constants.PC_ARTICLE_IDS + shId + ":" + categorySnStr + ":" + page + ":" + size + (branchId == null ? "" : ":" + branchId);
        Object cache = redisUtil.hget(cacheKey, "ids");
        //再次获取缓存不续期，如果没有从数据库重新查
        if (cache != null) {
            Object count = redisUtil.hget(cacheKey, "count");
            if (CommonUtil.isBlank(cache.toString())) {
                return result;
            }
            List<Integer> articleIds = Arrays.stream(cache.toString().split(","))
                    .filter(StringUtils::isNotBlank).map(Integer::valueOf).collect(Collectors.toList());
            List<XhyArticleBo> list = getByIds(shId, articleIds, true);
            result.setTotal((Integer)count);
            result.setRecords(transToItem(shId, list));

            return result;
        }
        //如果只传了0，需要查出所有栏目下的文章，将categorySns置空
        if ("0".equals(categorySnStr)) {
            categorySns.clear();
        }

        // 查询栏目下的文章列表 这里只拿到内容列表 不会出现栏目,如果categorySns有isList=1的数据返回的数据包含他本身
        List<Integer> leaveList = categoryDao.getLeaveList(shId, Constants.WEB_VISIBLE_LIST, categorySns);
        if (leaveList.isEmpty()) {
            return result;
        }

        // 排序栏目 按照传递过来的 subCategorySnStr 的栏目顺序 排序
        leaveList.sort(Comparator.comparingInt(leave -> {
            int index = categorySns.indexOf(leave);
            return index != -1 ? index : Integer.MAX_VALUE;
        }));
        // 分页查询文章结果
        XhyPage<XhyArticleBo> articlePage = articleDao.getByTitle(shId, null, 1, leaveList, branchId, false,
                Constants.WEB_VISIBLE_LIST, false, null, page, size);

        result.setTotal(articlePage.getCount());
        result.setRecords(transToItem(shId, articlePage.getRecords()));

        // 将文章 id 拼接之后 进缓存
        //缓存5分钟，不续期
        if (Constants.isProd()) {
            redisUtil.hset(cacheKey, "ids", articlePage.getRecords().stream().map(e -> e.getId().toString())
                    .collect(Collectors.joining(",")));
            redisUtil.hset(cacheKey, "count", result.getTotal());
            redisUtil.expire(cacheKey, 300);
        }

        return result;
    }

    private List<HomeModuleItem> transToItem(Integer shId, List<XhyArticleBo> list) {
        return list.stream().map(e -> {
            HomeModuleItem item = new HomeModuleItem();
            item.fromArticle(e, getArticleNewFlag(shId));
            return item;
        }).collect(Collectors.toList());
    }

    public List<XhyArticleBo> getByIds(Integer shId, List<Integer> articleIds, boolean withCategoryInfo) {
        if (CollUtil.isEmpty(articleIds)) {
            return new ArrayList<>();
        }

        List<XhyArticleBo> articles = articleDao.getByIdsWithOrderBy(shId, articleIds);
        if(withCategoryInfo){
            setCategoryInfo(articles);
        }

        return articles;
    }

    @Override
    public XhyPage<XhyArticleBo> getDistinctListByTitle(Integer shId, String title, Integer page, Integer size,
                                                      Integer publishStatus, Integer branchId) {
        return articleDao.getPage(shId, title, publishStatus, branchId, page, size);
    }

    @Override
    public XhyPage<XhyArticleBo> getArticleList(Integer shId, Long userId, Integer page, Integer size) {
        XhyPage<XhyArticleBo> articlePage = articleDao.getArticleListByUserId(shId, userId, page, size);

        //设置浏览数量
        setViewDisplay(shId, articlePage.getRecords());

        setProcessUser(shId, articlePage.getRecords());

        return articlePage;
    }

    @Override
    public List<SearchResultVO> searchArticleByEs(Integer shId, String keyword, Integer requestType) {
        List<Integer> articleIds = esClient.searchArticleByEs(shId, keyword, requestType);
        if (CommonUtil.collectionIsNotNull(articleIds)) {
            List<XhyArticleBo> events;
            if (requestType == null) {
                events = articleDao.getByIdsWithOrderBy(shId, articleIds);
            } else {
                events = articleDao.getByIdsWithOnlineAndOrderBy(shId, articleIds);
            }

            return events.stream().map(e -> {
                SearchResultVO resultVO = new SearchResultVO();
                BeanUtils.copyProperties(e, resultVO);
                resultVO.setId(e.getId());
                resultVO.setResultType(1);
                return resultVO;
            }).collect(Collectors.toList());
        }
        return new ArrayList<>();
    }

    @Override
    public void batchModifyThumbImg(ArticleUpdateDto articleUpdateDto) {
        if (CommonUtil.isBlank(articleUpdateDto.getThumbImg())) {
            articleDao.clearArticlesImg(articleUpdateDto.getShId(), articleUpdateDto.getArticleIds());
        } else {
            articleDao.batchModifyThumbImg(articleUpdateDto.getShId(), articleUpdateDto.getThumbImg(), articleUpdateDto.getArticleIds());
        }
    }

    @Override
    public List<CategoryArticleVo> categoryArticle(Integer mappingShId, Integer categorySn) {
        XhyCategoryBo category = categoryDao.getCategoryByCategorySn(mappingShId, categorySn, 0, 1);
        if (category == null) {
            return new ArrayList<>(0);
        }
        if (category.getIsList() != 2) {
            return new ArrayList<>(0);
        }

        return articleDao.categoryArticle(category.getShId(), category.getCategorySn());
    }

    /**
     * 导出文章 并压缩到目标路径
     * @param exportDto 导出参数dto
     * @param taskId 任务id
     * @param saveKey 对象存储保存路径
     * @return
     */
    @Override
    public String exportArticles(ArticleExportDto exportDto, Long taskId, String saveKey) {
        //生成临时目录
        String shKey = "shy/" + DateUtils.formatDate(new Date(), "yyyy-MM") + "/" + exportDto.getShId();
        String baseKey = shKey + "/zipTemp/" + taskId + "/article/";

        //处理导出数据
        exportArticlesWithNoZip(exportDto, baseKey);

        //打包成压缩包
        String fileName = "文章导出";
        if(exportDto.getStartTime() != null){
            fileName += "-" + DateUtils.formatDate(exportDto.getStartTime(),"yyyyMMdd");
        }
        if(exportDto.getEndTime() != null){
            fileName += "-" + DateUtils.formatDate(exportDto.getEndTime(),"yyyyMMdd");
        }
        //如传参有保存地址 则直接使用该地址
        if(StrUtil.isNotBlank(saveKey)){
            return cosClientUtils.fileCompress(saveKey + fileName + "_" + System.currentTimeMillis() + ".zip", baseKey, taskId);
        }
        //没有则生成地址
        return cosClientUtils.fileCompress(shKey + "/zip/" + fileName + "_" + System.currentTimeMillis() + ".zip", baseKey, taskId);
    }

    /**
     * 导出文章 不带压缩包 直接将数据导出到目标路径
     * @param exportDto 导出参数dto
     * @param saveKey 对象存储保存路径
     * @return
     */
    @Override
    public void exportArticlesWithNoZip(ArticleExportDto exportDto, String saveKey){
        boolean batch = exportDto.getOffset() != null && exportDto.getLimit() != null;
        List<XhyArticleBo> articles = articleDao.findByPublishTime(exportDto.getShId(), exportDto.getStartTime(),
                exportDto.getEndTime(), batch ? exportDto.getOffset() : null, batch ? exportDto.getLimit() : null);
        fillTagName(exportDto.getShId(), articles);
        logger.info("待导出文章数量:{}, offset:{}, limit:{}", articles.size(), exportDto.getOffset(), exportDto.getLimit());
        // 分批只写正文和附件。文章列表由 exportArticleList 单独写，避免后一批覆盖前一批
        if (!batch) {
            exportArticleExcel(exportDto.getShId(), articles, saveKey);
        }
        exportArticleFiles(articles, saveKey);
    }

    @Override
    public void exportArticleList(ArticleExportDto exportDto, String saveKey) {
        List<XhyArticleBo> articles = articleDao.findByPublishTime(exportDto.getShId(), exportDto.getStartTime(),
                exportDto.getEndTime(), null, null);
        fillTagName(exportDto.getShId(), articles);
        exportArticleExcel(exportDto.getShId(), articles, saveKey);
    }

    /**
     * 逐篇下载正文并拷贝正文里的附件。单篇失败不影响其余文章。
     */
    private void exportArticleFiles(List<XhyArticleBo> articles, String saveKey) {
        for (XhyArticleBo article : articles) {
            String title = CommonUtil.isNotBlank(article.getTitle()) ? article.getTitle() : article.getId().toString();
            String fileKey = saveKey + title + "/";
            try {
                String result = article.articleContent();
                if (CommonUtil.isBlank(result)) {
                    continue;
                }
                List<String> fileUrls = COSClientUtils.getUrls(result);
                if (CollUtil.isNotEmpty(fileUrls)) {
                    for (String fileUrl : fileUrls) {
                        try {
                            fileUrl = URLUtil.decode(fileUrl);
                            cosClientUtils.copyFile(COSClientUtils.getKey(fileUrl), fileKey + COSClientUtils.getFileName(fileUrl));
                        } catch (Exception e) {
                            logger.error("文件拷贝出错：{}", fileUrl, e);
                        }
                    }
                }
                result = replaceAllUrl(result, fileUrls);
                cosClientUtils.uploadFile(result.getBytes(), fileKey + title + ".html");
            } catch (Exception e) {
                logger.error("导出文章，获取文章内容失败，", e);
            }
        }
    }

    /**
     * 补充标签数据
     * @param articles
     */
    private void fillTagName(Integer shId, List<XhyArticleBo> articles) {
        if(CollUtil.isEmpty(articles)){
            return;
        }
        //获取文章关联的标签
        List<Integer> articleIds = articles.stream().map(XhyArticleBo::getId).collect(Collectors.toList());
        Map<Integer, XhyArticlePublishRecordBo> tagMap = BatchExecutor.batch(logger, articleIds, CallerStackUtil.DEFAULT_BATCH_SIZE,
                        batch -> articlePublishRecordDao.getByArticleIds(shId, batch))
                .stream().collect(Collectors.toMap(XhyArticlePublishRecordBo::getArticleId, e -> e, (a, b) -> a));
        List<Integer> tagIds = tagMap.values().stream().map(XhyArticlePublishRecordBo::getTagId).filter(Objects::nonNull)
                .distinct().collect(Collectors.toList());
        Map<Integer, String> tagNameMap = CollUtil.isEmpty(tagIds) ? new HashMap<>()
                : BatchExecutor.batchMap(logger, tagIds, CallerStackUtil.DEFAULT_BATCH_SIZE, batch -> {
                    Map<Integer, String> names = apiClient.getTagNameByIds(shId, batch);
                    return names == null ? new HashMap<>() : names;
                });
        //填充标签和名称
        for (XhyArticleBo article : articles) {
            XhyArticlePublishRecordBo articlePublishRecordBo = tagMap.get(article.getId());
            if(articlePublishRecordBo == null){
                continue;
            }
            Integer tagId = articlePublishRecordBo.getTagId();
            article.setTagId(tagId);
            if(tagId == null){
                continue;
            }
            article.setTag(tagNameMap.get(tagId));
        }
    }

    /**
     * 替换文章中所有链接为相对路径
     * @return
     */
    private static String replaceAllUrl(String result, List<String> fileUrls){
        if(CollUtil.isEmpty(fileUrls) || StrUtil.isEmpty(result)){
            return result;
        }
        //构造正则表达式
        String regex = fileUrls.stream().map(url -> "(" + url + ")").collect(Collectors.joining("|"));
        Matcher matcher = Pattern.compile(regex).matcher(result);
        StringBuffer sb = new StringBuffer();
        //替换每个匹配的子项
        while(matcher.find()){
            matcher.appendReplacement(sb, "./" + COSClientUtils.getFileName(matcher.group(0)));
        }
        matcher.appendTail(sb);

        return sb.toString();
    }


    private void exportArticleExcel(Integer shId, List<XhyArticleBo> articles, String cosKey) {
        Map<Integer, String> branchMap = chamberClient.getBranchName(shId);
        List<ArticleExportBo> exportBos = articles.stream().map(e -> {
            ArticleExportBo exportBo = new ArticleExportBo();
            exportBo.setTitle(e.getTitle());
            exportBo.setBranchName(branchMap.get(e.getBranchId()));
            exportBo.setPublishTime(e.getPublishTime());
            exportBo.setCategoryName(e.getCategoryName());
            exportBo.setSource(e.getSource());
            exportBo.setTag(e.getTag());
            return exportBo;
        }).collect(Collectors.toList());

        byte[] bytes = ExcelUtils.writeExcel(exportBos, "文章列表", null, ArticleExportBo.class);
        cosClientUtils.uploadFile(bytes, cosKey + "文章列表.xlsx");
    }

    @Override
    public List<String> getSourceList(String source, Integer shId) {
        return articleDao.getSourceList(source, shId);
    }

    @Override
    public List<HomeModuleItem> getHomeItemList(Integer shId, List<Integer> ids) {
        List<XhyArticleBo> articleList= getByIds(shId, ids, true);
        Map<Integer, XhyArticleBo> articleMap = articleList.stream().collect(Collectors.toMap(XhyArticleBo::getId, e -> e));
        return ids.stream().map(e -> {
            XhyArticleBo article = articleMap.get(e);
            if(article != null){
                HomeModuleItem item = new HomeModuleItem();
                item.fromArticle(article, getArticleNewFlag(shId));
                return item;
            }else{
                return null;
            }
        }).filter(Objects::nonNull).collect(Collectors.toList());
    }

    @Override
    public Map<Integer, XhyArticleBo> getByIds(List<Integer> articleIds) {
        List<XhyArticleBo> list = articleDao.findByIds(articleIds);
        return list.stream().collect(Collectors.toMap(XhyArticleBo::getId, e -> e));
    }

    @Override
    public List<XhyArticleBo> findByIds(List<Integer> articleIds) {
        return articleDao.findByIds(articleIds);
    }

    @Override
    public XhyArticleBo findById(int articleId) {
        return articleDao.findById(articleId);
    }

    @Override
    public Integer countByPublishTime(Integer shId, Date startTime, Date endTime) {
        return articleDao.countByPublishTime(shId, startTime, endTime);
    }

    @Override
    public Integer countByShId(Integer shId) {
        return articleDao.countByShId(shId);
    }

    @Override
    public XhyArticleBo getDetailByCategorySn(Integer shId, Integer categorySn, Integer branchId) {
        XhyCategoryBo category = categoryDao.getCategoryByCategorySn(shId, categorySn, branchId, 1);
        if (category == null) {
            throw new ValidateException("未找到新闻栏目！");
        }
        if (category.getIsList() != 0) {
            throw new ValidateException("新闻栏目类型错误！");
        }

        Map<Integer, XhyArticleBo> articleMap = articleDao.getListByCategoryIds(shId, Collections.singletonList(category.getId()));
        XhyArticleBo article = articleMap.get(category.getId());
        if (article == null) {
            article = new XhyArticleBo();
        }
        article.setCategoryIds(Collections.singletonList(category.getId()));
        article.setCategoryName(category.getCategoryName());
        article.setArticle(article.articleContent());
        return article;
    }

    @Override
    public XhyArticleBo getForwardToMina(Integer shId) {
        List<XhyCategoryBo> categories = categoryDao.getCategoryList(shId, 11, 1, 0, 1, null, null);
        XhyCategoryBo category = categories.stream().min(Comparator.comparing(XhyCategoryBo::getOrderSort)).orElse(null);
        if (category == null) {
            return null;
        }
        XhyArticleBo article = getDetailByCategorySn(shId, category.getCategorySn(), 0);
        if (article == null) {
            return null;
        }
        article.setCategoryName(category.getCategoryName());
        return article;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void pushArticle(XhyArticleBo article) {
        AtomicReference<Integer> articleId = new AtomicReference<>();
        if (article.getPublishTime() == null) {
            article.setPublishTime(new Date());
        }
        XhyArticleBo articleBo = articleDao.getOneByTitleAndPublishTime(article.getShId(), article.getTitle(), article.getId(), article.getPublishTime());
        if(CommonUtil.isNotBlank(article.getOldHtmlId())){
            //如果oldHtmlId不为空，则就根据oldHtmlId是否同步过
            articleBo = articleDao.getByOldHtmlId(article.getShId(), article.getOldHtmlId());
        }
        XhyArticleBo finalArticleBo = articleBo;
        Integer id = transactionTemplate.execute(e -> {
            if (finalArticleBo == null) {
                article.setPublishStatus(1);
                article.initArticle();
                articleDao.save(article);
                articleId.set(article.getId());
            } else {
                articleId.set(finalArticleBo.getId());
            }
            //保存文章栏目
            addArticleCategory(article.getShId(), articleId.get(), article.getCategoryIds());
            return article.getId();
        });
        article.setId(id);
        redisUtil.batchDel(Constants.PC_ARTICLE_IDS + article.getShId());
        redisUtil.del(Constants.WX_HOME_NEWS + article.getShId());
    }

    @Override
    public Boolean getArticleByOldHtmlId(Integer shId, String oldHtmlId) {
        XhyArticleBo articleBo = articleDao.getByOldHtmlId(shId, oldHtmlId);
        return articleBo != null;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateArticleByAi(XhyArticleBo articleBo) {
        XhyArticleBo exist = findById(articleBo.getId());
        if (exist == null) {
            throw new BizException("文章不存在！");
        }
        if (!Objects.equals(exist.getCommitUser(), articleBo.getCommitUser())) {
            throw new BizException("非文章创建人，无法修改！");
        }
        articleDao.updateById(articleBo);
        updateCategorySn(exist.getShId(), Collections.singletonList(articleBo.getId()), articleBo.getCategoryIds());
    }

    @Override
    public List<Long> searchTitle4Process(Integer shId, String keyword) {
        return articleDao.searchTitle4Process(shId, keyword);
    }

    @Override
    public List<XhyArticleBo> findArticleNeedSyncEs() {
        LambdaQueryWrapper<XhyArticle> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(XhyArticle::getSyncEs, false);
        if (!Constants.isProd()) {
            wrapper.eq(XhyArticle::getShId, 624);
        }
        wrapper.last(" limit 100");
        return articleDao.selectList(wrapper);
    }

    @Override
    public Boolean updateArticleEsSyncStatus(List<Integer> articleIds) {
        if (CollUtil.isEmpty(articleIds)) {
            return true;
        }
        LambdaQueryWrapper<XhyArticle> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(XhyArticle::getId, articleIds);
        XhyArticle article = new XhyArticle();
        article.setSyncEs(true);
        return articleDao.update(article, wrapper);
    }

    @Override
    public WxHomeArticle getHomeArticle(Integer shId, String openId, Long subjectId) {
        WxHomeArticle wxHomeArticle = new WxHomeArticle();
        XhyArticleBo chamberGuide = getForwardToMina(shId);
        List<XhyHomeSlideBo> homeSlide = homeSlideDao.getWxList(shId);
        //过滤不可见的新闻和活动
        List<XhyHomeSlideBo> newsList = homeSlide.stream().filter(e -> e.getParentSn() != null && (e.getParentSn() == 13 || e.getParentSn() >= 50) && e.getArticleId() != null).collect(Collectors.toList());
        if (!newsList.isEmpty()) {
            List<Integer> newsIds = newsList.stream().map(XhyHomeSlideBo::getArticleId).map(Long::intValue).collect(Collectors.toList());
            Map<Integer, XhyArticleBo> articleMap = getByIds(newsIds);
            homeSlide.forEach(e -> e.setRemoteUrl(articleMap.getOrDefault(e.getArticleId().intValue(),new XhyArticleBo()).getRemoteUrl()));
        }
        wxHomeArticle.setChamberGuide(chamberGuide);
        MinaStyleConfigBo minaStyleConfigBo = chamberClient.getMinaStyleConfig(shId);
        // 轮播图的固定数量
        wxHomeArticle.setHomeSlide(homeSlide.subList(0, Math.min(homeSlide.size(), minaStyleConfigBo.getHomeSlideNum())));
        return wxHomeArticle;
    }

}
