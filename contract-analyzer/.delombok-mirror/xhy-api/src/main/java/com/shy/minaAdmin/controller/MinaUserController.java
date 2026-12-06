package com.shy.minaAdmin.controller;

import com.shy.common.annotation.DesensitizationData;
import com.shy.common.annotation.LoginInfo;
import com.shy.common.auth.entity.XhyPrincipal;
import com.shy.common.util.ResponseUtil;
import com.shy.db.bo.MemberMapSearchBo;
import com.shy.db.bo.MemberSearchBo;
import com.shy.db.entity.XhyUser;
import com.shy.db.service.LoginService;
import com.shy.db.service.MemberService;
import com.shy.db.service.UserService;
import com.shy.db.service.MemberUserService;
import com.shy.db.vo.ZpUserListForMap;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;


/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2020/8/13
 */
@RestController
@RequestMapping("minaAdmin/user")
@Tag(name= "会员api")
public class MinaUserController {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @Autowired
    private MemberService memberService;
    @Autowired
    private MemberUserService MemberUserService;

    @Autowired
    private LoginService loginService;
    @Autowired
    private UserService userService;

    @PostMapping("list")
    @Operation(summary="会员列表")
    @DesensitizationData()
    public Object memberList(@RequestBody @Validated MemberSearchBo memberSearchBo, @LoginInfo XhyPrincipal principal) {
        Map<String, Object> map = memberService.searchMembers(memberSearchBo, principal.getUserId(), principal.getAdminBranch(), principal.getIsAdmin());
        return ResponseUtil.ok(map);
    }

    @GetMapping("searchMemberUser")
    @Operation(summary="根据姓名手机号搜索会员")
    @DesensitizationData()
    public Object searchMemberUser(@RequestParam Integer shId, String keyword) {
        List<XhyUser> users = memberService.searchMemberUser(shId, keyword);
        return ResponseUtil.ok(users);
    }

    @PostMapping("/list_for_map")
    public Object getUserForMap(@Validated @RequestBody MemberMapSearchBo searchBo) {
        List<ZpUserListForMap> list = memberService.getUserWithBranchForMap(searchBo);
        return ResponseUtil.ok(list);
    }

    @GetMapping("loginLogs")
    public Object loginLogs(@RequestParam Integer shId, @RequestParam(defaultValue = "1") Integer page,
                            @RequestParam(defaultValue = "10") Integer size, Integer type) {
        return ResponseUtil.ok(loginService.getLoginLogs(shId, page, size, type, null));
    }

    @GetMapping("getMemberUserByIds")
    public Object getMemberUserByIds(@RequestParam List<Long> userIds) {
        Map<Long, XhyUser> userMap = MemberUserService.getByIds(userIds);
        return ResponseUtil.ok(userMap.values());
    }

}
