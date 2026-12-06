package com.shy.open.ai.admin;

import com.shy.common.bo.FormPageBo;
import com.shy.common.dto.MemberFormInfo;
import com.shy.common.dto.SimpleFormAnswer;
import com.shy.common.dto.SingleFieldAnswer;
import com.shy.common.util.ResponseUtil;
import com.shy.db.entity.XhyAdmin;
import com.shy.db.entity.XhyFormAnswer;
import com.shy.db.enums.PermissionEnum;
import com.shy.db.service.AdminService;
import com.shy.db.service.FormService;
import com.shy.db.service.MemberService;
import com.shy.db.service.XhyAdminRoleService;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Objects;

/**
 * @author lxl
 * @Description 表单相关开放接口
 * @createTime 2026年02月27日 09:29:00
 */
@RestController
@RequestMapping("open/ai/member")
public class AiMemberController {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(AiMemberController.class);
    @Autowired
    private MemberService memberService;
    @Autowired
    private AdminService adminService;
    @Autowired
    private FormService formService;
    @Autowired
    private XhyAdminRoleService adminRoleService;

    @GetMapping("search")
    @Operation(summary = "查询会员（通过姓名或单位名称）")
    public Object search(@RequestParam String appKey, @RequestParam String keyword) {
        XhyAdmin admin = adminService.getByAppKey(appKey);
        return ResponseUtil.ok(memberService.getMembersByCompanyNameOrUsername(admin.getShId(), keyword));
    }

    @GetMapping("detail")
    @Operation(summary = "获取会员详情")
    public Object addQuestionnaire(@RequestParam String appKey, @RequestParam Long memberId) {
        XhyAdmin admin = adminService.getByAppKey(appKey);
        MemberFormInfo memberFormInfo = memberService.memberFormInfo(admin.getShId(), memberId);
        List<FormPageBo> formInfo = memberFormInfo.getFormPages();
        return ResponseUtil.ok(SimpleFormAnswer.fromFormPageBos(formInfo));
    }

    @PostMapping("updateMember")
    @Operation(summary = "修改会员")
    public Object bindingForm(@RequestParam String appKey, @RequestBody @Validated SingleFieldAnswer fieldAnswer) {
        if (fieldAnswer.getAnswerId() == null) {
            return ResponseUtil.fail(-1, "answerId不能为空");
        }
        XhyAdmin admin = adminService.getByAppKey(appKey);
        if (!adminRoleService.getEffectiveButtonPermission(admin.getShId(), admin, admin.getAdminBranch()).contains(PermissionEnum.MEMBER_LIST_EDIT.getPermission())) {
            return ResponseUtil.fail(-1, "无操作权限");
        }
        XhyFormAnswer formAnswer = formService.getAnswerById(fieldAnswer.getAnswerId());
        if (formAnswer == null) {
            return ResponseUtil.fail(-1, "answerId错误");
        }
        if (!Objects.equals(admin.getShId(), formAnswer.getShId())) {
            return ResponseUtil.fail(-1, "无操作权限");
        }
        fieldAnswer.setRecordId(formAnswer.getRecordId());
        memberService.updateBizFieldAnswer(fieldAnswer, false);
        return ResponseUtil.ok();
    }
}
