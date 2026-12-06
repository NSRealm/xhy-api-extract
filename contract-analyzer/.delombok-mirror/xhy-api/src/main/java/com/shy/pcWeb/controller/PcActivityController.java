package com.shy.pcWeb.controller;

import com.shy.common.util.ResponseUtil;
import com.shy.db.service.ActivityService;
import com.shy.db.vo.ActivityDetailVo;
import com.shy.pcWeb.config.anno.DomainMapping;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * @author lxl
 * @Description 官网活动api（详情仅双轨 VO，无老版扁平兼容）
 * @createTime 2023年08月17日 09:13:00
 */
@RestController
@RequestMapping("pcWeb/activity")
@Tag(name = "官网活动api")
public class PcActivityController {

    @Autowired
    private ActivityService activityService;

    /**
     * 官网活动列表。
     *
     * <p>title 为活动名称搜索关键词（选填），官网新活动列表页使用；不传时保持原逻辑不过滤。</p>
     */
    @GetMapping("list")
    public Object list(@DomainMapping Integer mappingShId, String categorySn, String title,
                       @RequestParam(required = false) Integer branchId,
                       @RequestParam Integer page, @RequestParam Integer size) {
        Map<String, Object> map = activityService.getListByCategorySnToPc(mappingShId, categorySn, title, branchId, page, size);
        return ResponseUtil.ok(map);
    }

    /**
     * 官网活动类型列表（活动分类），供官网新活动列表页的类型行使用。
     *
     * <p>返回精简 VO（id/tagName/parentId/sortOrder），底层复用活动域既有的分类查询，不新增 SQL。</p>
     */
    @GetMapping("tags")
    public Object tags(@DomainMapping Integer mappingShId) {
        return ResponseUtil.ok(activityService.getPcActivityTags(mappingShId));
    }

    @GetMapping("detail")
    public Object detail(@DomainMapping Integer mappingShId, @RequestParam Integer id) {
        ActivityDetailVo vo = activityService.getPcWebActivityDetailVo(mappingShId, id);
        if (vo == null) {
            return ResponseUtil.ok();
        }
        return ResponseUtil.ok(vo);
    }
}
