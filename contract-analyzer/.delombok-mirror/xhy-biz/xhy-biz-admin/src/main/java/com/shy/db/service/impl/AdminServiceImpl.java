package com.shy.db.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.exceptions.ValidateException;
import com.shy.common.auth.entity.PrincipalType;
import com.shy.common.auth.entity.XhyPrincipal;
import com.shy.common.bo.UserBo;
import com.shy.common.enums.AdminTypeEnum;
import com.shy.common.exception.BizException;
import com.shy.common.util.*;
import com.shy.db.dao.XhyAdminMapper;
import com.shy.db.entity.TkChamber;
import com.shy.db.entity.XhyAdmin;
import com.shy.db.entity.XhyAdminUserRole;
import com.shy.db.entity.XhyUser;
import com.shy.db.service.AdminService;
import com.shy.db.service.AdminUserRoleService;
import com.shy.db.service.TechSupportChamberService;
import com.shy.db.service.UserService;
import com.shy.db.spi.member.ChamberBranchReadSpi;
import com.shy.db.util.ZPExample;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.security.NoSuchAlgorithmException;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 管理员扩展表 xhy_admin
 */
@Service
public class AdminServiceImpl implements AdminService {

    @Autowired
    private XhyAdminMapper adminMapper;
    @Autowired
    private UserService userService;
    @Autowired
    private ChamberBranchReadSpi chamberBranchReadSpi;
    @Autowired
    private TechSupportChamberService techSupportChamberService;
    @Autowired
    private AdminUserRoleService adminUserRoleService;

    @Override
    public XhyAdmin getByWechatWorkId(String wechatWorkId) {
        if (StringUtils.isBlank(wechatWorkId)) {
            return null;
        }
        ZPExample example = new ZPExample(XhyAdmin.class);
        example.and().andEqualTo("wechatWorkId", wechatWorkId).andEqualTo("deleted", false);
        example.setOrderByClause("sh_id asc, id asc");
        XhyAdmin admin = adminMapper.selectByExampleLimitOne(example);
        if (admin == null) {
            return null;
        }
        applyUserInfo(admin, userService.getById(admin.getUserId()));
        return admin;
    }

    @Override
    public XhyAdmin getByUserId(Long userId) {
        ZPExample example = new ZPExample(XhyAdmin.class);
        example.and().andEqualTo("userId", userId)
                .andEqualTo("deleted", false);
        example.setOrderByClause("sh_id asc, id asc");
        XhyAdmin admin = adminMapper.selectByExampleLimitOne(example);
        if (admin == null) {
            return null;
        }
        applyUserInfo(admin, userService.getById(admin.getUserId()));
        return admin;
    }

    @Override
    public Boolean getIsAdminByUserId(Long userId) {
        return getByUserId(userId) != null;
    }

    @Override
    public Boolean checkMobileIsAdmin(Integer shId, String mobile) {
        UserBo user = toBo(userService.getOneByMobileWithoutMemberInfo(shId, mobile));
        if (user == null) {
            return false;
        }
        return getByUserId(user.getId()) != null;
    }

    @Override
    public List<XhyAdmin> getAdminListByType(Integer type) {
        ZPExample aex = new ZPExample(XhyAdmin.class);
        aex.or().andEqualTo("shId", 0).andEqualTo("isAdmin", type).andEqualTo("deleted", false);
        List<XhyAdmin> adminRows = adminMapper.selectByExample(aex);
        if (adminRows.isEmpty()) {
            return new ArrayList<>();
        }
        setUserInfo(adminRows);
        return adminRows;
    }

    private void setUserInfo(List<XhyAdmin> adminRows) {
        List<Long> userIds = adminRows.stream().map(XhyAdmin::getUserId).collect(Collectors.toList());
        Map<Long, XhyUser> userMap = userService.getByIds(userIds);
        adminRows.forEach(e -> applyUserInfo(e, userMap.get(e.getUserId())));
    }

    private void applyUserInfo(XhyAdmin admin, XhyUser user) {
        if (user == null) {
            admin.setUsername(null);
            admin.setMobile(null);
            return;
        }
        admin.setUsername(user.getUsername());
        admin.setMobile(user.getMobile());
    }

    @Override
    public List<XhyAdmin> getAdminList(Integer shId, int isAdmin) {
        ZPExample example = new ZPExample(XhyAdmin.class);
        example.or().andEqualTo("shId", shId)
                .andGreaterThanOrEqualTo("isAdmin", isAdmin)
                .andEqualTo("deleted", false);
        List<XhyAdmin> adminRows = adminMapper.selectByExample(example);
        if (adminRows.isEmpty()) {
            return new ArrayList<>();
        }
        setUserInfo(adminRows);
        return adminRows;
    }

    @Override
    public XhyAdmin getAdminByMobile(Integer shId, String mobile, Integer adminLevel) {
        UserBo user = toBo(userService.getOneByMobileWithoutMemberInfo(shId, mobile));
        if (user == null) {
            return null;
        }
        ZPExample example = new ZPExample(XhyAdmin.class);
        example.and().andEqualTo("userId", user.getId())
                .andGreaterThanOrEqualTo("isAdmin", adminLevel)
                .andEqualTo("deleted", false);
        XhyAdmin admin = adminMapper.selectByExampleLimitOne(example);
        if (admin != null) {
            admin.setUsername(user.getUsername());
            admin.setMobile(user.getMobile());
        }
        return admin;
    }

    @Override
    public List<XhyAdmin> getAdminMobile(Integer shId, int receiveType, Integer branchId) {
        Integer normalizedBranchId = branchId == null ? 0 : branchId;
        List<Integer> receiveSmsList = CommonUtil.getListByOffset(receiveType, 16);
        List<XhyAdmin> adminRows = new ArrayList<>();

        List<Long> userIds = adminUserRoleService.getAdminUserIdsByBranches(shId, Collections.singletonList(normalizedBranchId));
        if (!userIds.isEmpty()) {
            ZPExample roleExample = new ZPExample(XhyAdmin.class);
            roleExample.or().andEqualTo("shId", shId).andEqualTo("deleted", false)
                    .andIn("userId", userIds)
                    .andIn("isAdmin", Arrays.asList(1, 2)).andIn("receiveSms", receiveSmsList);
            adminRows.addAll(adminMapper.selectByExample(roleExample));
        }

        ZPExample branchExample = new ZPExample(XhyAdmin.class);
        branchExample.or().andEqualTo("shId", shId).andEqualTo("deleted", false)
                .andEqualTo("adminBranch", normalizedBranchId)
                .andIn("isAdmin", Arrays.asList(1, 2)).andIn("receiveSms", receiveSmsList);
        adminRows.addAll(adminMapper.selectByExample(branchExample));

        adminRows = adminRows.stream()
                .collect(Collectors.collectingAndThen(Collectors.toMap(XhyAdmin::getUserId, e -> e, (a, b) -> a), e -> new ArrayList<>(e.values())));
        if (adminRows.isEmpty()) {
            return new ArrayList<>();
        }
        setUserInfo(adminRows);
        return adminRows;
    }

    @Override
    public List<XhyAdmin> findAdminByBranch(Integer shId, List<Integer> branchIds) {
        List<Integer> normalizedBranchIds = branchIds == null ? new ArrayList<>() : branchIds.stream()
                .map(e -> e == null ? 0 : e).distinct().collect(Collectors.toList());
        if (normalizedBranchIds.isEmpty()) {
            return new ArrayList<>();
        }

        List<XhyAdminUserRole> userRoles = adminUserRoleService.getAdminUserRolesByBranches(shId, normalizedBranchIds);
        List<Long> userIds = userRoles.stream().map(XhyAdminUserRole::getUserId).distinct().collect(Collectors.toList());
        List<XhyAdmin> result = new ArrayList<>();

        if (!userIds.isEmpty()) {
            ZPExample roleExample = new ZPExample(XhyAdmin.class);
            roleExample.and().andEqualTo("shId", shId).andIn("isAdmin", Arrays.asList(1, 2))
                    .andIn("userId", userIds).andEqualTo("deleted", false);
            List<XhyAdmin> adminRows = adminMapper.selectByExample(roleExample);
            if (!adminRows.isEmpty()) {
                setUserInfo(adminRows);
                Map<Long, XhyAdmin> adminMap = adminRows.stream().collect(Collectors.toMap(XhyAdmin::getUserId, e -> e, (a, b) -> a));
                for (XhyAdminUserRole userRole : userRoles) {
                    XhyAdmin admin = adminMap.get(userRole.getUserId());
                    if (admin == null) {
                        continue;
                    }
                    XhyAdmin branchAdmin = new XhyAdmin();
                    BeanUtil.copyProperties(admin, branchAdmin);
                    branchAdmin.setAdminBranch(userRole.getBranchId() == null ? 0 : userRole.getBranchId());
                    result.add(branchAdmin);
                }
            }
        }

        ZPExample branchExample = new ZPExample(XhyAdmin.class);
        branchExample.and().andEqualTo("shId", shId).andIn("isAdmin", Arrays.asList(1, 2))
                .andIn("adminBranch", normalizedBranchIds).andEqualTo("deleted", false);
        List<XhyAdmin> branchAdmins = adminMapper.selectByExample(branchExample);
        if (!branchAdmins.isEmpty()) {
            setUserInfo(branchAdmins);
            result.addAll(branchAdmins);
        }

        return result.stream()
                .collect(Collectors.collectingAndThen(Collectors.toMap(e -> e.getUserId() + ":" + e.getAdminBranch(), e -> e, (a, b) -> a), e -> new ArrayList<>(e.values())));
    }

    @Override
    public XhyAdmin getSuperAdminByMobileAndPassword(String mobile, String password) {
        XhyUser user = userService.getOneByMobileWithoutMemberInfo(0, mobile);
        if (user == null || StringUtils.isBlank(password) || !password.equals(user.getPassword())) {
            return null;
        }
        return getByUserId(user.getId());
    }

    @Override
    public String getAdminRegion(Integer shId, Long userId) {
        return getAdminRegion(shId, userId, null);
    }

    @Override
    public String getAdminRegion(Integer shId, Long userId, Integer currentAdminBranch) {
        XhyAdmin admin = getByUserId(userId);
        int adminRegion = admin != null && admin.getAdminRegion() != null ? admin.getAdminRegion() : 0;
        int adminBranch = currentAdminBranch == null ? admin != null && admin.getAdminBranch() != null ? admin.getAdminBranch() : 0 : currentAdminBranch;
        if (adminRegion > 0) {
            return RegionCache.getDistrictsByCodeLike(adminRegion);
        }
        return chamberBranchReadSpi.getServiceRegionCodeIfServiceCentre(adminBranch);
    }

    @Override
    public XhyAdmin getById(Long id) {
        return adminMapper.selectByPrimaryKey(id);
    }

    @Override
    public void updateById(XhyAdmin admin) {
        adminMapper.updateByPrimaryKeySelective(admin);
    }

    @Override
    public void addSuperAdmin(XhyAdmin admin) throws NoSuchAlgorithmException {
        XhyUser user = userService.getOneByMobileWithoutMemberInfo(0, admin.getMobile());
        if (user == null) {
            user = new XhyUser();
            user.setShId(0);
            user.setId(SequenceUtils.getLongSequence());
            user.setPassword(Md5Util.encoderByMd5(admin.getPassword()));
            user.setUsername(admin.getUsername());
            user.setMobile(admin.getMobile());
            userService.insertUser(user);
        }
        admin.setUserId(user.getId());
        addAdmin(admin);
    }

    @Override
    public void updateSuperAdmin(XhyAdmin admin) throws NoSuchAlgorithmException {
        XhyAdmin exist = getById(admin.getId());
        UserBo user = toBo(userService.getById(exist.getUserId()));
        user.setUsername(admin.getUsername());
        user.setMobile(admin.getMobile());
        if (StringUtils.isNotBlank(admin.getPassword())) {
            user.setPassword(Md5Util.encoderByMd5(admin.getPassword()));
        }
        XhyUser entity = new XhyUser();
        BeanUtils.copyProperties(user, entity);
        userService.updateById(entity);
        updateById(admin);
    }

    @Override
    public XhyPrincipal getPrincipal(Long id) {
        XhyAdmin admin = adminMapper.selectByPrimaryKey(id);
        if (admin == null) {
            return null;
        }
        XhyUser user = userService.getById(admin.getUserId());
        if (user == null) {
            return null;
        }
        XhyPrincipal principal = new XhyPrincipal();
        BeanUtil.copyProperties(admin, principal);
        // BeanUtil 会把 XhyAdmin.password 一起拷进来；口令不能进登录主体（会被序列化进 Redis 的 access:*）
        principal.setPassword(null);
        principal.setUsername(user.getUsername());
        principal.setMobile(user.getMobile());
        principal.setPrincipalType(PrincipalType.ADMIN.getType());
        return principal;
    }

    @Override
    public void addAdmin(XhyAdmin admin) {
        admin.setId(admin.getUserId());
        adminMapper.insertSelective(admin);
    }

    @Override
    public void deleteById(Long adminId) {
        adminMapper.logicDeleteById(adminId);
    }

    @Override
    public String refreshAppKey(Long userId) {
        XhyAdmin admin = getByUserId(userId);
        AssertUtils.error(admin == null, "未找到管理员信息");
        try {
            admin.setAppKey(UUIDGen.getUUID());
            admin.setKeyGenTime(new Date());
            updateById(admin);
        } catch (Exception e) {
            throw new BizException("请稍后再试！");
        }
        return admin.getAppKey();
    }

    @Override
    public XhyAdmin getByAppKey(String appKey) {
        ZPExample example = new ZPExample(XhyAdmin.class);
        example.and().andEqualTo("appKey", appKey)
                .andEqualTo("deleted", 0);
        XhyAdmin admin = adminMapper.selectByExampleLimitOne(example);
        if (admin == null || admin.getShId() == 0) {
            throw new BizException("无效凭证！");
        }
        return admin;
    }

    @Override
    public XhyAdmin getByUserIdWithDeleted(Long userId) {
        ZPExample example = new ZPExample(XhyAdmin.class);
        example.and().andEqualTo("userId", userId);
        example.setOrderByClause("sh_id asc, id asc");
        return adminMapper.selectByExampleLimitOne(example);
    }

    @Override
    public Boolean checkAdmin(XhyAdmin admin, TkChamber chamber) {
        if (admin.getShId() != 0) {
            throw new ValidateException("无访问权限！");
        }
        if (admin.getIsAdmin().equals(AdminTypeEnum.SUPER_ADMIN.getKey())) {
            return true;
        }
        if (admin.getId().equals(chamber.getSaleId())) {
            return true;
        }
        List<Long> supportIds = techSupportChamberService.getByShId(chamber.getId());
        return supportIds.contains(admin.getId());
    }

    private UserBo toBo(XhyUser user) {
        if (user == null) {
            return null;
        }
        UserBo bo = new UserBo();
        BeanUtils.copyProperties(user, bo);
        return bo;
    }
}
