package com.shy.wx.controller;

import com.shy.common.bo.FormFieldBo;
import com.shy.common.enums.SubjectEnum;
import com.shy.common.mybatis.annotation.ApiDeprecated;
import com.shy.common.util.ResponseUtil;
import com.shy.common.vo.FormAnswerVo;
import com.shy.db.entity.*;
import com.shy.db.service.*;
import com.shy.common.annotation.RequestUser;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@RestController
@RequestMapping("${minaCp.name}/wx/form")
@Tag(name = "动态表单小程序接口")
public class WxFormController {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(WxFormController.class);

    @Operation(summary = "根据主体ID和主体类型查找表单题目")
    @GetMapping("/list")
    @ApiDeprecated(version = "3.0.8")
    public Object list(@RequestParam Integer shId, @RequestParam Long subjectId, @RequestParam Integer subjectType) {
        return ResponseUtil.levelUp();
    }

    @Operation(summary = "表单分页")
    @GetMapping("/listWithPage")
    @ApiDeprecated(version = "3.0.8")
    public Object listWithPage(@RequestParam Integer shId, @RequestParam Long subjectId, @RequestParam Integer subjectType) {
        return ResponseUtil.levelUp();
    }

    /**
     * 根据手机号获取动态表单题目的默认答案
     * @return
     */
    @GetMapping("/initQuestionAnswers")
    @ApiDeprecated(version = "3.0.8")
    public Object initQuestionAnswers(Integer shId, @RequestParam String mobile, @RequestParam List<Long> questionIds) {
        return ResponseUtil.levelUp();
    }

    @Operation(summary = "根据主体ID和主体类型查找某个用户答案")
    @GetMapping("/answerList")
    @ApiDeprecated(version = "3.0.8")
    public Object answerList(Integer shId, @RequestParam Long subjectId, @RequestParam Integer subjectType, @RequestParam Long userId) {
        return ResponseUtil.levelUp();
    }

    /**
     * 暂时不分页
     */
    @Operation(summary = "根据主体ID和主体类型查找答案")
    @GetMapping("/answerPage")
    @ApiDeprecated(version = "3.0.8")
    public Object answerPage(Integer shId, @RequestParam Long subjectId, String subjectType, @RequestParam("wx_user_openid") String openId) {
        return ResponseUtil.levelUp();
    }

    @Operation(summary = "根据id用户答案")
    @GetMapping("/{id}/getAnswerById")
    @ApiDeprecated(version = "3.0.8")
    public Object getAnswerById(@PathVariable("id") Long id) {
        return ResponseUtil.levelUp();
    }

    @Operation(summary = "根据id删除用户答案")
    @PostMapping("/{id}/deleteAnswer")
    @ApiDeprecated(version = "3.0.8")
    public Object deleteAnswer(@PathVariable("id") Long id, @RequestUser Long requestUser) {
        return ResponseUtil.levelUp();
    }

    @Operation(summary = "根据recordId用户答案")
    @GetMapping("/{recordId}/getAnswerByRecordId")
    @ApiDeprecated(version = "3.0.8")
    public Object getAnswerByRecordId(Integer shId, Long subjectId, Integer subjectType, @PathVariable("recordId") Long recordId, @RequestUser Long requestUser) {
        return ResponseUtil.levelUp();
    }

    @Operation(summary = "保存答案")
    @PostMapping("saveAnswers")
    @ApiDeprecated(version = "3.0.8")
    public Object saveAnswers(@RequestBody XhyFormAnswer answers) {
        return ResponseUtil.levelUp();
    }

    @GetMapping("getPageConfigList")
    @Operation(summary = "获取表单页面tab配置")
    @ApiDeprecated(version = "3.0.8")
    public Object getPageConfigList(@RequestParam Integer shId, @RequestParam Long subjectId, @RequestParam Integer subjectType) {
        return ResponseUtil.levelUp();
    }
}
