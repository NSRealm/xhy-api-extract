package com.shy.open.ai.admin;

import com.shy.common.util.ResponseUtil;
import com.shy.db.entity.XhyAdmin;
import com.shy.db.service.AdminService;
import com.shy.db.service.SkillExamService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * @author lxl
 * @Description 职业技能认定相关开放接口（供智能体使用：拉取认定列表、绑定打分表单到认定批次）
 * @createTime 2026年08月26日 19:00:00
 */
@RestController
@RequestMapping("open/ai/skillExam")
public class AiSkillExamController {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(AiSkillExamController.class);
    @Autowired
    private SkillExamService skillExamService;
    @Autowired
    private AdminService adminService;

    @GetMapping("list")
    @Operation(summary = "拉取职业技能认定批次列表（按创建时间倒序，title 支持模糊搜索）")
    public Object list(@RequestParam String appKey, @RequestParam Integer page, @RequestParam Integer size, @RequestParam(required = false) String title) {
        XhyAdmin admin = adminService.getByAppKey(appKey);
        // 复用管理端查询：返回 {list, total}，list 元素含 id/title/examStartTime/examEndTime/publishStatus 等
        return ResponseUtil.ok(skillExamService.getExamList(admin.getShId(), page, size, title));
    }

    @PostMapping("bindingForm")
    @Operation(summary = "绑定打分表单到指定认定批次（formId 为 addForm 返回的 useTo=3 打分表单 id）", parameters = {@Parameter(name = "examId", description = "认定批次 id（list 接口返回）"), @Parameter(name = "formId", description = "打分表单 id（addForm 返回）")})
    public Object bindingForm(@RequestParam String appKey, @RequestParam Long examId, @RequestParam Long formId) {
        XhyAdmin admin = adminService.getByAppKey(appKey);
        skillExamService.bindingPaperForm(admin.getShId(), examId, formId);
        return ResponseUtil.ok();
    }
}
