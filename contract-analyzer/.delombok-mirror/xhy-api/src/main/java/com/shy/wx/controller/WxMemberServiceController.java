package com.shy.wx.controller;

import com.shy.common.annotation.Idempotent;
import com.shy.common.mybatis.annotation.ApiDeprecated;
import com.shy.common.util.ResponseUtil;
import com.shy.db.entity.ZpLogin;
import com.shy.common.util.Valid;
import com.shy.db.entity.ZpMemberConsult;
import com.shy.db.entity.ZpMemberService;
import com.shy.db.service.LoginService;
import com.shy.db.service.MemberServiceService;
import com.shy.common.annotation.RequestUser;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2021/3/23
 */
@RestController
@RequestMapping("${minaCp.name}/member/service")
public class WxMemberServiceController {

    @Autowired
    private MemberServiceService memberServiceService;

    @PostMapping("consult")
    @Operation(summary="提交咨询")
    @ApiDeprecated(version = "4.4")
    @Idempotent
    public Object consult(@RequestBody @Validated ZpMemberConsult consult, @RequestUser Long userId) {
        consult.setUserId(userId);
        ZpMemberConsult memberConsult = memberServiceService.createConsultNew(consult);
        return ResponseUtil.ok(memberConsult);
    }

    @PostMapping("consultCommit")
    @Operation(summary="提交咨询")
    @Idempotent
    public Object consultCommit(@RequestBody @Validated ZpMemberConsult consult, @RequestUser Long userId) {
        consult.setUserId(userId);
        ZpMemberConsult memberConsult = memberServiceService.consultCommit(consult);
        return ResponseUtil.ok(memberConsult);
    }

    @PostMapping("continueConsult")
    @Operation(summary="继续咨询")
    @Idempotent
    public Object continueConsult(@RequestParam Long id, @RequestParam String question,
                                  @RequestParam(required = false) List<String> pics) {
        memberServiceService.continueConsult(id, question, pics);
        return ResponseUtil.ok();
    }

    @Operation(summary = "回复", parameters = {
            @Parameter(name = "reply", description = "回复内容"),
            @Parameter(name = "answerPics", description = "携带的图片地址集合")
    })
    @PostMapping("reply")
    @Idempotent
    public Object reply(@RequestParam Long id, @RequestParam String reply, @RequestUser Long userId,
                        @RequestParam(required = false) List<String> answerPics) {
        memberServiceService.reply(id, reply, userId, answerPics);
        return ResponseUtil.ok();
    }

    @PostMapping("update")
    public Object update(@RequestBody @Validated(Valid.Update.class) ZpMemberConsult consult) {
        memberServiceService.updateConsult(consult);
        return ResponseUtil.ok();
    }

    @PostMapping("delete")
    public Object delete(@RequestParam Integer shId, @RequestParam Long id, @RequestUser Long requestUser) {
        memberServiceService.deleteConsult(shId, id, requestUser);
        return ResponseUtil.ok();
    }

    @GetMapping("services")
    public Object services(@RequestParam Integer shId, @RequestUser(false) Long userId, Integer typeId) {
        Map<String, Object> map = new HashMap<>();

        List<ZpMemberService> serviceList = memberServiceService.getWxServiceList(shId, typeId);
        Boolean unViewed = memberServiceService.hasUnViewedConsult(userId);
        map.put("unViewed", unViewed);

        map.put("list", serviceList);
        return ResponseUtil.ok(map);
    }

    @GetMapping("myConsult")
    public Object myConsult(@RequestUser(false) Long userId, @RequestParam(defaultValue = "1") Integer page,
                            @RequestParam(defaultValue = "10") Integer size, @RequestParam(required = false) String minaVersion) {
        if (userId == 0) {
            return ResponseUtil.fail(-1, "请先登录！");
        }

        List<ZpMemberConsult> consultList = memberServiceService.getConsultByUserId(userId, page, size, minaVersion);
        return ResponseUtil.ok(consultList);
    }

    @GetMapping("consultDetail")
    public Object consultDetail(@RequestParam Long id, @RequestUser(false) Long userId){
        ZpMemberConsult detail = memberServiceService.getConsultDetail(id, userId);
        return ResponseUtil.ok(detail);
    }

    @PostMapping("score")
    public Object score(@RequestParam Long id, @RequestParam Integer score) {
        memberServiceService.scoreConsult(id, score);
        return ResponseUtil.ok();
    }

    /**
     * 获取咨询信息详情
     * @param id 咨询id
     * @return
     */
    @GetMapping("/detail")
    public Object serviceDetail(@RequestParam @Parameter(description = "咨询id") Integer id) {
        ZpMemberService detail = memberServiceService.getServiceDetail(id);
        return ResponseUtil.ok(detail);
    }
}
