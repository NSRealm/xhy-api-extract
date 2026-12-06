package com.shy.db.process.operator.resolver;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import com.shy.common.process.ProcessUserBo;
import com.shy.common.process.enums.ProcessUserTypeEnum;
import com.shy.db.entity.XhyProcessGroup;
import com.shy.db.entity.XhyProcessGroupUser;
import com.shy.db.process.operator.OperateUserContext;
import com.shy.db.process.operator.OperateUserResolved;
import com.shy.db.process.operator.OperateUserResolver;
import com.shy.db.service.ProcessTemplateService;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 流程用户组（{@code group}）：operate_user 是用户组 id，候选人是组内成员。
 *
 * <p>用户组与部门是仅有的两种支持 and 会签的类型（组内全员通过才流转）。
 */
@Component
public class GroupIdResolver implements OperateUserResolver {

    @Resource
    private ProcessTemplateService processTemplateService;

    @Override
    public String type() {
        return ProcessUserTypeEnum.GROUP_ID.getType();
    }

    @Override
    public List<Long> resolveUserIds(OperateUserContext ctx) {
        Long groupId = ctx.getOperateUser();
        if (groupId == null || groupId <= 0 || ctx.getShId() == null) {
            return Collections.emptyList();
        }
        List<Long> userIds = processTemplateService.findUserByGroupId(ctx.getShId(), groupId);
        return userIds == null ? Collections.emptyList() : userIds;
    }

    @Override
    public String displayName(OperateUserContext ctx) {
        Long groupId = ctx.getOperateUser();
        if (groupId == null || groupId <= 0) {
            return "";
        }
        XhyProcessGroup group = processTemplateService.getGroupById(groupId);
        return group == null || group.getGroupName() == null ? "" : group.getGroupName();
    }

    @Override
    public boolean supportsCountersign() {
        return true;
    }

    @Override
    public String countersignMissMessage() {
        // 部门会签另给提示，避免秘书处按「用户组」去排查部门节点
        return "会签用户组未配置成员，请联系秘书处检查流程设置！";
    }

    @Override
    public Map<Long, OperateUserResolved> resolveBatch(List<OperateUserContext> ctxList) {
        // 先按本页用到的 groupId 各查一次：组名一次 IN、组员一次 IN，避免逐行查库
        Integer shId = firstShId(ctxList);
        List<Long> groupIds = new ArrayList<>(new LinkedHashSet<>(ctxList.stream()
                .map(OperateUserContext::getOperateUser)
                .filter(id -> id != null && id > 0)
                .collect(Collectors.toList())));
        Map<Long, String> groupNameMap = new HashMap<>(groupIds.size());
        Map<Long, List<XhyProcessGroupUser>> groupUserMap = new HashMap<>(groupIds.size());
        if (CollUtil.isNotEmpty(groupIds) && shId != null) {
            List<XhyProcessGroup> groups = processTemplateService.getGroupByIds(groupIds);
            if (CollUtil.isNotEmpty(groups)) {
                for (XhyProcessGroup group : groups) {
                    groupNameMap.put(group.getId(), group.getGroupName());
                }
            }
            List<XhyProcessGroupUser> groupUsers = processTemplateService.findByGroupIds(shId, groupIds);
            if (CollUtil.isNotEmpty(groupUsers)) {
                groupUserMap = groupUsers.stream().collect(Collectors.groupingBy(XhyProcessGroupUser::getGroupId));
            }
        }
        Map<Long, OperateUserResolved> result = new HashMap<>(ctxList.size());
        for (OperateUserContext ctx : ctxList) {
            Long groupId = ctx.getOperateUser();
            OperateUserResolved resolved = new OperateUserResolved();
            if (groupId != null && groupId > 0) {
                List<XhyProcessGroupUser> members = groupUserMap.getOrDefault(groupId, Collections.emptyList());
                List<Long> userIds = members.stream()
                        .map(XhyProcessGroupUser::getSubjectId)
                        .filter(id -> id != null)
                        .collect(Collectors.toList());
                resolved.setUserIds(userIds);
                String groupName = groupNameMap.get(groupId);
                resolved.setDisplayName(groupName == null ? "" : groupName);
                // 组内成员明细只有批量展示用得上（单条展示不返回，保持改造前口径）
                resolved.setGroupUsers(members.stream().map(member -> {
                    ProcessUserBo userBo = new ProcessUserBo();
                    BeanUtil.copyProperties(member, userBo);
                    return userBo;
                }).collect(Collectors.toList()));
            }
            result.put(ctx.getProcessId(), resolved);
        }
        return result;
    }

    private Integer firstShId(List<OperateUserContext> ctxList) {
        for (OperateUserContext ctx : ctxList) {
            if (ctx.getShId() != null) {
                return ctx.getShId();
            }
        }
        return null;
    }
}
