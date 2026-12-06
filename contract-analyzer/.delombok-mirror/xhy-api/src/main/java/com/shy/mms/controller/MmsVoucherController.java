package com.shy.mms.controller;

import com.shy.common.annotation.LoginInfo;
import com.shy.common.auth.entity.XhyPrincipal;
import com.shy.common.exception.NeedLoginException;
import com.shy.common.util.AssertUtils;
import com.shy.common.util.ResponseUtil;
import com.shy.db.entity.XhySignUpUser;
import com.shy.db.service.MemberCompanyService;
import com.shy.db.service.SignUpUserService;
import com.shy.db.service.VoucherService;
import com.shy.db.spi.member.MemberUserSpi;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.List;
import java.util.Objects;

/**
 * MMS 报名代金券网关。
 */
@RestController
@RequestMapping("/mms/voucher")
public class MmsVoucherController {

    @Resource
    private VoucherService voucherService;
    @Resource
    private SignUpUserService signUpUserService;
    @Resource
    private MemberUserSpi memberUserSpi;
    @Resource
    private MemberCompanyService memberCompanyService;

    @GetMapping("getAvailableVouchers")
    @Operation(summary = "查询可用代金券列表")
    public Object getAvailableVouchers(@RequestParam(required = false) Integer shId,
                                       @RequestParam(required = false) Integer ownerType,
                                       @RequestParam(required = false) Long ownerId,
                                       @RequestParam(required = false) Integer type,
                                       @RequestParam(required = false) Long subjectId,
                                       @RequestParam(required = false) Long registerCompanyId,
                                       @RequestParam(required = false) Boolean includeOwnedCompany,
                                       @RequestParam(required = false) Long holdSignUserId,
                                       @RequestParam(defaultValue = "1") Integer page,
                                       @RequestParam(defaultValue = "10") Integer size,
                                       @LoginInfo XhyPrincipal principal) {
        Integer principalShId = requirePrincipalShId(principal);
        AssertUtils.error(shId != null && !Objects.equals(shId, principalShId), "无权查询其它协会的代金券！");
        AssertUtils.error(ownerType != null && ownerType != 1, "当前仅支持查询本人代金券！");
        Long currentUserId = requirePrincipalUserId(principal);
        AssertUtils.error(ownerId != null && !Objects.equals(ownerId, currentUserId), "无权查询他人的代金券！");
        validateHeldSignUpUser(holdSignUserId, principalShId, currentUserId, principal);
        validateRegisterCompany(registerCompanyId, principalShId, currentUserId);

        return ResponseUtil.ok(voucherService.getAvailableVoucherList(principalShId, page, size, type, subjectId,
                1, currentUserId, registerCompanyId, includeOwnedCompany, holdSignUserId));
    }

    private Integer requirePrincipalShId(XhyPrincipal principal) {
        AssertUtils.error(principal == null || principal.getShId() == null, "未找到当前登录协会！");
        return principal.getShId();
    }

    private Long requirePrincipalUserId(XhyPrincipal principal) {
        if (principal == null || principal.getUserId() == null || principal.getUserId() <= 0) {
            throw new NeedLoginException();
        }
        return principal.getUserId();
    }

    private void validateHeldSignUpUser(Long holdSignUserId, Integer shId, Long userId, XhyPrincipal principal) {
        if (holdSignUserId == null) {
            return;
        }
        XhySignUpUser signUpUser = signUpUserService.getById(holdSignUserId);
        if (signUpUser == null || Objects.equals(signUpUser.getDeleted(), 1)
                || !Objects.equals(signUpUser.getShId(), shId)) {
            AssertUtils.error(true, "报名人员不属于当前用户！");
        }
        boolean owned = Objects.equals(signUpUser.getUserId(), userId)
                || Objects.equals(signUpUser.getRegistrationId(), userId);
        if (!owned && signUpUser.getRequestId() == null
                && signUpUser.getCompanyId() != null && signUpUser.getCompanyId() > 0) {
            // 单位管理员在待报名池编辑员工提交的预报名时，需回显并调整该员工已占用的代金券。
            boolean companyPrincipal = principal.getPrincipalType() == 5
                    && Objects.equals(principal.getId(), signUpUser.getCompanyId());
            List<Long> adminIds = memberCompanyService.getAdminIds(shId, signUpUser.getCompanyId());
            owned = companyPrincipal || (adminIds != null && adminIds.contains(userId));
        }
        AssertUtils.error(!owned, "报名人员不属于当前用户！");
    }

    private void validateRegisterCompany(Long registerCompanyId, Integer shId, Long userId) {
        if (registerCompanyId == null) {
            return;
        }
        AssertUtils.error(!memberUserSpi.belongsToCompany(shId, userId, registerCompanyId),
                "无权使用该单位的代金券！");
    }
}
