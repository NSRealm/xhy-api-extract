package com.shy.db.process.metadata;

import cn.hutool.core.collection.CollUtil;
import com.shy.common.client.InfoClient;
import com.shy.common.bo.ArticleBo;
import com.shy.common.dto.ProcessApplyDigest;
import com.shy.common.dto.ProcessDetail;
import com.shy.common.process.enums.ProcessTypeEnum;
import com.shy.common.util.CommonUtil;
import com.shy.db.entity.XhyProcess;
import com.shy.db.process.pipeline.meta.ProcessMetadataProvider;

import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;

/**
 * 文章审核元数据。
 *
 * @author lxl
 * @since 2026-06-17
 */
@Component
public class ArticleAuditMetadataProvider implements ProcessMetadataProvider {

    @Resource
    private InfoClient infoClient;

    @Override
    public int processType() {
        return ProcessTypeEnum.ARTICLE_AUDIT.getType();
    }

    @Override
    public Map<Long, String> getApplySubject(Integer shId, List<Long> subjectIds) {
        return infoClient.getApplySubject(shId, subjectIds);
    }

    @Override
    public void fillApplyDigest(XhyProcess process, ProcessDetail detail) {
        ArticleBo articleBo = infoClient.getArticleById(process.getSubjectId().intValue());
        if (articleBo == null) {
            return;
        }
        ProcessApplyDigest d = detail.getApplyDigest();
        d.putExtra("标题", articleBo.getTitle());
        d.putExtra("内容", articleBo.getContentUrl());
    }

    @Override
    public List<Long> searchApplySubject(Integer shId, String applySubject) {
        if (CommonUtil.isBlank(applySubject)) {
            return java.util.Collections.emptyList();
        }
        return infoClient.searchTitle4Process(shId, applySubject);
    }

    @Override
    public String getMsgTitle(int auditStatus) {
        return auditStatus == 1
                ? "您的文章已经通过审核，请进入小程序查看详情。"
                : "您的文章未通过审核，请进入小程序查看详情。";
    }
}
