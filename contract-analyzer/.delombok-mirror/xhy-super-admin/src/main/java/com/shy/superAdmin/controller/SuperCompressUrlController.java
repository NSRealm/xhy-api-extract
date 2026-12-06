package com.shy.superAdmin.controller;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.shy.common.util.CommonUtil;
import com.shy.common.util.ResponseUtil;
import com.shy.common.vo.CompressUrlListVo;
import com.shy.db.entity.XhyCompressUrl;
import com.shy.db.service.AdminCompressUrlService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author : zhaoli
 * @version : 1.0
 * @apiNote :
 * @since : 2023/6/19
 */
@RestController
@RequestMapping("/superAdmin/compressUrl")
public class SuperCompressUrlController {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(SuperCompressUrlController.class);
    @Autowired
    private AdminCompressUrlService adminCompressUrlService;

    @GetMapping("list")
    public Object list(@RequestParam(defaultValue = "1") Integer page, @RequestParam(defaultValue = "10") Integer size, Integer shId, Integer status, String title, String courseTitle) {
        PageHelper.startPage(page, size);
        List<CompressUrlListVo> list = adminCompressUrlService.getList(shId, status, title, courseTitle);
        Map<String, Object> map = new HashMap<>();
        map.put("total", (int) PageInfo.of(list).getTotal());
        map.put("list", list);
        return ResponseUtil.ok(map);
    }

    /**
     * 批量开始压缩，仅处理 status=0（待压缩）的记录
     *
     * @param ids 压缩记录ID，逗号拼接如 "1,2,3"，放 URL 传参，Spring 自动转成 List
     */
    @PostMapping("startCompress")
    public Object startCompress(@RequestParam(required = true) List<Integer> ids) {
        adminCompressUrlService.startCompress(ids);
        return ResponseUtil.ok();
    }

    /**
     * cos回调
     */
    @RequestMapping("callback")
    public Object callback(@RequestBody String body) {
        log.info("=============cos压缩回调：{}", body);
        if (CommonUtil.isNotBlank(body)) {
            JSONObject callbackObj = JSONObject.parseObject(body);
            if ("TaskFinish".equals(callbackObj.getString("EventName"))) {
                JSONArray jobsDetail = callbackObj.getJSONArray("JobsDetail");
                for (int i = 0; i < jobsDetail.size(); i++) {
                    JSONObject item = jobsDetail.getJSONObject(i);
                    if ("Success".equals(item.getString("Code"))) {
                        String jobId = item.getString("JobId");
                        String newUrl = item.getJSONObject("Operation").getJSONObject("Output").getString("Object");
                        XhyCompressUrl compressUrl = adminCompressUrlService.findByJobId(jobId);
                        if (compressUrl != null) {
                            compressUrl.setStatus(2);
                            compressUrl.setNewUrl(compressUrl.getSourceUrl().split("shy/")[0] + newUrl);
                            compressUrl.setUpdateTime(new Date());
                            adminCompressUrlService.update(compressUrl);
                            try {
                                adminCompressUrlService.modifySourceUrl(compressUrl.getId());
                                adminCompressUrlService.deleteCompress(compressUrl.getId());
                            } catch (Exception e) {
                                log.error(e.getMessage(), e);
                            }
                        }
                    }
                }
            }
        }
        return ResponseUtil.ok();
    }

    /**
     * 替换文件
     */
    @PostMapping("updateCompress")
    public Object updateCompress(@RequestParam Integer id) {
        adminCompressUrlService.modifySourceUrl(id);
        return ResponseUtil.ok();
    }

    /**
     * 删除原始文件
     */
    @PostMapping("deleteCompress")
    public Object deleteCompress(@RequestParam Integer id) {
        adminCompressUrlService.deleteCompress(id);
        return ResponseUtil.ok();
    }
}
