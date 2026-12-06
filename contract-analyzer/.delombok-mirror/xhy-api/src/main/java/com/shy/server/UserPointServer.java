package com.shy.server;

import com.shy.common.enums.UserPointEnum;
import com.shy.db.service.UserPointAutoGrantService;
import com.shy.db.service.UserPointService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

@RestController
@RequestMapping("/server/userPoint")
public class UserPointServer {

    @Resource
    private UserPointAutoGrantService userPointAutoGrantService;
    @Resource
    private UserPointService userPointService;

    @GetMapping("/getPointRuleId")
    public Integer getPointRuleId(@RequestParam Integer shId, @RequestParam Long subjectId, @RequestParam Integer type) {
        return userPointAutoGrantService.getPointRuleId(shId, subjectId, UserPointEnum.getByType(type));
    }

    @PostMapping("/addPointRelation")
    public void addPointRelation(Integer pointRuleId, @RequestParam Long subjectId, @RequestParam Integer type) {
        userPointService.addPointRelation(pointRuleId, subjectId, UserPointEnum.getByType(type));
    }

    @PostMapping("/clearPointRelation")
    public void clearPointRelation(@RequestParam Long subjectId, @RequestParam Integer type) {
        userPointService.clearPointRelation(subjectId, UserPointEnum.getByType(type));
    }

    @PostMapping("/addUserPoint")
    public void addUserPoint(@RequestParam Integer shId, Long memberId, Long userId, Long subjectId, @RequestParam int autoType) {
        userPointAutoGrantService.addUserPoint(shId, memberId, userId, subjectId, UserPointEnum.getByType(autoType));
    }

}
