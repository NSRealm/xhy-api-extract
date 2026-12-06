package com.shy.wx.controller;


import com.shy.common.annotation.RequestUser;
import com.shy.common.annotation.LoginInfo;
import com.shy.common.auth.entity.XhyPrincipal;
import com.shy.common.exception.NoAuthorityException;
import com.shy.common.util.ResponseUtil;
import com.shy.db.service.OfficialLetterService;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Objects;

@RestController
@RequestMapping("${minaCp.name}/wx/officialLetter")
@Tag(name= "公函操作相关")
public class WxOfficialLetterController {

    @Autowired  
    private OfficialLetterService officialLetterService;

    @GetMapping("/findByMemberApply")
    public Object findByMemberApply(@RequestParam Integer shId, Long applyId,
                                   String memberFeeOptionKey, Integer payYear) {
        return ResponseUtil.ok(officialLetterService.findByMemberApply(shId, applyId, memberFeeOptionKey, payYear));
    }

    @GetMapping("/findByType")
    public Object findByType(@RequestParam Integer shId, @RequestParam Integer type) {
        return ResponseUtil.ok(officialLetterService.findByType(shId, type));
    }

    @GetMapping("/findMemberFeeOfficialLetter")
    public Object findMemberFeeOfficialLetter(@RequestParam Integer shId, @RequestParam Long userId,
                                              Long memberId, Integer orderSn,
                                              String memberFeeOptionKey, Integer payYear,
                                              @LoginInfo XhyPrincipal principal) {
        // 旧链接仅有 userId 时使用本人的登录会籍；分享代缴必须保留显式缴费目标。
        if (memberId == null && Objects.equals(userId, principal.getUserId())
                && Objects.equals(shId, principal.getShId())) {
            memberId = principal.getMemberId();
        }
        if (memberId != null && memberId > 0 && !Objects.equals(shId, principal.getShId())) {
            throw new NoAuthorityException();
        }
        return ResponseUtil.ok(officialLetterService.findMemberFeeOfficialLetter(
                shId, userId, memberId, orderSn, memberFeeOptionKey, payYear));
    }

}
