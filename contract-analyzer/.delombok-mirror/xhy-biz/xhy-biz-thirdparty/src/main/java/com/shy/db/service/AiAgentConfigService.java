package com.shy.db.service;

import com.github.pagehelper.PageInfo;
import com.shy.db.entity.XhyAiAgentConfig;
import com.shy.db.vo.AiAgentListVo;

import java.util.Map;

/**
 * AI 智能体租户配置服务：按商会维护展示三件套（名字/头像/欢迎语）与上下线开关。
 */
public interface AiAgentConfigService {

    /**
     * 按商会查询配置（deleted=0）；无记录返回 null（调用方走平台默认值）
     */
    XhyAiAgentConfig getByShId(Integer shId);

    /**
     * 保存/更新配置：同商会已有记录则更新展示三件套，否则插入新记录
     */
    void save(Integer shId, String agentName, String avatar, String welcomeMessage);

    /**
     * 上下线校验：无配置或 online=false 抛 ValidateException（C 端对话/悬浮球拦截用）
     */
    void assertOnline(Integer shId);

    /**
     * 切换上下线
     */
    void toggleOnline(Integer shId, boolean online);

    /**
     * 悬浮球轻量数据：online/expired/botName/avatar（字段名与 mina 悬浮球消费契约一致；
     * agentConfig 无到期概念，expired 恒为 false；未开通返回 null）
     */
    Map<String, Object> floatInfo(Integer shId);

    /**
     * 超管列表：分页查询配置记录（联表商会名，商会名模糊搜索），返回 PageInfo<AiAgentListVo>
     */
    com.github.pagehelper.PageInfo<AiAgentListVo> list(String name, Integer page, Integer size);
}
