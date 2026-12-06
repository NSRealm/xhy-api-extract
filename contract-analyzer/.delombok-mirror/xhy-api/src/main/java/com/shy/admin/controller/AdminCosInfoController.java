package com.shy.admin.controller;


import com.shy.common.annotation.RequestShId;
import com.shy.common.util.ResponseUtil;
import com.shy.db.dto.CosInfoDto;
import com.shy.db.dto.RemarkDto;
import com.shy.db.entity.ZpCosInfo;
import com.shy.db.service.CosInfoService;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/admin/CosInfo")
@Tag(name= "COS操作相关")
public class AdminCosInfoController {

    @Autowired
    private CosInfoService cosInfoService;

    @PostMapping("/insertCosInfo")
    public Object insertCosInfo(@RequestBody @Valid CosInfoDto dto, @RequestShId Integer shId) {
        // 文件归属只取登录令牌
        dto.setShId(shId);
        cosInfoService.insertCosInfo(dto);
        return ResponseUtil.ok();
    }

    @GetMapping("/getVideoList")
    public Object getVideoList(@RequestShId Integer shId, @RequestParam(defaultValue = "1") Integer page, @RequestParam(defaultValue = "10") Integer size) {
        Map<String, Object> list = cosInfoService.getVideoList(shId, page, size);
        return ResponseUtil.ok(list);
    }

    @GetMapping("/getFileName")
    public Object getFileName(@RequestParam @Valid String url) {
        String fileName = cosInfoService.getFileName(url);
        return ResponseUtil.ok(fileName);
    }

    @GetMapping("/getFileInfo")
    public Object getFileInfo(@RequestParam @Valid String url) {
        ZpCosInfo fileInfo = cosInfoService.getFileInfo(url);
        return ResponseUtil.ok(fileInfo);
    }

    @PostMapping("/getFileNames")
    public Object getFileNames(@RequestBody @Valid List<String> urls) {
        Map<String, String> fileNameMap = cosInfoService.getFileNames(urls);
        return ResponseUtil.ok(fileNameMap);
    }

    @GetMapping("/getCosFileSize")
    public Object getCosFileSize() {
        return ResponseUtil.ok(cosInfoService.getCosFileSize());
    }

    /**
     * @param shId
     * @param remark
     * @param commonlyUsed 是否常用 1常用 0不常用   不传则获取所有文件
     * @return
     */
    @GetMapping("/getFileListByShId")
    @Operation(summary="获取所有文件列表resourceType0图片 1视频 2其它")
    public Object getAllFileListByShId(@RequestShId Integer shId, String remark, Byte commonlyUsed, @RequestParam(defaultValue = "1") Integer page, @RequestParam(defaultValue = "10") Integer size) {
        return ResponseUtil.ok(cosInfoService.getFileListByShId(shId, remark, commonlyUsed, page, size));
    }

    /**
     * 移除常用列表
     */
    @GetMapping("/removeCommonlyUsedList")
    public Object removeCommonlyUsedList(@RequestShId Integer shId, Integer[] ids) {
        cosInfoService.removeCommonlyUsedList(shId, ids);
        return ResponseUtil.ok();
    }

    /**
     * 加入常用列表
     */
    @GetMapping("/addCommonlyUsedList")
    public Object addCommonlyUsedList(@RequestShId Integer shId, Integer[] ids) {
        cosInfoService.addCommonlyUsedList(shId, ids);
        return ResponseUtil.ok();
    }

    @PostMapping("/updateRemark")
    public Object updateRemark(@RequestBody RemarkDto dto, @RequestShId Integer shId) {
        if (dto.getId() == null) {
            return ResponseUtil.fail(-1, "ID不能为空");
        }
        cosInfoService.updateRemark(dto.getId(), dto.getRemark(), shId);
        return ResponseUtil.ok();
    }
}
