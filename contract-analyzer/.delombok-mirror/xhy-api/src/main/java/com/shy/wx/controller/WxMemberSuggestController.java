package com.shy.wx.controller;

import com.shy.common.util.ResponseUtil;
import com.shy.db.entity.ZpMemberSuggest;
import com.shy.db.service.MemberSuggestService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2021/6/29
 */
@RestController
@RequestMapping("${minaCp.name}/suggest")
public class WxMemberSuggestController {

    @Autowired
    private MemberSuggestService memberSuggestService;

    @PostMapping("commit")
    public Object commit(@Validated ZpMemberSuggest suggest) {
        memberSuggestService.commit(suggest);
        return ResponseUtil.ok();
    }
}
