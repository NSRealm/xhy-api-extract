package com.shy.db.member.spi;

import com.shy.common.process.ProcessUserGroupBo;
import com.shy.db.entity.XhyProcessGroup;
import com.shy.db.entity.XhyProcessGroupUser;
import com.shy.db.service.ProcessTemplateService;
import com.shy.db.spi.member.MemberProcessGroupReadSpi;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class MemberProcessGroupReadSpiImpl implements MemberProcessGroupReadSpi {

    @Resource
    private ProcessTemplateService processTemplateService;

    @Override
    public List<ProcessUserGroupBo> groupDetailByIds(Integer shId, List<Long> groupIds) {
        if (groupIds == null || groupIds.isEmpty()) {
            return Collections.emptyList();
        }
        return processTemplateService.groupDetailByIds(shId, groupIds);
    }

    @Override
    public List<Long> findGroupUserSubjectIds(Integer shId, Long groupId) {
        if (groupId == null) {
            return Collections.emptyList();
        }
        List<XhyProcessGroupUser> groupUsers = processTemplateService.findByGroupId(shId, groupId);
        if (groupUsers == null || groupUsers.isEmpty()) {
            return Collections.emptyList();
        }
        return groupUsers.stream().map(XhyProcessGroupUser::getSubjectId).collect(Collectors.toList());
    }

    @Override
    public String getGroupName(Long groupId) {
        if (groupId == null) {
            return null;
        }
        XhyProcessGroup group = processTemplateService.getGroupById(groupId);
        return group != null ? group.getGroupName() : null;
    }
}
