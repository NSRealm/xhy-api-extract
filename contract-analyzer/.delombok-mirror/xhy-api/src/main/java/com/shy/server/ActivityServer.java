package com.shy.server;

import com.shy.common.bo.GuideBo;
import com.shy.db.service.ActivityService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.List;

@RestController
@RequestMapping("/server/activity")
public class ActivityServer {

    @Resource
    private ActivityService activityService;

    /**
     * 取轮播可选的活动（已发布且已到发布时间的活动）
     *
     * @param categorySn 活动分类 id；传 Constants.ACTIVITY_CATEGORY_ALL 表示不限分类
     */
    @GetMapping("getByCategorySnForHomeSlide")
    List<GuideBo> getByCategorySnForHomeSlide(@RequestParam Integer shId, @RequestParam Integer categorySn){
        return activityService.getByCategorySnForHomeSlide(shId, categorySn);
    }

    @GetMapping("getNoAccessActivity")
    List<Integer> getNoAccessActivity(@RequestParam List<Integer> activityIds){
        return activityService.getNoAccessActivity(activityIds);
    }

}
