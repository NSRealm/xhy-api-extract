package com.shy.db.spi.no;

/**
 * 编号规则变量片段解析主体表单 id（证书模板、从业类型等），由 xhy-db 聚合层实现。
 */
public interface NoRuleSubjectFormSpi {

    Long getSubjectFormId(Integer shId, Integer noRuleType, Long subjectId);
}
