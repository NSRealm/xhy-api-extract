package com.info.service;

import com.info.entity.dto.ArticleProofreadTaskQuery;
import com.info.entity.vo.ArticleProofreadBatchVo;
import com.info.entity.vo.ArticleProofreadDetailVo;
import com.info.entity.vo.ArticleProofreadSyncVo;
import com.info.entity.vo.ArticleProofreadTaskRow;

import java.util.List;
import java.util.Map;

public interface ArticleProofreadService {

    ArticleProofreadSyncVo submitFromEditor(Integer articleId, String html);

    ArticleProofreadBatchVo submitBatch(List<Integer> articleIds);

    Map<String, Object> taskPage(ArticleProofreadTaskQuery query);

    ArticleProofreadDetailVo taskDetail(Long taskId);

    ArticleProofreadTaskRow syncTask(Long taskId);

    void acceptCallback(String body);

    void pollDue();
}
