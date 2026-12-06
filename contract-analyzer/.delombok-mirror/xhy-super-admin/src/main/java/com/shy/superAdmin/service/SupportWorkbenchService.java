package com.shy.superAdmin.service;

import cn.hutool.core.collection.CollUtil;
import com.shy.common.enums.AdminTypeEnum;
import com.shy.common.util.CommonUtil;
import com.shy.db.dao.TkChamberMapper;
import com.shy.db.dao.XhyChamberBuildMapper;
import com.shy.db.entity.TkChamber;
import com.shy.db.entity.XhyAdmin;
import com.shy.db.entity.XhyChamberBuild;
import com.shy.db.entity.XhyTechSupportChamber;
import com.shy.db.entity.XhyTechSupportFollow;
import com.shy.db.enums.ChamberBuildItemEnum;
import com.shy.db.enums.ChamberBuildStatusEnum;
import com.shy.db.service.AdminService;
import com.shy.db.service.TechSupportChamberService;
import com.shy.db.util.ZPExample;
import org.springframework.stereotype.Service;
import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 技术支持工作台：按人聚合企微待办与搭建设置未完成项。
 */
@Service
public class SupportWorkbenchService {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(SupportWorkbenchService.class);
    private static final Set<String> EXCLUDED_SUPPORT_NAMES = new HashSet<>(Arrays.asList("陈娜", "李怀欣", "李德威"));
    private static final String EXCLUDED_SUPPORT_NAME_PREFIX = "代理商";
    private static final String INCLUDE_SUPPORT_NAME = "赵黎";
    private static final String INCLUDE_SUPPORT_WECOM_ID = "ZhaoLi";
    /**
     * 工作台搭建统计只看该 ID 之后的协会，更早的默认已完成
     */
    private static final int MIN_BUILD_SH_ID = 946;
    @Resource
    private AdminService adminService;
    @Resource
    private TechSupportChamberService techSupportChamberService;
    @Resource
    private TkChamberMapper tkChamberMapper;
    @Resource
    private XhyChamberBuildMapper xhyChamberBuildMapper;

    public List<Map<String, Object>> listSupportStaff() {
        List<Map<String, Object>> list = new ArrayList<>();
        for (PersonBucket bucket : collectPeople().values()) {
            Map<String, Object> row = new HashMap<>();
            // 雪花 ID 必须当字符串返回，否则前端 Number 会丢精度
            row.put("userId", bucket.userId == null ? "" : String.valueOf(bucket.userId));
            row.put("userName", CommonUtil.isBlank(bucket.userName) ? "未命名" : bucket.userName);
            list.add(row);
        }
        list.sort(Comparator.comparing(row -> String.valueOf(row.get("userName"))));
        return list;
    }

    public Map<String, Object> getWorkbench() {
        Map<Long, PersonBucket> people = collectPeople();
        List<Integer> shIds = new ArrayList<>();
        List<Integer> buildShIds = new ArrayList<>();
        for (PersonBucket bucket : people.values()) {
            for (XhyTechSupportChamber rel : bucket.relations) {
                if (rel.getShId() == null) {
                    continue;
                }
                shIds.add(rel.getShId());
                if (rel.getShId() > MIN_BUILD_SH_ID) {
                    buildShIds.add(rel.getShId());
                }
            }
        }
        Map<Long, List<XhyTechSupportFollow>> todosByUser = loadTodosByUser(new ArrayList<>(people.keySet()));
        for (List<XhyTechSupportFollow> todos : todosByUser.values()) {
            for (XhyTechSupportFollow todo : todos) {
                if (todo.getShId() != null) {
                    shIds.add(todo.getShId());
                }
            }
        }
        Map<Integer, TkChamber> chamberMap = loadChambers(shIds);
        Map<Integer, XhyChamberBuild> buildMap = loadBuilds(buildShIds);
        List<Map<String, Object>> list = new ArrayList<>();
        int todoTotal = 0;
        int unfinishedTotal = 0;
        for (PersonBucket bucket : people.values()) {
            Map<String, Object> row = buildPersonRow(bucket, chamberMap, buildMap, todosByUser.get(bucket.userId));
            todoTotal += (Integer) row.get("todoCount");
            unfinishedTotal += (Integer) row.get("unfinishedCount");
            list.add(row);
        }
        list.sort(Comparator.comparingInt((Map<String, Object> m) -> (Integer) m.get("unfinishedCount")).thenComparingInt(m -> (Integer) m.get("todoCount")).reversed());
        Map<String, Object> result = new HashMap<>();
        result.put("list", list);
        result.put("supportCount", list.size());
        result.put("todoTotal", todoTotal);
        result.put("unfinishedTotal", unfinishedTotal);
        return result;
    }

    private Map<Long, PersonBucket> collectPeople() {
        List<XhyAdmin> techAdmins = adminService.getAdminListByType(AdminTypeEnum.TECH_SUPPORT.getKey());
        List<XhyTechSupportChamber> primaries = techSupportChamberService.listPrimary();
        if (primaries == null) {
            primaries = Collections.emptyList();
        }
        Map<Long, PersonBucket> people = new LinkedHashMap<>();
        if (CollUtil.isNotEmpty(techAdmins)) {
            for (XhyAdmin admin : techAdmins) {
                if (admin == null || admin.getUserId() == null) {
                    continue;
                }
                PersonBucket bucket = people.computeIfAbsent(admin.getUserId(), id -> new PersonBucket());
                bucket.userId = admin.getUserId();
                if (CommonUtil.isNotBlank(admin.getUsername())) {
                    bucket.userName = admin.getUsername();
                }
                bucket.wecomUserId = admin.getWechatWorkId();
            }
        }
        includeZhaoLi(people);
        for (XhyTechSupportChamber rel : primaries) {
            if (rel == null || rel.getUserId() == null) {
                continue;
            }
            PersonBucket bucket = people.computeIfAbsent(rel.getUserId(), id -> new PersonBucket());
            bucket.userId = rel.getUserId();
            if (CommonUtil.isBlank(bucket.userName) && CommonUtil.isNotBlank(rel.getUserName())) {
                bucket.userName = rel.getUserName();
            }
            bucket.relations.add(rel);
        }
        for (PersonBucket bucket : people.values()) {
            if (CommonUtil.isNotBlank(bucket.wecomUserId) && CommonUtil.isNotBlank(bucket.userName)) {
                continue;
            }
            XhyAdmin admin = adminService.getByUserId(bucket.userId);
            if (admin == null) {
                continue;
            }
            if (CommonUtil.isBlank(bucket.wecomUserId)) {
                bucket.wecomUserId = admin.getWechatWorkId();
            }
            if (CommonUtil.isBlank(bucket.userName) && CommonUtil.isNotBlank(admin.getUsername())) {
                bucket.userName = admin.getUsername();
            }
        }
        people.entrySet().removeIf(entry -> isExcluded(entry.getValue()));
        return people;
    }

    private void includeZhaoLi(Map<Long, PersonBucket> people) {
        XhyAdmin admin = adminService.getByWechatWorkId(INCLUDE_SUPPORT_WECOM_ID);
        if (admin == null) {
            List<XhyAdmin> supers = adminService.getAdminListByType(AdminTypeEnum.SUPER_ADMIN.getKey());
            if (CollUtil.isNotEmpty(supers)) {
                for (XhyAdmin item : supers) {
                    if (item != null && INCLUDE_SUPPORT_NAME.equals(item.getUsername())) {
                        admin = item;
                        break;
                    }
                }
            }
        }
        if (admin == null || admin.getUserId() == null) {
            return;
        }
        PersonBucket bucket = people.computeIfAbsent(admin.getUserId(), id -> new PersonBucket());
        bucket.userId = admin.getUserId();
        if (CommonUtil.isNotBlank(admin.getUsername())) {
            bucket.userName = admin.getUsername();
        } else if (CommonUtil.isBlank(bucket.userName)) {
            bucket.userName = INCLUDE_SUPPORT_NAME;
        }
        if (CommonUtil.isNotBlank(admin.getWechatWorkId())) {
            bucket.wecomUserId = admin.getWechatWorkId();
        } else if (CommonUtil.isBlank(bucket.wecomUserId)) {
            bucket.wecomUserId = INCLUDE_SUPPORT_WECOM_ID;
        }
    }

    private boolean isExcluded(PersonBucket bucket) {
        if (bucket == null || CommonUtil.isBlank(bucket.userName)) {
            return false;
        }
        String name = bucket.userName.trim();
        if (EXCLUDED_SUPPORT_NAMES.contains(name)) {
            return true;
        }
        return name.startsWith(EXCLUDED_SUPPORT_NAME_PREFIX);
    }

    private Map<String, Object> buildPersonRow(PersonBucket bucket, Map<Integer, TkChamber> chamberMap, Map<Integer, XhyChamberBuild> buildMap, List<XhyTechSupportFollow> todoRows) {
        List<Map<String, Object>> chambers = new ArrayList<>();
        int unfinishedCount = 0;
        for (XhyTechSupportChamber rel : bucket.relations) {
            if (rel.getShId() == null || rel.getShId() <= MIN_BUILD_SH_ID) {
                continue;
            }
            TkChamber chamber = chamberMap.get(rel.getShId());
            if (chamber == null || (chamber.getDeleted() != null && chamber.getDeleted() != 0)) {
                continue;
            }
            List<Map<String, Object>> items = unfinishedItems(buildMap.get(rel.getShId()));
            if (items.isEmpty()) {
                continue;
            }
            unfinishedCount += items.size();
            Map<String, Object> chamberRow = new HashMap<>();
            chamberRow.put("shId", chamber.getId());
            chamberRow.put("name", CommonUtil.isNotBlank(chamber.getShortName()) ? chamber.getShortName() : chamber.getName());
            chamberRow.put("items", items);
            chambers.add(chamberRow);
        }
        List<Map<String, Object>> todos = new ArrayList<>();
        if (todoRows != null) {
            for (XhyTechSupportFollow todo : todoRows) {
                if (todo == null) {
                    continue;
                }
                Map<String, Object> item = new HashMap<>();
                item.put("todoId", todo.getTodoId());
                item.put("followId", todo.getId());
                item.put("content", todo.getContent());
                item.put("handlerNames", todo.getHandlerNames() == null ? "" : todo.getHandlerNames());
                item.put("shId", todo.getShId());
                TkChamber chamber = todo.getShId() == null ? null : chamberMap.get(todo.getShId());
                String chamberName = "";
                if (chamber != null) {
                    chamberName = CommonUtil.isNotBlank(chamber.getShortName()) ? chamber.getShortName() : chamber.getName();
                }
                item.put("chamberName", chamberName == null ? "" : chamberName);
                item.put("createTime", todo.getCreateTime());
                item.put("todoStatus", todo.getTodoStatus() == null ? 0 : todo.getTodoStatus());
                todos.add(item);
            }
        }
        Map<String, Object> row = new HashMap<>();
        row.put("userId", bucket.userId);
        row.put("userName", CommonUtil.isBlank(bucket.userName) ? "未命名" : bucket.userName);
        row.put("wecomUserId", bucket.wecomUserId == null ? "" : bucket.wecomUserId);
        row.put("todos", todos);
        row.put("todoCount", todos.size());
        row.put("todoError", "");
        row.put("chambers", chambers);
        row.put("unfinishedCount", unfinishedCount);
        return row;
    }

    private Map<Long, List<XhyTechSupportFollow>> loadTodosByUser(List<Long> userIds) {
        Map<Long, List<XhyTechSupportFollow>> map = new HashMap<>();
        Set<Long> userIdSet = userIds == null ? Collections.emptySet() : new HashSet<>(userIds);
        appendTodos(map, techSupportChamberService.listTodosByUserIds(userIds), true, userIdSet);
        appendTodos(map, techSupportChamberService.listAssignedFollows(), false, userIdSet);
        return map;
    }

    private void appendTodos(Map<Long, List<XhyTechSupportFollow>> map, List<XhyTechSupportFollow> list, boolean byCreator, Set<Long> userIdSet) {
        if (list == null || list.isEmpty()) {
            return;
        }
        for (XhyTechSupportFollow todo : list) {
            if (todo == null) {
                continue;
            }
            if (todo.getTodoStatus() != null && todo.getTodoStatus() == 1) {
                continue;
            }
            if (byCreator) {
                if (todo.getUserId() == null || !userIdSet.contains(todo.getUserId())) {
                    continue;
                }
                addTodoIfAbsent(map, todo.getUserId(), todo);
                continue;
            }
            for (Long handlerId : parseHandlerIds(todo.getHandlerIds())) {
                if (!userIdSet.contains(handlerId)) {
                    continue;
                }
                addTodoIfAbsent(map, handlerId, todo);
            }
        }
    }

    private void addTodoIfAbsent(Map<Long, List<XhyTechSupportFollow>> map, Long userId, XhyTechSupportFollow todo) {
        List<XhyTechSupportFollow> rows = map.computeIfAbsent(userId, id -> new ArrayList<>());
        for (XhyTechSupportFollow exist : rows) {
            if (exist != null && exist.getId() != null && exist.getId().equals(todo.getId())) {
                return;
            }
        }
        rows.add(todo);
    }

    private List<Long> parseHandlerIds(String handlerIds) {
        List<Long> ids = new ArrayList<>();
        if (CommonUtil.isBlank(handlerIds)) {
            return ids;
        }
        for (String part : handlerIds.split(",")) {
            if (CommonUtil.isBlank(part)) {
                continue;
            }
            try {
                ids.add(Long.valueOf(part.trim()));
            } catch (NumberFormatException ignored) {
            }
        }
        return ids;
    }

    private List<Map<String, Object>> unfinishedItems(XhyChamberBuild build) {
        List<Map<String, Object>> items = new ArrayList<>();
        for (ChamberBuildItemEnum itemEnum : ChamberBuildItemEnum.values()) {
            if (itemEnum == ChamberBuildItemEnum.BAIDU_STAT) {
                continue;
            }
            int status = itemEnum.readStatus(build);
            if (status != ChamberBuildStatusEnum.NOT_STARTED.getCode() && status != ChamberBuildStatusEnum.IN_PROGRESS.getCode()) {
                continue;
            }
            Map<String, Object> item = new HashMap<>();
            item.put("key", itemEnum.getKey());
            item.put("label", itemEnum.getLabel());
            item.put("status", status);
            item.put("statusText", ChamberBuildStatusEnum.of(status).getDesc());
            items.add(item);
        }
        return items;
    }

    private Map<Integer, TkChamber> loadChambers(List<Integer> shIds) {
        Map<Integer, TkChamber> map = new HashMap<>();
        if (CollUtil.isEmpty(shIds)) {
            return map;
        }
        ZPExample example = new ZPExample(TkChamber.class);
        example.and().andIn("id", shIds);
        List<TkChamber> list = tkChamberMapper.selectByExample(example);
        if (list == null) {
            return map;
        }
        for (TkChamber chamber : list) {
            map.put(chamber.getId(), chamber);
        }
        return map;
    }

    private Map<Integer, XhyChamberBuild> loadBuilds(List<Integer> shIds) {
        Map<Integer, XhyChamberBuild> map = new HashMap<>();
        if (CollUtil.isEmpty(shIds)) {
            return map;
        }
        ZPExample example = new ZPExample(XhyChamberBuild.class);
        example.and().andIn("shId", shIds);
        List<XhyChamberBuild> list = xhyChamberBuildMapper.selectByExample(example);
        if (list == null) {
            return map;
        }
        for (XhyChamberBuild build : list) {
            if (build == null || Boolean.TRUE.equals(build.getDeleted())) {
                continue;
            }
            map.put(build.getShId(), build);
        }
        return map;
    }


    private static class PersonBucket {
        Long userId;
        String userName;
        String wecomUserId;
        List<XhyTechSupportChamber> relations = new ArrayList<>();
    }
}
