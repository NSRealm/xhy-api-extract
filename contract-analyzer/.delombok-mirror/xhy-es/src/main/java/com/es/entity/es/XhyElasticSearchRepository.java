package com.es.entity.es;

import org.elasticsearch.index.query.QueryBuilder;
import org.elasticsearch.search.sort.SortBuilder;
import org.springframework.data.domain.Pageable;
import org.springframework.data.elasticsearch.core.SearchPage;
import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;
import org.springframework.data.repository.NoRepositoryBean;

@NoRepositoryBean
public interface XhyElasticSearchRepository<T, ID> extends ElasticsearchRepository<T, ID> {

    SearchPage<T> searchPage(QueryBuilder queryBuilder, Pageable pageable, String... fields);

    SearchPage<T> searchPageWithSort(QueryBuilder query, Pageable pageable, SortBuilder sortBuilder, String... fields);
}
