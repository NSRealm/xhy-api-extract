package com.shy.db.dao;

import com.shy.db.bo.DocumentSealUsageBo;
import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.entity.XhyOfficialDocumentTemplate;
import com.shy.db.vo.DocumentTemplateVo;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface XhyOfficialDocumentTemplateMapper extends CustomerMapper<XhyOfficialDocumentTemplate> {

    /** 模板列表（发文配置页 / 新建页下拉） */
    List<DocumentTemplateVo> selectTemplateList(@Param("shId") Integer shId);

    /**
     * 锁定读模板行（FOR UPDATE）：删模板与提交必须串行，
     * 普通查询是 MVCC 一致性读，看不到对方未提交的改动、也不被对方行锁阻塞，挡不住并发。
     */
    XhyOfficialDocumentTemplate selectForUpdate(@Param("shId") Integer shId, @Param("id") Long id);

    /**
     * 按印章分组统计模板引用数：印章列表要一次给出「被几个模板使用」，
     * 逐个印章查库就是循环内查库（硬规则禁止），所以分组一次取回。
     */
    List<DocumentSealUsageBo> countUsedSealIds(@Param("shId") Integer shId);
}
