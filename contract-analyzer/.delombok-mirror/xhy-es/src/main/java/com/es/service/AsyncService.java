package com.es.service;

import cn.hutool.http.HttpRequest;
import com.es.config.shardRule.TenantContext;
import com.es.entity.es.article.EsArticle;
import com.es.entity.es.infoSet.EsInfoSet;
import com.es.entity.es.infoSet.EsInfoSetResult;
import com.es.entity.es.member.EsMember;
import com.es.entity.es.member.EsMemberField;
import com.es.service.es.EsArticleService;
import com.es.service.es.EsInfoSetService;
import com.es.service.es.EsMemberService;
import com.shy.common.bo.ArticleBo;
import com.shy.common.bo.FormAnswerItem;
import com.shy.common.bo.FormFieldBo;
import com.shy.common.bo.InfoSetBo;
import com.shy.common.enums.ArticleTypeEnum;
import com.shy.common.enums.FormFieldTypeEnum;
import com.shy.common.util.ArticleContentUtil;
import com.shy.common.util.CommonUtil;
import com.shy.common.util.FormAnswerUtils;
import com.shy.common.util.HttpTimeout;
import com.shy.common.vo.MemberListItem;
import org.apache.commons.lang3.StringUtils;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import javax.annotation.Resource;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.CompletableFuture;

@Service
public class AsyncService {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(AsyncService.class);
    @Resource
    private EsArticleService esArticleService;
    @Resource
    private EsInfoSetService esInfoSetService;
    @Resource
    private EsMemberService esMemberService;

    public Integer batchAddArticle(List<ArticleBo> articles) {
        List<EsArticle> esArticles = new ArrayList<>();
        for (ArticleBo item : articles) {
            if (!item.getDeleted()) {
                EsArticle esArticle = generateArticleVo(item);
                if (esArticle != null) {
                    esArticles.add(esArticle);
                }
            } else {
                //删除es文件
                try {
                    log.info("===========删除文章ID：" + item.getId());
                    esArticleService.deleteArticle(item.getId().longValue());
                } catch (Exception e) {
                    log.error("====删除文章报错" + e.getMessage());
                }
            }
        }
        if (!esArticles.isEmpty()) {
            esArticleService.batchSaveArticle(esArticles);
        }
        return 1;
    }

    public EsArticle generateArticleVo(ArticleBo article) {
        EsArticle articleVo = new EsArticle();
        articleVo.setId(article.getId());
        articleVo.setShId(article.getShId());
        articleVo.setType("article");
        articleVo.setVisible(article.getVisible());
        articleVo.setTitle(article.getTitle());
        articleVo.setCreateTime(article.getCreateTime());
        articleVo.setUpdateTime(article.getUpdateTime());
        articleVo.setInsertTime(new Date());
        String content = ArticleContentUtil.getFullContent(article.getContentUrl(), article.getShId(), article.getId(), ArticleTypeEnum.ARTICLE, article.getUpdateTime());
        if (StringUtils.isBlank(content) && StringUtils.isNotBlank(article.getRemoteUrl())) {
            try {
                // 外链抓正文必须带超时（原 HttpUtil.downloadString 无超时，外链不响应会把 ES 同步线程挂死）
                content = HttpRequest.get(article.getRemoteUrl()).timeout(HttpTimeout.FILE_MS).charset(StandardCharsets.UTF_8).execute().body();
            } catch (Exception e) {
                log.error("=====通过外链未获取到文章内容，id：{}，外链地址：{}", article.getId(), article.getRemoteUrl());
            }
        }
        //单篇文章不要超过5M，否则截取
        final int MAX_CHAR = 1500000;
        if (content.length() > MAX_CHAR) {
            content = content.substring(0, MAX_CHAR);
        }
        articleVo.setContent(content);
        return CommonUtil.isBlank(content) && StringUtils.isBlank(article.getTitle()) ? null : articleVo;
    }

    @Async("esSyncExecutor")
    public CompletableFuture<Long> batchAddInfoSet(Integer shId, List<InfoSetBo> infoSets) {
        TenantContext.setCurrentShId(shId);
        boolean isSuccess = false;
        try {
            List<EsInfoSet> esItems = new ArrayList<>();
            for (InfoSetBo item : infoSets) {
                if (!item.getDeleted()) {
                    EsInfoSet infoSet = new EsInfoSet();
                    infoSet.setId(item.getId());
                    infoSet.setInfoId(item.getInfoId());
                    infoSet.setShId(item.getShId());
                    infoSet.setCreateTime(item.getCreateTime());
                    infoSet.setUpdateTime(item.getUpdateTime());
                    List<EsInfoSetResult> infoResults = new ArrayList<>();
                    for (String key : item.getInfoResult().keySet()) {
                        EsInfoSetResult infoSetResult = new EsInfoSetResult();
                        infoSetResult.setFieldKey(key);
                        infoSetResult.setFieldValueText(item.getInfoResult().get(key));
                        infoSetResult.setFieldValue(infoSetResult.getFieldValueText());
                        infoSetResult.setFieldValueNum(EsInfoSetResult.toFieldValueNum(infoSetResult.getFieldValue()));
                        infoResults.add(infoSetResult);
                    }
                    infoSet.setInfoResults(infoResults);
                    esItems.add(infoSet);
                } else {
                    //删除es文件
                    try {
                        log.info("===========删除文章ID：" + item.getId());
                        esInfoSetService.delete(item.getId());
                    } catch (Exception e) {
                        log.error("====删除文章报错" + e.getMessage());
                    }
                }
            }
            if (!esItems.isEmpty()) {
                esInfoSetService.batchSave(esItems);
            }
            isSuccess = true;
        } catch (Exception e) {
            log.error("batchAddInfoSet error:", e);
        } finally {
            TenantContext.clear();
        }
        return isSuccess ? CompletableFuture.completedFuture(1L) : null;
    }

    /**
     * 将表单答案转换为ES会员实体
     * @param memberId 会员ID
     * @param shId 商会ID
     * @param fieldBos 页面字段配置
     * @param allAnsMap 会员答案映射
     * @return ES会员实体
     */
    public EsMember convertToEsMember(Long memberId, Integer shId, List<FormFieldBo> fieldBos, Map<Long, List<FormAnswerItem>> allAnsMap) {
        if (memberId == null || shId == null) {
            return null;
        }
        // 构建搜索内容和表单字段
        List<EsMemberField> formFields = new ArrayList<>();
        Set<String> fieldNames = new HashSet<>();
        // 遍历页面字段配置
        for (FormFieldBo field : fieldBos) {
            if (FormFieldTypeEnum.needHyperlink(field.getParamType()) || field.getParamType().equals(FormFieldTypeEnum.FULL_INPUT.getCode())) {
                continue;
            }
            List<FormAnswerItem> answerItems = allAnsMap.get(field.getId());
            String answer = FormAnswerUtils.getLineSeparatorAnswer(answerItems);
            if (!answer.isEmpty() && fieldNames.add(field.getFieldName())) {
                // 添加到表单字段
                EsMemberField esField = EsMemberField.builder().fieldName(field.getFieldName()).value(answer).build();
                formFields.add(esField);
            }
        }
        // 构建ES会员实体
        return EsMember.builder().id(memberId).shId(shId).formFields(formFields).build();
    }

    /**
     * 批量同步会员数据到ES
     *
     * @param shId           商会ID
     * @param memberDataList 会员数据列表
     * @return
     */
    @Async("esSyncExecutor")
    public CompletableFuture<Integer> batchSyncMembersToEs(Integer shId, List<FormFieldBo> fieldBos, List<MemberListItem> memberDataList) {
        if (CommonUtil.collectionIsNull(memberDataList)) {
            return CompletableFuture.completedFuture(0);
        }
        List<EsMember> esMembers = new ArrayList<>();
        for (MemberListItem memberData : memberDataList) {
            if (!memberData.getDeleted()) {
                try {
                    EsMember esMember = convertToEsMember(memberData.getMemberId(), shId, fieldBos, memberData.getFieldAnswers());
                    if (esMember != null) {
                        esMembers.add(esMember);
                    }
                } catch (Exception e) {
                    log.error("转换会员数据失败，memberId: {}", memberData.getMemberId(), e);
                }
            } else {
                esMemberService.delete(memberData.getMemberId());
            }
        }
        if (!esMembers.isEmpty()) {
            // 调用异步服务批量保存到ES
            esMemberService.batchSave(esMembers);
        }
        return CompletableFuture.completedFuture(1);
    }
}
