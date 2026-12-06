package com.info.controller.minaAdmin;

import com.info.entity.bo.XhyHomeHeadlineBo;
import com.info.service.HomeHeadlineService;
import com.shy.common.annotation.RequestShId;
import com.shy.common.util.ResponseUtil;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.Collections;
import java.util.Map;

@RestController
@RequestMapping("minaAdmin/${application.prefix}/headline")
public class MinaHomeHeadlineController {

    private final Log logger = LogFactory.getLog(MinaHomeHeadlineController.class);

    @Resource
    private HomeHeadlineService homeHeadlineService;

    @GetMapping("/list")
    public Object getList(Integer uplineStatus, @RequestShId Integer shId, @RequestParam(defaultValue = "1") Integer page, @RequestParam(defaultValue = "10") Integer limit) {
        Map<String, Object> map = homeHeadlineService.getHomeHeadlineListByShId(uplineStatus, shId, page, limit);
        return ResponseUtil.ok(map);
    }

    @PostMapping("/addRecord")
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
    public Object getDetail(Long id, @RequestShId Integer shId) {
        if (id == null) {
            return ResponseUtil.badArgument();
        }
        return ResponseUtil.ok(homeHeadlineService.getDetailById(shId, id));
    }

    @PostMapping("/deleteRecord")
    public Object delete(Long id, @RequestShId Integer shId) {
        if (id == null) {
            return ResponseUtil.badArgument();
        }

        int result = homeHeadlineService.deleteRecord(Collections.singletonList(id), shId);
        return ResponseUtil.ok(result);
    }


}
