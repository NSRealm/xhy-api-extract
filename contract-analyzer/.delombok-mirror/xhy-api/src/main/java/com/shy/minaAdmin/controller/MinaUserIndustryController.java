package com.shy.minaAdmin.controller;

import com.shy.common.annotation.RequestShId;
import com.shy.common.enums.ClassificationTypeEnum;
import com.shy.common.util.ResponseUtil;
import com.shy.db.service.ClassificationService;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2020/8/20
 * <p>
 * 租户 id 统一取自登录令牌，不再接收前端传入的 shId。
 */
@RestController
@RequestMapping("minaAdmin/user/industry")
@Tag(name= "用户行业api")
public class MinaUserIndustryController {

    @Autowired
    private ClassificationService classificationService;

    @RequestMapping("/list")
    public Object getList(@RequestShId Integer shId, @RequestParam Integer page, @RequestParam Integer limit) {
        Map<String, Object> map = classificationService.getListWithTotal(shId, ClassificationTypeEnum.INDUSTRY.getType(), page, limit);
        return ResponseUtil.ok(map);
    }
}
