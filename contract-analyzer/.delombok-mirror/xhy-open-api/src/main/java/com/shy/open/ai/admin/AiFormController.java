package com.shy.open.ai.admin;

import com.shy.common.bo.FormPageBo;
import com.shy.common.dto.SimpleFieldInfo;
import com.shy.common.dto.SimpleFormAnswer;
import com.shy.common.util.ResponseUtil;
import com.shy.db.entity.XhyAdmin;
import com.shy.db.entity.XhyFormField;
import com.shy.db.service.AdminService;
import com.shy.db.service.FormService;
import com.shy.common.dto.SimpleFormInfo;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import java.util.List;

/**
 * @author lxl
 * @Description 表单相关开放接口
 * @createTime 2026年02月27日 09:29:00
 */
@RestController
@RequestMapping("open/ai/form")
public class AiFormController {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(AiFormController.class);
    @Autowired
    private FormService formService;
    @Autowired
    private AdminService adminService;

    @PostMapping("addForm")
    @Operation(summary = "添加表单，返回formId")
    public Object addForm(@RequestParam String appKey, @RequestBody @Validated SimpleFormInfo formInfo) {
        XhyAdmin admin = adminService.getByAppKey(appKey);
        Long formId = formService.saveForm(formInfo, admin.getShId());
        return ResponseUtil.ok(formId);
    }

    @GetMapping("getFormInfo")
    @Operation(summary = "获取表单信息")
    public Object getFormInfo(@RequestParam String appKey, @RequestParam Long formId) {
        XhyAdmin admin = adminService.getByAppKey(appKey);
        List<FormPageBo> list = formService.getPagesWithAnswer(admin.getShId(), formId, null, false);
        return ResponseUtil.ok(SimpleFormAnswer.fromFormPageBos(list));
    }

    @PostMapping("updateField")
    @Operation(summary = "修改单个字段")
    public Object updateField(@RequestParam String appKey, @RequestBody @Validated SimpleFieldInfo fieldInfo) {
        XhyAdmin admin = adminService.getByAppKey(appKey);
        XhyFormField field = new XhyFormField();
        BeanUtils.copyProperties(fieldInfo, field);
        field.setShId(admin.getShId());
        // 任务 3990：打分字段的数值范围/选项可输入数量组装进 formParamLimit 随字段落库
        // （bzType/scoreCalcType/scoreLimit 为 XhyFormField 直接字段，已由 copyProperties 拷贝）
        field.setFormParamLimit(fieldInfo.toFormParamLimit());
        formService.upsertField(field);
        return ResponseUtil.ok();
    }
}
