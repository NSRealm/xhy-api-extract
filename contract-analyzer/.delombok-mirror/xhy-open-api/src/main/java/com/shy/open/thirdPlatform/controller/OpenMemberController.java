package com.shy.open.thirdPlatform.controller;

import com.shy.common.util.ResponseUtil;
import com.shy.db.entity.XhyCompany;
import com.shy.db.entity.XhyMember;
import com.shy.db.service.CompanyService;
import com.shy.db.service.MemberService;
import com.shy.db.service.OpenAccountService;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;
import java.util.Objects;

/**
 * @author lxl
 * @Description 会员相关开放接口
 * @createTime 2026年02月27日 09:29:00
 */
@RestController
@RequestMapping("open/member")
public class OpenMemberController {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(OpenMemberController.class);
    @Autowired
    private MemberService memberService;
    @Autowired
    private CompanyService companyService;
    @Autowired
    private OpenAccountService openAccountService;

    @GetMapping("checkMember")
    @Operation(summary = "校验单位名称和会员编号是否为会员")
    public Object getUserInfoByTicket(@RequestParam String companyName, @RequestParam String memberNo, @RequestParam String appId, @RequestParam String secret) {
        List<Integer> shIds = openAccountService.check(appId, secret);
        XhyCompany company = companyService.getExistByCompanyName(shIds.get(0), companyName);
        if (company == null) {
            return ResponseUtil.ok(false);
        }
        XhyMember member = memberService.getByCompanyId(company.getId());
        if (member == null) {
            return ResponseUtil.ok(false);
        }
        return ResponseUtil.ok(Objects.equals(member.getMemberNo(), memberNo));
    }
}
