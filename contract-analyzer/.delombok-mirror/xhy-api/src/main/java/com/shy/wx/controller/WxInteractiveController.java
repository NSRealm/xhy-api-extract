package com.shy.wx.controller;

import com.shy.common.annotation.RequestUser;
import com.shy.common.auth.entity.XhyPrincipal;
import com.shy.common.util.ResponseUtil;
import com.shy.common.util.TokenUtils;
import com.shy.db.entity.ZpArticleInteractive;
import com.shy.db.service.ArticleInteractiveService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.Map;

/**
 * @author tanglc 后台管理服务类
 */
@RestController
@RequestMapping("${minaCp.name}/wx/interactive")
public class WxInteractiveController {

    @Autowired
    private ArticleInteractiveService articleInteractiveService;
    @Autowired
    private TokenUtils tokenUtils;

    @PostMapping("/addInteractive")
    public Object addInteractive(@Validated ZpArticleInteractive records, @RequestParam(name = "wx_user_openid", required = false) String openId,
                                 @RequestUser(false) Long userId) {
        if (records.getType() == null) {
            records.setType(1);
        }
        records.setOpenId(openId);
        records.setUserId(userId);

        articleInteractiveService.addInteractive(records);

        return ResponseUtil.ok(records.getId());
    }


    /**
     * 点赞/浏览更新。朋友圈单页模式(scene=1154)可能无 token，不能强制 LoginInfo。
     */
    @PostMapping("/updateInteractive_new")
    public Object updateInteractive(ZpArticleInteractive interactive, HttpServletRequest request) {
        if (interactive.getId() == null) {
            return ResponseUtil.badArgument();
        }
        // 有 token 用登录身份（可加积分）；无 token 走匿名，不阻断点赞
        XhyPrincipal principal = tokenUtils.getPrincipalWithOutCheck(request);
        articleInteractiveService.updateById(interactive, principal);

        return ResponseUtil.ok();
    }

    @GetMapping("getInteractiveMap")
    public Object getInteractiveMap(@RequestParam Long id, @RequestParam Integer shId, String openId,
                                    @RequestParam(defaultValue = "1") Integer type, @RequestUser(false) Long userId) {
        Map<String, Object> interactiveMap = articleInteractiveService.getStatisticsByArticleId(shId, id, openId, type, userId);
        return ResponseUtil.ok(interactiveMap);
    }

}
