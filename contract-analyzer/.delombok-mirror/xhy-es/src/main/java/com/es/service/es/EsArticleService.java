package com.es.service.es;

import com.es.entity.es.article.EsArticle;
import com.es.entity.es.article.EsArticleRepository;
import com.google.common.collect.Lists;
import org.elasticsearch.index.query.BoolQueryBuilder;
import org.elasticsearch.index.query.QueryBuilder;
import org.elasticsearch.index.query.QueryBuilders;
import org.springframework.data.domain.Pageable;
import org.springframework.data.elasticsearch.core.SearchHit;
import org.springframework.data.elasticsearch.core.SearchPage;
import org.springframework.stereotype.Service;
import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class EsArticleService {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(EsArticleService.class);
    @Resource
    private EsArticleRepository articleRepository;

    public void batchSaveArticle(List<EsArticle> articles) {
        articleRepository.saveAll(articles);
    }

    public void deleteArticle(Long id) {
        articleRepository.deleteById(id);
    }

    public Map<String, Object> findByContent(Integer shId, String param, Pageable page) {
        QueryBuilder query = QueryBuilders.boolQuery().must(QueryBuilders.termQuery("shId", shId)).must(QueryBuilders.boolQuery().should(QueryBuilders.matchPhraseQuery("content", param)).should(QueryBuilders.matchPhraseQuery("title", param)));
        String[] fields = new String[] {"id", "shId", "title", "type", "visible", "createTime", "updateTime"};
        SearchPage<EsArticle> articlePage = articleRepository.searchPage(query, page, fields);
        Map<String, Object> map = new HashMap<>();
        if (articlePage != null) {
            List<EsArticle> list = articlePage.getContent().stream().map(SearchHit::getContent).collect(Collectors.toList());
            map.put("list", list);
            map.put("total", articlePage.getTotalPages());
        }
        return map;
    }

    public List<Integer> searchArticleByEs(Integer shId, String keyword, Integer requestType) {
        BoolQueryBuilder query = QueryBuilders.boolQuery().must(QueryBuilders.termQuery("shId", shId)).must(QueryBuilders.boolQuery().should(QueryBuilders.matchPhraseQuery("content", keyword)).should(QueryBuilders.matchPhraseQuery("title", keyword)));
        if (requestType != null) {
            if (requestType == 1) {
                query.must(QueryBuilders.termsQuery("visible", Lists.newArrayList(2, 3)));
            } else if (requestType == 2) {
                query.must(QueryBuilders.termsQuery("visible", Lists.newArrayList(1, 3)));
            }
        }
        long start = System.currentTimeMillis();
        String[] fields = new String[] {"id"};
        SearchPage<EsArticle> articlePage = articleRepository.searchPage(query, Pageable.ofSize(100), fields);
        List<Integer> result = new ArrayList<>();
        if (articlePage != null) {
            List<EsArticle> list = articlePage.getContent().stream().map(SearchHit::getContent).collect(Collectors.toList());
            result = list.stream().map(EsArticle::getId).collect(Collectors.toList());
        }
        long end = System.currentTimeMillis();
        log.info("searchArticleByEs,keyword: {}, time: {}ms", keyword, end - start);
        return result;
    }
}
