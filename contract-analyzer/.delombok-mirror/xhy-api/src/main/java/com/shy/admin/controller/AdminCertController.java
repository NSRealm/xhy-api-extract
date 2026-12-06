package com.shy.admin.controller;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.exceptions.ValidateException;
import cn.hutool.json.JSONUtil;
import com.shy.common.annotation.Idempotent;
import com.shy.common.annotation.RequestShId;
import com.shy.common.annotation.RequestUser;
import com.shy.common.entity.ApiResult;
import com.shy.common.entity.FormOption;
import com.shy.common.export.TaskTypeEnum;
import com.shy.common.process.dto.ProcessAuditDto;
import com.shy.common.util.RedisUtil;
import com.shy.common.util.ResponseUtil;
import com.shy.common.util.Valid;
import com.shy.db.bo.BatchCreateCertResultBo;
import com.shy.db.bo.CertSearchBo;
import com.shy.db.dto.*;
import com.shy.db.entity.*;
import com.shy.db.enums.CertMultiTypeEnum;
import com.shy.db.service.*;
import com.shy.db.vo.CertOwnerVo;
import com.shy.db.vo.CertPermitLevelUpdateVo;
import com.shy.db.vo.DefaultCertVo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.io.IOException;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2021/7/8
 *
 * <p>租户接口统一用 {@link RequestShId} 取当前登录协会，不再接收前端 shId；
 * 涉及角色限制的接口（如 batchUpdateCertFields）只校验操作人角色，租户仍取当前登录协会；
 * 证书截图/二维码等无登录态链路按证书自身归属反查租户。
 */
@RestController
@RequestMapping("admin/cert")
@Tag(name= "资质证书api")
public class AdminCertController {

    @Autowired
    private CertService certService;
    @Autowired
    private MemberUserService MemberUserService;
    @Autowired
    private ProcessService processService;
    @Autowired
    private AdminService adminService;
    @Autowired
    private MemberService memberService;
    @Autowired
    private DeclareService declareService;
    @Resource
    private RedisUtil redisUtil;
    @Autowired
    private ExportTaskService exportTaskService;
    @Autowired
    private CertClassificationFieldService certClassificationFieldService;
    /**
     * 会员视图「证书列表」用：只读，直接注入查询域，不经过 CertService 聚合层（Task 4132）
     */
    @Autowired
    private MemberCertQueryService memberCertQueryService;

    @GetMapping("certList")
    @Operation(summary = "证书模板列表")
    public Object certList(@RequestShId Integer shId, Integer type, String keyword,Integer auditType) {
        List<ZpCert> cert = certService.getCertListWithProcess(shId, type, keyword, auditType);
        return ResponseUtil.ok(cert);
    }

    @GetMapping("certListWithPageImg")
    @Operation(summary = "获取有底板的证书列表，用于批量出证")
    public Object certListWithPageImg(@RequestShId Integer shId, Integer type) {
        List<ZpCert> certs = certService.getCertWithPageImg(shId, type);
        return ResponseUtil.ok(certs);
    }

    @PostMapping("updateMemberCertImg")
    @Operation(summary = "修改会员证书的证书图片，批量出证调用")
    public Object updateMemberCertImg(@RequestBody @Validated CertPermitResultDto result, @RequestShId Integer shId) {
        certService.updateMemberCertImg(result, shId);
        return ResponseUtil.ok();
    }

    /**
     * 根据商会 id 和 证书 id 查询某一类证书
     *
     * @param shId   商会 id
     * @param certId 证书 id
     */
    @GetMapping("getMemberCertsByCertId")
    @Operation(summary = "根据shId 和 certId 查询某一类会员证书，用于批量出证")
    public Object getMemberCertsByCertId( @RequestShId Integer shId, @RequestParam Integer certId) {
        List<ZpMemberCert> memberCerts = certService.getMemberCertsForAward(shId, certId);
        return ResponseUtil.ok(memberCerts);
    }

    @GetMapping("/certAutoImg/generate")
    @Operation(summary = "根据证书类型批量出证", parameters = {
            @Parameter(name = "certId", description = "证书类型id"),
    })
    public Object certAutoGenerateImg(@RequestShId Integer shId,
                                      @RequestParam Integer certId) {
        certService.certAutoGenerateImg(shId, certId);
        return ResponseUtil.ok();
    }

    @GetMapping("/certAutoImg/generateById")
    @Operation(summary = "根据证书id批量出证（当前仅支持同种类证书批量）", parameters = {
            @Parameter(name = "certId", description = "证书类型id"),
            @Parameter(name = "memberCertIds", description = "证书id集合")
    })
    public Object certAutoGenerateImgById(@RequestShId Integer shId,
                                          @RequestParam Integer certId,
                                          @RequestParam List<Long> memberCertIds) {
        certService.certAutoGenerateImgById(shId, certId, memberCertIds);
        return ResponseUtil.ok();
    }

    /**
     * @param shId 商会 id
     */
    @GetMapping("/certAutoImg/record")
    @Operation(summary = "批量出证记录")
    public Object certAutoGenerateRecord( @RequestShId Integer shId, @RequestParam(defaultValue = "1") Integer page,
                                         @RequestParam(defaultValue = "10") Integer size) {
        Map<String, Object> record = certService.certAutoGenerateRecord(shId, page, size);
        return ResponseUtil.ok(record);
    }

    @GetMapping("certListWithLevel")
    @Operation(summary = "带有等级的人员证书列表")
    public Object certListWithLevel(@RequestShId Integer shId) {
        List<ZpCert> cert = certService.getCertWithLevelByShId(shId);
        return ResponseUtil.ok(cert);
    }

    @GetMapping("templateDetail")
    @Operation(summary = "证书模板详情")
    public Object templateDetail(@RequestParam Integer id, Long memberCertId, @RequestShId Integer shId) {
        return ResponseUtil.ok(certService.getCertById(id, memberCertId, true, true, shId));
    }

    @Operation(summary = "创建证书模板")
    @PostMapping("createCert")
    public Object createCert(@RequestBody @Validated(Valid.Create.class) ZpCert cert) {
        certService.insertCert(cert);
        return ResponseUtil.ok();
    }

    @PostMapping("updateCert")
    @Operation(summary = "编辑证书模板")
    public Object updateCert(@RequestBody @Validated(Valid.Update.class) ZpCert cert) {
        certService.updateCert(cert);
        return ResponseUtil.ok();
    }

    @PostMapping("updateCertDirectoryShow")
    @Operation(summary = "修改模板是否展示在名录")
    public Object updateCertDirectoryShow(@RequestParam Integer certId, @RequestShId Integer shId) {
        certService.updateCertDirectoryShow(certId, shId);
        return ResponseUtil.ok();
    }

    @PostMapping("updateCertSearchShow")
    @Operation(summary = "修改模板是否可对外查询（官网/小程序证书查询总开关）")
    public Object updateCertSearchShow(@RequestShId Integer shId, @RequestParam Integer certId) {
        certService.updateCertSearchShow(shId, certId);
        return ResponseUtil.ok();
    }

    @GetMapping("classificationFieldCandidates")
    @Operation(summary = "证书分类可配置的列表字段（分类下各模板字段的交集）")
    public Object classificationFieldCandidates(@RequestShId Integer shId, @RequestParam Integer classificationId) {
        return ResponseUtil.ok(certClassificationFieldService.getCandidates(shId, classificationId));
    }

    @GetMapping("classificationFields")
    @Operation(summary = "证书分类已配置的列表字段")
    public Object classificationFields(@RequestShId Integer shId, @RequestParam Integer classificationId) {
        return ResponseUtil.ok(certClassificationFieldService.getConfigs(shId, classificationId, 2));
    }

    @PostMapping("classificationFields")
    @Operation(summary = "保存证书分类列表字段配置（覆盖式）")
    public Object saveClassificationFields(@RequestShId Integer shId, @RequestParam Integer classificationId,
                                           @RequestBody List<XhyCertClassificationField> configs) {
        certClassificationFieldService.saveConfigs(shId, classificationId, configs);
        return ResponseUtil.ok();
    }

    /**
     * 证书模板拷贝
     */
    @PostMapping("copyCert")
    @Operation(summary="复制证书模板")
    public Object copyCert( @RequestShId Integer shId,
                            @RequestParam Integer certId,
                            @RequestParam String newCertName) {
        certService.copyCert(shId, certId, newCertName);
        return ResponseUtil.ok();
    }

    @PostMapping("deleteCert")
    @Operation(summary = "删除证书模板")
    public Object deleteCert(@RequestParam Integer certId, @RequestShId Integer shId) {
        certService.deleteCert(certId, shId);
        return ResponseUtil.ok();
    }

    /**
     * 判断证书是否有冗余数据
     * 1-当修改证书模板之前先调用，防止系统中已有数据对新的唯一性规则来说是冗余的，此时不需要传userId
     * 2-当给用户添加证书的时候调用，传入userId
     *
     * @param certId      证书id
     * @param idCard      身份证号
     * @param companyName 单位名称
     * @return 冗余数据
     */
    @GetMapping("judgeCertIsRedundant")
    public Object judgeCertIsRedundant(@RequestShId Integer shId, @RequestParam Integer certId,
                                       String idCard, String companyName, Long memberCertId) {
        Map<String, Object> map = certService.judgeCertIsRedundant(shId, certId, idCard, companyName, memberCertId);
        return ResponseUtil.ok(map);
    }

    @GetMapping("staticFields")
    @Operation(summary = "可添加的默认字段列表")
    public Object staticFields(@RequestShId Integer shId, @RequestParam Integer certId) {
        List<XhyFormField> staticFields = certService.getStaticFields(shId, certId);
        return ResponseUtil.ok(staticFields);
    }

    @GetMapping("permitListWithMemberInfo")
    @Operation(summary = "获取证书字段，包含会员信息结果集映射（memberId 与 offerId 二选一，任职证书传 offerId）")
    public Object permitListWithMemberInfo(@RequestShId Integer shId, @RequestParam Integer certId,
                                           @RequestParam(required = false) Long memberId,
                                           @RequestParam(required = false) Long offerId) {
        CertWithFields permitList = memberService.permitListWithMemberInfo(shId, certId, memberId, offerId);
        return ResponseUtil.ok(permitList);
    }

    @GetMapping("permitListWithDeclareInfo")
    @Operation(summary = "获取证书字段，包含项目申报预填（会员答案 + 申报特殊字段 + 提交人所属）")
    public Object permitListWithDeclareInfo(@RequestShId Integer shId, @RequestParam Integer certId,
                                            @RequestParam Long declareRecordId) {
        return ResponseUtil.ok(declareService.permitListWithDeclareInfo(shId, certId, declareRecordId));
    }

    @PostMapping("batchGenCertQrCode")
    @Operation(summary = "批量生成证书二维码")
    public Object batchGenCertQrCode(@RequestParam Integer certId, @RequestShId Integer shId) {
        String redisKey = "batchGenCertQrCode:" + shId;
        if(redisUtil.tryLock(redisKey, 3600_000)){
            try {
                certService.batchGenCertQrCode(certId, shId, redisKey);
            }finally {
                redisUtil.del(redisKey);
            }
            return ResponseUtil.ok();
        }
        return ResponseUtil.fail(456, "系统处理中，请稍后查看！");
    }

    @PostMapping("createMemberCert")
    @Operation(summary = "添加证书")
    @Idempotent
    public Object createMemberCert(@RequestBody @Validated(Valid.Create.class) MemberCertDto memberCert) throws IllegalAccessException {
        ZpMemberCert mc = certService.createMemberCert(memberCert, true);
        //生成证书二维码
        if (StringUtils.isBlank(mc.getQrCode())) {
            certService.setQrCode(mc);
        }
        return ResponseUtil.ok();
    }

    /**
     * 预生成证书小程序码
     */
    @GetMapping("getCertQrCode")
    public Object getCertQrCode(@RequestShId Integer shId) {
        Map<String, Object> map = certService.getQrCode(shId);
        return ResponseUtil.ok(map);
    }

    @PostMapping("updateMemberCert")
    @Operation(summary = "修改会员证书")
    @Idempotent
    public Object updateMemberCert(@RequestBody @Validated(Valid.Update.class) MemberCertDto memberCert,@RequestUser Long userId) {
        certService.updateMemberCert(memberCert, true, userId);
        return ResponseUtil.ok();
    }

    @PostMapping("memberCertOnline")
    @Operation(summary = "证书上下线")
    @Idempotent
    public Object memberCertOnline(@RequestParam Long memberCertId, @RequestShId Integer shId) {
        certService.memberCertOnline(memberCertId, shId);
        return ResponseUtil.ok();
    }

    @GetMapping("genCertQrCode")
    public Object genCertQrCode(@RequestShId Integer shId, @RequestParam Long memberCertId) {
        String code = certService.genCertQrCode(memberCertId, shId);
        return ResponseUtil.ok(code);
    }

    @PostMapping("deleteMemberCert")
    @Operation(summary = "删除证书")
    public Object deleteMemberCert(@RequestShId Integer shId, @RequestParam Long id) {
        certService.deleteMemberCertById(shId, id, true, null);
        return ResponseUtil.ok();
    }

    @PostMapping("deleteMemberCerts")
    @Operation(summary = "批量删除证书")
    public Object deleteMemberCerts(@RequestShId Integer shId, @RequestParam List<Long> ids) {
        certService.deleteMemberCerts(shId, ids);
        return ResponseUtil.ok();
    }

    @PostMapping("batchDeleteMemberCertImg")
    @Operation(summary = "批量删除会员证书图片")
    public Object batchDeleteMemberCertImg(@RequestShId Integer shId, @RequestParam Long certId,
                                           @RequestParam List<Long> ids) {
        certService.batchDeleteMemberCertImg(shId, ids, certId);
        return ResponseUtil.ok();
    }

    @PostMapping("batchOnlineMemberCert")
    @Operation(summary = "证书批量上下线")
    public Object batchOnlineMemberCert( @RequestShId Integer shId, @RequestParam List<Long> ids,@RequestParam Boolean online) {
        certService.batchOnlineMemberCert(shId, ids, online);
        return ResponseUtil.ok();
    }

    @PostMapping("batchInvalidMemberCert")
    @Operation(summary = "证书批量作废")
    public Object batchInvalidMemberCert( @RequestShId Integer shId, @RequestParam List<Long> ids,@RequestParam Boolean invalid) {
        certService.batchInvalidMemberCert(shId, ids, invalid);
        return ResponseUtil.ok();
    }

    @PostMapping("batchNoticeRecipients")
    @Operation(summary = "批量通知接收人")
    public Object batchNoticeRecipients( @RequestShId Integer shId,
                                         @RequestParam List<Long> ids) {
        certService.batchNoticeRecipients(shId, ids);
        return ResponseUtil.ok();
    }

    @GetMapping("genUserCardInfoQrCode")
    @Operation(summary = "获取名片小程序码（memberId 与 offerId 二选一，任职场景传 offerId）")
    public Object genUserCardInfoQrCode(@RequestShId Integer shId,
                                        @RequestParam(required = false) Long memberId,
                                        @RequestParam(required = false) Long offerId,
                                        @RequestParam(defaultValue = "1") Integer cardType) {
        if (offerId != null && offerId > 0) {
            if (memberId != null && memberId > 0) {
                return ResponseUtil.fail(456, "memberId 与 offerId 不能同时传入");
            }
            String qrCode = memberService.genUserCardInfoQrCodeByOffer(shId, offerId);
            return ResponseUtil.ok(qrCode);
        }
        if (memberId == null || memberId <= 0) {
            return ResponseUtil.badArgument();
        }
        String qrCode = memberService.genUserCardInfoQrCode(shId, memberId, cardType);
        return ResponseUtil.ok(qrCode);
    }

    @PostMapping("/batchGenNo")
    @Operation(summary = "批量生成证书编号")
    public Object batchGenNo(@RequestParam Integer certId, @RequestParam List<Long> mcIds, @RequestShId Integer shId) {
        certService.batchGenNo(certId, mcIds, shId);
        return ResponseUtil.ok();
    }

    @GetMapping("getCardQrCode")
    @Operation(summary = "获取名片小程序码")
    public Object genUserCardInfoQrCode( @RequestShId Integer shId, @RequestParam Long memberCertId) {
        String qrCode = memberService.genUserCardInfoQrCode(shId, memberCertId);
        return ResponseUtil.ok(qrCode);
    }

    @GetMapping("memberCerts")
    @Operation(summary = "会员证书列表")
    public Object memberCerts(Long companyId, Long userId, @RequestShId Integer shId, Integer certType, String certName,
                              @RequestParam(defaultValue = "1") Integer page, @RequestParam(defaultValue = "10") Integer size) {
        if (companyId == null && userId == null) {
            return ResponseUtil.badArgument();
        }
        Map<String, Object> memberCerts = certService.getMemberCerts(shId, companyId, certType, userId, certName, page, size);
        return ResponseUtil.ok(memberCerts);
    }

    /**
     * 会员视图「证书列表」：按证书所属分「单位 / 个人」两个 tab，列表显式取列，不直出实体。
     */
    @GetMapping("memberViewCerts")
    @Operation(summary = "会员视图-会员关联证书列表（单位/个人 tab，按证书所属）", parameters = {
            @Parameter(name = "memberId", description = "会员id"),
            @Parameter(name = "certType", description = "证书类型 1单位 2个人"),
            @Parameter(name = "page", description = "页码，默认1"),
            @Parameter(name = "size", description = "每页条数，默认10，最大50")
    })
    public Object memberViewCerts(@RequestShId Integer shId, @RequestParam Long memberId,
                                  @RequestParam Integer certType,
                                  @RequestParam(defaultValue = "1") Integer page,
                                  @RequestParam(defaultValue = "10") Integer size) {
        // shId 由登录令牌解析（task 4159），前端自动补的 shId 忽略，不做比对
        if (memberId == null || memberId <= 0 || certType == null || (certType != 1 && certType != 2)
                || page == null || page < 1 || size == null || size < 1 || size > 50) {
            return ResponseUtil.badArgument();
        }
        return ResponseUtil.ok(memberCertQueryService.getMemberViewCerts(shId, memberId, certType, page, size));
    }

    /**
     * 会员视图「证书列表」只读详情：去掉编辑态数据，字段裁剪与脱敏在服务端完成。
     */
    @GetMapping("memberViewCertDetail")
    @Operation(summary = "会员视图-会员关联证书只读详情（归属与列表一致）", parameters = {
            @Parameter(name = "memberId", description = "会员id"),
            @Parameter(name = "memberCertId", description = "会员证书id")
    })
    public Object memberViewCertDetail(@RequestShId Integer shId, @RequestParam Long memberId,
                                       @RequestParam Long memberCertId) {
        if (memberId == null || memberId <= 0 || memberCertId == null || memberCertId <= 0) {
            return ResponseUtil.badArgument();
        }
        return ResponseUtil.ok(memberCertQueryService.getMemberViewCertDetail(shId, memberId, memberCertId));
    }

    @PostMapping("searchMemberCerts")
    @Operation(summary = "证书列表",parameters = {
    })
    public Object searchMemberCerts(@Validated(Valid.Page.class) @RequestBody CertSearchBo certSearchBo) {
        Map<String, Object> map = certService.searchMemberCerts(certSearchBo);
        return ResponseUtil.ok(map);
    }

    @PostMapping("syncMemberExpireTime")
    @Operation(summary = "更新会员证到期时间")
    public Object syncMemberExpireTime(@RequestShId Integer shId, @RequestParam Integer certId) {
        certService.syncMemberExpireTime(shId, certId);
        return ResponseUtil.ok();
    }

    @GetMapping("getCertLevelsByCertId")
    @Operation(summary = "根据证书id获取证书的所有等级")
    public Object getCertLevelsByCertId(@RequestShId Integer shId, @RequestParam Integer certId) {
        List<FormOption> certLevels = certService.getCertLevelsByCertId(shId, certId);
        return ResponseUtil.ok(certLevels);
    }

    @PostMapping("updateCertFee")
    @Operation(summary = "更新证书费用")
    public Object updateCertFee(@RequestBody CertFee certFee, @RequestShId Integer shId) {
        certService.updateCertFee(certFee, shId);
        return ResponseUtil.ok();
    }

    @GetMapping("certDetail")
    @Operation(summary = "证书详情带答案")
    public Object permitDetail(@RequestShId Integer shId, @RequestParam Long memberCertId) {
        CertDetail certDetail = certService.getCertDetail(memberCertId, shId, -1L, false);
        return ResponseUtil.ok(certDetail);
    }

    @GetMapping("certMultiTypes")
    @Operation(summary = "多模板类型")
    public Object certMultiTypes() {
        return ResponseUtil.ok(CertMultiTypeEnum.getAll());
    }

    @GetMapping("noticeList")
    @Operation(summary = "首页待办，资质过期提醒列表")
    public Object noticeList(@RequestShId Integer shId, @RequestParam(required = false) Date endTime, Boolean expired,
                             Integer certId, String keyword, @RequestParam(defaultValue = "1") Integer type,
                             @RequestParam(defaultValue = "1") Integer page, @RequestParam(defaultValue = "10") Integer size) {
        if (endTime == null) {
            endTime = DateUtil.offsetDay(new Date(), 7);
        }
        Map<String, Object> res = certService.getNoticeList(shId, endTime, expired, page, size, certId, keyword, type);
        return ResponseUtil.ok(res);
    }

    //Excel导入前预处理，显示有几条数据将会被覆盖，由前端控制是否进行接下来的导入工作
    @PostMapping("importMemberCertPreview")
    public Object importMemberCertPreview(@RequestPart MultipartFile file, @RequestShId Integer shId,
                                          @RequestParam Integer certId) {
        // 证书模板由前端选择（不再按 Excel 的 sheet 名反查）
        Map<String, Object> map = certService.importMemberCertPreview(file, shId, certId);

        return ResponseUtil.ok(map);
    }

    //调用importMemberCertPreview接口完后，数据缓存在内存里，调用这个接口实现导入
    @PostMapping("importExcelData")
    public Object importExcelData(@RequestParam String importDataId, @RequestShId Integer shId) {
        certService.importExcelData(importDataId, shId);
        return ResponseUtil.ok();
    }

    /**
     * 根据 certId 获取导入模板
     *
     * @param certId   证书模板id
     */
    @GetMapping("getCertExcel")
    public Object getCertExcel(@RequestParam Integer certId, @RequestShId Integer shId) {
        String certExcel = certService.getCertExcel(certId, shId);
        return ResponseUtil.ok(certExcel);
    }

    @GetMapping("ownerList")
    @Operation(summary = "证书所属列表")
    public Object ownerList(@RequestShId Integer shId, @RequestParam String keyword, @RequestParam(defaultValue = "2") Integer certType) {
        List<CertOwnerVo> certOwnerList = MemberUserService.getCertOwnerList(shId, keyword, certType);
        return ResponseUtil.ok(certOwnerList);
    }

    @GetMapping("receiverList")
    @Operation(summary = "证书接收人列表")
    public Object receiverList(@RequestParam Long companyId, @RequestShId Integer shId) {
        if (companyId == 0) {
            return ResponseUtil.ok();
        }
        List<XhyUser> receiverList =  memberService.getCertReceiverList(companyId, shId);

        return ResponseUtil.ok(receiverList);
    }

    @GetMapping("auditList")
    @Operation(summary = "证书审核列表")
    public Object auditList(@RequestShId Integer shId, Integer certType, @RequestParam(defaultValue = "1") Integer page,
                            @RequestParam(defaultValue = "10") Integer size, Integer auditStatus, String searchText) {
        Map<String, Object> map = certService.getAuditList(shId, certType, page, size, auditStatus, searchText);
        return ResponseUtil.ok(map);
    }

    @PostMapping("certAudit")
    @Operation(summary = "审核证书",parameters = {
            @Parameter(name = "processId", description = "流程实例id"),
            @Parameter(name = "auditStatus", description = "审核结果 -1拒绝 1通过"),
            @Parameter(name = "curNodeId", description = "页面打开时的流程节点id，可选；传了会校验流程是否已被推进")
    })
    @Idempotent
    public Object certAudit(@RequestParam Long processId, @RequestParam Integer auditStatus, String remark,
                            @RequestParam(required = false) Long curNodeId, @RequestUser Long userId,
                            @RequestShId Integer shId) {
        ProcessAuditDto auditDto = new ProcessAuditDto(processId, userId, auditStatus, remark);
        // 页面打开时的流程节点：传了才校验，防止停留页面把流程又推进一个节点
        auditDto.setCurNodeId(curNodeId);
        auditDto.setShId(shId);
        processService.audit(auditDto);
        return ResponseUtil.ok();
    }

    @PostMapping("batchAudit")
    @Operation(summary = "批量审核证书", parameters = {
            @Parameter(name = "auditStatus", description = "审核结果 -1拒绝 1通过")
    })
    public Object batchAudit(@RequestParam List<Long> processIds, @RequestParam Integer auditStatus,String rejectReason,
                             @RequestUser Long userId, @RequestShId Integer shId) {
        processService.batchAuditCert(processIds, auditStatus, rejectReason, userId, shId);
        return ResponseUtil.ok();
    }

    @GetMapping("auditDetail")
    @Operation(summary = "证书审核详情")
    public Object auditDetail(@RequestParam Long changeId, @RequestShId Integer shId) {
        Map<String, Object> auditDetail = certService.getAuditDetail(changeId, shId);
        return ResponseUtil.ok(auditDetail);
    }

    @GetMapping("getDefaultCert")
    public Object getDefaultCert(@RequestShId Integer shId) {
        DefaultCertVo defaultCert = certService.getDefaultCert(shId);
        return ResponseUtil.ok(defaultCert);
    }

    @PostMapping("updateDefaultCert")
    @Idempotent
    public Object updateDefaultCert(@RequestBody DefaultCertVo defaultCert) {
        certService.updateDefaultCert(defaultCert);
        return ResponseUtil.ok();
    }

    @GetMapping("exportMemberCert")
    @Operation(summary = "证书导出")
    @Idempotent(ttlSeconds = 600)
    public Object exportMemberCert(@RequestShId Integer shId, @RequestParam Integer certId) throws IOException {
        String filename = certService.exportMemberCert(shId, certId);
        return ResponseUtil.ok(filename);
    }

    @PostMapping("updatePermitLevels")
    @Operation(summary = "修改证书等级信息")
    public Object updatePermitLevels(@RequestBody CertPermitLevelUpdateVo certPermitLevelVo, @RequestShId Integer shId) {
        certService.updatePermitLevels(certPermitLevelVo, shId);
        return ResponseUtil.ok();
    }

    @GetMapping("getCertLevelPages")
    @Operation(summary = "获取证书等级对应的page")
    public Object getCertLevelPages(@RequestShId Integer shId, @RequestParam Integer certId, String levelName) {
        // 管理端/截图端都按租户取证书模板页；公开链路已迁到 /server/cert
        List<ZpCertPage> certLevelPage = certService.getCertLevelPage(shId, certId, levelName);
        return ResponseUtil.ok(certLevelPage);
    }

    @GetMapping("getMemberByMcId")
    @Operation(summary = "根据证书id获取对应会员的信息")
    public Object getMemberByMcId(@RequestParam Long mcId, @RequestShId Integer shId) {
        XhyMember member = memberService.getMemberByMcId(mcId, shId);
        return ResponseUtil.ok(member);
    }

    @PostMapping("exportCertImage")
    @Operation(summary = "导出证书图片")
    public Object exportCertImage(@RequestBody CertSearchBo certSearchBo, HttpServletRequest request) {
        exportTaskService.addTask(certSearchBo.getShId(), JSONUtil.toJsonStr(certSearchBo),
                TaskTypeEnum.CERT_PICTURE_EXPORT.getTypeName(), TaskTypeEnum.CERT_PICTURE_EXPORT, request);
        return ResponseUtil.ok();
    }

    @PostMapping("batchCreateMemberCert")
    @Operation(summary = "批量生成会员证")
    @Idempotent
    public Object batchCreateMemberCert(@RequestShId Integer shId, boolean isOffer){
        // 单批按主体 id 游标推进，返回统计与 hasMore，前端据此连续调用直到处理完（bug 7459）
        BatchCreateCertResultBo result = certService.batchCreateMemberCert(shId, isOffer, false);
        //异步生成小程序码
        certService.batchGenQrCode(shId, result.getRecords());

        return ResponseUtil.ok(result);
    }

    @GetMapping("applyRecords")
    @Operation(summary = "证书申领记录")
    public Object applyRecords(@RequestShId Integer shId, @RequestParam Integer page, @RequestParam Integer size) {
        Map<String, Object> map = certService.getApplyRecordsByShId(shId, page, size);
        return ResponseUtil.ok(map);
    }

    @PostMapping("updateExpressNo")
    @Operation(summary = "发货，更新快递单号")
    public Object updateExpressNo(@RequestParam Long applyId, @RequestParam String expressNo, @RequestShId Integer shId) {
        certService.updateExpressNo(applyId, expressNo, shId);
        return ResponseUtil.ok();
    }

    @GetMapping("certPdf")
    @Idempotent(uniqSufIdx = {1})
    @Operation(summary = "获取证书pdf版")
    public Object certPdf(@RequestShId Integer shId,@RequestParam Long memberCertId){
        String certPdf = certService.getCertPdf(shId, memberCertId);
        return ResponseUtil.ok(certPdf);
    }

    @PostMapping("batchUpdateCertFields")
    @Operation(summary = "批量修改证书的字段内容（超管、技术支持可用）", parameters = {
            @Parameter(name = "ids", description = "证书id集合"),
            @Parameter(name = "fieldName", description = "字段名称（支持字段：发证机关、发证日期、到期日期）"),
            @Parameter(name = "fieldValue", description = "字段内容")
    })
    public ApiResult<Boolean> batchUpdateCertFields(@RequestShId Integer shId,
                                                    @RequestParam List<Long> ids,
                                                    @RequestParam String fieldName,
                                                    @RequestParam String fieldValue,
                                                    @RequestUser Long userId) {
        //校验是否为超管、技术支持
        XhyAdmin admin = adminService.getByUserId(userId);
        if (admin == null || !Arrays.asList(3, 4).contains(admin.getIsAdmin())) {
            throw new ValidateException("无操作权限！");
        }
        //校验待更新字段是否合法
        if(!Arrays.asList("awardSource", "awardTime", "expireTime").contains(fieldName)){
            throw new ValidateException("不支持更新该字段！");
        }
        //更新证书字段内容
        return ApiResult.ok(certService.batchUpdateCertFields(shId, ids, fieldName, fieldValue));
    }

}
