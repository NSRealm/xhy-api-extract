package com.shy.superAdmin.controller;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.shy.common.auth.entity.XhyPrincipal;
import com.shy.common.enums.CosFilePathEnum;
import com.shy.common.prop.WechatWorkProperties;
import com.shy.common.util.COSClientUtils;
import com.shy.common.util.CommonUtil;
import com.shy.common.util.RedisUtil;
import com.shy.common.util.ResponseUtil;
import com.shy.common.util.WechatWorkUtil;
import com.shy.db.entity.XhyAdmin;
import com.shy.db.entity.XhyTechSupportChamber;
import com.shy.db.enums.ChamberBuildStatusEnum;
import com.shy.db.service.AdminService;
import com.shy.db.service.TechSupportChamberService;
import com.shy.db.service.WechatWorkService;
import com.shy.superAdmin.service.SupportWorkbenchService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * 超管企微群侧边栏 H5 接口。路径走 /superAdmin/**，发布超管即可，无需发 xhy-api。
 */
@RestController
@RequestMapping("/superAdmin/wechatWork")
public class SuperWechatWorkController {

    private static final String REDIS_KEY_OPERATOR = "WECHAT_WORK_OPERATOR:";
    private static final long OPERATOR_TICKET_TTL = 7200L;
    /** 搭建设置超级编辑人（企微 UserId），不限制是否为该群主要技术支持 */
    private static final String CHAMBER_BUILD_SUPER_EDITOR = "ZhaoLi";

    @Resource
    private RedisUtil redisUtil;
    @Resource
    private WechatWorkUtil wechatWorkUtil;
    @Resource
    private WechatWorkService wechatWorkService;
    @Resource
    private WechatWorkProperties wechatWorkProperties;
    @Resource
    private AdminService adminService;
    @Resource
    private TechSupportChamberService techSupportChamberService;
    @Resource
    private SupportWorkbenchService supportWorkbenchService;
    @Resource
    private COSClientUtils cosClientUtils;

    @GetMapping("/internalJsSdkConfig")
    public Object internalJsSdkConfig() {
        if (CommonUtil.isBlank(wechatWorkProperties.getInternalCorpId())
                || CommonUtil.isBlank(wechatWorkProperties.getInternalAgentId())
                || CommonUtil.isBlank(wechatWorkProperties.getInternalSecret())) {
            return ResponseUtil.fail(-1, "未配置自建应用参数");
        }
        String jsapiTicket = wechatWorkUtil.getInternalJsapiTicket();
        String agentTicket = wechatWorkUtil.getInternalAgentTicket();
        if (CommonUtil.isBlank(jsapiTicket) || CommonUtil.isBlank(agentTicket)) {
            return ResponseUtil.fail(-1, "获取自建应用票据失败");
        }
        Map<String, Object> result = new HashMap<>();
        result.put("corpId", wechatWorkProperties.getInternalCorpId());
        try {
            result.put("agentId", Integer.parseInt(wechatWorkProperties.getInternalAgentId()));
        } catch (NumberFormatException e) {
            result.put("agentId", wechatWorkProperties.getInternalAgentId());
        }
        result.put("jsapiTicket", jsapiTicket);
        result.put("agentTicket", agentTicket);
        return ResponseUtil.ok(result);
    }

    @GetMapping("/supportWorkbench")
    public Object supportWorkbench() {
        try {
            return ResponseUtil.ok(supportWorkbenchService.getWorkbench());
        } catch (cn.hutool.core.exceptions.ValidateException e) {
            return ResponseUtil.fail(-1, e.getMessage());
        }
    }

    @GetMapping("/supportStaff")
    public Object supportStaff() {
        try {
            return ResponseUtil.ok(supportWorkbenchService.listSupportStaff());
        } catch (cn.hutool.core.exceptions.ValidateException e) {
            return ResponseUtil.fail(-1, e.getMessage());
        }
    }

    @GetMapping("/groupChatInfo")
    public Object groupChatInfo(String roomId) {
        try {
            Map<String, Object> data = wechatWorkService.getGroupChatChamberInfo(roomId);
            if (data == null) {
                return ResponseUtil.fail(-1, "当前群未关联协会");
            }
            Integer shId = (Integer) data.get("shId");
            XhyTechSupportChamber primary = techSupportChamberService.findPrimaryByShId(shId);
            data.put("primarySupportName", primary == null ? "" : primary.getUserName());
            data.put("primarySupportUserId", primary == null ? null : primary.getUserId());
            return ResponseUtil.ok(data);
        } catch (cn.hutool.core.exceptions.ValidateException e) {
            return ResponseUtil.fail(-1, e.getMessage());
        }
    }

    @PostMapping("/bindGroupChamber")
    public Object bindGroupChamber(@RequestBody JSONObject body) {
        try {
            if (body == null) {
                return ResponseUtil.fail(-1, "参数错误");
            }
            String roomId = body.getString("roomId");
            String chamberName = body.getString("chamberName");
            Map<String, Object> data = wechatWorkService.bindGroupChamber(roomId, chamberName);
            Integer shId = (Integer) data.get("shId");
            XhyTechSupportChamber primary = techSupportChamberService.findPrimaryByShId(shId);
            data.put("primarySupportName", primary == null ? "" : primary.getUserName());
            data.put("primarySupportUserId", primary == null ? null : primary.getUserId());
            return ResponseUtil.ok(data);
        } catch (cn.hutool.core.exceptions.ValidateException e) {
            return ResponseUtil.fail(-1, e.getMessage());
        }
    }

    @GetMapping("/minaAuthInfo")
    public Object minaAuthInfo(String roomId) {
        try {
            return ResponseUtil.ok(wechatWorkService.queryMinaAuthByRoomId(roomId));
        } catch (cn.hutool.core.exceptions.ValidateException e) {
            return ResponseUtil.fail(-1, e.getMessage());
        }
    }

    @GetMapping("/minaIcpInfo")
    public Object minaIcpInfo(String roomId) {
        try {
            return ResponseUtil.ok(wechatWorkService.queryMinaIcpByRoomId(roomId));
        } catch (cn.hutool.core.exceptions.ValidateException e) {
            return ResponseUtil.fail(-1, e.getMessage());
        }
    }

    @GetMapping("/phoneQuickVerifyUsage")
    public Object phoneQuickVerifyUsage(String roomId) {
        try {
            return ResponseUtil.ok(wechatWorkService.queryPhoneQuickVerifyUsageByRoomId(roomId));
        } catch (cn.hutool.core.exceptions.ValidateException e) {
            return ResponseUtil.fail(-1, e.getMessage());
        }
    }

    @GetMapping("/chamberBuild")
    public Object chamberBuild(String roomId) {
        try {
            Map<String, Object> data = wechatWorkService.getChamberBuildByRoomId(roomId);
            if (data == null) {
                return ResponseUtil.fail(-1, "当前群未关联协会");
            }
            return ResponseUtil.ok(data);
        } catch (cn.hutool.core.exceptions.ValidateException e) {
            return ResponseUtil.fail(-1, e.getMessage());
        }
    }

    @GetMapping("/followList")
    public Object followList(String roomId, Integer page, Integer size) {
        try {
            Integer shId = wechatWorkService.findShIdByRoomId(roomId);
            if (shId == null) {
                return ResponseUtil.fail(-1, "当前群未关联协会");
            }
            if (page == null || page < 1) {
                page = 1;
            }
            if (size == null || size < 1) {
                size = 10;
            }
            return ResponseUtil.ok(techSupportChamberService.followList(shId, page, size));
        } catch (cn.hutool.core.exceptions.ValidateException e) {
            return ResponseUtil.fail(-1, e.getMessage());
        }
    }

    @PostMapping("/follow")
    public Object addFollow(@RequestBody JSONObject body) {
        try {
            if (body == null) {
                return ResponseUtil.fail(-1, "参数错误");
            }
            String roomId = body.getString("roomId");
            String operatorTicket = body.getString("operatorTicket");
            String content = body.getString("content");
            String type = body.getString("type");
            boolean isTodo = "todo".equalsIgnoreCase(type);
            if (!isTodo && (CommonUtil.isBlank(content) || CommonUtil.isBlank(content.trim()))) {
                return ResponseUtil.fail(-1, "跟进内容不能为空");
            }
            if (isTodo && CommonUtil.isBlank(body.getString("todoId"))) {
                return ResponseUtil.fail(-1, "待办ID不能为空");
            }
            Map<Long, String> staffNames = staffNameMap();
            List<Long> handlerUserIds = resolveHandlerUserIds(body, staffNames);
            if (!isTodo && handlerUserIds.isEmpty()) {
                return ResponseUtil.fail(-1, "请选择处理人");
            }
            for (Long handlerId : handlerUserIds) {
                if (!staffNames.containsKey(handlerId)) {
                    return ResponseUtil.fail(-1, "处理人无效");
                }
            }
            JSONObject cache = loadOperatorCache(operatorTicket);
            if (cache == null) {
                return ResponseUtil.fail(-1, "操作人身份无效");
            }
            Integer shId = wechatWorkService.findShIdByRoomId(roomId);
            if (shId == null) {
                return ResponseUtil.fail(-1, "当前群未关联协会");
            }
            XhyPrincipal principal = new XhyPrincipal();
            principal.setUserId(cache.getLong("userId"));
            String operatorName = cache.getString("operatorName");
            if (CommonUtil.isBlank(operatorName)) {
                operatorName = cache.getString("wecomUserId");
            }
            principal.setUsername(operatorName);
            if (isTodo) {
                String todoContent = CommonUtil.isBlank(content) ? "未命名待办" : content.trim();
                techSupportChamberService.addChamberTodo(shId, todoContent, body.getString("todoId").trim(), principal);
            } else {
                String handlerIds = joinLongs(handlerUserIds);
                String handlerNames = joinHandlerNames(handlerUserIds, staffNames);
                techSupportChamberService.addChamberFollow(shId, content.trim(), principal, handlerIds, handlerNames,
                        readAttachmentsJson(body));
            }
            return ResponseUtil.ok();
        } catch (cn.hutool.core.exceptions.ValidateException e) {
            return ResponseUtil.fail(-1, e.getMessage());
        }
    }

    @PostMapping("/followAttach")
    public Object followAttach(@RequestPart("file") MultipartFile file,
                               @RequestParam String roomId,
                               @RequestParam String operatorTicket) {
        try {
            if (loadOperatorCache(operatorTicket) == null) {
                return ResponseUtil.fail(-1, "操作人身份无效");
            }
            Integer shId = wechatWorkService.findShIdByRoomId(roomId);
            if (shId == null) {
                return ResponseUtil.fail(-1, "当前群未关联协会");
            }
            if (file == null || file.isEmpty()) {
                return ResponseUtil.fail(-1, "请选择附件");
            }
            if (file.getSize() > 20 * 1024 * 1024L) {
                return ResponseUtil.fail(-1, "附件不能超过20MB");
            }
            String originalName = file.getOriginalFilename();
            String suffix = resolveFileSuffix(originalName);
            String url = cosClientUtils.uploadFile(file.getBytes(), shId, CosFilePathEnum.FOLLOW, suffix);
            if (CommonUtil.isBlank(url)) {
                return ResponseUtil.fail(-1, "上传失败");
            }
            Map<String, Object> result = new HashMap<>();
            result.put("url", url);
            result.put("name", CommonUtil.isBlank(originalName) ? ("附件." + suffix) : originalName);
            return ResponseUtil.ok(result);
        } catch (IOException e) {
            return ResponseUtil.fail(-1, "上传失败");
        } catch (cn.hutool.core.exceptions.ValidateException e) {
            return ResponseUtil.fail(-1, e.getMessage());
        }
    }

    @PostMapping("/completeFollow")
    public Object completeFollow(@RequestBody JSONObject body) {
        try {
            if (body == null || body.getLong("id") == null) {
                return ResponseUtil.fail(-1, "参数错误");
            }
            String operatorTicket = body.getString("operatorTicket");
            if (CommonUtil.isNotBlank(operatorTicket) && loadOperatorCache(operatorTicket) == null) {
                return ResponseUtil.fail(-1, "操作人身份无效");
            }
            techSupportChamberService.completeFollow(body.getLong("id"));
            return ResponseUtil.ok();
        } catch (cn.hutool.core.exceptions.ValidateException e) {
            return ResponseUtil.fail(-1, e.getMessage());
        }
    }

    @GetMapping("/operatorInfo")
    public Object operatorInfo(String code, String operatorTicket, String roomId) {
        try {
            JSONObject cache = null;
            if (CommonUtil.isNotBlank(operatorTicket)) {
                cache = loadOperatorCache(operatorTicket);
            }
            if (cache == null && CommonUtil.isNotBlank(code)) {
                String wecomUserId = wechatWorkUtil.getInternalUserIdByCode(code);
                if (CommonUtil.isBlank(wecomUserId)) {
                    return ResponseUtil.fail(-1, "无法获取企业微信身份");
                }
                XhyAdmin admin = adminService.getByWechatWorkId(wecomUserId);
                cache = new JSONObject();
                cache.put("wecomUserId", wecomUserId);
                cache.put("userId", admin == null ? null : admin.getUserId());
                cache.put("operatorName", admin == null ? "" : admin.getUsername());
                operatorTicket = UUID.randomUUID().toString().replace("-", "");
                redisUtil.set(REDIS_KEY_OPERATOR + operatorTicket, cache.toJSONString(), OPERATOR_TICKET_TTL);
            }
            if (cache == null) {
                return ResponseUtil.fail(-1, "操作人身份无效");
            }
            Map<String, Object> result = new HashMap<>();
            result.put("operatorTicket", operatorTicket);
            result.put("operatorName", cache.getString("operatorName"));
            result.put("wecomUserId", cache.getString("wecomUserId"));
            result.put("isPrimary", canEditChamberBuild(cache, roomId));
            return ResponseUtil.ok(result);
        } catch (cn.hutool.core.exceptions.ValidateException e) {
            return ResponseUtil.fail(-1, e.getMessage());
        }
    }

    @PostMapping("/chamberBuild")
    public Object saveChamberBuild(@RequestBody JSONObject body) {
        try {
            if (body == null) {
                return ResponseUtil.fail(-1, "参数错误");
            }
            String roomId = body.getString("roomId");
            Integer shId = body.getInteger("shId");
            String operatorTicket = body.getString("operatorTicket");
            String key = body.getString("key");
            Integer status = body.getInteger("status");
            JSONObject cache = loadOperatorCache(operatorTicket);
            if (shId != null) {
                if (cache == null) {
                    return ResponseUtil.fail(-1, "操作人身份无效");
                }
                wechatWorkService.updateChamberBuildItemByShId(shId, key, status);
            } else {
                if (!canEditChamberBuild(cache, roomId)) {
                    return ResponseUtil.fail(-1, "仅主要负责人可修改");
                }
                wechatWorkService.updateChamberBuildItem(roomId, key, status);
            }
            Map<String, Object> result = new HashMap<>();
            result.put("key", key);
            result.put("status", status);
            result.put("statusText", ChamberBuildStatusEnum.of(status).getDesc());
            return ResponseUtil.ok(result);
        } catch (cn.hutool.core.exceptions.ValidateException e) {
            return ResponseUtil.fail(-1, e.getMessage());
        }
    }

    private Map<Long, String> staffNameMap() {
        Map<Long, String> map = new LinkedHashMap<>();
        List<Map<String, Object>> staff = supportWorkbenchService.listSupportStaff();
        if (staff == null) {
            return map;
        }
        for (Map<String, Object> row : staff) {
            if (row == null) {
                continue;
            }
            Long userId = parseUserId(row.get("userId"));
            if (userId == null) {
                continue;
            }
            String name = row.get("userName") == null ? "" : String.valueOf(row.get("userName"));
            map.put(userId, name);
        }
        return map;
    }

    private List<Long> resolveHandlerUserIds(JSONObject body, Map<Long, String> staffNames) {
        List<Long> rawIds = readHandlerUserIds(body);
        List<String> names = readHandlerUserNames(body);
        int size = Math.max(rawIds.size(), names.size());
        List<Long> ids = new ArrayList<>();
        for (int i = 0; i < size; i++) {
            Long id = i < rawIds.size() ? rawIds.get(i) : null;
            String name = i < names.size() ? names.get(i) : null;
            Long resolved = (id != null && staffNames.containsKey(id))
                    ? id : findUniqueStaffIdByName(staffNames, name);
            if (resolved == null) {
                throw new cn.hutool.core.exceptions.ValidateException("处理人无效");
            }
            if (!ids.contains(resolved)) {
                ids.add(resolved);
            }
        }
        return ids;
    }

    private List<Long> readHandlerUserIds(JSONObject body) {
        List<Long> ids = new ArrayList<>();
        JSONArray arr = body.getJSONArray("handlerUserIds");
        if (arr == null || arr.isEmpty()) {
            return ids;
        }
        for (int i = 0; i < arr.size(); i++) {
            Long id = parseUserId(arr.get(i));
            if (id == null) {
                ids.add(null);
                continue;
            }
            ids.add(id);
        }
        return ids;
    }

    private List<String> readHandlerUserNames(JSONObject body) {
        List<String> names = new ArrayList<>();
        JSONArray arr = body.getJSONArray("handlerUserNames");
        if (arr == null || arr.isEmpty()) {
            return names;
        }
        for (int i = 0; i < arr.size(); i++) {
            String name = arr.getString(i);
            names.add(name == null ? "" : name.trim());
        }
        return names;
    }

    private Long findUniqueStaffIdByName(Map<Long, String> staffNames, String name) {
        if (staffNames == null || CommonUtil.isBlank(name)) {
            return null;
        }
        String target = name.trim();
        Long found = null;
        for (Map.Entry<Long, String> entry : staffNames.entrySet()) {
            String staffName = entry.getValue() == null ? "" : entry.getValue().trim();
            if (!target.equals(staffName)) {
                continue;
            }
            if (found != null) {
                return null;
            }
            found = entry.getKey();
        }
        return found;
    }

    /** 雪花 ID 按十进制字符串解析，避免 Double 精度丢失 */
    private Long parseUserId(Object raw) {
        if (raw == null) {
            return null;
        }
        if (raw instanceof Long || raw instanceof Integer || raw instanceof Short || raw instanceof Byte) {
            return ((Number) raw).longValue();
        }
        String text = String.valueOf(raw).trim();
        if (text.isEmpty() || "null".equalsIgnoreCase(text)) {
            return null;
        }
        try {
            return Long.valueOf(text);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private String joinLongs(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return null;
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < ids.size(); i++) {
            if (i > 0) {
                sb.append(",");
            }
            sb.append(ids.get(i));
        }
        return sb.toString();
    }

    private String joinHandlerNames(List<Long> ids, Map<Long, String> staffNames) {
        if (ids == null || ids.isEmpty()) {
            return null;
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < ids.size(); i++) {
            if (i > 0) {
                sb.append(",");
            }
            String name = staffNames.get(ids.get(i));
            sb.append(name == null ? "" : name);
        }
        return sb.toString();
    }

    private String readAttachmentsJson(JSONObject body) {
        JSONArray arr = body.getJSONArray("attachments");
        if (arr == null || arr.isEmpty()) {
            return null;
        }
        JSONArray saved = new JSONArray();
        int max = Math.min(arr.size(), 9);
        for (int i = 0; i < max; i++) {
            JSONObject item = arr.getJSONObject(i);
            if (item == null) {
                continue;
            }
            String url = item.getString("url");
            if (CommonUtil.isBlank(url) || (!url.startsWith("http://") && !url.startsWith("https://"))) {
                continue;
            }
            String name = item.getString("name");
            JSONObject one = new JSONObject();
            one.put("url", url.trim());
            one.put("name", CommonUtil.isBlank(name) ? "附件" : name.trim());
            saved.add(one);
        }
        return saved.isEmpty() ? null : saved.toJSONString();
    }

    private String resolveFileSuffix(String originalName) {
        if (CommonUtil.isBlank(originalName) || !originalName.contains(".")) {
            return "bin";
        }
        String suffix = originalName.substring(originalName.lastIndexOf('.') + 1).toLowerCase();
        if (!suffix.matches("[a-z0-9]{1,8}")) {
            return "bin";
        }
        return suffix;
    }

    private boolean canEditChamberBuild(JSONObject cache, String roomId) {
        if (cache == null) {
            return false;
        }
        if (isChamberBuildSuperEditor(cache.getString("wecomUserId"))) {
            return true;
        }
        if (CommonUtil.isBlank(roomId)) {
            return false;
        }
        Integer shId = wechatWorkService.findShIdByRoomId(roomId);
        Long userId = cache.getLong("userId");
        XhyTechSupportChamber rel = techSupportChamberService.findByUserIdAndShId(userId, shId);
        return rel != null && Boolean.TRUE.equals(rel.getIsPrimary());
    }

    private boolean isChamberBuildSuperEditor(String wecomUserId) {
        return CommonUtil.isNotBlank(wecomUserId)
                && CHAMBER_BUILD_SUPER_EDITOR.equalsIgnoreCase(wecomUserId);
    }

    @SuppressWarnings("unchecked")
    private JSONObject loadOperatorCache(String operatorTicket) {
        if (CommonUtil.isBlank(operatorTicket)) {
            return null;
        }
        Object val = redisUtil.get(REDIS_KEY_OPERATOR + operatorTicket);
        if (val == null) {
            return null;
        }
        if (val instanceof JSONObject) {
            return (JSONObject) val;
        }
        if (val instanceof Map) {
            return new JSONObject((Map<String, Object>) val);
        }
        return JSON.parseObject(String.valueOf(val));
    }
}
