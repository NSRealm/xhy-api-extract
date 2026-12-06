package com.shy.db.service.support;

import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.shy.common.util.RedisUtil;
import org.springframework.stereotype.Component;
import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * 导入名单暂存（批量短信的**服务端暂存**，解决"大 body → 截断 → 验签失败"）。
 * <p>
 * 背景：导入 Excel 时服务端本来就会解析（`ReceiptMessageServiceImpl#uploadMessageTemplate`），但原实现解析完
 * **只回传前端、不留存**，于是点发送时前端必须把整份名单再塞进 JSON body（1000 行 → MB 级），
 * 超过 nginx/容器 body 限制被截断后服务端算出的 sign 与前端不一致 → 报验签失败。
 * <p>
 * 现方案（B1）：解析结果**导入时就暂存到 Redis**并返回 {@code batchId}，发送时只传 `{公共字段, recipients, batchId}`，
 * body 保持 KB 级。**不落库**（名单不需要长期留存），TTL 到期自动回收 —— 因此失败时只能重新导入，
 * 由调用方给出明确提示（见 {@link #MISSING_HINT}）。
 */
@Component
public class SmsImportBatchStore {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(SmsImportBatchStore.class);
    /**
     * key 前缀：sms:import:&lt;shId&gt;:&lt;batchId&gt;（shId 进 key，天然租户隔离）
     */
    private static final String KEY_PREFIX = "sms:import:";
    /**
     * 暂存有效期（秒）：匹配"导入完就发"的实际用法；过期后需重新导入
     */
    private static final long TTL_SECONDS = 30 * 60L;
    /**
     * 名单在暂存结构里的键名（即 `uploadMessageTemplate` 出参的 userList）
     */
    private static final String USER_LIST_KEY = "userList";
    /**
     * 批次不存在/已过期时给前端的统一提示（调用方直接抛出即可）
     */
    public static final String MISSING_HINT = "导入名单已过期，请重新导入后发送！";
    @Resource
    private RedisUtil redisUtil;

    /**
     * 暂存解析结果（即 `uploadMessageTemplate` 的 `{headList, userList}` 整体）。
     *
     * @return 批次号（前端发送时回传）
     */
    public String save(Integer shId, Map<String, Object> result) {
        String batchId = UUID.randomUUID().toString().replace("-", "");
        // 用 JSON 字符串存：避免 JDK 序列化跨版本不兼容；整体存不挑行结构（短信/消息两条导入路径共用）
        Map<String, Object> payload = new LinkedHashMap<>(result);
        payload.remove("batchId");
        redisUtil.set(key(shId, batchId), JSONUtil.toJsonStr(payload), TTL_SECONDS);
        log.info("导入名单已暂存：shId={}, batchId={}, ttl={}s", shId, batchId, TTL_SECONDS);
        return batchId;
    }

    /**
     * 取回导入名单的行列表（每行是「表格列名 → 单元格文本」的扁平 Map；消息导入路径为 {userInfo, excelUserInfo} 结构，由调用方识别）。
     *
     * @return 名单行；**批次不存在或已过期返回 null**（调用方须给出明确提示，不得静默空发）
     */
    @SuppressWarnings("unchecked")
    public List<Map<String, Object>> getUserList(Integer shId, String batchId) {
        if (shId == null || StrUtil.isBlank(batchId)) {
            return null;
        }
        Object value = redisUtil.get(key(shId, batchId));
        if (value == null) {
            return null;
        }
        try {
            JSONObject payload = JSONUtil.parseObj(value.toString());
            JSONArray rows = payload.getJSONArray(USER_LIST_KEY);
            if (rows == null) {
                return null;
            }
            List<Map<String, Object>> list = new ArrayList<>(rows.size());
            for (Object row : rows) {
                // 行本身是 JSONObject（implements Map）；结构异常的行直接跳过，不让脏数据拖垮整批发送
                if (row instanceof Map) {
                    list.add((Map<String, Object>) row);
                }
            }
            return list;
        } catch (Exception e) {
            // 脏数据（极少见）：按"名单不可用"处理，让调用方提示重新导入
            log.error("导入名单解析失败：shId={}, batchId={}", shId, batchId, e);
            return null;
        }
    }

    private String key(Integer shId, String batchId) {
        return KEY_PREFIX + shId + ":" + batchId;
    }
}
