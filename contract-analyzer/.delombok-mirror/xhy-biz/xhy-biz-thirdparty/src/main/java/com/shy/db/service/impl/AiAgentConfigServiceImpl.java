package com.shy.db.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.shy.common.exception.BizException;
import com.shy.db.dao.XhyAiAgentConfigMapper;
import com.shy.db.entity.XhyAiAgentConfig;
import com.shy.db.service.AiAgentConfigService;
import com.shy.db.util.ZPExample;
import com.shy.db.vo.AiAgentListVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * AI 智能体租户配置服务实现：按商会维护展示三件套与上下线（模型 Key/提示词平台统一，不在租户维度配置）。
 */
@Service
public class AiAgentConfigServiceImpl implements AiAgentConfigService {

    @Autowired
    private XhyAiAgentConfigMapper configMapper;

    @Override
    public XhyAiAgentConfig getByShId(Integer shId) {
        // 每商会一条配置：按 shId + 未删查，取第一条
        ZPExample example = new ZPExample(XhyAiAgentConfig.class);
        example.createCriteria().andEqualTo("shId", shId).andEqualTo("deleted", 0);
        return configMapper.selectByExampleLimitOne(example);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void save(Integer shId, String agentName, String avatar, String welcomeMessage) {
        XhyAiAgentConfig existing = getByShId(shId);
        if (existing != null) {
            // 已存在：更新展示三件套
            existing.setAgentName(agentName);
            existing.setAvatar(avatar);
            existing.setWelcomeMessage(welcomeMessage);
            existing.setUpdateTime(new Date());
            configMapper.updateByPrimaryKey(existing);
            return;
        }
        // 首次配置：插入新记录（默认上线）
        XhyAiAgentConfig config = new XhyAiAgentConfig();
        config.setShId(shId);
        config.setAgentName(agentName);
        config.setAvatar(avatar);
        config.setWelcomeMessage(welcomeMessage);
        config.setOnline(true);
        config.setDeleted(false);
        config.setCreateTime(new Date());
        config.setUpdateTime(new Date());
        configMapper.insert(config);
    }

    @Override
    public void assertOnline(Integer shId) {
        XhyAiAgentConfig config = getByShId(shId);
        // 无配置视为未开通：与下线同等拦截（C 端不可用）
        if (config == null || Boolean.FALSE.equals(config.getOnline())) {
            throw new BizException("AI智能体服务已下线");
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void toggleOnline(Integer shId, boolean online) {
        XhyAiAgentConfig config = getByShId(shId);
        if (config == null) {
            throw new BizException("AI智能体服务未开通");
        }
        config.setOnline(online);
        config.setUpdateTime(new Date());
        configMapper.updateByPrimaryKeySelective(config);
    }

    @Override
    public Map<String, Object> floatInfo(Integer shId) {
        XhyAiAgentConfig config = getByShId(shId);
        // 未开通直接返回 null：前端拿不到数据即不显示悬浮球
        if (config == null) {
            return null;
        }
        Map<String, Object> res = new HashMap<>(4);
        res.put("online", !Boolean.FALSE.equals(config.getOnline()));
        // agentConfig 无到期概念，expired 恒 false（mina 悬浮球按 online 判断显隐）
        res.put("expired", false);
        // 字段原样返回（未配置为 null，前端 || 兜底）
        res.put("botName", config.getAgentName());
        res.put("avatar", config.getAvatar());
        return res;
    }

    @Override
    public PageInfo<AiAgentListVo> list(String name, Integer page, Integer size) {
        // PageHelper 分页：查询语句中无分页参数，由插件自动拼 LIMIT/COUNT
        PageHelper.startPage(page, size);
        List<AiAgentListVo> list = configMapper.selectAgentConfigList(name);
        return new PageInfo<>(list);
    }
}
