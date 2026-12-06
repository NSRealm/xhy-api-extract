package com.shy.admin.controller;


import com.shy.common.annotation.RequestShId;
import com.shy.common.util.ResponseUtil;
import com.shy.common.util.Valid;
import com.shy.db.entity.XhyOfficialLetter;
import com.shy.db.service.OfficialLetterService;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/admin/officialLetter")
@Tag(name= "公函操作相关")
public class AdminOfficialLetterController {

    @Autowired
    private OfficialLetterService officialLetterService;

    @PostMapping("/saveOrUpdate")
    public Object saveOrUpdate(@RequestBody @Validated(Valid.Create.class) XhyOfficialLetter officialLetter,
                               @RequestShId Integer shId) {
        // 公函的租户归属只取登录令牌，请求体 shId 不参与落库
        officialLetter.setShId(shId);
        officialLetterService.saveOrUpdate(officialLetter);
        return ResponseUtil.ok();
    }

    @GetMapping("/findByType")
    public Object findByType(@RequestShId Integer shId, Integer type) {
        return ResponseUtil.ok(officialLetterService.findByType(shId, type));
    }

}
