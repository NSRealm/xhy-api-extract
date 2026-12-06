package com.shy.db.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.exceptions.ValidateException;
import com.google.common.collect.Lists;
import com.shy.common.bo.ChamberBo;
import com.shy.common.dto.AssignExpertDto;
import com.shy.common.dto.ProcessGroupDto;
import com.shy.common.dto.ProcessGroupUserDto;
import com.shy.common.event.ChamberInitEvent;
import com.shy.common.process.CascaderBo;
import com.shy.common.process.ProcessNodeBo;
import com.shy.common.process.ProcessUserBo;
import com.shy.common.process.ProcessUserGroupBo;
import com.shy.common.process.enums.ProcessNodeTypeEnum;
import com.shy.common.process.enums.ProcessUserTypeEnum;
import com.shy.common.util.AssertUtils;
import com.shy.common.util.CommonUtil;
import com.shy.common.util.SequenceUtils;
import com.shy.common.vo.ProcessNodeVo;
import com.shy.db.dao.*;
import com.shy.db.entity.*;
import com.shy.db.service.*;
import com.shy.db.spi.dept.SecretariatDeptDto;
import com.shy.db.spi.dept.SecretariatDeptReadSpi;
import com.shy.db.spi.offer.MemberOfferReadSpi;
import com.shy.db.spi.offer.OfferJobBo;
import com.shy.db.util.ZPExample;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tk.mybatis.mapper.entity.Example;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author : zhaoli
 * @version : 1.0
 * @apiNote :
 * @since : 2023/9/27
 */
@Service
public class ProcessTemplateServiceImpl implements ProcessTemplateService {

    @Resource
    private XhyProcessTemplateMapper processTemplateMapper;
    @Resource
    private XhyProcessGroupMapper groupMapper;
    @Resource
    private XhyProcessGroupUserMapper groupUserMapper;
    @Resource
    private UserService userService;
    @Autowired
    private AdminService adminService;
    @Resource
    private XhyProcessNodeMapper processNodeMapper;
    @Resource
    private CompanyService companyService;
    /**
     * 部门数据（禅道 #4063）：流程域不依赖部门表 —— 部门清单、部门名、部门成员都经该 SPI 取（admin 域实现）
     */
    @Resource
    private SecretariatDeptReadSpi secretariatDeptReadSpi;
    @Autowired
    private FormService formService;
    @Resource
    private XhyGlobalProcessConfigMapper processConfigMapper;

    /** 任职只读（机构操作人下拉的职务列表：分支机构 / 理事会各取自己那一档职务） */
    @Resource
    private MemberOfferReadSpi memberOfferReadSpi;

    /** 机构操作人选项的固定 value 前缀（前端按前缀拼接叶子的值） */
    private static final String BRANCH_OPTION_ROOT = "branch";
    private static final String BRANCH_OPTION_OFFER_MODE = "branch-offer";
    private static final String BRANCH_OPTION_ADMIN = "branch-admin";
    /** 中间层节点的 type：不可作为操作人提交（只有叶子才有真正的 type） */
    private static final String BRANCH_OPTION_ROOT_TYPE = "branchRoot";
    private static final String BRANCH_OPTION_OFFER_MODE_TYPE = "branchOfferMode";

    /** 任职职务机构类型档位：2=专委会（分支机构在当前产品口径下就是专委会） */
    private static final int BRANCH_TYPE_SPECIAL_COMMITTEE = 2;

    /** 理事会操作人选项的固定 value 前缀（与分支机构同构，前端按前缀拼接叶子） */
    private static final String COUNCIL_OPTION_ROOT = "council";
    private static final String COUNCIL_OPTION_OFFER = "council-offer";
    private static final String COUNCIL_OPTION_ROOT_TYPE = "councilRoot";

    /** 任职职务机构类型档位：1=总会/理事会（职务设置「理事会」页签下的职务） */
    private static final int BRANCH_TYPE_COUNCIL = 1;

    @Override
    public List<XhyProcessTemplate> getTemplateList(Integer shId, String title) {
        ZPExample example = new ZPExample(XhyProcessTemplate.class);
        Example.Criteria criteria = example.and().andEqualTo("shId", shId)
                .andEqualTo("listShow", true)
                .andEqualTo("deleted", false);
        if (StringUtils.isNotBlank(title)) {
            criteria.andLike("name", "%" + title.trim() + "%");
        }
        example.setOrderByClause(" id desc ");
        return processTemplateMapper.selectByExample(example);
    }

    public XhyProcessGroup findByGroupName(Integer shId, String groupName) {
        ZPExample example = new ZPExample(XhyProcessGroup.class);
        example.and().andEqualTo("shId", shId).andEqualTo("groupName", groupName).andEqualTo("deleted", false);
        return groupMapper.selectByExampleLimitOne(example);
    }

    @EventListener(ChamberInitEvent.class)
    public void initDefaultTemplate(ChamberInitEvent event) {
        ChamberBo chamberBo = event.getChamberBo();
        Integer shId = chamberBo.getId();

        initProcessTemplateIfAbsent(shId, "秘书处内部发文流程");
        Integer articleBranchProcess = initProcessTemplateIfAbsent(shId, "分支机构发文流程");
        Integer articleMemberProcess = initProcessTemplateIfAbsent(shId, "会员投稿审核流程");
        Integer memberApplyProcess = initProcessTemplateIfAbsent(shId, "个人入会审核流程");
        Integer companyMemberApplyProcess = initProcessTemplateIfAbsent(shId, "单位入会审核流程");
        Integer memberOfferProcess = initProcessTemplateIfAbsent(shId, "任职申请审核流程");
        Integer expertApplyProcess = initProcessTemplateIfAbsent(shId, "专家审核流程");
        Integer expertPointApplyProcess = initProcessTemplateIfAbsent(shId, "专家积分申请流程");
        Integer memberPointApplyProcess = initProcessTemplateIfAbsent(shId, "会员积分申请流程");
        initProcessTemplateIfAbsent(shId, "从业注册登记流程");

        XhyGlobalProcessConfig processConfig = new XhyGlobalProcessConfig();
        processConfig.setId(chamberBo.getId());
        processConfig.setCreateTime(new Date());
        processConfig.setArticleBranch(articleBranchProcess);
        processConfig.setArticleMember(articleMemberProcess);
        processConfig.setArticleSecret(0);
        processConfig.setMemberApply(memberApplyProcess);
        processConfig.setMemberOfferApply(memberOfferProcess);
        processConfig.setCompanyMemberApply(companyMemberApplyProcess);
        processConfig.setExpertApply(expertApplyProcess);
        processConfig.setExpertPointApply(expertPointApplyProcess);
        processConfig.setMemberPointApply(memberPointApplyProcess);
        processConfigMapper.insertSelective(processConfig);
    }

    @Override
    public Integer initProcessTemplate(Integer shId, String templateName) {
        //初始化流程模板
        XhyProcessTemplate template = new XhyProcessTemplate();
        template.setName(templateName);
        template.setShId(shId);
        processTemplateMapper.insertSelective(template);

        //创建用户组
        XhyProcessGroup group = findByGroupName(shId, "秘书处");
        if (group == null) {
            group = new XhyProcessGroup();
            group.setId(SequenceUtils.getLongSequence());
            group.setShId(shId);
            group.setGroupName("秘书处");
            groupMapper.insertSelective(group);

            //向组里添加用户
            List<XhyAdmin> adminList = adminService.getAdminList(shId, 1);
            if (CollUtil.isNotEmpty(adminList)) {
                XhyProcessGroup finalGroup = group;
                adminList.forEach(e -> {
                    XhyProcessGroupUser groupUser = new XhyProcessGroupUser();
                    groupUser.setShId(shId);
                    groupUser.setSubjectId(e.getUserId());
                    groupUser.setGroupId(finalGroup.getId());
                    groupUserMapper.insertSelective(groupUser);
                });
            }
        }

        ProcessUserTypeEnum applyUser = ProcessUserTypeEnum.APPLY_USER;
        XhyProcessNode startNode = initNode(shId, template.getId(), "开始", ProcessNodeTypeEnum.START, 0L,
                applyUser.getType(), 1, applyUser.getDesc(), "0");

        XhyProcessNode auditNode = initNode(shId, template.getId(), "秘书处审核", ProcessNodeTypeEnum.OPERATION,
                group.getId(), ProcessUserTypeEnum.GROUP_ID.getType(), 2, "秘书处", group.getId().toString());

        XhyProcessNode endNode = initNode(shId, template.getId(), "结束", ProcessNodeTypeEnum.END, null,
                null, 4, null, "0");

        startNode.setPassId(auditNode.getId());
        //入会审核流程添加缴费节点
        if (templateName.contains("入会审核")) {
            XhyProcessNode payNode = initNode(shId, template.getId(), "会费缴纳", ProcessNodeTypeEnum.MEMBER_PAY, 0L,
                    applyUser.getType(), 3, applyUser.getDesc(), "0");
            auditNode.setPassId(payNode.getId());
            payNode.setPassId(endNode.getId());
            processNodeMapper.insertSelective(payNode);
        } else {
            auditNode.setPassId(endNode.getId());
        }

        auditNode.setRejectId(startNode.getId());

        processNodeMapper.insertSelective(startNode);
        processNodeMapper.insertSelective(auditNode);
        processNodeMapper.insertSelective(endNode);


        return template.getId();
    }

    private Integer initProcessTemplateIfAbsent(Integer shId, String templateName) {
        XhyProcessTemplate existTemplate = findTemplateByName(shId, templateName);
        return existTemplate != null ? existTemplate.getId() : initProcessTemplate(shId, templateName);
    }

    private XhyProcessTemplate findTemplateByName(Integer shId, String templateName) {
        ZPExample example = new ZPExample(XhyProcessTemplate.class);
        example.and().andEqualTo("shId", shId).andEqualTo("name", templateName).andEqualTo("deleted", false);
        example.setOrderByClause("id asc");
        return processTemplateMapper.selectByExampleLimitOne(example);
    }

    private XhyProcessNode initNode(Integer shId, Integer templateId, String nodeName, ProcessNodeTypeEnum nodeType,
                                    Long operateUserId, String operateUserType, Integer sortOrder,
                                    String operateUserName, String operateUserSelect) {
        XhyProcessNode node = new XhyProcessNode();
        node.setId(SequenceUtils.getLongSequence());
        node.setShId(shId);
        node.setTemplateId(templateId);
        node.setName(nodeName);
        node.setType(nodeType.getCode());
        node.setOperateUserId(operateUserId);
        node.setOperateUserType(operateUserType);
        node.setOperateUserName(operateUserName);
        node.setOperateUserSelect(operateUserSelect);
        node.setOnShow(true);
        node.setSortOrder(sortOrder);
        return node;
    }

    private void addOrUpdateGroup(XhyProcessGroup group) {
        if (!group.getTemporary()) {
            validGroupName(group);
        }
        if (group.getId() == null) {
            group.setId(SequenceUtils.getLongSequence());
            group.setCreateTime(new Date());
            group.setUpdateTime(new Date());
            group.setDeleted(false);
            groupMapper.insertSelective(group);
        } else {
            group.setUpdateTime(new Date());
            groupMapper.updateByPrimaryKeySelective(group);
        }
    }

    private void validGroupName(XhyProcessGroup group) {
        ZPExample example = new ZPExample(XhyProcessGroup.class);
        Example.Criteria criteria = example.and().andEqualTo("shId", group.getShId()).andEqualTo("deleted", false)
                .andEqualTo("type", group.getType())
                .andEqualTo("groupName", group.getGroupName());
        if (group.getId() != null) {
            criteria.andNotEqualTo("id", group.getId());
        }
        if (group.getExpertGroupId() != null && group.getExpertGroupId() != 0) {
            criteria.andEqualTo("expertGroupId", group.getExpertGroupId());
        }
        XhyProcessGroup exist = groupMapper.selectByExampleLimitOne(example);
        if (exist != null) {
            throw new ValidateException("组名已存在！");
        }
    }

    @Override
    public void delGroup(Long groupId) {
        delGroup(groupId, null);
    }

    @Override
    public void delGroup(Long groupId, Integer shId) {
        if (shId != null) {
            XhyProcessGroup group = groupMapper.selectByPrimaryKeyWithTenant(groupId, shId);
            if (group == null) {
                throw new ValidateException("评审组不存在！");
            }
        }
        groupMapper.logicDeleteById(groupId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delTeam(Integer shId, Long groupId) {
        XhyProcessGroup group = groupMapper.selectByPrimaryKey(groupId);
        if (group == null || Boolean.TRUE.equals(group.getDeleted())
                || !Objects.equals(group.getShId(), shId)
                || group.getExpertGroupId() == null || group.getExpertGroupId() <= 0
                || Boolean.TRUE.equals(group.getTemporary())) {
            throw new ValidateException("评审小组不存在");
        }
        // “是否已分配”以评审记录（xhy_expert_review_round / xhy_project_node_vote）为准，删除前已在 declare 侧校验
        ZPExample userExample = new ZPExample(XhyProcessGroupUser.class);
        userExample.and().andEqualTo("shId", shId)
                .andEqualTo("groupId", groupId).andEqualTo("deleted", false);
        XhyProcessGroupUser userUpdate = new XhyProcessGroupUser();
        userUpdate.setDeleted(true);
        userUpdate.setUpdateTime(new Date());
        groupUserMapper.updateByExampleSelective(userUpdate, userExample);

        groupMapper.logicDeleteById(groupId);
    }

    @Override
    public List<ProcessUserGroupBo> getUserGroupList(Integer shId, Integer type, Boolean isExpert) {
        return groupMapper.getUserGroupList(shId, type,isExpert);
    }

    @Override
    public List<XhyProcessGroupUser> findByGroupId(Integer shId, Long groupId){
        ZPExample example = new ZPExample(XhyProcessGroupUser.class);
        example.and().andEqualTo("shId", shId).andEqualTo("deleted", false)
        .andEqualTo("groupId", groupId);
        return groupUserMapper.selectByExample(example);
    }

    @Override
    public List<XhyProcessGroupUser> findByGroupIds(Integer shId, List<Long> groupIds){
        ZPExample example = new ZPExample(XhyProcessGroupUser.class);
        example.and().andEqualTo("shId", shId).andEqualTo("deleted", false)
                .andIn("groupId", groupIds);
        return groupUserMapper.selectByExample(example);
    }

    @Override
    public List<XhyProcessGroup> getGroupByIds(List<Long> groupIds){
        ZPExample example = new ZPExample(XhyProcessGroup.class);
        example.and().andIn("id", groupIds).andEqualTo("deleted", false);
        return groupMapper.selectByExample(example);
    }


    @Override
    public ProcessUserGroupBo groupDetail(Long id) {
        return groupDetail(id, null);
    }

    @Override
    public ProcessUserGroupBo groupDetail(Long id, Integer shId) {
        // 管理端必须按当前登录租户校验评审组归属，避免按 id 跨租户读取组员
        XhyProcessGroup group = shId == null
                ? groupMapper.selectByPrimaryKey(id)
                : groupMapper.selectByPrimaryKeyWithTenant(id, shId);
        if (group == null) {
            throw new ValidateException("当前组不存在");
        }
        return buildGroupDetail(group, id);
    }

    private ProcessUserGroupBo buildGroupDetail(XhyProcessGroup group, Long id) {
        ProcessUserGroupBo groupBo = new ProcessUserGroupBo();
        BeanUtils.copyProperties(group, groupBo);

        //查询流程组的用户信息
        List<XhyProcessGroupUser> groupUsers = findByGroupId(group.getShId(), id);
        List<Long> subjectIds = groupUsers.stream().map(XhyProcessGroupUser::getSubjectId).collect(Collectors.toList());
        if(group.getType() == 0){
            Map<Long, XhyUser> userMap = userService.getByIds(subjectIds);
            List<ProcessUserBo> userBoList = groupUsers.stream().map(e -> {
                XhyUser user = userMap.get(e.getSubjectId());
                ProcessUserBo userBo = new ProcessUserBo();
                userBo.setId(e.getSubjectId());
                userBo.setName(user.getUsername());
                userBo.setIsChecker(e.getIsChecker());
                userBo.setIsLeader(e.getIsLeader());
                return userBo;
            }).collect(Collectors.toList());
            groupBo.setGroupUserList(userBoList);
        }else{
            List<XhyCompany> companyList = companyService.getListByIds(subjectIds);
            groupBo.setGroupUserList(transCompany(companyList));
        }

        return groupBo;
    }

    /**
     * 根据groupIds获取用户组详情 携带用户信息
     */
    @Override
    public List<ProcessUserGroupBo> groupDetailByIds(Integer shId, List<Long> groupIds) {
        List<XhyProcessGroup> userGroup = getGroupByIds(groupIds);
        if(CollUtil.isEmpty(userGroup)){
            return Collections.emptyList();
        }

        //查询流程组关联的用户
        List<XhyProcessGroupUser> groupUsers = findByGroupIds(shId, groupIds);
        Map<Long, List<XhyProcessGroupUser>> groupUserMap = groupUsers.stream().collect(Collectors.groupingBy(XhyProcessGroupUser::getGroupId));

        Map<Long, List<XhyUser>> userMap = new HashMap<>();

        //查询用户信息
        List<Long> userIds = userGroup.stream().map(group -> groupUserMap.get(group.getId()))
                .filter(Objects::nonNull)
                .flatMap(List::stream)
                .map(XhyProcessGroupUser::getSubjectId)
                .distinct()
                .collect(Collectors.toList());
        if(CollUtil.isNotEmpty(userIds)){
            List<XhyUser> users = userService.getListByIds(userIds);
            userMap = users.stream().collect(Collectors.groupingBy(XhyUser::getId));
        }

        //构造响应对象
        Map<Long, List<XhyUser>> finalUserMap = userMap;
        return userGroup.stream().map(group -> {
            ProcessUserGroupBo groupBo = new ProcessUserGroupBo();
            BeanUtils.copyProperties(group, groupBo);
            //填充用户信息
            List<XhyProcessGroupUser> groupUserList = groupUserMap.get(group.getId());
            if (CollUtil.isNotEmpty(groupUserList)) {
                if (group.getType() == 0) {
                    List<XhyUser> userList = groupUserList.stream().map(groupUser -> finalUserMap.get(groupUser.getSubjectId()))
                            .filter(Objects::nonNull)
                            .flatMap(List::stream)
                            .collect(Collectors.toList());
                    groupBo.setGroupUserList(transUser(userList));
                }
            }
            return groupBo;
        }).collect(Collectors.toList());

    }

    private List<ProcessUserBo> transUser(List<XhyUser> users){
        return users.stream().map(e -> {
            ProcessUserBo userBo = new ProcessUserBo();
            userBo.setId(e.getId());
            userBo.setName(e.getUsername());
            userBo.setMobile(e.getMobile());
            return userBo;
        }).collect(Collectors.toList());
    }

    private List<ProcessUserBo> transCompany(List<XhyCompany> companyList){
        return companyList.stream().map(e -> {
            ProcessUserBo userBo = new ProcessUserBo();
            userBo.setId(e.getId());
            userBo.setName(e.getCompanyName());
            return userBo;
        }).collect(Collectors.toList());
    }

    public XhyProcessGroupUser findByGroupIdAndSubjectId(Integer shId, Long groupId, Long subjectId){
        ZPExample example = new ZPExample(XhyProcessGroupUser.class);
        example.and().andEqualTo("shId", shId).andEqualTo("deleted", false)
                .andEqualTo("groupId", groupId).andEqualTo("subjectId", subjectId);
        return groupUserMapper.selectByExampleLimitOne(example);
    }

    @Override
    public List<ProcessUserBo> searchSubject(Integer shId, Integer type, String searchText) {
        return type == 0 ? searchUser(shId, searchText) : searchCompany(shId, searchText);
    }

    @Override
    public List<ProcessUserBo> searchUser(Integer shId, String searchText) {
        List<XhyUser> users = userService.searchUser(shId, 4, searchText, 20);
        return transUser(users);
    }

    @Override
    public List<ProcessUserBo> searchCompany(Integer shId, String searchText) {
        List<XhyCompany> companyList = companyService.getByCompanyName(shId, searchText);
        return transCompany(companyList);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Integer addOrUpdateProcessTemplate(XhyProcessTemplate processTemplate) {

        // 编辑模板时按当前租户校验归属，防止按 id 改写其他租户的流程配置
        if (processTemplate.getId() != null && processTemplate.getShId() != null) {
            XhyProcessTemplate exists = processTemplateMapper.selectByPrimaryKeyWithTenant(processTemplate.getId(), processTemplate.getShId());
            AssertUtils.error(exists == null, "流程模板不存在！");
        }

        processTemplate.setUpdateTime(new Date());
        if(processTemplate.getId() == null){
            processTemplate.setCreateTime(new Date());
            processTemplate.setDeleted(false);
            processTemplateMapper.insertSelective(processTemplate);

            //初始化开始和结束节点
            initNode(processTemplate);
        }else{
            processTemplateMapper.updateByPrimaryKeySelective(processTemplate);
        }
        return  processTemplate.getId();
    }

    private void initNode(XhyProcessTemplate processTemplate){
        XhyProcessNode startNode = new XhyProcessNode();
        startNode.setId(SequenceUtils.getLongSequence());
        startNode.setName("开始");
        startNode.setTemplateId(processTemplate.getId());
        startNode.setShId(processTemplate.getShId());
        startNode.setSortOrder(1);
        startNode.setType(ProcessNodeTypeEnum.START.getCode());
        processNodeMapper.insertSelective(startNode);

        XhyProcessNode endNode = new XhyProcessNode();
        endNode.setId(SequenceUtils.getLongSequence());
        endNode.setName("结束");
        endNode.setTemplateId(processTemplate.getId());
        endNode.setShId(processTemplate.getShId());
        endNode.setSortOrder(2);
        endNode.setType(ProcessNodeTypeEnum.END.getCode());
        processNodeMapper.insertSelective(endNode);

    }

    @Override
    public List<CascaderBo> groupUsers(Integer shId) {
        //查询当前协会所有的流程用户
        List<XhyProcessGroupUser> groupUsers = findAllGroupUsers(shId, 0);
        List<Long> userIds = groupUsers.stream().map(XhyProcessGroupUser::getSubjectId).distinct().collect(Collectors.toList());
        Map<Long, List<XhyProcessGroupUser>>  groupMap = groupUsers.stream().collect(Collectors.groupingBy(XhyProcessGroupUser::getGroupId));

        //获取用户信息
        List<XhyUser> users = userService.getListByIds(userIds);
        Map<Long, XhyUser> userMap = users.stream().collect(Collectors.toMap(XhyUser::getId, e -> e, (a, b) -> a));
        //查询当前协会所有的流程用户组
        List<XhyProcessGroup> groups = findAllGroups(shId, 0);
        //组装ProcessUserBo数据
        List<CascaderBo> groupBoList = new ArrayList<>();

        //创建申请人选项
        groupBoList.add(CascaderBo.createApplyUser());

        for(XhyProcessGroup group : groups){
            CascaderBo groupBo = new CascaderBo();
            groupBo.setLabel(group.getGroupName());
            groupBo.setValue(group.getId().toString());
            groupBo.setIsExpert(group.getIsExpert());
            groupBo.setType(ProcessUserTypeEnum.GROUP_ID.getType());
            if(groupMap.containsKey(group.getId())){
                List<CascaderBo> children = new ArrayList<>();
                List<XhyProcessGroupUser> groupUserList = groupMap.get(group.getId());
                for(XhyProcessGroupUser groupUser : groupUserList){
                    CascaderBo userBo = new CascaderBo();
                    userBo.setValue(groupUser.getSubjectId().toString());
                    userBo.setLabel(userMap.getOrDefault(groupUser.getSubjectId(), new XhyUser()).getUsername());
                    userBo.setType(ProcessUserTypeEnum.USER_ID.getType());
                    children.add(userBo);
                }
                groupBo.setChildren(children);
            }
            groupBoList.add(groupBo);
        }

        // 秘书处部门（禅道 #4063）：与**用户组同级**并列作为操作人来源，不再包一层「秘书处部门」父节点。
        // 树形：部门（可整选＝该部门全员审批，type=dept）→ 部门成员（可展开选到个人，type=user）。
        // 成员一次批量取（循环外），用户信息一次 IN 查（不循环查库）。
        List<SecretariatDeptDto> deptList = secretariatDeptReadSpi.listDepts(shId);
        if (CommonUtil.collectionIsNotNull(deptList)) {
            List<Long> deptIds = deptList.stream().map(SecretariatDeptDto::getId).collect(Collectors.toList());
            Map<Long, List<Long>> deptUserMap = secretariatDeptReadSpi.mapUserIdsByDeptIds(shId, deptIds);
            List<Long> deptMemberIds = deptUserMap.values().stream().flatMap(List::stream).distinct()
                    .collect(Collectors.toList());
            Map<Long, XhyUser> deptMemberMap = userService.getListByIds(deptMemberIds).stream()
                    .collect(Collectors.toMap(XhyUser::getId, e -> e, (a, b) -> a));

            for (SecretariatDeptDto dept : deptList) {
                CascaderBo deptBo = new CascaderBo();
                deptBo.setLabel(dept.getDeptName());
                deptBo.setValue(dept.getId().toString());
                deptBo.setType(ProcessUserTypeEnum.DEPT.getType());
                List<CascaderBo> memberNodes = new ArrayList<>();
                for (Long memberId : deptUserMap.getOrDefault(dept.getId(), new ArrayList<>())) {
                    CascaderBo memberBo = new CascaderBo();
                    memberBo.setValue(memberId.toString());
                    memberBo.setLabel(deptMemberMap.getOrDefault(memberId, new XhyUser()).getUsername());
                    memberBo.setType(ProcessUserTypeEnum.USER_ID.getType());
                    memberNodes.add(memberBo);
                }
                deptBo.setChildren(memberNodes);
                groupBoList.add(deptBo);
            }
        }

        return groupBoList;
    }

    @Override
    public List<CascaderBo> branchOperateOptions(Integer shId) {
        // 两个顶级并列分组：「分支机构」（跟发起分会走）与「理事会」（固定总会）。
        // 值用字符串前缀而非裸 id：前端操作人映射表是按 value 扁平索引的，裸 id 会与 userId/groupId 撞键。
        List<CascaderBo> roots = new ArrayList<>();
        roots.add(buildBranchOptionRoot(shId));
        CascaderBo councilRoot = buildCouncilOptionRoot(shId);
        // 租户还没在职务设置里建理事会档职务时不下发该分组，避免出现选不到人的空壳
        if (councilRoot != null) {
            roots.add(councilRoot);
        }
        return roots;
    }

    /** 顶级「分支机构」：任职（该协会专委会档职务）+ 管理员 */
    private CascaderBo buildBranchOptionRoot(Integer shId) {
        CascaderBo root = new CascaderBo();
        root.setLabel("分支机构");
        root.setValue(BRANCH_OPTION_ROOT);
        // 中间层给专门 type + 置灰：前端据此禁止选中间层（选了会拼出非数字的操作人 id）
        root.setType(BRANCH_OPTION_ROOT_TYPE);
        root.setDisabled(true);
        List<CascaderBo> children = new ArrayList<>();
        children.add(buildOfferModeNode("任职", BRANCH_OPTION_OFFER_MODE, BRANCH_OPTION_OFFER_MODE_TYPE,
                ProcessUserTypeEnum.BRANCH_OFFER, memberOfferReadSpi.listOfferJobs(shId, BRANCH_TYPE_SPECIAL_COMMITTEE)));
        CascaderBo adminNode = new CascaderBo();
        adminNode.setLabel("管理员");
        adminNode.setValue(BRANCH_OPTION_ADMIN);
        adminNode.setType(ProcessUserTypeEnum.BRANCH_ADMIN.getType());
        children.add(adminNode);
        root.setChildren(children);
        return root;
    }

    /**
     * 顶级「理事会」：职务直接挂在一级下（不经「任职」中间层），没有管理员 —— 理事会不挂机构管理员。
     *
     * @return 该租户没有理事会档职务时返回 null（调用方据此不下发该分组）
     */
    private CascaderBo buildCouncilOptionRoot(Integer shId) {
        List<OfferJobBo> jobs = memberOfferReadSpi.listOfferJobs(shId, BRANCH_TYPE_COUNCIL);
        if (CollUtil.isEmpty(jobs)) {
            return null;
        }
        CascaderBo root = new CascaderBo();
        root.setLabel("理事会");
        root.setValue(COUNCIL_OPTION_ROOT);
        // 顶级置灰：只是分组，不能选；真正的叶子是职务
        root.setType(COUNCIL_OPTION_ROOT_TYPE);
        root.setDisabled(true);
        root.setChildren(buildOfferJobNodes(COUNCIL_OPTION_OFFER, ProcessUserTypeEnum.COUNCIL_OFFER, jobs));
        return root;
    }

    /**
     * 「任职」中间层：下挂职务叶子，叶子的 type 决定运行期按哪档机构取人。
     *
     * @param value    中间层 value，叶子值按「value-职务id」拼（前端按前缀扁平索引）
     * @param leafType 叶子的操作人类型（branchOffer）
     */
    private CascaderBo buildOfferModeNode(String label, String value, String type,
                                          ProcessUserTypeEnum leafType, List<OfferJobBo> jobs) {
        CascaderBo offerMode = new CascaderBo();
        offerMode.setLabel(label);
        offerMode.setValue(value);
        offerMode.setType(type);
        offerMode.setDisabled(true);
        offerMode.setChildren(buildOfferJobNodes(value, leafType, jobs));
        return offerMode;
    }

    /**
     * 职务叶子：value 用「前缀-职务id」，避免裸数字与 userId/groupId 撞键；type 决定运行期取人档位。
     *
     * @param valuePrefix 叶子 value 前缀（分支任职 / 理事会任职各一套）
     * @param leafType    叶子的操作人类型（branchOffer / councilOffer）
     */
    private List<CascaderBo> buildOfferJobNodes(String valuePrefix, ProcessUserTypeEnum leafType, List<OfferJobBo> jobs) {
        List<CascaderBo> jobNodes = new ArrayList<>();
        if (CollUtil.isEmpty(jobs)) {
            return jobNodes;
        }
        for (OfferJobBo job : jobs) {
            CascaderBo jobNode = new CascaderBo();
            jobNode.setLabel(job.getJobName());
            jobNode.setValue(valuePrefix + "-" + job.getJobId());
            jobNode.setType(leafType.getType());
            jobNode.setJobId(job.getJobId() == null ? null : job.getJobId().longValue());
            jobNodes.add(jobNode);
        }
        return jobNodes;
    }

    @Override
    public void delProcessTemplate(Integer shId, Integer id) {
        XhyProcessTemplate processTemplate = processTemplateMapper.selectByPrimaryKey(id);

        if(processTemplate != null && processTemplate.getShId().equals(shId)){
            processTemplateMapper.logicDeleteById(id);
        }
    }

    @Override
    public XhyProcessGroupUser findOneByUserIdAndGroupId(Integer shId, Long subjectId, Long groupId) {
        ZPExample example = new ZPExample(XhyProcessGroupUser.class);
        example.and().andEqualTo("shId", shId).andEqualTo("deleted", false)
        .andEqualTo("groupId", groupId).andEqualTo("subjectId", subjectId);
        return groupUserMapper.selectByExampleLimitOne(example);
    }

    @Override
    public List<XhyProcessNode> findByNodeIds(List<Long> nodeIds){
        if(CollUtil.isEmpty(nodeIds)){
            return new ArrayList<>();
        }
        ZPExample example = new ZPExample(XhyProcessNode.class);
        example.and().andEqualTo("deleted", false).andIn("id", nodeIds);
        return processNodeMapper.selectByExample(example);
    }

    @Override
    public List<ProcessNodeBo> getMemberApplyNodes(Integer shId, Integer memberType, Integer applyType) {
        XhyGlobalProcessConfig processConfig = getProcessConfig(shId);
        return getNodesByTemplateId(shId, processConfig.applyTemplate(applyType, memberType), null);
    }

    @Override
    public void changeNodeSort(Long nodeId, Long nextNodeId) {
        changeNodeSort(nodeId, nextNodeId, null);
    }

    @Override
    public void changeNodeSort(Long nodeId, Long nextNodeId, Integer shId) {
        // 管理端调整顺序时两个节点都必须属于当前登录租户，避免按 id 跨租户改写
        XhyProcessNode processNode = shId == null
                ? getNodeById(nodeId)
                : processNodeMapper.selectByPrimaryKeyWithTenant(nodeId, shId);
        XhyProcessNode nextNode = shId == null
                ? getNodeById(nextNodeId)
                : processNodeMapper.selectByPrimaryKeyWithTenant(nextNodeId, shId);
        if (processNode == null || nextNode == null) {
            throw new ValidateException("流程节点不存在！");
        }
        Integer tempSort = processNode.getSortOrder();
        processNode.setSortOrder(nextNode.getSortOrder());
        nextNode.setSortOrder(tempSort);
        processNodeMapper.updateByPrimaryKeySelective(processNode);
        processNodeMapper.updateByPrimaryKeySelective(nextNode);
    }

    @Override
    public XhyProcessTemplate getById(Integer templateId) {
        return getById(templateId, null);
    }

    @Override
    public XhyProcessTemplate getById(Integer templateId, Integer shId) {
        // 管理端按 id 查看模板时先校验租户归属，避免读取其他租户的流程配置
        XhyProcessTemplate template = shId == null
                ? processTemplateMapper.selectByPrimaryKey(templateId)
                : processTemplateMapper.selectByPrimaryKeyWithTenant(templateId, shId);
        if (shId != null && template == null) {
            throw new ValidateException("流程模板不存在！");
        }
        return template;
    }

    @Override
    public void updateProcessCc(Integer shId, Integer templateId, Long groupId) {
        processTemplateMapper.updateProcessCc(shId, templateId, groupId);
    }

    @Override
    public XhyProcessNode getFirstNode(Integer shId, Integer processTemplateId) {
        List<XhyProcessNode> processNodes = findNodesByTemplateId(shId, processTemplateId, true);
        Map<Long, XhyProcessNode> nodeMap = processNodes.stream().collect(Collectors.toMap(XhyProcessNode::getId, e -> e));
        XhyProcessNode startNode = processNodes.stream().filter(e -> Objects.equals(e.getType(), ProcessNodeTypeEnum.START.getCode())).findFirst().get();
        XhyProcessNode nextNode = nodeMap.get(startNode.getPassId());
        if(nextNode != null && Objects.equals(nextNode.getType(), ProcessNodeTypeEnum.COMPANY_AUDIT.getCode()) && nextNode.getOperateUserId() != null){
            ProcessUserGroupBo groupDetail = groupDetail(nextNode.getOperateUserId());
            nextNode.setGroupBo(groupDetail);
        }
        return nextNode;
    }

    @Override
    public XhyProcessNode getStartNode(Integer shId, Integer processTemplateId) {
        List<XhyProcessNode> processNodes = findNodesByTemplateId(shId, processTemplateId, true);
        return processNodes.stream().filter(e -> Objects.equals(e.getType(), ProcessNodeTypeEnum.START.getCode())).findFirst().get();
    }

    @Override
    public ProcessNodeVo getNodeInfo(Integer shId, Long nodeId) {
        ProcessNodeVo nodeVo = processNodeMapper.getNodeInfo(shId, nodeId);
        fillDeptOperatorName(shId, nodeId, nodeVo);
        return nodeVo;
    }

    /**
     * 节点信息里的操作人名：部门节点经 SPI 补部门名（禅道 #4063）。
     * <p>
     * 不在流程 XML 里 JOIN 业务表：process 的 SQL 保持只碰流程自己的表，部门数据统一经 SPI 拿。
     */
    private void fillDeptOperatorName(Integer shId, Long nodeId, ProcessNodeVo nodeVo) {
        if (nodeVo == null) {
            return;
        }
        XhyProcessNode node = getNodeById(nodeId);
        if (node == null || node.getOperateUserId() == null
                || !ProcessUserTypeEnum.DEPT.getType().equals(node.getOperateUserType())) {
            return;
        }
        String deptName = secretariatDeptReadSpi
                .mapDeptNameByIds(shId, Collections.singletonList(node.getOperateUserId()))
                .get(node.getOperateUserId());
        if (StringUtils.isNotBlank(deptName)) {
            nodeVo.setGroupName(deptName);
        }
    }

    @Override
    public List<CascaderBo> groupCompanyList(Integer shId) {
        //查询当前协会所有的流程用户组
        List<XhyProcessGroup> groups = findAllGroups(shId, 1);
        //组装ProcessUserBo数据
        List<CascaderBo> groupBoList = new ArrayList<>();

        if(groups != null && !groups.isEmpty()){
            for(XhyProcessGroup group : groups){
                CascaderBo groupBo = new CascaderBo();
                groupBo.setLabel(group.getGroupName());
                groupBo.setValue(group.getId().toString());
                groupBo.setType(ProcessUserTypeEnum.COMPANY.getType());
                groupBoList.add(groupBo);
            }
        }
        return groupBoList;
    }

    @Override
    public XhyProcessNode getNodeById(Long nodeId) {
        return processNodeMapper.selectByPrimaryKey(nodeId);
    }

    @Override
    public void addTempGroup(AssignExpertDto dto) {
        XhyProcessNode processNode = processNodeMapper.selectByPrimaryKey(dto.getNodeId());
        XhyProcessGroup group = new XhyProcessGroup();
        group.setId(SequenceUtils.getLongSequence());
        group.setIsExpert(ProcessNodeTypeEnum.isExpertNode(processNode.getType()));
        group.setTemporary(true);
        group.setShId(dto.getShId());
        group.setExpertGroupId(dto.getExpertGroupId());
        group.setCreateTime(new Date());
        groupMapper.insertSelective(group);

        dto.setGroupId(group.getId());

        List<XhyProcessGroupUser> groupUsers = dto.getUsers().stream().map(e -> {
            XhyProcessGroupUser groupUser = new XhyProcessGroupUser();
            groupUser.setGroupId(group.getId());
            groupUser.setShId(dto.getShId());
            groupUser.setSubjectId(e.getUserId());
            //校验和主评互斥
            groupUser.setIsLeader(e.getIsLeader());
            groupUser.setIsChecker((e.getIsLeader()==null || !e.getIsLeader())
                    && (e.getIsChecker()!=null && e.getIsChecker()));
            groupUser.setCreateTime(new Date());
            return groupUser;
        }).collect(Collectors.toList());
        groupUserMapper.batchInsertSelective(groupUsers);

    }

    @Override
    public XhyProcessGroup getGroupById(Long groupId) {
        return groupMapper.selectByPrimaryKey(groupId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long saveGroupUser(ProcessGroupDto dto) {
        // 更新已有评审组时先校验组归属，避免按 id 改写其他租户的组
        if (dto.getGroupId() != null && dto.getShId() != null) {
            XhyProcessGroup exists = groupMapper.selectByPrimaryKeyWithTenant(dto.getGroupId(), dto.getShId());
            AssertUtils.error(exists == null, "评审组不存在！");
        }
        //更新组
        XhyProcessGroup group = new XhyProcessGroup();
        group.setId(dto.getGroupId());
        group.setShId(dto.getShId());
        group.setType(dto.getType());
        group.setExpertGroupId(dto.getExpertGroupId());
        group.setIsExpert(dto.getIsExpert());
        group.setTemporary(dto.isTemporary());
        group.setGroupName(dto.getGroupName());
        addOrUpdateGroup(group);
        //更新组员
        if (CollUtil.isEmpty(dto.getUsers())) {
            deleteGroupUser(dto.getShId(), group.getId());
        } else {
            List<XhyProcessGroupUser> groupUser = findByGroupId(dto.getShId(), group.getId());
            Map<Long, XhyProcessGroupUser> existUsers = groupUser.stream().collect(Collectors.toMap(XhyProcessGroupUser::getSubjectId, e -> e));
            List<XhyProcessGroupUser> addGroupUsers = dto.getUsers().stream().filter(e -> !existUsers.containsKey(e.getUserId()))
                    .map(e -> {
                        XhyProcessGroupUser processUser = new XhyProcessGroupUser();
                        processUser.setGroupId(group.getId());
                        processUser.setShId(dto.getShId());
                        processUser.setIsChecker(e.getIsChecker());
                        processUser.setIsLeader(e.getIsLeader());
                        processUser.setCreateTime(new Date());
                        processUser.setSubjectId(e.getUserId());
                        return processUser;
                    }).collect(Collectors.toList());
            if (!addGroupUsers.isEmpty()) {
                groupUserMapper.batchInsertSelective(addGroupUsers);
            }
            List<XhyProcessGroupUser> updateGroupUsers = dto.getUsers().stream().filter(e -> existUsers.containsKey(e.getUserId()))
                    .map(e -> {
                        XhyProcessGroupUser exist = existUsers.get(e.getUserId());
                        exist.setIsChecker(e.getIsChecker());
                        exist.setIsLeader(e.getIsLeader());
                        exist.setUpdateTime(new Date());
                        return exist;
                    }).collect(Collectors.toList());

            List<Long> userIds = dto.getUsers().stream().map(ProcessGroupUserDto::getUserId).collect(Collectors.toList());
            List<XhyProcessGroupUser> deleteUsers = groupUser.stream().filter(e -> !userIds.contains(e.getSubjectId()))
                    .peek(e -> e.setDeleted(true))
                    .collect(Collectors.toList());
            updateGroupUsers.addAll(deleteUsers);
            if (!updateGroupUsers.isEmpty()) {
                groupUserMapper.batchUpdateSelective(updateGroupUsers);
            }
        }
        return group.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Integer copyTemplate(Integer shId, Integer processTemplateId) {
        XhyProcessTemplate processTemplate = processTemplateMapper.selectByPrimaryKey(processTemplateId);
        List<XhyProcessNode> nodeList = findNodesByTemplateId(shId, processTemplateId, null);

        processTemplate.setId(null);
        processTemplateMapper.insertSelective(processTemplate);
        Map<Long, Long> idMap = new HashMap<>(nodeList.size());
        nodeList.forEach(e -> {
            long id = SequenceUtils.getLongSequence();
            idMap.put(e.getId(), id);
            e.setId(id);
            e.setTemplateId(processTemplate.getId());
            if (ProcessNodeTypeEnum.isExpertNode(e.getType()) && e.getFormId() != null) {
                Long processForm = formService.copyForm(e.getFormId(), e.getName());
                e.setFormId(processForm);
            }
        });
        nodeList.forEach(e -> {
            e.setPassId(idMap.get(e.getPassId()));
            e.setRejectId(idMap.get(e.getRejectId()));
        });
        if (CollUtil.isNotEmpty(nodeList)) {
            processNodeMapper.batchInsertSelectiveWithoutGeneratedKeys(nodeList);
        }
        return processTemplate.getId();
    }

    @Override
    public Map<Integer, Boolean> getTemplateShowProcessByIds(List<Integer> processTemplateIds) {
        ZPExample example = new ZPExample(XhyProcessTemplate.class);
        example.and().andIn("id", processTemplateIds);
        return processTemplateMapper.selectByExample(example).stream().collect(Collectors.toMap(XhyProcessTemplate::getId, XhyProcessTemplate::getShowProcess));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Integer addTemplate(Integer shId, String title) {
        XhyProcessTemplate template = new XhyProcessTemplate();
        template.setName(title);
        template.setShId(shId);
        template.setListShow(false);
        processTemplateMapper.insertSelective(template);

        XhyProcessNode startNode = initNode(shId, template.getId(), "开始", ProcessNodeTypeEnum.START, 0L,
                ProcessUserTypeEnum.APPLY_USER.getType(), 1, ProcessUserTypeEnum.APPLY_USER.getDesc(), "0");
        XhyProcessNode endNode = initNode(shId, template.getId(), "结束", ProcessNodeTypeEnum.END, null,
                null, 4, null, "0");

        startNode.setPassId(endNode.getId());
        processNodeMapper.insertSelective(startNode);
        processNodeMapper.insertSelective(endNode);

        return template.getId();
    }

    @Override
    public List<ProcessGroupDto> existExpertGroups(Integer shId, Long expertGroupId) {
        ZPExample example = new ZPExample(XhyProcessGroup.class);
        example.and().andEqualTo("shId", shId).andEqualTo("expertGroupId", expertGroupId)
                .andEqualTo("temporary", false).andEqualTo("deleted", 0);
        List<XhyProcessGroup> groups = groupMapper.selectByExample(example);
        if (CollUtil.isEmpty(groups)) {
            return null;
        }
        List<Long> groupIds = groups.stream().map(XhyProcessGroup::getId).collect(Collectors.toList());
        List<XhyProcessGroupUser> groupUsers = findByGroupIds(shId, groupIds);
        List<Long> userIds = groupUsers.stream().map(XhyProcessGroupUser::getSubjectId).distinct().collect(Collectors.toList());
        Map<Long, XhyUser> userMap = userService.getByIds(userIds);
        Map<Long, List<XhyProcessGroupUser>> groupUserMap = groupUsers.stream().collect(Collectors.groupingBy(XhyProcessGroupUser::getGroupId));
        return groups.stream().map(e -> {
            ProcessGroupDto processGroupDto = new ProcessGroupDto();
            processGroupDto.setGroupId(e.getId());
            processGroupDto.setShId(e.getShId());
            processGroupDto.setGroupName(e.getGroupName());
            List<XhyProcessGroupUser> groupUserList = groupUserMap.getOrDefault(e.getId(), new ArrayList<>());
            List<ProcessGroupUserDto> userList = groupUserList.stream().map(g -> {
                ProcessGroupUserDto groupUser = new ProcessGroupUserDto();
                groupUser.setUserId(g.getSubjectId());
                groupUser.setIsChecker(g.getIsChecker());
                groupUser.setIsLeader(g.getIsLeader());
                XhyUser user = userMap.getOrDefault(g.getSubjectId(), new XhyUser());
                groupUser.setUsername(user.getUsername());
                groupUser.setCompanyName(user.getCompanyName());
                groupUser.setMobile(user.getMobile());
                return groupUser;
            }).collect(Collectors.toList());
            processGroupDto.setUsers(userList);
            return processGroupDto;
        }).collect(Collectors.toList());
    }

    @Override
    public void removeGroupUserByExpertGroup(Integer shId, Long expertGroupId, Long userId) {
        List<XhyProcessGroup> groupList = getGroupByExpertGroupId(shId, expertGroupId);
        if (CollUtil.isEmpty(groupList)) {
            return;
        }
        List<Long> groupIds = groupList.stream().map(XhyProcessGroup::getId).collect(Collectors.toList());
        ZPExample example = new ZPExample(XhyProcessGroupUser.class);
        example.and().andEqualTo("shId",shId).andIn("groupId", groupIds).andEqualTo("subjectId", userId);
        XhyProcessGroupUser record = new XhyProcessGroupUser();
        record.setDeleted(true);
        record.setUpdateTime(new Date());
        groupUserMapper.updateByExampleSelective(record, example);
    }

    @Override
    public XhyGlobalProcessConfig getProcessConfig(Integer shId) {
        return processConfigMapper.selectByPrimaryKey(shId);
    }

    @Override
    public void updateProcessConfig(XhyGlobalProcessConfig processConfig) {
        processConfig.setUpdateTime(new Date());
        processConfigMapper.updateByPrimaryKeySelective(processConfig);
    }

    @Override
    public List<Long> getGroupIdsByUsername(Integer shId, String expertName) {
        return groupUserMapper.getGroupIdsByUsername(shId, expertName);
    }

    @Override
    public List<ProcessGroupUserDto> getGroupUsersByGroupIds(Integer shId, List<Long> groupIds) {
        if (CollUtil.isEmpty(groupIds)) {
            return Collections.emptyList();
        }
        List<XhyProcessGroup> groupList = getGroupByIds(groupIds);
        Map<Long, XhyProcessGroup> groupMap = groupList.stream().collect(Collectors.toMap(XhyProcessGroup::getId, e -> e));

        ZPExample example = new ZPExample(XhyProcessGroupUser.class);
        example.or().andEqualTo("shId", shId).andIn("groupId", groupIds)
                .andEqualTo("deleted", 0);
        List<XhyProcessGroupUser> groupUsers = groupUserMapper.selectByExample(example);
        List<Long> userIds = groupUsers.stream().map(XhyProcessGroupUser::getSubjectId).distinct().collect(Collectors.toList());
        Map<Long, XhyUser> userMap = userService.getByIds(userIds);

        return groupUsers.stream().map(e -> {
            XhyProcessGroup group = groupMap.getOrDefault(e.getGroupId(), new XhyProcessGroup());
            ProcessGroupUserDto groupUser = new ProcessGroupUserDto();
            XhyUser user = userMap.getOrDefault(e.getSubjectId(), new XhyUser());
            groupUser.setIsChecker(e.getIsChecker());
            groupUser.setIsLeader(e.getIsLeader());
            groupUser.setUserId(e.getSubjectId());
            groupUser.setUsername(user.getUsername());
            groupUser.setCompanyName(user.getCompanyName());
            groupUser.setMobile(user.getMobile());
            groupUser.setGroupId(e.getGroupId());
            groupUser.setGroupName(group.getGroupName());
            groupUser.setTemporary(group.getTemporary());
            return groupUser;
        }).collect(Collectors.toList());
    }

    @Override
    public List<ProcessGroupUserDto> getGroupByUserIds(Integer shId, List<Long> userIds) {
        if (CollUtil.isEmpty(userIds)) {
            return Collections.emptyList();
        }
        ZPExample example = new ZPExample(XhyProcessGroupUser.class);
        example.and().andEqualTo("shId", shId).andIn("subjectId", userIds)
                .andEqualTo("deleted", 0);
        List<XhyProcessGroupUser> groupUsers = groupUserMapper.selectByExample(example);
        return groupUsers.stream().map(e -> {
            ProcessGroupUserDto groupUserDto = new ProcessGroupUserDto();
            groupUserDto.setUserId(e.getSubjectId());
            groupUserDto.setGroupId(e.getGroupId());
            groupUserDto.setIsLeader(e.getIsLeader());
            groupUserDto.setIsChecker(e.getIsChecker());
            return groupUserDto;
        }).collect(Collectors.toList());
    }

    @Override
    public List<XhyProcessNode> getNodeByIds(Integer shId, List<Long> nodeIds) {
        ZPExample example = new ZPExample(XhyProcessNode.class);
        example.and().andEqualTo("shId", shId).andIn("id", nodeIds)
                .andEqualTo("deleted", 0);
        return processNodeMapper.selectByExample(example);
    }

    @Override
    public List<Long> listGroupIdsByExpertGroupId(Integer shId, Long expertGroupId) {
        return getGroupByExpertGroupId(shId, expertGroupId).stream()
                .map(XhyProcessGroup::getId).collect(Collectors.toList());
    }

    private List<XhyProcessGroup> getGroupByExpertGroupId(Integer shId, Long expertGroupId) {
        ZPExample example = new ZPExample(XhyProcessGroup.class);
        example.and().andEqualTo("shId", shId).andEqualTo("expertGroupId", expertGroupId)
                .andEqualTo("deleted", 0);
        return groupMapper.selectByExample(example);
    }

    private void deleteGroupUser(Integer shId, Long groupId) {
        ZPExample example = new ZPExample(XhyProcessGroupUser.class);
        example.or().andEqualTo("shId", shId).andEqualTo("groupId", groupId);
        XhyProcessGroupUser groupUser = new XhyProcessGroupUser();
        groupUser.setDeleted(true);
        groupUserMapper.updateByExampleSelective(groupUser, example);
    }

    @Override
    public List<String> findNodeTypeByProcessTemplateId(Integer shId, Integer processTemplateId) {
        List<XhyProcessNode> processNodes = findNodesByTemplateId(shId, processTemplateId, null);
        return processNodes.stream().map(XhyProcessNode::getType).distinct().collect(Collectors.toList());
    }

    @Override
    public List<Long> findUserByGroupId(Integer shId, Long groupId) {
        return groupUserMapper.findUserByGroupId(shId, groupId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ProcessNodeBo addProcessNode(ProcessNodeBo processNodeBo){
        // 新增节点必须挂在本租户的流程模板下，避免把节点写入其他租户模板
        if (processNodeBo.getTemplateId() != null && processNodeBo.getShId() != null) {
            XhyProcessTemplate template = processTemplateMapper.selectByPrimaryKeyWithTenant(processNodeBo.getTemplateId(), processNodeBo.getShId());
            AssertUtils.error(template == null, "流程模板不存在！");
        }
        processNodeBo.setIsAdd(true);
        //处理节点顺序
        List<XhyProcessNode> needMoveNodes = findGeSortOrder(processNodeBo.getShId(), processNodeBo.getTemplateId(), processNodeBo.getSortOrder());
        for(XhyProcessNode item : needMoveNodes){
            item.setSortOrder(item.getSortOrder() + 1);
        }
        if (!needMoveNodes.isEmpty()) {
            processNodeMapper.batchUpdateSelective(needMoveNodes);
        }

        XhyProcessNode processNode = genProcessNode(processNodeBo);

        processNodeMapper.insertSelective(processNode);
        processNodeBo.setId(processNode.getId());

        return processNodeBo;
    }


    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateProcessNode(ProcessNodeBo processNodeBo){
        // 编辑节点时按当前租户校验节点归属，避免按 id 改写其他租户节点
        if (processNodeBo.getId() != null && processNodeBo.getShId() != null) {
            XhyProcessNode exists = processNodeMapper.selectByPrimaryKeyWithTenant(processNodeBo.getId(), processNodeBo.getShId());
            AssertUtils.error(exists == null, "流程节点不存在！");
        }
        // 同时校验节点被移动到的目标模板归属，避免把节点挂到其他租户模板
        if (processNodeBo.getTemplateId() != null && processNodeBo.getShId() != null) {
            XhyProcessTemplate template = processTemplateMapper.selectByPrimaryKeyWithTenant(processNodeBo.getTemplateId(), processNodeBo.getShId());
            AssertUtils.error(template == null, "流程模板不存在！");
        }
        //生成节点ID
        XhyProcessNode processNode = genProcessNode(processNodeBo);
        if(processNode.getTemplateId() == null){
            //防止数据丢失
            processNodeMapper.updateByPrimaryKeySelective(processNode);
        }else{
            processNodeMapper.updateByPrimaryKey(processNode);
        }
    }


    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteProcessNode(Long nodeId) {
        deleteProcessNode(nodeId, null);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteProcessNode(Long nodeId, Integer shId) {
        // 管理端删除节点前按当前登录租户校验归属，避免按 id 删除其他租户的流程节点
        XhyProcessNode processNode = shId == null
                ? processNodeMapper.selectByPrimaryKey(nodeId)
                : processNodeMapper.selectByPrimaryKeyWithTenant(nodeId, shId);
        if (processNode == null) {
            throw new ValidateException("流程节点不存在！");
        }

        processNodeMapper.logicDeleteById(nodeId);
        //处理节点顺序
        List<XhyProcessNode> needMoveNodes = findGeSortOrder(processNode.getShId(), processNode.getTemplateId(), processNode.getSortOrder());
        for(XhyProcessNode item : needMoveNodes){
            item.setSortOrder(item.getSortOrder() - 1);
        }
        if (!needMoveNodes.isEmpty()) {
            processNodeMapper.batchUpdateSelective(needMoveNodes);
        }

        //清空通过和驳回节点
        processNodeMapper.clearPassId(processNode.getShId(), processNode.getTemplateId(), nodeId);
        processNodeMapper.clearRejectId(processNode.getShId(), processNode.getTemplateId(), nodeId);
    }


    private XhyProcessNode genProcessNode(ProcessNodeBo processNodeBo){
        XhyProcessNode processNode = new XhyProcessNode();
        BeanUtils.copyProperties(processNodeBo, processNode);
        Long nodeId = processNodeBo.getId() == null ? SequenceUtils.getLongSequence() : processNodeBo.getId();
        processNode.setId(nodeId);
        if(processNodeBo.getRejectId() != null){
            // 驳回/通过节点也必须属于当前租户，避免把节点链路指向其他租户
            XhyProcessNode rejectNode = processNodeBo.getShId() == null
                    ? processNodeMapper.selectByPrimaryKey(processNodeBo.getRejectId())
                    : processNodeMapper.selectByPrimaryKeyWithTenant(processNodeBo.getRejectId(), processNodeBo.getShId());
            AssertUtils.error(rejectNode == null, "驳回节点不存在！");
            AssertUtils.error(!rejectNode.getType().equals(ProcessNodeTypeEnum.END.getCode())
                    && rejectNode.getSortOrder() >= processNodeBo.getSortOrder(), "驳回节点只能在当前节点上方或是结束节点！");

            processNode.setRejectId(processNodeBo.getRejectId());
        }
        if(processNodeBo.getPassId() != null){
            XhyProcessNode passNode = processNodeBo.getShId() == null
                    ? processNodeMapper.selectByPrimaryKey(processNodeBo.getPassId())
                    : processNodeMapper.selectByPrimaryKeyWithTenant(processNodeBo.getPassId(), processNodeBo.getShId());
            AssertUtils.error(passNode == null, "通过节点不存在！");
            AssertUtils.error(passNode.getSortOrder() <= processNodeBo.getSortOrder(), "通过节点只能在当前节点下方！");
            processNode.setPassId(processNodeBo.getPassId());
        }
        if(CommonUtil.collectionIsNotNull(processNodeBo.getOperatorId())){
            processNode.setOperateUserSelect(StringUtils.join(processNodeBo.getOperatorId(), ","));
        }
        //保存审批用户信息
        if(CommonUtil.collectionIsNotNull(processNodeBo.getApprovers())){
            ProcessUserBo processUserBo = processNodeBo.getApprovers().get(0);
            processNode.setOperateUserId(processUserBo.getId());
            processNode.setOperateUserType(processUserBo.getType());
            processNode.setOperateUserName(processUserBo.getName());
        }else{
            if(ProcessNodeTypeEnum.START.getCode().equals(processNodeBo.getType())){
                processNode.setOperateUserId(0L);
                processNode.setOperateUserType(ProcessUserTypeEnum.APPLY_USER.getType());
            }
        }
        processNode.setDeleted(false);
        processNode.setOnShow(true);
        validateBranchOperateUser(processNode);
        return processNode;
    }

    /**
     * 机构操作人（分支机构 / 理事会）的配置校验。
     * <p>为什么必须在后端校验而不是只靠前端：无专用 Handler 的节点会走 DefaultNodeHandler →
     * useDefaultOperateUser，会把职务 id 当成操作人写进流程实例，配错了很难排查。
     */
    private void validateBranchOperateUser(XhyProcessNode node) {
        String operateUserType = node.getOperateUserType();
        // 防御：前端若把「分支机构 / 任职」这类中间层当操作人提交（value 不是数字），直接拒绝；
        // 理事会没有中间层，其顶级分组同样要挡掉
        AssertUtils.error(BRANCH_OPTION_ROOT_TYPE.equals(operateUserType)
                || BRANCH_OPTION_OFFER_MODE_TYPE.equals(operateUserType)
                || COUNCIL_OPTION_ROOT_TYPE.equals(operateUserType), "请选择具体职务或机构管理员");
        boolean isBranchOffer = ProcessUserTypeEnum.BRANCH_OFFER.getType().equals(operateUserType);
        boolean isCouncilOffer = ProcessUserTypeEnum.COUNCIL_OFFER.getType().equals(operateUserType);
        boolean isOffer = isBranchOffer || isCouncilOffer;
        boolean isAdmin = ProcessUserTypeEnum.BRANCH_ADMIN.getType().equals(operateUserType);
        if (!isOffer && !isAdmin) {
            return;
        }
        // 部分更新（只改表单/名称）时 BO 不带 type，此时不做节点类型校验
        if (StringUtils.isNotBlank(node.getType())) {
            AssertUtils.error(!ProcessNodeTypeEnum.OPERATION.getCode().equals(node.getType()),
                    "该节点类型不支持机构操作人");
        }
        if (!isOffer) {
            return;
        }
        AssertUtils.error(node.getOperateUserId() == null || node.getOperateUserId() <= 0, "请选择职务");
        // 职务归属与档位必须能按租户校验：shId 缺失时无法判断职务是否属于本租户、档位是否匹配，
        // 配错后运行期取不到人、静默自动通过，因此直接拒绝，不再放行
        AssertUtils.error(node.getShId() == null, "节点缺少所属机构信息，请刷新页面后重试");
        // 两档职务不能混配：理事会节点只能选 branch_type=1 的职务，分支机构节点只能选 branch_type=2 的
        int jobBranchType = isCouncilOffer ? BRANCH_TYPE_COUNCIL : BRANCH_TYPE_SPECIAL_COMMITTEE;
        List<OfferJobBo> jobs = memberOfferReadSpi.listOfferJobs(node.getShId(), jobBranchType);
        boolean jobExists = CollUtil.isNotEmpty(jobs) && jobs.stream()
                .anyMatch(job -> job.getJobId() != null
                        && job.getJobId().longValue() == node.getOperateUserId().longValue());
        AssertUtils.error(!jobExists, "职务不存在");
    }

    @Override
    public List<XhyProcessNode> findGeSortOrder(Integer shId, Integer processTemplateId, Integer sortOrder){
        ZPExample example = new ZPExample(XhyProcessNode.class);
        example.and().andEqualTo("shId", shId).andEqualTo("deleted", false)
                .andEqualTo("templateId", processTemplateId).andGreaterThanOrEqualTo("sortOrder", sortOrder);
        return processNodeMapper.selectByExample(example);
    }

    /**
     * 查找我所在的流程组
     */
    @Override
    public List<Long> getOperateUsers(Integer shId, Long userId){
        List<Long> operateUsers = new ArrayList<>();
        operateUsers.add(userId);
        XhyAdmin admin = adminService.getByUserId(userId);
        //超管和技术支持能看到所有待办
        if (admin != null && admin.getIsAdmin() >= 3) {
            List<XhyProcessGroup> groupList = getGroupsByShId(shId);
            List<Long> groupIds = groupList.stream().map(XhyProcessGroup::getId).collect(Collectors.toList());
            operateUsers.addAll(groupIds);
            // 禅道 #4063：部门节点的 operate_user 存的是部门id，超管视图也要带上，否则超管看不到部门节点的待办
            List<SecretariatDeptDto> deptList = secretariatDeptReadSpi.listDepts(shId);
            if (CommonUtil.collectionIsNotNull(deptList)) {
                operateUsers.addAll(deptList.stream().map(SecretariatDeptDto::getId).collect(Collectors.toList()));
            }
        } else {
            List<Long> groupIds = groupUserMapper.findGroupByUserId(shId, userId);
            operateUsers.addAll(groupIds);
            // 禅道 #4063：加上「用户所在部门id」——部门id 与用户组id 同源雪花，混进同一个 operate_user IN 列表不会碰撞
            operateUsers.addAll(secretariatDeptReadSpi.listDeptIdsByUserId(shId, userId));
        }

        return operateUsers;
    }

    private List<XhyProcessGroup> getGroupsByShId(Integer shId) {
        ZPExample example = new ZPExample(XhyProcessGroup.class);
        example.and().andEqualTo("shId", shId).andEqualTo("deleted", false);
        return groupMapper.selectByExample(example);
    }

    @Override
    public List<XhyProcessNode> findNodesByTemplateId(Integer shId, Integer processTemplateId, Boolean onShow) {
        return findNodesByTemplateId(shId, processTemplateId, onShow, null);
    }

    @Override
    public List<XhyProcessNode> findNodesByTemplateId(Integer shId, Integer processTemplateId, Boolean onShow, List<String> nodeTypes) {
        ZPExample example = new ZPExample(XhyProcessNode.class);
        Example.Criteria criteria = example.and().andEqualTo("shId", shId).andEqualTo("deleted", false)
                .andEqualTo("templateId", processTemplateId);
        if(onShow != null){
            criteria.andEqualTo("onShow", onShow);
        }
        if(CollUtil.isNotEmpty(nodeTypes)){
            criteria.andIn("type", nodeTypes);
        }
        example.setOrderByClause(" sort_order ");
        return processNodeMapper.selectByExample(example);
    }

    @Override
    public List<ProcessNodeBo> transNode(List<XhyProcessNode> nodeList) {
        List<ProcessNodeBo> result = new ArrayList<>();
        for(XhyProcessNode item : nodeList){
            result.add(transNode(item));
        }
        return result;
    }

    @Override
    public ProcessNodeBo transNode(XhyProcessNode node) {
        ProcessNodeBo nodeBo = new ProcessNodeBo();
        BeanUtils.copyProperties(node, nodeBo);
        nodeBo.setId(node.getId());
        if(node.getRejectId() != null){
            nodeBo.setRejectId(node.getRejectId());
        }
        if(node.getPassId() != null){
            nodeBo.setPassId(node.getPassId());
        }

        if(node.getOperateUserId() != null){
            ProcessUserBo processUserBo = new ProcessUserBo();
            processUserBo.setId(node.getOperateUserId());
            processUserBo.setType(node.getOperateUserType());
            processUserBo.setName(node.getOperateUserName());
            nodeBo.setApprovers(Lists.newArrayList(processUserBo));
        }

        if(CommonUtil.isNotBlank(node.getOperateUserSelect())){
            nodeBo.setOperatorId(Lists.newArrayList(node.getOperateUserSelect().split(",")));
        }

        return nodeBo;
    }

    @Override
    public XhyProcessNode findNodesByTemplateIdAndNodeType(Integer shId, Integer processTemplateId, String nodeType) {
        ZPExample example = new ZPExample(XhyProcessNode.class);
        example.and().andEqualTo("shId", shId).andEqualTo("templateId", processTemplateId)
                .andEqualTo("type", nodeType).andEqualTo("deleted", false);
        return processNodeMapper.selectByExampleLimitOne(example);
    }

    @Override
    public List<XhyProcessNode> findNodesByTemplateIdsAndNodeType(Integer shId, List<Integer> processTemplateIds, String nodeType) {
        ZPExample example = new ZPExample(XhyProcessNode.class);
        Example.Criteria criteria = example.and().andEqualTo("shId", shId).andIn("templateId", processTemplateIds)
                .andEqualTo("deleted", false);
        if(CommonUtil.isNotBlank(nodeType)){
            criteria.andEqualTo("type", nodeType);
        }
        return processNodeMapper.selectByExample(example);
    }

    @Override
    public List<ProcessNodeBo> getNodesByTemplateId(Integer shId, Integer templateId, List<String> nodeTypes) {
        List<XhyProcessNode> processNodes = findNodesByTemplateId(shId, templateId, true, nodeTypes);
        List<ProcessNodeBo> processNodeBos = new ArrayList<>();
        if(CommonUtil.collectionIsNotNull(processNodes)){
            processNodeBos = transNode(processNodes);
        }
        return processNodeBos;
    }

    public List<XhyProcessGroup> findAllGroups(Integer shId, Integer type) {
        ZPExample example = new ZPExample(XhyProcessGroup.class);
        example.and().andEqualTo("shId", shId).andEqualTo("deleted", false)
                .andEqualTo("temporary", 0)
                .andEqualTo("type", type);
        return groupMapper.selectByExample(example);
    }

    public List<XhyProcessGroupUser> findAllGroupUsers(Integer shId, Integer type) {
        return groupUserMapper.findAllGroupUsers(shId, type);
    }

}
