package com.es.entity.es.infoSet;

import com.es.entity.es.XhyElasticSearchRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface EsInfoSetRepository extends XhyElasticSearchRepository<EsInfoSet, Long> {

}
