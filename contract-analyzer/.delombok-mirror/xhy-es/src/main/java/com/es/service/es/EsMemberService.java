package com.es.service.es;

import com.es.entity.es.member.EsMember;
import com.es.entity.es.member.EsMemberRepository;
import com.shy.common.dto.MemberSearchResult;
import org.apache.lucene.search.join.ScoreMode;
import org.elasticsearch.index.query.QueryBuilder;
import org.elasticsearch.index.query.QueryBuilders;
import org.elasticsearch.search.fetch.subphase.highlight.HighlightBuilder;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Pageable;
import org.springframework.data.elasticsearch.core.ElasticsearchOperations;
import org.springframework.data.elasticsearch.core.SearchHits;
import org.springframework.data.elasticsearch.core.query.NativeSearchQuery;
import org.springframework.data.elasticsearch.core.query.NativeSearchQueryBuilder;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.stream.Collectors;

/**
 * ES会员服务实现类
 */
@Service
public class EsMemberService {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(EsMemberService.class);
    @Autowired
    private EsMemberRepository esMemberRepository;
    @Autowired
    private ElasticsearchOperations elasticsearchOperations;

    public void delete(Long memberId) {
        esMemberRepository.deleteById(memberId);
    }

    public MemberSearchResult search(Integer shId, String keyword, Pageable pageable) {
        QueryBuilder query = QueryBuilders.boolQuery().must(QueryBuilders.termQuery("shId", shId)).must(QueryBuilders.boolQuery().should(QueryBuilders.nestedQuery("formFields", QueryBuilders.matchQuery("formFields.value", keyword), ScoreMode.Avg)));
        // 构建高亮
        HighlightBuilder highlightBuilder = new HighlightBuilder().preTags("<mark>").postTags("</mark>").requireFieldMatch(false);
        HighlightBuilder.Field valueField = new HighlightBuilder.Field("formFields.value");
        highlightBuilder.field(valueField);
        NativeSearchQuery searchQuery = new NativeSearchQueryBuilder().withQuery(query).withPageable(pageable).withHighlightBuilder(highlightBuilder).build();
        SearchHits<EsMember> searchHits = elasticsearchOperations.search(searchQuery, EsMember.class);
        MemberSearchResult memberSearchResult = new MemberSearchResult();
        memberSearchResult.setTotal(searchHits.getTotalHits());
        List<MemberSearchResult.MemberSearchResultItem> itemList = 
        // 从高亮中获取命中的片段
        // 如果有对应高亮片段，用高亮片段替换值，方便前端直接渲染
        searchHits.getSearchHits().stream().map(hit -> {
            EsMember e = hit.getContent();
            MemberSearchResult.MemberSearchResultItem listItem = new MemberSearchResult.MemberSearchResultItem();
            BeanUtils.copyProperties(e, listItem);
            List<String> hl = hit.getHighlightFields().get("formFields.value");
            List<MemberSearchResult.FieldAnswer> matched = e.getFormFields().stream().filter(f -> matchByHighlightFragments(f.getValue(), hl)).map(f -> {
                MemberSearchResult.FieldAnswer answer = new MemberSearchResult.FieldAnswer();
                answer.setFieldName(f.getFieldName());
                String highlighted = pickHighlightForValue(f.getValue(), hl);
                answer.setValue(highlighted != null ? highlighted : f.getValue());
                return answer;
            }).collect(Collectors.toList());
            listItem.setFormFields(matched);
            return listItem;
        }).collect(Collectors.toList());
        memberSearchResult.setMembers(itemList);
        return memberSearchResult;
    }

    private boolean matchByHighlightFragments(String value, List<String> fragments) {
        if (value == null || fragments == null || fragments.isEmpty()) {
            return false;
        }
        for (String frag : fragments) {
            String raw = frag == null ? null : frag.replaceAll("<(?!/?mark)[^>]*>", "").replace("<mark>", "").replace("</mark>", "");
            if (raw != null && !raw.isEmpty() && value.contains(raw)) {
                return true;
            }
        }
        return false;
    }

    private String pickHighlightForValue(String value, List<String> fragments) {
        if (value == null || fragments == null || fragments.isEmpty()) {
            return null;
        }
        for (String frag : fragments) {
            String raw = frag == null ? null : frag.replaceAll("<(?!/?mark)[^>]*>", "").replace("<mark>", "").replace("</mark>", "");
            if (raw != null && !raw.isEmpty() && value.contains(raw)) {
                return frag;
            }
        }
        return null;
    }

    public void batchSave(List<EsMember> members) {
        esMemberRepository.saveAll(members);
    }
}
