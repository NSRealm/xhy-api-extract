package com.shy.mms.controller;

import com.shy.common.annotation.LoginInfo;
import com.shy.common.auth.entity.XhyPrincipal;
import com.shy.common.util.ResponseUtil;
import com.shy.db.entity.ZpSpecialFile;
import com.shy.db.service.ClassificationService;
import com.shy.db.service.SpecialFileService;
import io.swagger.v3.oas.annotations.Operation;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * @author lxl
 * @Description mms端api
 * @createTime 2023年03月24日 10:40:00
 */
@RestController
@RequestMapping("/mms")
public class MmsSpecialFileController {

    @Autowired
    private SpecialFileService specialFileService;
    @Autowired
    private ClassificationService classificationService;

    @GetMapping("specialFile/getListWithRoleCode")
    public Object getListWithRoleCode(@RequestParam Integer shId, @RequestParam(defaultValue = "1") Integer page,
                                      @RequestParam(defaultValue = "10") Integer size,
                                      @LoginInfo XhyPrincipal principal,
                                      @RequestParam(required = false)  Integer tagId,
                                      @RequestParam(required = false) String keyword) {
        Map<String, Object> map = specialFileService.getListWithRoleCode(shId, page, size, principal, tagId, keyword);
        return ResponseUtil.ok(map);
    }

    @GetMapping("specialFile/read")
    public Object read(@RequestParam Integer shId, @RequestParam Integer id, @LoginInfo XhyPrincipal principal) {
        ZpSpecialFile file = specialFileService.read(shId, id, principal.getMemberId(), principal.getUserId());
        return file.getFileUrl() == null ? ResponseUtil.noResource() : ResponseUtil.ok(file.getFileUrl());
    }

    @GetMapping("/specialFile/getTagList")
    @Operation(summary="获取文件库分类")
    public Object getBranchClassList(@RequestParam Integer shId,
                                     @RequestParam(defaultValue = "5") Integer type,
                                     @RequestParam(defaultValue = "1") Integer page,
                                     @RequestParam(defaultValue = "1000") Integer limit) {
        Map<String, Object> map = classificationService.getListWithTotal(shId, type, null, page, limit, null, null);
        return ResponseUtil.ok(map);
    }

}
