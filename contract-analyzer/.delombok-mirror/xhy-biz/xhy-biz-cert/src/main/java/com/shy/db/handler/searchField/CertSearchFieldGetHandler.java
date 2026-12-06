package com.shy.db.handler.searchField;

import com.shy.common.bo.FieldSearchConditionBo;
import com.shy.common.enums.SubjectEnum;
import com.shy.db.spi.handler.SearchFieldGetHandler;
import com.shy.common.vo.SearchFieldVo;
import com.shy.db.entity.ZpCert;
import com.shy.db.service.CertService;
import com.shy.db.service.FormService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

/**
 * @author lxl
 * @Description
 * @createTime 2026年05月12日 18:21:00
 */
@Component
public class CertSearchFieldGetHandler implements SearchFieldGetHandler {
    @Autowired
    private CertService certService;

    @Override
    public List<SearchFieldVo> getSearchField(Integer shId, Long subjectId, Integer subjectType) {
        return certService.getSearchFields(shId, subjectId.intValue(), subjectType);
    }

    @Override
    public List<FieldSearchConditionBo> getConditions(Integer shId, Long subjectId, List<FieldSearchConditionBo> conditionList) {
        // 本 handler 只服务证书模板查询（subjectTypes 仅 CERT），官网与小程序取查询条件都会到这里：
        // 协会关闭「开启查询」后不再下发条件，两端据此提示「该证书暂不支持查询」，
        // 避免渲染出可填却查不到的表单（分类查询走 CertClassificationSearchFieldGetHandler，不受影响）
        certService.checkCertQueryable(shId, subjectId.intValue());
        return conditionList;
    }

    @Override
    public List<Object> getEnableSearchList(Integer shId, List<Long> subjectIds) {
        Map<Integer, ZpCert> certMap = certService.getCertByIds(subjectIds.stream().map(Long::intValue).collect(Collectors.toList()));
        // 可查模板 = 配过查询字段（subjectIds 来源）且「开启查询」打开：关闭的模板不出现在查询入口
        return certMap.values().stream()
                .filter(cert -> Boolean.TRUE.equals(cert.getSearchShow()))
                .map(cert -> (Object) cert)
                .collect(Collectors.toList());
    }


    @Override
    public List<SubjectEnum> subjectTypes() {
        return Collections.singletonList(SubjectEnum.CERT);
    }
}
