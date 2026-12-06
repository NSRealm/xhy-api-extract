package com.info.service.impl;

import cn.hutool.http.HtmlUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.info.dao.XhyArticleDao;
import com.info.entity.bo.XhyArticleBo;
import com.info.entity.dto.ArticleProofreadTaskQuery;
import com.info.entity.po.XhyArticleProofreadTask;
import com.info.entity.vo.ArticleProofreadBatchVo;
import com.info.entity.vo.ArticleProofreadDetailVo;
import com.info.entity.vo.ArticleProofreadItemVo;
import com.info.entity.vo.ArticleProofreadSyncVo;
import com.info.entity.vo.ArticleProofreadTaskRow;
import com.info.proofread.ArticleProofreadTaskStore;
import com.info.proofread.ArticleProofreadTexts;
import com.info.proofread.ArticleProofreader;
import com.info.proofread.FounderResultParser;
import com.info.proofread.ProofreadOperator;
import com.info.proofread.ProofreadVendorResult;
import com.info.service.ArticleProofreadService;
import com.shy.common.auth.AuthContext;
import com.shy.common.auth.entity.PrincipalType;
import com.shy.common.auth.entity.XhyPrincipal;
import com.shy.common.client.AdminClient;
import com.shy.common.exception.BizException;
import com.shy.common.util.COSClientUtils;
import com.shy.common.util.RedisUtil;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
public class ArticleProofreadServiceImpl implements ArticleProofreadService {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(ArticleProofreadServiceImpl.class);
    @Resource
    private ArticleProofreader proofreader;
    @Resource
    private ArticleProofreadTaskStore taskStore;
    @Resource
    private XhyArticleDao articleDao;
    @Resource
    private AdminClient adminClient;
    @Resource
    private RedisUtil redisUtil;

    @Override
    public ArticleProofreadSyncVo submitFromEditor(Integer articleId, String html) {
        ProofreadOperator operator = requireOperator();
        if (articleId == null) {
            throw new BizException(ArticleProofreadTexts.SAVE_FIRST);
        }
        XhyArticleBo article = requireArticle(operator, articleId);
        int length = visibleLength(html);
        if (noBody(article) || length == 0) {
            throw new BizException(ArticleProofreadTexts.EMPTY);
        }
        assertIdle(operator.getShId(), articleId);
        requireReady();
        if (length > ArticleProofreadTexts.SYNC_CHAR_LIMIT) {
            XhyArticleProofreadTask task = submitAsync(operator, articleId, html, 2);
            if (task == null) {
                throw new BizException(ArticleProofreadTexts.PROCESSING);
            }
            return toSyncVo(task, ArticleProofreadTexts.LONG_DOC);
        }
        return submitSync(operator, articleId, html);
    }

    @Override
    public ArticleProofreadBatchVo submitBatch(List<Integer> articleIds) {
        ProofreadOperator operator = requireOperator();
        List<Integer> ids = distinctIds(articleIds);
        if (ids.isEmpty()) {
            throw new BizException(ArticleProofreadTexts.ARTICLE_MISSING);
        }
        if (ids.size() > ArticleProofreadTexts.BATCH_MAX) {
            throw new BizException(ArticleProofreadTexts.BATCH_LIMIT);
        }
        requireReady();
        Map<Integer, XhyArticleBo> articles = loadArticles(operator.getShId(), ids);
        if (articles.isEmpty()) {
            throw new BizException(ArticleProofreadTexts.ARTICLE_MISSING);
        }
        Set<Integer> unfinished = new LinkedHashSet<>(taskStore.listUnfinishedArticleIds(operator.getShId(), ids));
        return submitOwned(operator, ids, articles, unfinished);
    }

    @Override
    public Map<String, Object> taskPage(ArticleProofreadTaskQuery query) {
        ProofreadOperator operator = requireOperator();
        ArticleProofreadTaskQuery safe = normalizeQuery(operator, query);
        Page<ArticleProofreadTaskRow> page = taskStore.page(safe);
        List<ArticleProofreadTaskRow> rows = page.getRecords() == null ? new ArrayList<>() : page.getRecords();
        for (ArticleProofreadTaskRow row : rows) {
            if (StringUtils.isBlank(row.getArticleTitle())) {
                row.setArticleTitle(ArticleProofreadTexts.ARTICLE_DELETED);
            }
        }
        Map<String, Object> result = new HashMap<>();
        result.put("list", rows);
        result.put("total", page.getTotal());
        return result;
    }

    @Override
    public ArticleProofreadDetailVo taskDetail(Long taskId) {
        ProofreadOperator operator = requireOperator();
        XhyArticleProofreadTask task = requireTask(operator, taskId);
        ArticleProofreadDetailVo vo = new ArticleProofreadDetailVo();
        vo.setId(task.getId());
        vo.setArticleId(task.getArticleId());
        vo.setArticleTitle(articleTitle(operator.getShId(), task.getArticleId()));
        vo.setTriggerType(task.getTriggerType());
        vo.setStatus(task.getStatus());
        vo.setItemCount(task.getItemCount());
        vo.setOperatorName(task.getOperatorName());
        vo.setCreateTime(task.getCreateTime());
        vo.setFailMessage(task.getFailMessage());
        vo.setItems(parseItems(task.getResultJson()));
        if (task.getStatus() != null && task.getStatus() == 2 && vo.getItems().isEmpty()) {
            vo.setMessage(ArticleProofreadTexts.NONE_FOUND);
        }
        return vo;
    }

    @Override
    public ArticleProofreadTaskRow syncTask(Long taskId) {
        ProofreadOperator operator = requireOperator();
        XhyArticleProofreadTask task = requireTask(operator, taskId);
        if (isOpen(task)) {
            pullOpenTask(task);
            XhyArticleProofreadTask latest = taskStore.findById(task.getId());
            if (latest != null) {
                task = latest;
            }
        }
        return toRow(task, operator);
    }

    @Override
    public void acceptCallback(String body) {
        JSONObject root = parseCallback(body);
        JSONObject data = callbackData(root);
        String jobId = data == null ? null : data.getString("jobId");
        if (StringUtils.isBlank(jobId)) {
            jobId = root.getString("jobId");
        }
        if (StringUtils.isBlank(jobId)) {
            log.error("审校回调没有任务号");
            return;
        }
        XhyArticleProofreadTask task = taskStore.findByJobId(jobId);
        if (task == null) {
            log.error("审校回调对不上任务 jobId={}", jobId);
            return;
        }
        if (!isOpen(task)) {
            return;
        }
        if (data != null && data.getJSONArray("detail") != null) {
            List<ArticleProofreadItemVo> items = FounderResultParser.itemsOf(data);
            taskStore.finish(task.getId(), jobId.trim(), JSON.toJSONString(items), items.size(), FounderResultParser.charCountOf(data));
            return;
        }
        if (data != null && FounderResultParser.failedState(data)) {
            taskStore.fail(task.getId(), FounderResultParser.messageOf(data, ArticleProofreadTexts.CALL_FAILED));
            return;
        }
        Integer topStatus = root.getInteger("status");
        if (topStatus != null && topStatus != 0) {
            taskStore.fail(task.getId(), FounderResultParser.messageOf(root, ArticleProofreadTexts.CALL_FAILED));
            return;
        }
        log.error("审校回调没有结果明细 jobId={}", jobId);
    }

    @Override
    public void pollDue() {
        if (!proofreader.ready()) {
            log.warn("审校服务未配置，跳过本轮轮询");
            return;
        }
        List<XhyArticleProofreadTask> tasks = taskStore.listDue(30);
        for (XhyArticleProofreadTask task : tasks) {
            pollOne(task);
        }
    }

    private ArticleProofreadSyncVo submitSync(ProofreadOperator operator, Integer articleId, String html) {
        XhyArticleProofreadTask task = createIfIdle(operator, articleId, 1);
        if (task == null) {
            throw new BizException(ArticleProofreadTexts.PROCESSING);
        }
        try {
            ProofreadVendorResult result = proofreader.submitSync(html, String.valueOf(task.getId()));
            taskStore.finish(task.getId(), result.getJobId(), JSON.toJSONString(result.getItems()), result.getItems().size(), result.getCharCount());
            ArticleProofreadSyncVo vo = new ArticleProofreadSyncVo();
            vo.setTaskId(task.getId());
            vo.setStatus(2);
            vo.setItems(result.getItems());
            if (result.getItems().isEmpty()) {
                vo.setMessage(ArticleProofreadTexts.NONE_FOUND);
            }
            return vo;
        } catch (RuntimeException ex) {
            taskStore.fail(task.getId(), safeMessage(ex));
            throw ex instanceof BizException ? ex : new BizException(ArticleProofreadTexts.CALL_FAILED);
        }
    }

    private ArticleProofreadSyncVo toSyncVo(XhyArticleProofreadTask task, String processingMessage) {
        ArticleProofreadSyncVo vo = new ArticleProofreadSyncVo();
        vo.setTaskId(task.getId());
        vo.setStatus(task.getStatus());
        if (task.getStatus() != null && task.getStatus() == 2) {
            vo.setItems(parseItems(task.getResultJson()));
            if (vo.getItems().isEmpty()) {
                vo.setMessage(ArticleProofreadTexts.NONE_FOUND);
            }
            return vo;
        }
        vo.setStatus(1);
        vo.setMessage(processingMessage);
        return vo;
    }

    private XhyArticleProofreadTask submitAsync(ProofreadOperator operator, Integer articleId, String html, int triggerType) {
        XhyArticleProofreadTask task = createIfIdle(operator, articleId, triggerType);
        if (task == null) {
            return null;
        }
        try {
            String callbackUrl = proofreader.callbackUrl();
            if (callbackUrl == null) {
                log.warn("审校回调地址未配置，任务只靠轮询 taskId={}", task.getId());
            }
            String jobId = proofreader.submitAsync(html, String.valueOf(task.getId()), callbackUrl);
            if (!taskStore.markProcessing(task.getId(), jobId)) {
                return reloadAsync(task.getId());
            }
            task.setStatus(1);
            task.setVendorJobId(jobId);
            return task;
        } catch (RuntimeException ex) {
            taskStore.fail(task.getId(), safeMessage(ex));
            log.error("审校提交失败 taskId={} error={}", task.getId(), ex.getClass().getSimpleName());
            throw ex instanceof BizException ? ex : new BizException(ArticleProofreadTexts.CALL_FAILED);
        }
    }

    private XhyArticleProofreadTask reloadAsync(Long taskId) {
        XhyArticleProofreadTask current = taskStore.findById(taskId);
        if (current != null && current.getStatus() != null && (current.getStatus() == 1 || current.getStatus() == 2)) {
            return current;
        }
        taskStore.fail(taskId, ArticleProofreadTexts.CALL_FAILED);
        throw new BizException(ArticleProofreadTexts.CALL_FAILED);
    }

    private ArticleProofreadBatchVo submitOwned(ProofreadOperator operator, List<Integer> ids, Map<Integer, XhyArticleBo> articles, Set<Integer> unfinished) {
        int success = 0;
        int fail = 0;
        int emptySkip = 0;
        int processingSkip = 0;
        for (Integer articleId : ids) {
            XhyArticleBo article = articles.get(articleId);
            if (!ownedArticle(operator, article)) {
                continue;
            }
            if (unfinished.contains(articleId)) {
                processingSkip++;
                continue;
            }
            if (noBody(article)) {
                emptySkip++;
                continue;
            }
            String html = COSClientUtils.getContentByUrl(article.getContentUrl());
            if (visibleLength(html) == 0) {
                emptySkip++;
                continue;
            }
            Boolean submitted = submitOne(operator, articleId, html);
            if (submitted == null) {
                processingSkip++;
            } else if (submitted) {
                success++;
            } else {
                fail++;
            }
        }
        if (success == 0 && fail == 0 && processingSkip == 0 && emptySkip == 0) {
            throw new BizException(ArticleProofreadTexts.ARTICLE_MISSING);
        }
        if (success == 0 && fail == 0 && processingSkip == 0) {
            throw new BizException(ArticleProofreadTexts.BATCH_ALL_EMPTY);
        }
        ArticleProofreadBatchVo vo = new ArticleProofreadBatchVo();
        vo.setSuccessCount(success);
        vo.setSkipCount(emptySkip + processingSkip);
        vo.setMessage(batchMessage(success, fail, emptySkip, processingSkip));
        return vo;
    }

    /**
     * @return true 已提交，null 该篇已有未完成任务，false 提交失败
     */
    private Boolean submitOne(ProofreadOperator operator, Integer articleId, String html) {
        try {
            XhyArticleProofreadTask task = submitAsync(operator, articleId, html, 3);
            return task == null ? null : Boolean.TRUE;
        } catch (RuntimeException ex) {
            return Boolean.FALSE;
        }
    }

    /**
     * 插入前再确认没有未完成任务。锁只包住这次检查和插入，不包住方正调用。
     * 连点时后一次拿不到锁，或看到前一次已插入的待提交/处理中任务，就不再提交。
     */
    private XhyArticleProofreadTask createIfIdle(ProofreadOperator operator, Integer articleId, int triggerType) {
        String lockKey = "ARTICLE_PROOFREAD:" + operator.getShId() + ":" + articleId;
        if (!redisUtil.tryLock(lockKey, 10000)) {
            return null;
        }
        try {
            if (!taskStore.listUnfinishedArticleIds(operator.getShId(), Collections.singletonList(articleId)).isEmpty()) {
                return null;
            }
            return taskStore.create(operator.getShId(), articleId, triggerType, operator.getUserId(), operator.getOperatorName());
        } finally {
            redisUtil.del(lockKey);
        }
    }

    private void pollOne(XhyArticleProofreadTask task) {
        try {
            if (StringUtils.isBlank(task.getVendorJobId())) {
                taskStore.advancePoll(task);
                return;
            }
            if (!applyVendorResult(task)) {
                taskStore.advancePoll(task);
            }
        } catch (Exception ex) {
            log.error("审校轮询失败 taskId={} error={}", task.getId(), ex.getClass().getSimpleName());
            taskStore.advancePoll(task);
        }
    }

    /**
     * 向审校服务拉一次结果。仍在处理时不改任务，手动刷新不消耗定时轮询次数。
     */
    private boolean applyVendorResult(XhyArticleProofreadTask task) {
        ProofreadVendorResult result = proofreader.fetchResult(task.getVendorJobId());
        if (result.isFinished()) {
            taskStore.finish(task.getId(), task.getVendorJobId(), JSON.toJSONString(result.getItems()), result.getItems().size(), result.getCharCount());
            return true;
        }
        if (result.isFailed()) {
            taskStore.fail(task.getId(), result.getMessage());
            return true;
        }
        return false;
    }

    private boolean isOpen(XhyArticleProofreadTask task) {
        Integer status = task.getStatus();
        return status != null && (status == 0 || status == 1);
    }

    private void pullOpenTask(XhyArticleProofreadTask task) {
        requireReady();
        if (StringUtils.isBlank(task.getVendorJobId())) {
            return;
        }
        try {
            applyVendorResult(task);
        } catch (RuntimeException ex) {
            log.error("审校主动同步失败 taskId={} error={}", task.getId(), ex.getClass().getSimpleName());
            throw ex instanceof BizException ? ex : new BizException(ArticleProofreadTexts.CALL_FAILED);
        }
    }

    private ArticleProofreadTaskRow toRow(XhyArticleProofreadTask task, ProofreadOperator operator) {
        ArticleProofreadTaskRow row = new ArticleProofreadTaskRow();
        row.setId(task.getId());
        row.setArticleId(task.getArticleId());
        row.setTriggerType(task.getTriggerType());
        row.setStatus(task.getStatus());
        row.setItemCount(task.getItemCount());
        row.setOperatorName(task.getOperatorName());
        row.setCreateTime(task.getCreateTime());
        row.setFailMessage(task.getFailMessage());
        row.setArticleTitle(articleTitle(operator.getShId(), task.getArticleId()));
        return row;
    }

    private ProofreadOperator requireOperator() {
        XhyPrincipal principal = AuthContext.current().requirePrincipal();
        if (principal.getPrincipalType() != PrincipalType.ADMIN.getType()) {
            throw new BizException(ArticleProofreadTexts.NO_AUTH);
        }
        Integer shId = AuthContext.current().requireShId();
        Long userId = principal.getUserId();
        if (userId == null || userId <= 0) {
            throw new BizException(ArticleProofreadTexts.NO_AUTH);
        }
        Boolean opened = adminClient.hasMenu(shId, userId, principal.getAdminBranch(), ArticleProofreadTexts.PARENT_ROUTE, ArticleProofreadTexts.ROUTE);
        if (!Boolean.TRUE.equals(opened)) {
            throw new BizException(ArticleProofreadTexts.NOT_OPEN);
        }
        ProofreadOperator operator = new ProofreadOperator();
        operator.setShId(shId);
        operator.setUserId(userId);
        operator.setAdminBranch(principal.getAdminBranch());
        operator.setOperatorName(operatorName(principal));
        return operator;
    }

    private XhyArticleBo requireArticle(ProofreadOperator operator, Integer articleId) {
        XhyArticleBo article = articleDao.findByIdAndShId(articleId, operator.getShId());
        if (!ownedArticle(operator, article)) {
            throw new BizException(ArticleProofreadTexts.ARTICLE_MISSING);
        }
        return article;
    }

    private boolean ownedArticle(ProofreadOperator operator, XhyArticleBo article) {
        if (article == null || Boolean.TRUE.equals(article.getDeleted())) {
            return false;
        }
        if (!operator.getShId().equals(article.getShId())) {
            return false;
        }
        return operator.getAdminBranch() <= 0 || operator.getAdminBranch() == branchId(article);
    }

    private XhyArticleProofreadTask requireTask(ProofreadOperator operator, Long taskId) {
        XhyArticleProofreadTask task = taskId == null ? null : taskStore.findById(taskId);
        if (task == null || !operator.getShId().equals(task.getShId())) {
            throw new BizException(ArticleProofreadTexts.NO_DATA);
        }
        if (operator.getAdminBranch() > 0 && !ownedArticle(operator, articleDao.findByIdAndShId(task.getArticleId(), operator.getShId()))) {
            throw new BizException(ArticleProofreadTexts.NO_DATA);
        }
        return task;
    }

    private void assertIdle(Integer shId, Integer articleId) {
        if (!taskStore.listUnfinishedArticleIds(shId, Collections.singletonList(articleId)).isEmpty()) {
            throw new BizException(ArticleProofreadTexts.PROCESSING);
        }
    }

    private void requireReady() {
        if (!proofreader.ready()) {
            throw new BizException(ArticleProofreadTexts.NOT_CONFIGURED);
        }
    }

    private Map<Integer, XhyArticleBo> loadArticles(Integer shId, List<Integer> ids) {
        List<XhyArticleBo> articles = articleDao.getByIdsWithOrderBy(shId, ids);
        Map<Integer, XhyArticleBo> map = new LinkedHashMap<>();
        if (articles == null) {
            return map;
        }
        for (XhyArticleBo article : articles) {
            map.put(article.getId(), article);
        }
        return map;
    }

    private List<Integer> distinctIds(List<Integer> articleIds) {
        LinkedHashSet<Integer> ids = new LinkedHashSet<>();
        if (articleIds != null) {
            for (Integer articleId : articleIds) {
                if (articleId != null) {
                    ids.add(articleId);
                }
            }
        }
        return new ArrayList<>(ids);
    }

    private ArticleProofreadTaskQuery normalizeQuery(ProofreadOperator operator, ArticleProofreadTaskQuery query) {
        ArticleProofreadTaskQuery safe = query == null ? new ArticleProofreadTaskQuery() : query;
        safe.setShId(operator.getShId());
        safe.setBranchId(operator.getAdminBranch() > 0 ? operator.getAdminBranch() : null);
        safe.setTitle(StringUtils.trimToNull(safe.getTitle()));
        int page = safe.getPage() == null || safe.getPage() < 1 ? 1 : safe.getPage();
        int size = safe.getSize() == null || safe.getSize() < 1 ? 10 : Math.min(safe.getSize(), 50);
        safe.setPage(page);
        safe.setSize(size);
        return safe;
    }

    private String articleTitle(Integer shId, Integer articleId) {
        XhyArticleBo article = articleDao.findByIdAndShId(articleId, shId);
        if (article == null || StringUtils.isBlank(article.getTitle())) {
            return ArticleProofreadTexts.ARTICLE_DELETED;
        }
        return article.getTitle();
    }

    private List<ArticleProofreadItemVo> parseItems(String resultJson) {
        if (StringUtils.isBlank(resultJson)) {
            return new ArrayList<>();
        }
        List<ArticleProofreadItemVo> items = JSON.parseArray(resultJson, ArticleProofreadItemVo.class);
        return items == null ? new ArrayList<>() : items;
    }

    private JSONObject parseCallback(String body) {
        try {
            JSONObject root = JSON.parseObject(body);
            if (root == null) {
                throw new BizException(ArticleProofreadTexts.CALL_FAILED);
            }
            return root;
        } catch (BizException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new BizException(ArticleProofreadTexts.CALL_FAILED);
        }
    }

    private JSONObject callbackData(JSONObject root) {
        JSONObject data = root.getJSONObject("data");
        if (data != null) {
            return data;
        }
        return root.getString("jobId") == null ? null : root;
    }

    private boolean noBody(XhyArticleBo article) {
        Integer type = article.getResourceType();
        return type != null && (type == 0 || type == 1 || type == 2 || type == 4);
    }

    private int visibleLength(String html) {
        if (html == null) {
            return 0;
        }
        String text = HtmlUtil.unescape(HtmlUtil.cleanHtmlTag(html)).replace(' ', ' ');
        return text.trim().isEmpty() ? 0 : text.length();
    }

    private int branchId(XhyArticleBo article) {
        return article.getBranchId() == null ? 0 : article.getBranchId();
    }

    private String operatorName(XhyPrincipal principal) {
        String name = StringUtils.isBlank(principal.getUsername()) ? "管理员" : principal.getUsername().trim();
        return name.length() > 50 ? name.substring(0, 50) : name;
    }

    private String safeMessage(RuntimeException ex) {
        if (ex instanceof BizException && StringUtils.isNotBlank(ex.getMessage())) {
            return ArticleProofreadTaskStore.clip(ex.getMessage());
        }
        return ArticleProofreadTexts.CALL_FAILED;
    }

    private String batchMessage(int success, int fail, int emptySkip, int processingSkip) {
        List<String> parts = new ArrayList<>();
        if (success > 0) {
            parts.add("已提交 " + success + " 篇");
        }
        if (emptySkip > 0) {
            parts.add("已跳过 " + emptySkip + " 篇无正文文章");
        }
        if (processingSkip > 0) {
            parts.add("已跳过 " + processingSkip + " 篇正在审校的文章");
        }
        if (fail > 0) {
            parts.add(fail + " 篇审校提交失败");
        }
        return String.join("，", parts);
    }
}
