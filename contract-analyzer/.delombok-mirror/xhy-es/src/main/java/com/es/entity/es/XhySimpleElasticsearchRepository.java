package com.es.entity.es;

import org.elasticsearch.index.query.QueryBuilder;
import org.elasticsearch.search.sort.SortBuilder;
import org.springframework.data.domain.Pageable;
import org.springframework.data.elasticsearch.core.ElasticsearchOperations;
import org.springframework.data.elasticsearch.core.SearchHitSupport;
import org.springframework.data.elasticsearch.core.SearchHits;
import org.springframework.data.elasticsearch.core.SearchPage;
import org.springframework.data.elasticsearch.core.mapping.IndexCoordinates;
import org.springframework.data.elasticsearch.core.query.FetchSourceFilter;
import org.springframework.data.elasticsearch.core.query.NativeSearchQuery;
import org.springframework.data.elasticsearch.core.query.NativeSearchQueryBuilder;
import org.springframework.data.elasticsearch.repository.support.ElasticsearchEntityInformation;
import org.springframework.data.elasticsearch.repository.support.SimpleElasticsearchRepository;

public class XhySimpleElasticsearchRepository<T, ID> extends SimpleElasticsearchRepository<T, ID> implements XhyElasticSearchRepository<T, ID> {

    public XhySimpleElasticsearchRepository(ElasticsearchEntityInformation<T, ID> metadata, ElasticsearchOperations operations) {
        super(metadata, operations);
    }

    @Override
    public SearchPage<T> searchPage(QueryBuilder query, Pageable pageable, String... fields) {
        NativeSearchQuery searchQuery = (new NativeSearchQueryBuilder()).withQuery(query).withPageable(pageable)
                .withSourceFilter(new FetchSourceFilter(fields, null)).build();
        SearchHits<T> searchHits = this.execute((operations) -> operations.search(searchQuery, this.entityClass, this.getIndexCoordinates()));
        return searchHits == null ? null : SearchHitSupport.searchPageFor(searchHits, searchQuery.getPageable());
    }

    @Override
    public SearchPage<T> searchPageWithSort(QueryBuilder query, Pageable pageable, SortBuilder sortBuilder, String... fields) {
        NativeSearchQuery searchQuery = (new NativeSearchQueryBuilder()).withQuery(query).withPageable(pageable).withSorts(sortBuilder)
                .withSourceFilter(new FetchSourceFilter(fields, null)).build();
        SearchHits<T> searchHits = this.execute((operations) -> operations.search(searchQuery, this.entityClass, this.getIndexCoordinates()));
        return searchHits == null ? null : SearchHitSupport.searchPageFor(searchHits, searchQuery.getPageable());
    }

    private IndexCoordinates getIndexCoordinates() {
        return this.operations.getIndexCoordinatesFor(this.entityClass);
    }
}
