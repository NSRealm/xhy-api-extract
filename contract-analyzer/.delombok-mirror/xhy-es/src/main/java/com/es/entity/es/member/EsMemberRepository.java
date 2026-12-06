package com.es.entity.es.member;

import com.es.entity.es.XhyElasticSearchRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface EsMemberRepository extends XhyElasticSearchRepository<EsMember, Long> {

}
