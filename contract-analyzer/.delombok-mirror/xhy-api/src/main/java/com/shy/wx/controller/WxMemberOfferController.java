package com.shy.wx.controller;

import cn.hutool.core.exceptions.ValidateException;
import com.shy.common.annotation.Idempotent;
import com.shy.common.annotation.RequestUser;
import com.shy.common.bo.FormFieldBo;
import com.shy.common.bo.FormPageBo;
import com.shy.common.util.ResponseUtil;
import com.shy.common.util.Valid;
import com.shy.db.dto.MemberApplyDto;
import com.shy.db.dto.MemberOfferApplyDto;
import com.shy.db.dto.MultiApplyDto;
import com.shy.db.entity.TKJob;
import com.shy.db.entity.XhyMemberApply;
import com.shy.db.entity.ZpLogin;
import com.shy.db.service.LoginService;
import com.shy.db.service.MemberOfferService;
import com.shy.db.service.UserApplyService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.tags.Tags;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import javax.annotation.Resource;
import java.util.List;
import java.util.Map;

/**
 * @author lxl
 */
@RestController
@RequestMapping("${minaCp.name}/wx/memberOffer")
@Tag(name = "会员任职api")
public class WxMemberOfferController {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(WxMemberOfferController.class);
    @Resource
    private UserApplyService userApplyService;
    @Resource
    private MemberOfferService memberOfferService;

    @GetMapping("branchShowList")
    @Operation(summary = "公开分支任职风采，不使用通讯录权限")
    public Object branchShowList(@RequestParam Integer shId, @RequestParam Integer branchId, @RequestParam(defaultValue = "1") Integer page, @RequestParam(defaultValue = "20") Integer size) {
        return ResponseUtil.ok(memberOfferService.getBranchShowList(shId, branchId, page, size));
    }

    @GetMapping("offerCardDetail")
    @Operation(summary = "公开任职名片，仅返回配置允许展示的资料")
    public Object offerCardDetail(@RequestParam Integer shId, @RequestParam Long offerId) {
        return ResponseUtil.ok(memberOfferService.offerDirectoryDetail(shId, offerId));
    }

    @GetMapping("/applyJobList")
    @Operation(summary = "申请职务列表")
    public Object applyJobList(@RequestParam Integer shId, Long memberId, @RequestParam Integer branchId, Integer jobId) {
        List<TKJob> applyJobList = memberOfferService.getApplyJobList(shId, memberId, jobId, branchId);
        return ResponseUtil.ok(applyJobList);
    }

    @GetMapping("/applyPageFields")
    @Operation(summary = "任职申请字段")
    public Object applyPageFields(@RequestParam Integer shId, Long applyId) {
        List<FormPageBo> applyFields = memberOfferService.getApplyPageFields(shId, applyId, false);
        return ResponseUtil.ok(applyFields);
    }

    @GetMapping("/getApplyById")
    @Operation(summary = "根据applyId获取任职申请信息")
    public Object getApplyById(@RequestParam Long applyId) {
        return ResponseUtil.ok(userApplyService.getByIdWithProcess(applyId));
    }

    @PostMapping("commit")
    @Operation(summary = "提交任职申请")
    @Idempotent
    public Object commit(@RequestBody @Validated MemberOfferApplyDto dto) throws IllegalAccessException {
        Map<String, Object> data = memberOfferService.commitApply(dto);
        return ResponseUtil.ok(data);
    }

    @PostMapping("uploadApplyScanResource")
    @Operation(summary = "上传任职申请扫描件")
    @Idempotent
    public Object uploadApplyScanResource(@RequestParam Long memberApplyId, @RequestParam String applyScanResource, @RequestUser Long myUserId) {
        return ResponseUtil.ok(userApplyService.uploadApplyScanResource(memberApplyId, applyScanResource, myUserId));
    }

    @PostMapping("getApplyDoc")
    @Operation(summary = "根据填写表单生成word")
    @Idempotent(ttlSeconds = 600)
    public Object getApplyDoc(@RequestBody List<FormPageBo> formPages, @RequestParam Integer shId, @RequestParam String applySubject) {
        String applyDoc = memberOfferService.genApplyDoc(shId, formPages, applySubject);
        return ResponseUtil.ok(applyDoc);
    }

    @GetMapping("getApplyDocByApplyId")
    @Operation(summary = "根据申请id生成word")
    public Object getApplyDoc(@RequestParam Integer shId, @RequestParam Long applyId) {
        String applyDoc = userApplyService.getApplyDocByApplyId(shId, applyId);
        return ResponseUtil.ok(applyDoc);
    }
}
