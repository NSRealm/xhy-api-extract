package com.shy.admin.controller;

import cn.hutool.core.exceptions.ValidateException;
import com.shy.common.annotation.AdminOperateLog;
import com.shy.common.annotation.OperateLogParam;
import com.shy.common.annotation.DesensitizationData;
import com.shy.common.annotation.Idempotent;
import com.shy.common.annotation.LoginInfo;
import com.shy.common.annotation.OpLogAnnotation;
import com.shy.common.annotation.RequestShId;
import com.shy.common.annotation.RequestUser;
import com.shy.admin.aop.AdminPerm;
import com.shy.common.auth.entity.XhyPrincipal;
import com.shy.common.bo.FormPageBo;
import com.shy.common.dto.ApplyUserDto;
import com.shy.common.dto.MemberFormInfo;
import com.shy.common.dto.MemberFullInfoDto;
import com.shy.common.dto.export.OfferPayStatExportDto;
import com.shy.common.enums.AdminOperateEnum;
import com.shy.common.export.TaskTypeEnum;
import com.shy.common.util.JsonUtils;
import com.shy.common.util.RedisUtil;
import com.shy.common.util.ResponseUtil;
import com.shy.db.bo.MemberSearchBo;
import com.shy.db.bo.OfferSearchBo;
import com.shy.db.dto.MemberApplyAuditDto;
import com.shy.db.dto.MemberOfferVoteLaunchDto;
import com.shy.db.dto.OfferCandidateAddDto;
import com.shy.db.dto.OfferCandidateBatchDto;
import com.shy.db.dto.OfferBatchDepartSubmitDto;
import com.shy.db.dto.OfferDepartSubmitDto;
import com.shy.db.service.ExportTaskService;
import com.shy.db.entity.TKJob;
import com.shy.db.entity.XhyMemberOffer;
import com.shy.db.service.MemberJobQueryService;
import com.shy.db.service.MemberOfferCandidateService;
import com.shy.db.service.MemberOfferPayStatService;
import com.shy.db.service.MemberOfferService;
import com.shy.db.service.MemberOfferVoteService;
import com.shy.db.service.OfferNoGenerateService;
import com.shy.db.service.UserApplyService;
import com.shy.db.service.UserApplyExportService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * @author lxl
 * @Description 会员任职api
 * @createTime 2025年06月19日 11:32:00
 */
@RestController
@RequestMapping("/admin/memberOffer")
@Tag(name=  "会员任职api")
public class AdminMemberOfferController {

    @Autowired
    private MemberOfferService memberOfferService;
    @Autowired
    private MemberJobQueryService memberJobQueryService;
    @Resource
    private OfferNoGenerateService offerNoGenerateService;
    @Resource
    private RedisUtil redisUtil;
    @Resource
    private UserApplyService userApplyService;
    // 导出直调导出服务（不再经 UserApplyService 的转发门面，#4049 环6）
    @Resource
    private UserApplyExportService userApplyExportService;
    @Autowired
    private ExportTaskService exportTaskService;
    @Resource
    private MemberOfferCandidateService memberOfferCandidateService;
    @Resource
    private MemberOfferVoteService memberOfferVoteService;
    @Resource
    private MemberOfferPayStatService memberOfferPayStatService;

    @PostMapping("/offerList")
    @Operation(summary = "任职列表 ---")
    @DesensitizationData()
    public Object offerList(@RequestBody @Validated OfferSearchBo memberSearchBo, @LoginInfo XhyPrincipal principal) {
        memberSearchBo.setCurrentAdminBranch(principal.getAdminBranch());
        memberSearchBo.setCurrentAdminLevel(principal.getIsAdmin());
        Map<String, Object> map = memberOfferService.searchMemberOffers(memberSearchBo, principal.getUserId());
        return ResponseUtil.ok(map);
    }

    @PostMapping("/sortByName")
    @Operation(summary = "任职列表按姓氏拼音排序")
    public Object sortByName(@RequestShId Integer shId, @RequestParam Integer jobId,
                             @RequestParam(defaultValue = "0") Integer branchId,
                             @RequestParam(defaultValue = "false") boolean allBranches) {
        memberOfferService.sortByName(shId, jobId, branchId, allBranches);
        return ResponseUtil.ok();
    }

    @PostMapping("getCurrentOfferNo")
    @Operation(summary = "获取自动生成的任职编号")
    public Object getCurrentOfferNo(@RequestShId Integer shId,
                                    @RequestParam(required = false) Integer branchId,
                                    @RequestParam(required = false) Integer jobId,
                                    @RequestParam(required = false) Long offerId) {
        return ResponseUtil.ok(offerNoGenerateService.getCurrentOfferNo(shId, branchId, jobId, offerId));
    }

    @PostMapping("batchGenOfferNo")
    @Operation(summary = "批量生成任职编号")
    public Object batchGenOfferNo(@RequestShId Integer shId, @RequestParam(required = false) List<Long> offerIds) {
        String lockKey = "batchGenOfferNo:" + shId;
        if (redisUtil.tryLock(lockKey, 5 * 60 * 1000)) {
            try {
                offerNoGenerateService.batchGenOfferNo(shId, offerIds);
            } finally {
                redisUtil.del(lockKey);
            }
        } else {
            throw new ValidateException("编号生成中，请不要重复操作！");
        }
        return ResponseUtil.ok();
    }

    @PostMapping("judgeOfferNo")
    @Operation(summary = "校验任职编号是否已被占用")
    public Object judgeOfferNo(@RequestShId Integer shId, @RequestParam String memberNo,
                               @RequestParam(required = false) Long offerId) {
        offerNoGenerateService.judgeOfferNo(shId, memberNo, offerId);
        return ResponseUtil.ok();
    }

    @PostMapping("updateOfferNo")
    @Operation(summary = "保存任职编号")
    public Object updateOfferNo(@RequestShId Integer shId, @RequestParam Long offerId,
                                @RequestParam(required = false) String memberNo) {
        offerNoGenerateService.updateOfferNo(shId, offerId, memberNo);
        return ResponseUtil.ok();
    }

    @GetMapping("offerDetail")
    @Operation(summary="获取任职详情")
    public Object offerDetail(@RequestShId Integer shId, @RequestParam Long offerId) {
        MemberFormInfo memberInfo = memberOfferService.offerFormInfo(shId, offerId);
        return ResponseUtil.ok(memberInfo);
    }

    @GetMapping("exportOfferInfo")
    @Operation(summary = "任职信息导出word")
    public Object exportOfferInfo(@RequestShId Integer shId, @RequestParam Long offerId) {
        String url = memberOfferService.exportOfferInfo(shId, offerId);
        return ResponseUtil.ok(url);
    }

    @PostMapping("addOffer")
    @AdminPerm("memberOfferList.edit")
    @Operation(summary="新增任职")
    @AdminOperateLog(AdminOperateEnum.ADD_MEMBER)
    @Idempotent
    public Object addOffer(@OperateLogParam @RequestBody MemberFullInfoDto memberFullInfoDto, @RequestUser Long userId) {
        memberFullInfoDto.setAdminId(userId);
        Long offerId = memberOfferService.addOffer(memberFullInfoDto);
        return ResponseUtil.ok(offerId);
    }

    @PostMapping("quickAddOffer")
    @AdminPerm({"memberList.edit", "memberOfferList.edit"})
    @Operation(summary="会员列表快捷新增任职")
    @AdminOperateLog(AdminOperateEnum.ADD_MEMBER)
    @Idempotent
    public Object quickAddOffer(@LoginInfo XhyPrincipal principal,
                                @RequestShId Integer shId,
                                @OperateLogParam @RequestParam Long memberId,
                                @RequestParam Integer branchId,
                                @RequestParam Integer jobId) {
        if (principal == null || principal.getIsAdmin() < 1) {
            return ResponseUtil.fail(456, "无访问权限！");
        }
        Long offerId = memberOfferService.quickAddOffer(shId, memberId, branchId, jobId);
        return ResponseUtil.ok(offerId);
    }

    @PostMapping("deleteOffer")
    @Operation(summary="删除任职")
    @AdminOperateLog(AdminOperateEnum.DELETE_MEMBER)
    @Idempotent
    public Object deleteOffer(@RequestShId Integer shId, @OperateLogParam @RequestParam Long offerId) {
        memberOfferService.deleteOffer(shId, offerId);
        return ResponseUtil.ok(offerId);
    }

    @PostMapping("/offerDepart")
    @Operation(summary = "任职离任")
    @AdminOperateLog(AdminOperateEnum.OFFER_DEPART)
    @Idempotent
    public Object offerDepart(@RequestShId Integer shId, @Validated OfferDepartSubmitDto offerDepartSubmitDto) {
        offerDepartSubmitDto.setShId(shId);
        memberOfferService.depart(offerDepartSubmitDto);
        return ResponseUtil.ok();
    }

    @PostMapping("/batchOfferDepart")
    @Operation(summary = "任职批量离任")
    @AdminOperateLog(AdminOperateEnum.OFFER_DEPART)
    @Idempotent
    public Object batchOfferDepart(@RequestBody @Validated OfferBatchDepartSubmitDto offerBatchDepartSubmitDto) {
        memberOfferService.batchDepart(offerBatchDepartSubmitDto);
        return ResponseUtil.ok();
    }

    @GetMapping("/applyList")
    @Operation(summary = "申请列表")
    public Object applyList(@RequestShId Integer shId, ApplyUserDto applyUserDto, @RequestUser Long userId) {
        applyUserDto.setShId(shId);
        applyUserDto.setApplyType(13);
        Map<String, Object> map = userApplyService.getList(applyUserDto, userId);
        return ResponseUtil.ok(map);
    }

    @GetMapping("/exportApplyList")
    @Operation(summary = "导出申请列表")
    public Object exportApplyList(@RequestShId Integer shId, ApplyUserDto applyUserDto) {
        applyUserDto.setShId(shId);
        applyUserDto.setApplyType(13);
        applyUserDto.setNeedPage(false);
        return ResponseUtil.ok(userApplyExportService.exportOffers(applyUserDto));
    }

    /**
     * 获取专家申请答案详情
     */
    @GetMapping("/getApplyAnswers")
    @Operation(summary="获取申请答案详情")
    public Object getApplyAnswers(@RequestShId Integer shId, @RequestParam Long applyId) {
        Map<String, Object> map = memberOfferService.getApplyAnswers(shId, applyId);
        return ResponseUtil.ok(map);
    }

    @PostMapping("audit")
    @AdminOperateLog(AdminOperateEnum.AUDIT_CHAMBER_APPLY)
    @Idempotent
    @Operation(summary = "任职审核")
    public Object audit(@RequestShId Integer shId, @OperateLogParam @RequestBody MemberApplyAuditDto applyDto, @RequestUser Long userId) throws IllegalAccessException {
        userApplyService.audit(applyDto, userId, shId);
        return ResponseUtil.ok();
    }

    /**
     */
    @GetMapping("/getApplyFields")
    @Operation(summary="获取申请字段")
    public Object getExpertApplyFields(@RequestShId Integer shId) {
        List<FormPageBo> pages = memberOfferService.getApplyPageFields(shId, null, true);
        return ResponseUtil.ok(pages);
    }

    @Operation(summary="保存申请扫描件模版")
    @PostMapping("/saveApplyDocTemplate")
    public Object saveApplyDocTemplate(@RequestShId Integer shId,@RequestParam String docTemplate) {
        memberOfferService.saveApplyDocTemplate(shId, docTemplate);
        return ResponseUtil.ok();
    }

    @Operation(summary="获取申请扫描件模版")
    @GetMapping("/getApplyDocTemplate")
    public Object getApplyDocTemplate(@RequestShId Integer shId) {
        String docTemplate = memberOfferService.getApplyDocTemplate(shId);
        return ResponseUtil.ok(docTemplate);
    }

    @PostMapping("updateOfferLink")
    @Operation(summary="修改任职关联的会籍")
    @Idempotent
    public Object updateOfferLink(@RequestShId Integer shId, @RequestParam Long offerId, @RequestParam(defaultValue = "-1") Long memberId) {
        memberOfferService.updateOfferLink(shId, offerId, memberId);
        return ResponseUtil.ok();
    }

    @PostMapping("changeOfferUser")
    @Operation(summary = "更换任职人员（仅替换人员，任职信息不变）")
    @Idempotent
    @OpLogAnnotation(OpLogAnnotation.OpLogTypeEnum.CHANGE_OFFER_USER)
    public Object changeOfferUser(@RequestShId Integer shId,
                                  @RequestParam Long offerId,
                                  @RequestParam Long newUserId) {
        memberOfferService.changeOfferUser(shId, offerId, newUserId);
        return ResponseUtil.ok();
    }

    @GetMapping("/getUserOffers")
    @Operation(summary = "获取用户全部任职信息")
    public Object getUserOffers(@RequestShId Integer shId,
                                @RequestParam(defaultValue = "0") Long userId,
                                @RequestParam(defaultValue = "0") Long memberId,
                                @RequestParam(required = false) Integer memberType) {
        List<XhyMemberOffer> offers = Collections.emptyList();
        boolean personalApply = Objects.equals(memberType, 1);
        if (personalApply) {
            if (userId > 0) {
                offers = memberOfferService.getByUserId(shId, userId);
            }
            if (offers.isEmpty() && memberId > 0) {
                offers = memberOfferService.getByMemberId(shId, memberId);
            }
        } else {
            if (memberId > 0) {
                offers = memberOfferService.getByMemberId(shId, memberId);
            }
            if (offers.isEmpty() && userId > 0) {
                offers = memberOfferService.getByUserId(shId, userId);
            }
        }
        fillOfferJobTitle(offers);
        return ResponseUtil.ok(offers);
    }

    /**
     * 本接口的 jobName 只返回职务名称。所属机构由前端按 branchId 单独展示。
     */
    private void fillOfferJobTitle(List<XhyMemberOffer> offers) {
        if (offers == null || offers.isEmpty()) {
            return;
        }
        List<Integer> jobIds = offers.stream().map(XhyMemberOffer::getJobId).distinct().collect(Collectors.toList());
        Map<Integer, TKJob> jobMap = memberJobQueryService.getByIds(jobIds);
        offers.forEach(offer -> {
            TKJob job = jobMap.get(offer.getJobId());
            offer.setJobName(job == null || job.getJobName() == null ? "" : job.getJobName());
        });
    }

    @PostMapping("/getUserListForExport")
    @AdminOperateLog(AdminOperateEnum.EXPORT_USER_LIST)
    @Operation(summary="导出会员列表")
    public Object exportMemberInfo(@OperateLogParam @RequestBody @Validated MemberSearchBo params,
                                   @LoginInfo XhyPrincipal principal, HttpServletRequest request) {
        params.setOfferList(true);
        params.setMemberType(4);
        params.setCurrentAdminBranch(principal.getAdminBranch());
        params.setCurrentAdminLevel(principal.getIsAdmin());
        exportTaskService.addTask(params.getShId(), JsonUtils.objectToJson(params), params.getExportTitle(), TaskTypeEnum.OFFER_EXPORT, request);
        return ResponseUtil.ok();
    }

    @GetMapping("/candidate/list")
    @Operation(summary = "任职候选列表")
    @DesensitizationData()
    public Object candidateList(@RequestShId Integer shId, @RequestParam Integer branchId,
                                @RequestParam(required = false) Integer candidateStatus,
                                @RequestParam(required = false) String keyword,
                                @RequestParam(defaultValue = "1") Integer page,
                                @RequestParam(defaultValue = "10") Integer size) {
        return ResponseUtil.ok(memberOfferCandidateService.pageList(
                shId, branchId, candidateStatus, keyword, page, size));
    }

    @PostMapping("/candidate/add")
    @Operation(summary = "手工新增任职候选")
    @Idempotent
    public Object addCandidate(@RequestBody @Validated OfferCandidateAddDto dto) {
        return ResponseUtil.ok(memberOfferCandidateService.addManual(dto));
    }

    @PostMapping("/candidate/delete")
    @Operation(summary = "淘汰任职候选")
    public Object deleteCandidate(@RequestShId Integer shId, @RequestParam Long id) {
        memberOfferCandidateService.delete(shId, id);
        return ResponseUtil.ok();
    }

    @PostMapping("/candidate/batchDelete")
    @Operation(summary = "批量淘汰任职候选")
    public Object batchDeleteCandidates(@RequestBody @Validated OfferCandidateBatchDto dto) {
        memberOfferCandidateService.batchDelete(dto);
        return ResponseUtil.ok();
    }

    @PostMapping("/candidate/promote")
    @Operation(summary = "候选转正")
    @Idempotent
    public Object promoteCandidate(@RequestShId Integer shId, @RequestParam Long id) {
        return ResponseUtil.ok(memberOfferCandidateService.promote(shId, id));
    }

    @PostMapping("/candidate/batchPromote")
    @Operation(summary = "批量候选转正")
    @Idempotent
    public Object batchPromoteCandidates(@RequestBody @Validated OfferCandidateBatchDto dto) {
        memberOfferCandidateService.batchPromote(dto);
        return ResponseUtil.ok();
    }

    @PostMapping("/candidate/import")
    @Operation(summary = "导入任职候选")
    @Idempotent(ttlSeconds = 600)
    public Object importCandidates(@RequestShId Integer shId, @RequestParam Integer branchId,
                                   @RequestPart("file") MultipartFile file) {
        memberOfferCandidateService.importCandidates(shId, branchId, file);
        return ResponseUtil.ok();
    }

    @PostMapping("/candidate/importFromOffers")
    @Operation(summary = "从本届正式任职带入候选")
    @Idempotent(ttlSeconds = 600)
    public Object importFromCurrentOffers(@RequestShId Integer shId, @RequestParam Integer branchId) {
        return ResponseUtil.ok(memberOfferCandidateService.importFromCurrentOffers(shId, branchId));
    }

    @GetMapping("/vote/page")
    @Operation(summary = "任职投票评选列表")
    public Object votePage(@RequestShId Integer shId, @RequestParam Integer branchId,
                           @RequestParam(defaultValue = "1") Integer page,
                           @RequestParam(defaultValue = "10") Integer size) {
        return ResponseUtil.ok(memberOfferVoteService.pageList(shId, branchId, page, size));
    }

    @PostMapping("/vote/launch")
    @Operation(summary = "发起任职投票评选")
    @Idempotent
    public Object launchVote(@RequestBody @Validated MemberOfferVoteLaunchDto dto) {
        return ResponseUtil.ok(memberOfferVoteService.launch(dto));
    }

    @GetMapping("/vote/qrCode")
    @Operation(summary = "获取任职投票二维码")
    public Object voteQrCode(@RequestShId Integer shId, @RequestParam Long voteId) {
        return ResponseUtil.ok(memberOfferVoteService.getQrCode(shId, voteId));
    }

    @PostMapping("/vote/delete")
    @Operation(summary = "删除任职投票组")
    public Object deleteVote(@RequestShId Integer shId, @RequestParam Long voteId) {
        memberOfferVoteService.delete(shId, voteId);
        return ResponseUtil.ok();
    }

    @GetMapping("/payStat/page")
    @Operation(summary = "任职缴费统计")
    @DesensitizationData()
    public Object payStatPage(@RequestShId Integer shId,
                              @RequestParam(required = false) Integer branchId,
                              @RequestParam(required = false) String keyword,
                              @RequestParam(defaultValue = "1") Integer page,
                              @RequestParam(defaultValue = "20") Integer size) {
        return ResponseUtil.ok(memberOfferPayStatService.page(shId, branchId, keyword, page, size));
    }

    @GetMapping("/payStat/paymentList")
    @Operation(summary = "任职缴费明细")
    public Object payStatPaymentList(@RequestShId Integer shId, @RequestParam Long offerId) {
        // 统一分页/列表出参结构，前端固定取 list
        return ResponseUtil.ok(Collections.singletonMap("list", memberOfferPayStatService.paymentList(shId, offerId)));
    }

    @PostMapping("/payStat/export")
    @Operation(summary = "任职缴费统计导出（异步导出任务）")
    public Object payStatExport(@RequestShId Integer shId, @RequestBody @Validated OfferPayStatExportDto dto,
                                HttpServletRequest request) {
        // shId 只认登录态，忽略请求体里的值
        dto.setShId(shId);
        // 导出在异步线程执行、取不到登录态：机构范围与「机构必填」必须在这里（请求线程）先校验一遍，
        // 否则分会管理员手拼别的 branchId 也能导出。缺省标题按「机构名 + 第N届」生成（§6 口径）
        String defaultTitle = memberOfferPayStatService.resolveExportTitle(shId, dto.getBranchId());
        dto.setExportTitle(StringUtils.isBlank(dto.getExportTitle()) ? defaultTitle : dto.getExportTitle());
        exportTaskService.addTask(shId, JsonUtils.objectToJson(dto), dto.getExportTitle(),
                TaskTypeEnum.OFFER_PAY_STAT_EXPORT, request);
        return ResponseUtil.ok();
    }

}
