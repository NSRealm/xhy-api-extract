package com.shy.db.dao;

import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.entity.XhyAiAgentConfig;
import com.shy.db.vo.AiAgentListVo;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * AI 智能体租户配置 Mapper（tk.mybatis 通用 Mapper；列表联表查询走 XML）
 */
public interface XhyAiAgentConfigMapper extends CustomerMapper<XhyAiAgentConfig> {

    /**
     * 超管列表：配置表联商会名，名称模糊过滤，分页由 PageHelper 完成
     */
    List<AiAgentListVo> selectAgentConfigList(@Param("name") String name);
}
