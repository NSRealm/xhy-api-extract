package com.shy.db.service.impl;

import com.shy.common.event.ChamberInitEvent;
import cn.hutool.core.exceptions.ValidateException;
import com.shy.db.dao.XhyCompanyEmployeePermissionMapper;
import com.shy.db.entity.XhyCompanyEmployeePermission;
import com.shy.db.entity.XhyMember;
import com.shy.db.entity.XhyUser;
import com.shy.db.entity.ZpRole;
import com.shy.db.enums.RoleLevelEnum;
import com.shy.db.service.MemberRoleService;
import com.shy.db.service.MemberQueryService;
import com.shy.db.service.UserService;
import com.shy.db.service.XhyCompanyEmployeePermissionService;
import com.shy.db.util.ZPExample;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class XhyCompanyEmployeePermissionServiceImpl implements XhyCompanyEmployeePermissionService {

    private final XhyCompanyEmployeePermissionMapper companyEmployeePermissionMapper;

    private final UserService userService;

    private final MemberQueryService memberQueryService;

    private final MemberRoleService memberRoleService;

    public XhyCompanyEmployeePermissionServiceImpl(XhyCompanyEmployeePermissionMapper companyEmployeePermissionMapper,
                                                   UserService userService,
                                                   MemberQueryService memberQueryService,
                                                   MemberRoleService memberRoleService) {
        this.companyEmployeePermissionMapper = companyEmployeePermissionMapper;
        this.userService = userService;
        this.memberQueryService = memberQueryService;
        this.memberRoleService = memberRoleService;
    }

    @Override
    public XhyCompanyEmployeePermission getPermissionConfig(Integer shId, Boolean authStatus) {
        ZPExample example = new ZPExample(XhyCompanyEmployeePermission.class);
        example.and()
                .andEqualTo("shId", shId)
                .andEqualTo("deleted", 0)
                .andEqualTo("type", authStatus ? 1 : 0);
        return companyEmployeePermissionMapper.selectByExampleLimitOne(example);
    }

    @Override
    public List<XhyCompanyEmployeePermission> getCompanyEmployeePermissionList(Integer shId) {
        ZPExample example = new ZPExample(XhyCompanyEmployeePermission.class);
        example.and()
                .andEqualTo("shId", shId)
                .andEqualTo("deleted", 0);
        List<XhyCompanyEmployeePermission> list = companyEmployeePermissionMapper.selectByExample(example);
        list.forEach(permission -> permission.setAllowCompanyMemberFeePayment(
                !Boolean.FALSE.equals(permission.getAllowCompanyMemberFeePayment())));
        return list;
    }

    @Override
    public void updateCompanyEmployeePermissionList(Integer shId, List<XhyCompanyEmployeePermission> list) {
        if (shId == null || shId <= 0 || list == null || list.isEmpty()) {
            throw new ValidateException("参数错误！");
        }
        Set<Integer> permissionIds = new HashSet<>();
        getCompanyEmployeePermissionList(shId).forEach(permission -> permissionIds.add(permission.getId()));
        if (list.stream().anyMatch(permission -> permission == null || permission.getId() == null
                || !permissionIds.contains(permission.getId()))) {
            throw new ValidateException("员工权限记录不存在或不属于当前协会！");
        }
        Date now = new Date();
        list.forEach(e -> {
            e.setShId(null);
            e.setType(null);
            e.setCreateTime(null);
            e.setUpdateTime(now);
            e.setDeleted(null);
        });
        companyEmployeePermissionMapper.batchUpdateSelective(list);
    }

    @Override
    public Integer getRoleCodeByResourceId(Long userId, Integer resourceId) {
        XhyUser theUser = userService.getById(userId);
        if (theUser == null || theUser.getCompanyId() == 0L) {
            return RoleLevelEnum.GUEST.getRoleCode();
        }

        return getRoleCodeByResourceId(theUser.getShId(), theUser.getCompanyId(), theUser.getAuthStatus(), resourceId);
    }

    @Override
    public Integer getRoleCodeByResourceId(Integer shId, Long companyId, Boolean authStatus, Integer resourceId) {
        Integer result = RoleLevelEnum.GUEST.getRoleCode();
        // 参数校验 参数不合法 或者没有绑定的单位 返回访客
        if (shId == null || companyId == null || companyId == 0L) {
            return result;
        }

        // 是否继承了该资源的权限
        Boolean hasAuthority = hasEmployeeResourceAuth(shId, authStatus, resourceId);
        if (hasAuthority) {
            // 查询该会员单位
            XhyMember member = memberQueryService.getByCompanyId(companyId);
            // 不是会员 或者过期了直接返回
            if (member == null || (member.getExpireTime() != null && member.getExpireTime().before(new Date()))) {
                return result;
            }
            // 返回该会员单位的会员权限 roleCode
            ZpRole role = memberRoleService.getRoleByMemberId(member.getId(), shId);
            return role.getRoleCode();
        }

        return result;
    }

    @Override
    public Map<String, Boolean> getAllResourceMap(Integer shId){
        Map<String, Boolean> result = new HashMap<>();
        //认证员工的权限
        XhyCompanyEmployeePermission hasAuth = getPermissionConfig(shId, true);
        result.put("1_1", hasAuth.getAddressBookAccess());
        result.put("2_1", hasAuth.getSupplyAccess());
        result.put("3_1", hasAuth.getDemandAccess());
        result.put("11_1", hasAuth.getSpecialFileAccess());
        result.put("12_1", hasAuth.getBusinessCardAccess());
        result.put("13_1", hasAuth.getEnjoyMemberPrice());
        result.put("14_1", hasAuth.getEnjoyMemberDiscountPrice());
        result.put("15_1", hasAuth.getPeriodicalAccess());
        //认证员工的权限
        XhyCompanyEmployeePermission noAuth = getPermissionConfig(shId, false);
        result.put("1_0", noAuth.getAddressBookAccess());
        result.put("2_0", noAuth.getSupplyAccess());
        result.put("3_0", noAuth.getDemandAccess());
        result.put("11_0", noAuth.getSpecialFileAccess());
        result.put("12_0", noAuth.getBusinessCardAccess());
        result.put("13_0", noAuth.getEnjoyMemberPrice());
        result.put("14_0", noAuth.getEnjoyMemberDiscountPrice());
        result.put("15_0", noAuth.getPeriodicalAccess());
        return result;
    }

    @Override
    public Boolean hasEmployeeResourceAuth(Integer shId, Boolean authStatus, Integer resourceId) {
        XhyCompanyEmployeePermission permissionConfig = getPermissionConfig(shId, authStatus);
        return hasEmployeeResourceAuth(permissionConfig, resourceId);
    }

    @Override
    public Boolean hasEmployeeResourceAuth(XhyCompanyEmployeePermission permissionConfig, Integer resourceId) {
        if (permissionConfig == null) {
            return false;
        }
        //如果继承全部会员权限
        if (permissionConfig.getMemberPermission()) {
            return true;
        }

        // 是否继承了权限
        Boolean hasAuthority = false;
        switch (resourceId) {
            case 1:
                // 通讯录
                hasAuthority = permissionConfig.getAddressBookAccess();
                break;
            case 2:
                // 供应
                hasAuthority = permissionConfig.getSupplyAccess();
                break;
            case 3:
                hasAuthority = permissionConfig.getDemandAccess();
                break;
            case 11:
                // 文件库
                hasAuthority = permissionConfig.getSpecialFileAccess();
                break;
            case 12:
                // 名片
                hasAuthority = permissionConfig.getBusinessCardAccess();
                break;
            case 13:
                // 活动会员价
                hasAuthority = permissionConfig.getEnjoyMemberPrice();
                break;
            case 14:
                // 会员折扣价
                hasAuthority = permissionConfig.getEnjoyMemberDiscountPrice();
                break;
            case 15:
                // 电子会刊
                hasAuthority = permissionConfig.getPeriodicalAccess();
                break;
            case 16:
                // 员工折扣
                hasAuthority = permissionConfig.getEnjoyEmployeeDiscount();
                break;
            default:
                break;
        }

        return hasAuthority;
    }

    /**
     * 初始化单位员工角色权限
     */
    @EventListener(ChamberInitEvent.class)
    public void initCompanyEmployeePermission(ChamberInitEvent event) {
        Integer shId = event.getChamberBo().getId();
        Date now = new Date();
        XhyCompanyEmployeePermission unAuditCompanyEmployeePermission = new XhyCompanyEmployeePermission(shId, 0,
                true, false, false, false,
                false, false, false, now, now, false);
        XhyCompanyEmployeePermission auditCompanyEmployeePermission = new XhyCompanyEmployeePermission(shId, 1,
                true, true, true, true,
                false, true, true, now, now, false);
        unAuditCompanyEmployeePermission.setAllowCompanyMemberFeePayment(true);
        auditCompanyEmployeePermission.setAllowCompanyMemberFeePayment(true);
        List<XhyCompanyEmployeePermission> permissionList = new ArrayList<>();
        permissionList.add(auditCompanyEmployeePermission);
        permissionList.add(unAuditCompanyEmployeePermission);
        companyEmployeePermissionMapper.batchInsertSelective(permissionList);
    }
}
