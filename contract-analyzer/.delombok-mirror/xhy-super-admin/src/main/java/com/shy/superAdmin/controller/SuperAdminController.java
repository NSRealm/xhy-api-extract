package com.shy.superAdmin.controller;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.shy.common.entity.RegionSelection;
import com.shy.common.enums.AdminTypeEnum;
import com.shy.common.util.Md5Util;
import com.shy.common.util.ResponseUtil;
import com.shy.common.util.SequenceUtils;
import com.shy.db.entity.XhyAdmin;
import com.shy.db.entity.XhyUser;
import com.shy.db.entity.ZpRegionSelection;
import com.shy.db.service.AdminService;
import com.shy.db.service.ChamberService;
import com.shy.db.service.RegionService;
import com.shy.db.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.security.NoSuchAlgorithmException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2021/3/10
 */
@RestController
@RequestMapping("/superAdmin/admin")
public class SuperAdminController {

    @Autowired
    private ChamberService chamberService;
    @Resource
    private AdminService adminService;
    @Autowired
    private RegionService regionService;

    /**
     * 获取管理员账号列表
     * @param type 管理员身份标识 0普通用户 1普通管理员 2高级管理员(销售) 3超级管理员 4技术支持
     * @return
     */
    @GetMapping("list")
    public Object list(@RequestParam Integer page, @RequestParam Integer size, @RequestParam(defaultValue = "2") Integer type) {
        PageHelper.startPage(page, size);
        List<XhyAdmin> sales = adminService.getAdminListByType(type);
        Map<String, Object> map = new HashMap<>();
        map.put("total", ((int) PageInfo.of(sales).getTotal()));
        map.put("list", sales);
        return ResponseUtil.ok(map);
    }

    @PostMapping("create")
    @Operation(summary = "添加管理员")
    public Object addAdmin(@RequestBody XhyAdmin admin) throws NoSuchAlgorithmException {
        adminService.addSuperAdmin(admin);
        return ResponseUtil.ok();
    }

    @PostMapping("deleteAdmin")
    @Operation(summary = "删除管理员")
    public Object deleteAdmin(@RequestParam Long adminId){
        adminService.deleteById(adminId);
        return ResponseUtil.ok();
    }

    @PostMapping("updateAdmin")
    @Operation(summary = "编辑管理员")
    public Object updateAdmin(@RequestBody XhyAdmin admin) throws NoSuchAlgorithmException {
        adminService.updateSuperAdmin(admin);
        return ResponseUtil.ok();
    }

    @PostMapping("bindingChamber")
    public Object bindingChamber(@RequestParam List<Integer> shIds, @RequestParam Long saleId) {
        if (shIds.isEmpty()) {
            return ResponseUtil.badArgumentValue();
        }
        chamberService.bindingChamber(shIds, saleId);
        return ResponseUtil.ok();
    }

    @GetMapping("allAreaMobileCode")
    public Object getAllAreaCode() {
        List<RegionSelection> allAreaCode = regionService.getAllAreaCode();
        return ResponseUtil.ok(allAreaCode);
    }
}
