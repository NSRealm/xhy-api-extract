package com.info.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.info.entity.dto.ArticleProofreadTaskQuery;
import com.info.entity.po.XhyArticleProofreadTask;
import com.info.entity.vo.ArticleProofreadTaskRow;
import org.apache.ibatis.annotations.Param;

public interface XhyArticleProofreadTaskMapper extends BaseMapper<XhyArticleProofreadTask> {

    IPage<ArticleProofreadTaskRow> selectTaskPage(Page<ArticleProofreadTaskRow> page,
                                                   @Param("query") ArticleProofreadTaskQuery query);
}
