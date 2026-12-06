package com.shy.superAdmin.controller;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClientException;

import com.shy.common.util.ResponseUtil;
import com.shy.db.entity.TkChamber;
import com.shy.db.service.ChamberService;
import com.shy.superAdmin.client.AiAgentChatRecordClient;
import com.shy.superAdmin.dto.AiChatRecordDetailVo;
import com.shy.superAdmin.dto.AiChatRecordQuery;
import com.shy.superAdmin.dto.AiChatRecordRowVo;
import com.shy.superAdmin.dto.AiChatTokenStatListVo;
import com.shy.superAdmin.dto.AiChatTokenStatVo;
import com.shy.superAdmin.dto.AiChatSessionPageVo;
import com.shy.superAdmin.dto.AiChatSessionVo;
import com.shy.superAdmin.util.ChatContentMasker;

import io.swagger.v3.oas.annotations.Operation;

/**
 * 超管：AI 会话记录查询（只读）。
 * <p>
 * 分层：本类保持薄层（参数透传 + 调 client + 补商会名/文案 + 包响应），查询口径与鉴权回调都在
 * agent 侧与 {@link AiAgentChatRecordClient}；商会名按 {@code shId} **批量**反查主库（不在循环里单查）。
 * <p>
 * 鉴权：本路径**不在** {@code SecurityConfig#ignorePath()} 白名单中 → 天然要求超管登录态；
 * 再把同一个 {@code Authorization} 头转给 agent，由 agent 回调 xhy 判定是否**平台超管**（双层）。
 */
@RestController
@RequestMapping("/superAdmin/aiChatRecord")
public class SuperAiChatRecordController {

    /** agent 侧回调鉴权未通过（token 失效/非超管）→ 提示重新登录 */
    private static final int ERRNO_RELOGIN = 447;
    /** agent 不可达/内部错误 → 系统类错误提示 */
    private static final int ERRNO_AGENT_UNAVAILABLE = 523;

    @Autowired
    private AiAgentChatRecordClient aiAgentChatRecordClient;

    @Autowired
    private ChamberService chamberService;

    /**
     * 会话记录列表：**一行 = 一个会话**（agent 侧按 sh_id + conversation_id 聚合），按最后活跃时间倒序分页。
     */
    @GetMapping("list")
    @Operation(summary = "AI会话记录列表（一行=一个会话）")
    public Object list(@RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authorization,
                       AiChatRecordQuery query) {
        AiChatSessionPageVo page;
        try {
            page = aiAgentChatRecordClient.list(authorization, query);
        } catch (HttpClientErrorException e) {
            // agent 侧 401：超管 token 失效或经回调判定不是平台超管
            return ResponseUtil.fail(ERRNO_RELOGIN, "登录态校验未通过，请重新登录后再试");
        } catch (RestClientException | IllegalStateException e) {
            // 连接失败/超时/未配置 agent 地址：给可读提示，不影响超管其它菜单
            return ResponseUtil.fail(ERRNO_AGENT_UNAVAILABLE, "AI 会话记录服务暂不可用，请稍后再试");
        }
        List<AiChatSessionVo> list = page == null || page.getList() == null ? new ArrayList<>() : page.getList();
        Map<Integer, String> names = chamberNamesFrom(list);
        for (AiChatSessionVo session : list) {
            session.setChamberName(nameOf(names, session.getShId()));
        }
        if (page != null) {
            page.setList(list);
        }
        return ResponseUtil.ok(page);
    }

    /**
     * 会话详情：整段会话的原始行（时间正序），供前端"一轮一块"渲染。
     * <p>
     * 详情页对 {@code content} 里的手机号做掩码；列表页保持原文（便于关键词定位）。
     */
    @GetMapping("detail")
    @Operation(summary = "AI咨询会话详情（原始行，手机号已掩码）")
    public Object detail(@RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authorization,
                         @RequestParam String conversationId,
                         @RequestParam(required = false) Integer limit) {
        AiChatRecordDetailVo detail;
        try {
            detail = aiAgentChatRecordClient.detail(authorization, conversationId, limit);
        } catch (HttpClientErrorException e) {
            return ResponseUtil.fail(ERRNO_RELOGIN, "登录态校验未通过，请重新登录后再试");
        } catch (RestClientException | IllegalStateException e) {
            return ResponseUtil.fail(ERRNO_AGENT_UNAVAILABLE, "AI 会话记录服务暂不可用，请稍后再试");
        }
        List<AiChatRecordRowVo> rows = detail == null || detail.getRows() == null ? new ArrayList<>() : detail.getRows();
        for (AiChatRecordRowVo row : rows) {
            row.setRoleText(roleText(row.getRole()));
            row.setStatusText(statusText(row.getStatus()));
            // 唯一做掩码的地方：详情正文里的手机号
            row.setContent(ChatContentMasker.maskMobile(row.getContent()));
        }
        if (detail != null) {
            detail.setRows(rows);
        }
        return ResponseUtil.ok(detail);
    }

    /**
     * 按商会汇总 token（只统计回答行，并标注其中估算行数）。
     */
    @GetMapping("stat")
    @Operation(summary = "AI咨询token按商会汇总（只统计回答行）")
    public Object stat(@RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authorization,
                       @RequestParam(required = false) Integer shId,
                       @RequestParam(required = false) String startTime,
                       @RequestParam(required = false) String endTime) {
        AiChatTokenStatListVo stat;
        try {
            stat = aiAgentChatRecordClient.stat(authorization, shId, startTime, endTime);
        } catch (HttpClientErrorException e) {
            return ResponseUtil.fail(ERRNO_RELOGIN, "登录态校验未通过，请重新登录后再试");
        } catch (RestClientException | IllegalStateException e) {
            return ResponseUtil.fail(ERRNO_AGENT_UNAVAILABLE, "AI 会话记录服务暂不可用，请稍后再试");
        }
        List<AiChatTokenStatVo> list = stat == null || stat.getList() == null ? new ArrayList<>() : stat.getList();
        List<Long> shIds = new ArrayList<>();
        for (AiChatTokenStatVo row : list) {
            if (row.getShId() != null) {
                shIds.add(row.getShId());
            }
        }
        Map<Integer, String> names = chamberNames(shIds);
        for (AiChatTokenStatVo row : list) {
            row.setChamberName(nameOf(names, row.getShId()));
        }
        if (stat != null) {
            stat.setList(list);
        }
        return ResponseUtil.ok(stat);
    }

    /** 从列表行里收集 shId 并批量反查商会名 */
    private Map<Integer, String> chamberNamesFrom(List<AiChatSessionVo> list) {
        List<Long> shIds = new ArrayList<>();
        for (AiChatSessionVo session : list) {
            if (session.getShId() != null) {
                shIds.add(session.getShId());
            }
        }
        return chamberNames(shIds);
    }

    /**
     * 按 shId **批量**反查商会名（去重后一次查询；不在循环里单查）。
     * 查不到商会（已删/数据异常）时返回空串，由前端展示为"—"。
     */
    private Map<Integer, String> chamberNames(List<Long> shIds) {
        Map<Integer, String> names = new HashMap<>();
        if (shIds == null || shIds.isEmpty()) {
            return names;
        }
        List<Integer> distinct = new ArrayList<>();
        for (Long shId : shIds) {
            Integer key = shId.intValue();
            if (!distinct.contains(key)) {
                distinct.add(key);
            }
        }
        Map<Integer, TkChamber> chambers = chamberService.getNameByIds(distinct);
        if (chambers == null) {
            return names;
        }
        for (Map.Entry<Integer, TkChamber> entry : chambers.entrySet()) {
            TkChamber chamber = entry.getValue();
            names.put(entry.getKey(), chamber == null ? "" : chamber.getName());
        }
        return names;
    }

    /** 取商会名；无对应商会时返回"未知商会"，避免前端显示 null */
    private String nameOf(Map<Integer, String> names, Long shId) {
        if (shId == null) {
            return "";
        }
        String name = names.get(shId.intValue());
        return name == null || name.isEmpty() ? "未知商会" : name;
    }

    /** 状态文案：1=正常 2=异常中断 */
    private String statusText(Integer status) {
        if (status == null) {
            return "";
        }
        return status == 2 ? "异常中断" : "正常";
    }

    /** 角色文案：1=用户提问 2=助手回答 */
    private String roleText(Integer role) {
        if (role == null) {
            return "";
        }
        return role == 2 ? "助手回答" : "用户提问";
    }
}
