package com.shy.open.ai.admin;

import com.shy.common.client.DeclareClient;
import com.shy.common.util.ResponseUtil;
import com.shy.db.entity.TkQuestionnaire;
import com.shy.db.entity.XhyAdmin;
import com.shy.db.enums.QuestionnaireTypeEnum;
import com.shy.db.service.AdminService;
import com.shy.db.service.FormService;
import com.shy.db.service.QuestionnaireService;
import com.shy.open.ai.dto.Questionnaire;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
 * @author lxl
 * @Description 项目申报相关开放接口
 * @createTime 2026年02月27日 09:29:00
 */
@RestController
@RequestMapping("open/ai/declare")
public class AiProjectDeclareController {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(AiProjectDeclareController.class);
    @Autowired
    private DeclareClient declareClient;
    @Autowired
    private AdminService adminService;

    @PostMapping("bindingForm")
    @Operation(summary = "绑定项目申报表单（指定项目申报）")
    public Object bindingForm(@RequestParam String appKey, @RequestParam String decTitle, @RequestParam Long formId) {
        XhyAdmin admin = adminService.getByAppKey(appKey);
        return ResponseUtil.ok(declareClient.bindingForm(admin.getShId(), decTitle, formId));
    }

    @PostMapping("bindingExpertCommonForm")
    @Operation(summary = "绑定专家评审表单（指定项目申报的指定评审节点）")
    public Object bindingForm(@RequestParam String appKey, @RequestParam String decTitle, @RequestParam String nodeName, @RequestParam Long formId) {
        XhyAdmin admin = adminService.getByAppKey(appKey);
        return ResponseUtil.ok(declareClient.bindingExpertCommonForm(admin.getShId(), decTitle, nodeName, formId));
    }
}
