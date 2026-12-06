package com.info.controller.wx;

import com.info.entity.bo.XhyArticleBo;
import com.info.enums.CategoryEnum;
import com.info.service.ArticleGuideService;
import com.info.service.ArticleService;
import com.shy.common.util.ResponseUtil;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

/**
 * @author tanglc 后台管理服务类
 */
@RestController
@RequestMapping("${minaCp.name}/wx/${application.prefix}/chamber_guide")
public class WxChamberGuideController {
    private final Log logger = LogFactory.getLog(WxChamberGuideController.class);

    @Autowired
    private ArticleGuideService articleGuideService;
    @Resource
    private ArticleService articleService;

    /**
     * @param shId
     * @param
     * @param
     * @return
     * @desc 【商会简介】列表
     */
    @GetMapping("/list")
    public Object getChamberGuideList(@RequestParam Integer shId, @RequestParam(defaultValue = "0") Integer branchId) {
        List<XhyArticleBo> list = articleGuideService.getList(shId, 1, branchId, CategoryEnum.CHAMBER_GUIDE.getCategorySn());
        return ResponseUtil.ok(list);
    }


    @GetMapping("/{id}/detail")
    public Object getDetail(@PathVariable(value = "id") Integer id, @RequestParam Integer shId) {
        return ResponseUtil.ok(articleService.getDetail(shId, id, true, true, false, false));
    }

    // 可以获取联系商会详情
    @GetMapping("/getDetailByCategorySn")
    public Object getDetailByCategorySn(@RequestParam Integer shId, @RequestParam Integer categorySn, @RequestParam(defaultValue = "0") Integer branchId) {
        //党支部介绍兼容老版本
        if (categorySn == 1107) {
            categorySn = 2203;
        }

        return ResponseUtil.ok(articleService.getDetailByCategorySn(shId, categorySn, branchId));
    }


}
