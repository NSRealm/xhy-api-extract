package com.es.service.es;

import com.es.entity.es.infoSet.EsInfoSet;
import com.es.entity.es.infoSet.EsInfoSetRepository;
import com.shy.common.vo.EsInfoSetResultVo;
import com.shy.common.vo.FieldSearchVo;
import org.apache.lucene.search.join.ScoreMode;
import org.elasticsearch.index.query.BoolQueryBuilder;
import org.elasticsearch.index.query.QueryBuilders;
import org.elasticsearch.search.sort.FieldSortBuilder;
import org.elasticsearch.search.sort.NestedSortBuilder;
import org.elasticsearch.search.sort.SortBuilders;
import org.elasticsearch.search.sort.SortOrder;
import org.springframework.data.domain.Pageable;
import org.springframework.data.elasticsearch.core.SearchHit;
import org.springframework.data.elasticsearch.core.SearchPage;
import org.springframework.stereotype.Service;
import javax.annotation.Resource;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class EsInfoSetService {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(EsInfoSetService.class);
    @Resource
    private EsInfoSetRepository esInfoSetRepository;

    public void batchSave(List<EsInfoSet> items) {
        esInfoSetRepository.saveAll(items);
    }

    public void delete(Long id) {
        esInfoSetRepository.deleteById(id);
    }

    public EsInfoSetResultVo searchByCondition(Integer shId, List<FieldSearchVo> conditions, Integer infoId, Pageable page, Long sortFieldId) {
        BoolQueryBuilder query = QueryBuilders.boolQuery().must(QueryBuilders.termQuery("shId", shId)).must(QueryBuilders.termQuery("infoId", infoId));
        for (FieldSearchVo condition : conditions) {
            if (condition.isCanVague()) {
                query.must(QueryBuilders.nestedQuery("infoResults", QueryBuilders.boolQuery().must(QueryBuilders.termQuery("infoResults.fieldKey", condition.getFieldKey())).must(QueryBuilders.matchPhraseQuery("infoResults.fieldValueText", condition.getFieldValue())), ScoreMode.None));
            } else {
                query.must(QueryBuilders.nestedQuery("infoResults", QueryBuilders.boolQuery().must(QueryBuilders.termQuery("infoResults.fieldKey", condition.getFieldKey())).must(QueryBuilders.termQuery("infoResults.fieldValue", condition.getFieldValue())), ScoreMode.None));
            }
        }
        SearchPage<EsInfoSet> result;
        String[] fields = new String[] {"id"};
        if (sortFieldId > 0) {
            // 按指定 fieldKey 的 fieldValueNum 数值升序排序（非数字或缺失排到最后）
            NestedSortBuilder nestedSort = new NestedSortBuilder("infoResults").setFilter(QueryBuilders.termQuery("infoResults.fieldKey.keyword", String.valueOf(sortFieldId)));
            FieldSortBuilder sortBuilder = SortBuilders.fieldSort("infoResults.fieldValueNum").setNestedSort(nestedSort).order(SortOrder.ASC).missing("_last");
            result = esInfoSetRepository.searchPageWithSort(query, page, sortBuilder, fields);
        } else {
            result = esInfoSetRepository.searchPage(query, page, fields);
        }
        log.info(query.toString());
        if (result != null) {
            EsInfoSetResultVo resultVo = new EsInfoSetResultVo();
            List<EsInfoSet> list = result.getContent().stream().map(SearchHit::getContent).collect(Collectors.toList());
            List<Long> ids = list.stream().map(EsInfoSet::getId).collect(Collectors.toList());
            resultVo.setIds(ids);
            resultVo.setTotalCount(result.getTotalElements());
            return resultVo;
        }
        return null;
    }
}
