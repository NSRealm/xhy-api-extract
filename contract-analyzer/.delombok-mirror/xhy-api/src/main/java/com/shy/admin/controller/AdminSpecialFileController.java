package com.shy.admin.controller;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.shy.common.annotation.RequestShId;
import com.shy.common.util.ResponseUtil;
import com.shy.db.entity.ZpRole;
import com.shy.db.entity.ZpSpecialFile;
import com.shy.db.enums.RoleLevelEnum;
import com.shy.db.service.RoleService;
import com.shy.db.service.SpecialFileService;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Tag(name= "文件库api")
@RestController
@RequestMapping("/admin/specialFile")
public class AdminSpecialFileController {

    @Resource
    private SpecialFileService specialFileService;
    @Autowired
    private RoleService roleService;

    @GetMapping("/list")
    @Operation(summary = "文件列表")
    public Object getList(@RequestShId Integer shId, @RequestParam(defaultValue = "1") Integer page,
                          @RequestParam(defaultValue = "10") Integer size,
                          @RequestParam(required = false)  Integer tagId, String keyword) {
        Map<String, Object> map = specialFileService.getList(shId, page, size, tagId, keyword);
        return ResponseUtil.ok(map);
    }

    @GetMapping("/roleCodes")
    @Operation(summary = "可见角色范围")
    public Object roleCodes(@RequestShId Integer shId) {
        List<ZpRole> roleList = roleService.getByShId(shId);
        List<JSONObject> list = roleList.stream().filter(e -> e.getRoleCode() < 4).map(e -> {
            JSONObject item = new JSONObject();
            item.put(e.getRoleCode().toString(), e.getRoleName());
            return item;
        }).collect(Collectors.toList());

        JSONObject item = new JSONObject();
        item.put(RoleLevelEnum.VISITOR.getRoleCode().toString(), RoleLevelEnum.VISITOR.getDesc());

        list.add(item);

        return ResponseUtil.ok(list);
    }

    /**
     * 根据shId初始化文件库中的排序号
     */
    @Operation(summary = "根据shId初始化文件库中的排序号")
    @GetMapping("/initSort")
    public Object initSort(@RequestShId Integer shId) {
        specialFileService.initSort(shId);
        return ResponseUtil.ok();
    }

    @PostMapping("/save")
    @Operation(summary = "保存文件")
    public Object save(@RequestBody ZpSpecialFile specialFile, @RequestShId Integer shId) {
        specialFile.setShId(shId);
        specialFileService.save(specialFile);
        return ResponseUtil.ok();
    }

    @PostMapping("/batchSave")
    @Operation(summary = "批量保存文件")
    public Object batchSave(@RequestBody List<ZpSpecialFile> specialFiles, @RequestShId Integer shId) {
        if (specialFiles != null) {
            specialFiles.forEach(file -> file.setShId(shId));
        }
        specialFileService.batchSave(specialFiles);
        return ResponseUtil.ok();
    }


    @GetMapping("/delete")
    @Operation(summary = "删除文件")
    public Object delete(@RequestShId Integer shId, @RequestParam Integer fileId) {
        specialFileService.delete(fileId, shId);
        return ResponseUtil.ok();
    }

    @PostMapping("/batchDelete")
    @Operation(summary = "批量删除文件")
    public Object batchDelete(@RequestShId Integer shId, @RequestParam String fileIds) {
        if (StringUtils.isBlank(fileIds)) {
            return ResponseUtil.ok();
        }
        List<Integer> idList = Arrays.stream(fileIds.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .map(Integer::valueOf)
                .collect(Collectors.toList());
        specialFileService.batchDelete(shId, idList);
        return ResponseUtil.ok();
    }

    @PostMapping("/move")
    @Operation(summary = "调整文件排序")
    public Object move (@RequestShId Integer shId, @RequestParam Integer id, @RequestParam(defaultValue = "1") Integer sortOrder){
        specialFileService.move(id, sortOrder, shId);
        return ResponseUtil.ok();
    }
}
