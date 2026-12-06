package com.es.entity.es.article;

import com.es.entity.es.XhyElasticSearchRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface EsArticleRepository extends XhyElasticSearchRepository<EsArticle, Long> {

}
