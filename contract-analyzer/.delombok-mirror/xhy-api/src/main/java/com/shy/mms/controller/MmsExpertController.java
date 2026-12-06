package com.shy.mms.controller;

import com.shy.common.annotation.Idempotent;
import com.shy.common.annotation.RequestUser;
import com.shy.common.bo.FormFieldBo;
import com.shy.common.dto.ExpertFormInfo;
import com.shy.common.dto.SingleFieldAnswer;
import com.shy.common.mybatis.annotation.ApiDeprecated;
import com.shy.common.util.ResponseUtil;
import com.shy.db.entity.ZpExpertInfo;
import com.shy.db.service.ExpertService;
import com.shy.db.vo.ExpertGuideInfo;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * @author lxl
 * @date 2022/2/25
 * @desc
 */
@RestController
@RequestMapping("/mms/expert/")
public class MmsExpertController {

    @Autowired
    private ExpertService expertService;

    @GetMapping("expertFields")
    @Operation(summary="获取专家字段及其值")
    @ApiDeprecated(version = "3.2.3")
    public Object expertFields( @RequestParam Integer shId,
                                   Long expertId) {
        Map<Long, Map<Long,List<List<FormFieldBo>>>> listMap = expertService.getExpertFields(shId, expertId);
        return ResponseUtil.ok(listMap);
    }

    @GetMapping("expertPageFields")
    @Operation(summary = "获取专家字段及其值")
    public Object expertPageFields(@RequestParam Integer shId, @RequestParam Long expertId) {
        ExpertFormInfo expertFormInfo = expertService.expertDetail(shId, expertId);
        return ResponseUtil.ok(expertFormInfo);
    }

    @GetMapping("detail")
    public Object detail(@RequestParam Long id) {
        ZpExpertInfo expertInfo = expertService.getExpertById(id);
        return ResponseUtil.ok(expertInfo);
    }

    @PostMapping("updateSingleFieldAns")
    @Operation(summary="修改单个表单字段答案")
    @Idempotent
    public Object updateSingleFieldAns(@RequestBody @Validated SingleFieldAnswer fieldAnswer, @RequestUser Long userId) {
        return ResponseUtil.ok(expertService.updateSingleFieldAns(fieldAnswer, true, userId));
    }

    @GetMapping("guideList")
    public Object guideList(@RequestParam Integer shId, String keyword, Integer tagId,
                            @RequestParam(defaultValue = "1") Integer page, @RequestParam(defaultValue = "10") Integer size) {
        Map<String, Object> guideList = expertService.getGuideList(shId, keyword, tagId, true, page, size, 1);
        return ResponseUtil.ok(guideList);
    }

    @GetMapping("guideDetail")
    public Object guideDetail(@RequestParam Integer id) {
        ExpertGuideInfo guideDetail = expertService.getGuideDetail(id);
        return ResponseUtil.ok(guideDetail);
    }
}
