package com.info.controller.admin;

import com.info.entity.bo.XhyHomeHeadlineBo;
import com.info.service.HomeHeadlineService;
import com.shy.common.annotation.RequestShId;
import com.shy.common.util.ResponseUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.apache.commons.lang3.StringUtils;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

/**
 * @author PC
 */
@RestController
@RequestMapping("/admin/${application.prefix}/headline")
@Tag(name = "头条管理")
public class AdminHomeHeadlineController {

    @Resource
    private HomeHeadlineService homeHeadlineService;

    @GetMapping("/list")
    @Operation(summary = "头条列表")
    public Object getList(Integer onlineStatus, @RequestShId Integer shId, @RequestParam(defaultValue = "1") Integer page,
                          @RequestParam(defaultValue = "10") Integer limit) {
        Map<String, Object> map = homeHeadlineService.getHomeHeadlineListByShId(onlineStatus, shId, page, limit);
        return ResponseUtil.ok(map);
    }

    @PostMapping("/addRecord")
    @Operation(summary = "添加头条记录")
    public Object add(@RequestShId Integer shId, XhyHomeHeadlineBo record) {
        // 租户取登录态，覆盖请求体里的 shId
        record.setShId(shId);
        if (StringUtils.isEmpty(record.getContent())) {
            return ResponseUtil.badArgument();
        }

        int result = homeHeadlineService.addRecord(record);
        return ResponseUtil.ok(result);
    }

    @PostMapping("/updateRecord")
    @Operation(summary = "更新头条记录")
    public Object update(@RequestShId Integer shId, XhyHomeHeadlineBo record) {
        // 租户取登录态，覆盖请求体里的 shId
        record.setShId(shId);
        if (record.getId() == null) {
            return ResponseUtil.badArgument();
        }

        int result = homeHeadlineService.updateRecord(record);
        return ResponseUtil.ok(result);
    }

    @GetMapping("/getDetail")
    @Operation(summary = "获取头条详情")
    public Object getDetail(@RequestParam Long id, @RequestShId Integer shId) {
        return ResponseUtil.ok(homeHeadlineService.getDetailById(shId, id));
    }

    @PostMapping("/deleteRecord")
    @Operation(summary = "删除头条记录")
    public Object delete(@RequestParam List<Long> id, @RequestShId Integer shId) {
        if (id.isEmpty()) {
            return ResponseUtil.badArgument();
        }

        int result = homeHeadlineService.deleteRecord(id, shId);
        return ResponseUtil.ok(result);
    }

    @PostMapping("/onlineRecord")
    @Operation(summary = "头条上下线")
    public Object onlineRecord(@RequestShId Integer shId, Long[] ids, @RequestParam Integer online) {
        int result = homeHeadlineService.onlineRecord(Arrays.asList(ids), shId, online);
        return ResponseUtil.ok(result);
    }

    @PostMapping("/toHomeHeadline")
    @Operation(summary = "直接上头条")
    public Object toHomeHeadline(@RequestShId Integer shId, String title, String linkId, Integer type) {
        if (StringUtils.isEmpty(linkId) || StringUtils.isEmpty(title)) {
            return ResponseUtil.badArgument();
        }

        int num = homeHeadlineService.addHeadline(shId, linkId, title, type);
        if (-1 == num) {
            return ResponseUtil.fail(-1, "已上过头条!");
        }
        return ResponseUtil.ok(num);
    }

}
