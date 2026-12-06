package com.shy.db.service;

import com.shy.common.dto.AssignExpertDto;
import com.shy.common.dto.ProcessGroupDto;
import com.shy.common.dto.ProcessGroupUserDto;
import com.shy.common.process.CascaderBo;
import com.shy.common.process.ProcessNodeBo;
import com.shy.common.process.ProcessUserBo;
import com.shy.common.process.ProcessUserGroupBo;
import com.shy.common.vo.ProcessNodeVo;
import com.shy.db.entity.*;

import java.util.List;
import java.util.Map;

/**
 * @author : zhaoli
 * @version : 1.0
 * @apiNote :
 * @since : 2023/9/27
 */
public interface ProcessTemplateService {

    List<XhyProcessTemplate> getTemplateList(Integer shId, String title);

    Integer initProcessTemplate(Integer shId, String templateName);

    void delGroup(Long groupId);

    /**
     * 管理端删除评审组：按当前登录租户校验组归属后再删除。
     */
    void delGroup(Long groupId, Integer shId);

    /**
     * 删除评审小组（逻辑删除组和组员）
     */
    void delTeam(Integer shId, Long groupId);

    List<ProcessUserGroupBo> getUserGroupList(Integer shId, Integer type, Boolean isExpert);

    List<XhyProcessGroup> getGroupByIds(List<Long> groupIds);

    ProcessUserGroupBo groupDetail(Long id);

    /**
     * 管理端查看评审组详情：按当前登录租户校验组归属。
     */
    ProcessUserGroupBo groupDetail(Long id, Integer shId);

    /**
     * 根据groupIds获取用户组详情 携带用户信息
     * @param shId
     * @param groupIds
     * @return
     */
    List<ProcessUserGroupBo> groupDetailByIds(Integer shId, List<Long> groupIds);

    List<ProcessUserBo> searchUser(Integer shId, String searchText);

    List<ProcessUserBo> searchSubject(Integer shId, Integer type, String searchText);

    List<ProcessUserBo> searchCompany(Integer shId, String searchText);

    Integer addOrUpdateProcessTemplate(XhyProcessTemplate processTemplate);

    List<CascaderBo> groupUsers(Integer shId);

    /**
     * 机构操作人选项树：分支机构 → 任职（挂专委会档职务）/ 管理员，以及并列的
     * 理事会 → 职务（挂总会/理事会档职务，不再套「任职」中间层）。
     * <p>独立成一个接口（而不是塞进 groupUsers）：只有「审批节点」能选，
     * 由前端按节点类型决定是否合并进操作人下拉，避免入会/申报流程误配。
     */
    List<CascaderBo> branchOperateOptions(Integer shId);

    void delProcessTemplate(Integer shId, Integer id);

    XhyProcessGroupUser findOneByUserIdAndGroupId(Integer shId, Long userId, Long groupId);

    List<XhyProcessNode> findByNodeIds(List<Long> nodeIds);

    List<XhyProcessGroupUser> findByGroupId(Integer shId, Long groupId);

    List<XhyProcessGroupUser> findByGroupIds(Integer shId, List<Long> groupIds);

    List<XhyProcessNode> findNodesByTemplateIdsAndNodeType(Integer shId, List<Integer> processTemplateIds, String nodeType);

    List<String> findNodeTypeByProcessTemplateId(Integer shId, Integer processTemplateId);

    List<Long> findUserByGroupId(Integer shId, Long groupId);

    ProcessNodeBo addProcessNode(ProcessNodeBo processNodeBo);

    void updateProcessNode(ProcessNodeBo processNodeBo);

    void deleteProcessNode(Long id);

    /**
     * 管理端删除流程节点：按当前登录租户校验节点归属。
     */
    void deleteProcessNode(Long id, Integer shId);

    List<XhyProcessNode> findGeSortOrder(Integer shId, Integer processTemplateId, Integer sortOrder);

    List<Long> getOperateUsers(Integer shId, Long userId);

    List<XhyProcessNode> findNodesByTemplateId(Integer shId, Integer processTemplateId, Boolean onShow);

    List<XhyProcessNode> findNodesByTemplateId(Integer shId, Integer processTemplateId, Boolean onShow, List<String> nodeTypes);

    List<ProcessNodeBo> transNode(List<XhyProcessNode> nodeList);

    ProcessNodeBo transNode(XhyProcessNode node);

    XhyProcessNode findNodesByTemplateIdAndNodeType(Integer shId, Integer processTemplateId, String nodeType);

    List<ProcessNodeBo> getNodesByTemplateId(Integer shId, Integer templateId, List<String> nodeTypes);

    List<ProcessNodeBo> getMemberApplyNodes(Integer shId, Integer memberType, Integer applyType);

    void changeNodeSort(Long nodeId, Long nextNodeId);

    /**
     * 管理端交换节点顺序：按当前登录租户校验两个节点归属。
     */
    void changeNodeSort(Long nodeId, Long nextNodeId, Integer shId);

    XhyProcessTemplate getById(Integer templateId);

    /**
     * 管理端查看流程模板：按当前登录租户校验模板归属。
     */
    XhyProcessTemplate getById(Integer templateId, Integer shId);

    void updateProcessCc(Integer shId, Integer templateId, Long groupId);

    XhyProcessNode getFirstNode(Integer shId, Integer processTemplateId);

    XhyProcessNode getStartNode(Integer shId, Integer processTemplateId);

    ProcessNodeVo getNodeInfo(Integer shId, Long nodeId);

    List<CascaderBo> groupCompanyList(Integer shId);

    XhyProcessNode getNodeById(Long nodeId);

    void addTempGroup(AssignExpertDto dto);

    XhyProcessGroup getGroupById(Long groupId);

    Long saveGroupUser(ProcessGroupDto processGroupDto);

    Integer copyTemplate(Integer shId, Integer processTemplateId);

    Map<Integer, Boolean> getTemplateShowProcessByIds(List<Integer> processTemplateIds);

    Integer addTemplate(Integer shId, String title);

    List<ProcessGroupDto> existExpertGroups(Integer shId, Long expertGroupId);

    /**
     * 挂在该工作组下的流程组 id，含分配专家时新建的临时组。
     */
    List<Long> listGroupIdsByExpertGroupId(Integer shId, Long expertGroupId);

    void removeGroupUserByExpertGroup(Integer shId, Long expertGroupId, Long userId);

    XhyGlobalProcessConfig getProcessConfig(Integer shId);

    void updateProcessConfig(XhyGlobalProcessConfig processConfig);

    List<Long> getGroupIdsByUsername(Integer shId, String expertName);

    List<ProcessGroupUserDto> getGroupUsersByGroupIds(Integer shId, List<Long> groupIds);

    List<ProcessGroupUserDto> getGroupByUserIds(Integer shId, List<Long> userIds);

    List<XhyProcessNode> getNodeByIds(Integer shId, List<Long> nodeIds);
}
