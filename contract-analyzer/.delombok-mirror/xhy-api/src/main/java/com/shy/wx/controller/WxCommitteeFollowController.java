package com.shy.wx.controller;

import com.shy.common.annotation.Idempotent;
import com.shy.common.annotation.RequestUser;
import com.shy.common.exception.BizException;
import com.shy.common.util.ResponseUtil;
import com.shy.db.service.MemberCommitteeService;
import com.shy.db.service.UserAttendService;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Collections;

/**
 * 小程序专委会关注。会员 id 只认 myMemberId，并校验属于当前登录用户。
 */
@RestController
@RequestMapping("${minaCp.name}/wx/committeeFollow")
public class WxCommitteeFollowController {

    @Autowired
    private MemberCommitteeService memberCommitteeService;
    @Autowired
    private UserAttendService userAttendService;

    @Operation(summary = "关注专委会")
    @PostMapping("follow")
    @Idempotent
    public Object follow(@RequestParam Integer shId,
                         @RequestParam Integer branchId,
                         @RequestParam(name = "myMemberId", required = false) Long myMemberId,
                         @RequestUser Long userId) {
        Long memberId = userAttendService.getSelfMemberId(shId, userId, myMemberId);
        memberCommitteeService.updateFollowCommittee(shId, memberId, branchId);
        return ResponseUtil.ok();
    }

    @Operation(summary = "取消关注专委会")
    @PostMapping("unfollow")
    @Idempotent
    public Object unfollow(@RequestParam Integer shId,
                           @RequestParam Integer branchId,
                           @RequestParam(name = "myMemberId", required = false) Long myMemberId,
                           @RequestUser Long userId) {
        Long memberId = userAttendService.getSelfMemberId(shId, userId, myMemberId);
        memberCommitteeService.updateUnfollowCommittee(shId, memberId, branchId);
        return ResponseUtil.ok();
    }

    @Operation(summary = "当前会籍对某个专委会的关注状态")
    @GetMapping("status")
    public Object status(@RequestParam Integer shId,
                         @RequestParam Integer branchId,
                         @RequestParam(name = "myMemberId", required = false) Long myMemberId,
                         @RequestUser(false) Long userId) {
        if (userId == null || userId <= 0) {
            return ResponseUtil.ok(memberCommitteeService.getCommitteeFollowStatus(shId, null, null, branchId));
        }
        return ResponseUtil.ok(memberCommitteeService.getCommitteeFollowStatus(
                shId, userId, optionalMemberId(shId, userId, myMemberId), branchId));
    }

    @Operation(summary = "当前会籍已关注的专委会 id")
    @GetMapping("followedIds")
    public Object followedIds(@RequestParam Integer shId,
                              @RequestParam(name = "myMemberId", required = false) Long myMemberId,
                              @RequestUser(false) Long userId) {
        Long memberId = userId == null || userId <= 0 ? null : optionalMemberId(shId, userId, myMemberId);
        if (memberId == null) {
            return ResponseUtil.ok(Collections.emptyList());
        }
        return ResponseUtil.ok(memberCommitteeService.getFollowedCommitteeIds(shId, memberId));
    }

    @Operation(summary = "我关注的专委会")
    @GetMapping("myList")
    public Object myList(@RequestParam Integer shId,
                         @RequestParam(name = "myMemberId", required = false) Long myMemberId,
                         @RequestUser(false) Long userId) {
        Long memberId = userId == null || userId <= 0 ? null : optionalMemberId(shId, userId, myMemberId);
        if (memberId == null) {
            return ResponseUtil.ok(Collections.emptyList());
        }
        return ResponseUtil.ok(memberCommitteeService.getMyCommitteeFollowList(shId, memberId));
    }

    /**
     * 没有会籍时返回 null，不把「请先登录会员」抛给查询接口。
     * 传了别人的会员 id 仍按原校验拒绝。
     */
    private Long optionalMemberId(Integer shId, Long userId, Long myMemberId) {
        try {
            return userAttendService.getSelfMemberId(shId, userId, myMemberId);
        } catch (BizException ex) {
            if (ex.getMessage() != null && ex.getMessage().contains("请先登录会员")) {
                return null;
            }
            throw ex;
        }
    }
}
