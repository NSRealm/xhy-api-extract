package com.shy.mms.controller;

import com.shy.common.annotation.Idempotent;
import com.shy.common.annotation.LoginInfo;
import com.shy.common.auth.entity.XhyPrincipal;
import com.shy.common.exception.NeedLoginException;
import com.shy.common.util.AssertUtils;
import com.shy.common.util.ResponseUtil;
import com.shy.common.util.Valid;
import com.shy.db.dto.CertDetail;
import com.shy.db.dto.CertWithFields;
import com.shy.db.dto.MemberCertDto;
import com.shy.db.entity.XhyCompany;
import com.shy.db.entity.XhyMember;
import com.shy.db.entity.XhyUser;
import com.shy.db.entity.ZpCert;
import com.shy.db.entity.ZpMemberCert;
import com.shy.db.service.CertAuditService;
import com.shy.db.service.CertService;
import com.shy.db.service.CompanyService;
import com.shy.db.service.MemberCompanyService;
import com.shy.db.service.MemberService;
import com.shy.db.service.UserService;
import com.shy.db.spi.member.MemberUserSpi;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/**
 * @author lxl
 * @Description mms端api
 * @createTime 2023年03月24日 10:40:00
 */
@RestController
@RequestMapping("/mms/cert/")
public class MmsCertController {

    @Autowired
    private CertService certService;
    @Resource
    private CertAuditService certAuditService;
    @Autowired
    private MemberUserSpi memberUserSpi;
    @Autowired
    private MemberCompanyService memberCompanyService;
    @Autowired
    private CompanyService companyService;
    @Autowired
    private MemberService memberService;
    @Autowired
    private UserService userService;

    @GetMapping("/getMcByUserId")
    @Operation(summary = "我的证书", parameters = {
            @Parameter(name = "withField", description = "是否携带自定义表单字段，默认不带")
    })
    public Object getMemberCertByUserId(Integer certType, @RequestParam(required = false) String certName,
                                        @RequestParam(required = false) String certNo, @RequestParam(required = false) String username,
                                        @RequestParam(defaultValue = "1") Integer page, Long companyId, Integer certId,
                                        @RequestParam(required = false) Long userId,
                                        @RequestParam(defaultValue = "10") Integer size, @RequestParam(defaultValue = "false") Boolean withField,
                                        @LoginInfo XhyPrincipal principal) {
        Integer shId = requirePrincipalShId(principal);
        Long currentUserId = requirePrincipalUserId(principal);
        if (certId != null) {
            requireCertTemplate(certId, shId, false);
        }
        if (companyId != null && companyId > 0) {
            AssertUtils.error(!isCompanyMemberOrAdmin(shId, companyId, principal), "无权查询该单位证书！");
        }
        Long targetUserId = currentUserId;
        if (userId != null && userId > 0 && !Objects.equals(userId, currentUserId)) {
            AssertUtils.error(!canManageTargetUser(shId, userId, principal), "无权查看他人证书！");
            if (companyId != null && companyId > 0) {
                AssertUtils.error(!memberUserSpi.belongsToCompany(shId, userId, companyId), "员工与目标单位不匹配！");
            }
            targetUserId = userId;
        }
        Map<String, Object> map = certService.getMemberCertByUserId(targetUserId, companyId, certType, page, size,
                certName, certNo, username, certId, withField);
        return ResponseUtil.ok(map);
    }

    @GetMapping("/certDetail")
    public Object certDetail(@RequestParam Long memberCertId, @LoginInfo XhyPrincipal principal) {
        Integer shId = requirePrincipalShId(principal);
        requirePrincipalUserId(principal);
        requireAccessibleMemberCert(memberCertId, shId, principal, true);
        // 已在上方校验证书归属，这里用 -1 跳过“仅在线证书”可见性，允许本人及本单位查看审核中的证书
        CertDetail certDetail = certService.getCertDetail(memberCertId, shId, -1L, false);
        return ResponseUtil.ok(certDetail);
    }

    @GetMapping("list")
    @Operation(summary = "获取用户可上传编辑的证书列表",parameters = {
            @Parameter(name = "certType", description = "证书类型，1企业证书 2人员证书"),
            @Parameter(name = "auditType", description = "1 添加证书  2 编辑证书"),
    })
    public Object list(Integer auditType,Integer certType,
                       @RequestParam(defaultValue = "1") Integer page, @RequestParam(defaultValue = "10") Integer limit,
                       @LoginInfo XhyPrincipal principal) {
        return ResponseUtil.ok(certAuditService.getList(requirePrincipalShId(principal), auditType, certType, page, limit));
    }

    @GetMapping("certFields")
    @Operation(summary = "获取证书字段", parameters = {
            @Parameter(name = "type", description = "1 添加证书  2 编辑证书")
    })
    public Object certFields(@RequestParam Integer certId, @RequestParam Integer type, Long mcId,
                             @LoginInfo XhyPrincipal principal) {
        Integer shId = requirePrincipalShId(principal);
        requirePrincipalUserId(principal);
        requireCertTemplate(certId, shId, false);
        if (mcId != null) {
            requireAccessibleMemberCert(mcId, shId, principal, false);
        }
        return ResponseUtil.ok(certService.getCertAuditFields(shId, certId, type, mcId));
    }


    @PostMapping("/updateMemberCert")
    @Operation(summary = "修改会员证书")
    public Object updateMemberCert(@RequestBody @Validated(Valid.Update.class) MemberCertDto memberCert,
                                   @LoginInfo XhyPrincipal principal) {
        Integer shId = requirePrincipalShId(principal);
        Long userId = requirePrincipalUserId(principal);
        ZpMemberCert existing = requireAccessibleMemberCert(memberCert.getMemberCertId(), shId, principal, false);
        memberCert.setShId(shId);
        // 企业证书保留原有持证主体与所属企业，防止管理员编辑企业证书时篡改 companyId 或覆盖 userId。
        if (existing.getCompanyId() != null && existing.getCompanyId() > 0) {
            memberCert.setCompanyId(existing.getCompanyId());
            memberCert.setUserId(existing.getUserId());
        } else {
            memberCert.setCompanyId(existing.getCompanyId());
            memberCert.setUserId(userId);
        }
        memberCert.setUploadUser(userId);
        Long mcId = certService.updateMemberCert(memberCert, false, userId);
        return ResponseUtil.ok(mcId);
    }

    @GetMapping("/judgeCertIsRedundant")
    public Object judgeCertIsRedundant(@RequestParam Integer certId, String idCard, String companyName,
                                       Long memberCertId, @LoginInfo XhyPrincipal principal) {
        Map<String, Object> map = certService.judgeCertIsRedundant(requirePrincipalShId(principal), certId,
                idCard, companyName, memberCertId);
        return ResponseUtil.ok(map);
    }

    @PostMapping("/createMemberCert")
    @Operation(summary = "添加会员证书")
    @Idempotent
    public Object createMemberCert(@RequestBody @Validated(Valid.Create.class) MemberCertDto certDto,
                                   @LoginInfo XhyPrincipal principal) throws IllegalAccessException {
        Integer shId = requirePrincipalShId(principal);
        Long currentUserId = requirePrincipalUserId(principal);
        ZpCert cert = requireCertTemplate(certDto.getCertId(), shId, false);
        if (Objects.equals(cert.getType(), 1)) {
            // 企业证书须显式指定并具备管理权限，防止省略 companyId 后由下层按登录人绑定企业自动回填绕过权限。
            AssertUtils.error(certDto.getCompanyId() == null || certDto.getCompanyId() <= 0
                    || !isManagedCompany(shId, certDto.getCompanyId(), principal), "无权为该单位添加证书！");
        } else if (certDto.getCompanyId() != null && certDto.getCompanyId() > 0) {
            AssertUtils.error(!isManagedCompany(shId, certDto.getCompanyId(), principal), "无权为该单位添加证书！");
        }
        if (certDto.getMemberCertId() != null && certDto.getMemberCertId() > 0) {
            requireAccessibleMemberCert(certDto.getMemberCertId(), shId, principal, false);
        } else {
            certDto.setChangeId(null);
        }
        if (certDto.getMemberId() != null && certDto.getMemberId() > 0) {
            XhyMember member = memberService.getMemberById(certDto.getMemberId());
            boolean ownMember = member != null && !Boolean.TRUE.equals(member.getDeleted())
                    && Objects.equals(member.getShId(), shId)
                    && (Objects.equals(member.getUserId(), currentUserId)
                    || (member.getCompanyId() != null && member.getCompanyId() > 0
                    && isManagedCompany(shId, member.getCompanyId(), principal)));
            AssertUtils.error(!ownMember, "无权使用该会员身份添加证书！");
        }
        // 证书申请人、协会与上传人只能来自会话，忽略客户端传入值
        certDto.setShId(shId);
        certDto.setUserId(currentUserId);
        certDto.setUploadUser(currentUserId);
        ZpMemberCert mc = certService.createMemberCert(certDto, false);
        certService.setQrCode(mc);
        return ResponseUtil.ok(mc.getId());
    }

    @GetMapping("/genCertQrCode")
    public Object genCertQrCode(@RequestParam Long memberCertId, @LoginInfo XhyPrincipal principal) {
        Integer shId = requirePrincipalShId(principal);
        requirePrincipalUserId(principal);
        requireAccessibleMemberCert(memberCertId, shId, principal, true);
        String code = certService.genCertQrCode(memberCertId);
        return ResponseUtil.ok(code);
    }

    @GetMapping("/permitList")
    @Operation(summary = "证书许可列表，包含许可等级")
    public Object permitList(@RequestParam Integer certId, @LoginInfo XhyPrincipal principal) {
        CertWithFields cert = certService.getPermitList(certId, requirePrincipalShId(principal), true);
        return ResponseUtil.ok(cert);
    }

    @PostMapping("/deleteMemberCert")
    @Operation(summary = "删除会员证书")
    public Object deleteMemberCert(@RequestParam Long id, @RequestParam Integer shId) {
        certService.deleteMemberCertById(shId, id, false, null);

        return ResponseUtil.ok();
    }

    @PostMapping("/deleteMemberCerts")
    @Operation(summary = "批量删除会员证书")
    @Idempotent
    public Object deleteMemberCerts(@RequestParam Integer shId, @RequestParam List<Long> ids) {
        ids.forEach(e -> certService.deleteMemberCertById(shId, e, false, null));
        return ResponseUtil.ok();
    }

    /**
     * Excel导入前预处理，显示有几条数据将会被覆盖，由前端控制是否进行接下来的导入工作
     */
    @PostMapping("/importMemberCertPreview")
    public Object importMemberCertPreview(@RequestPart MultipartFile file, @RequestParam Integer shId, @RequestParam Long memberId,
                                          @RequestParam Long userId) {
        return ResponseUtil.unSupport();
    }

    /**
     * 调用importMemberCertPreview接口完后，数据缓存在内存里，调用这个接口实现导入
     */
    @PostMapping("/importExcelData")
    @Idempotent
    public Object importExcelData(@RequestParam String importDataId) {
        return ResponseUtil.unSupport();
    }

    @GetMapping("/getCertExcel")
    public Object getCertExcel(@RequestParam Integer certId,  String platform) {
        return ResponseUtil.unSupport();
    }

    @GetMapping("/getCertDetailById")
    @Operation(summary = "证书详情")
    public Object getCertDetailById(@RequestParam Integer id, @LoginInfo XhyPrincipal principal) {
        return ResponseUtil.ok(requireCertTemplate(id, requirePrincipalShId(principal), true));
    }

    @GetMapping("/certList")
    @Operation(summary = "证书模板列表")
    public Object certList(Integer type, String keyword, @LoginInfo XhyPrincipal principal) {
        List<ZpCert> cert = certService.getCertByShId(requirePrincipalShId(principal), type, keyword);
        return ResponseUtil.ok(cert);
    }

    @GetMapping("getEffectiveMemberCert")
    @Operation(summary = "获取当前用户有效的证书")
    public Object getEffectiveMemberCert(@RequestParam Integer certId, @LoginInfo XhyPrincipal principal) {
        AssertUtils.error(certId == null || certId <= 0, "证书参数错误！");
        Integer shId = requirePrincipalShId(principal);
        Long userId = requirePrincipalUserId(principal);
        // certId 是全局主键，先按协会校验模板归属，再用当前登录用户查询有效证书。
        ZpCert cert = certService.getCertById(certId, null, false, false, shId);
        AssertUtils.error(cert == null || Boolean.TRUE.equals(cert.getDeleted()),
                "未找到当前协会的证书模板！");
        List<ZpMemberCert> memberCertList = certService.getEffectiveMemberCert(certId, userId);
        return ResponseUtil.ok(memberCertList);
    }

    private Integer requirePrincipalShId(XhyPrincipal principal) {
        AssertUtils.error(principal == null || principal.getShId() == null, "未找到当前登录协会！");
        return principal.getShId();
    }

    private Long requirePrincipalUserId(XhyPrincipal principal) {
        if (principal == null || principal.getUserId() == null || principal.getUserId() <= 0) {
            throw new NeedLoginException();
        }
        return principal.getUserId();
    }

    private ZpCert requireCertTemplate(Integer certId, Integer shId, Boolean needContent) {
        ZpCert cert = certService.getCertById(certId, null, needContent, false, shId);
        AssertUtils.error(cert == null || Boolean.TRUE.equals(cert.getDeleted()),
                "未找到当前协会的证书模板！");
        return cert;
    }

    private ZpMemberCert requireAccessibleMemberCert(Long memberCertId, Integer shId, XhyPrincipal principal,
                                                     boolean allowStaffRead) {
        AssertUtils.error(memberCertId == null, "证书参数错误！");
        ZpMemberCert memberCert = certService.getMemberCertByMcId(memberCertId);
        AssertUtils.error(memberCert == null || Boolean.TRUE.equals(memberCert.getDeleted())
                        || !Objects.equals(memberCert.getShId(), shId),
                "未找到您的证书记录！");
        Long currentUserId = requirePrincipalUserId(principal);
        if (Objects.equals(memberCert.getUserId(), currentUserId)) {
            return memberCert;
        }
        if (memberCert.getCompanyId() != null && memberCert.getCompanyId() > 0) {
            boolean companyAllowed = allowStaffRead
                    ? isCompanyMemberOrAdmin(shId, memberCert.getCompanyId(), principal)
                    : isManagedCompany(shId, memberCert.getCompanyId(), principal);
            if (companyAllowed) {
                return memberCert;
            }
        }
        if (allowStaffRead && memberCert.getUserId() != null && memberCert.getUserId() > 0
                && canManageTargetUser(shId, memberCert.getUserId(), principal)) {
            return memberCert;
        }
        AssertUtils.error(true, "未找到您的证书记录！");
        return memberCert;
    }

    private Set<Long> getManagedCompanyIds(Integer shId, XhyPrincipal principal) {
        Set<Long> companyIds = new LinkedHashSet<>();
        Long currentUserId = requirePrincipalUserId(principal);
        if (principal.getPrincipalType() == 5 && principal.getId() != null && principal.getId() > 0) {
            companyIds.add(principal.getId());
        }
        List<Long> ownedCompanies = memberUserSpi.findCompanyIdByUser(shId, currentUserId, principal.getMemberId());
        if (ownedCompanies != null) {
            ownedCompanies.stream().filter(id -> id != null && id > 0).forEach(companyIds::add);
        }
        List<Long> memberCompanies = memberUserSpi.getCompanyIdsByUserMemberInfo(currentUserId, 2);
        if (memberCompanies != null) {
            for (Long companyId : memberCompanies) {
                if (companyId == null || companyId <= 0 || companyIds.contains(companyId)) {
                    continue;
                }
                XhyCompany company = companyService.findById(companyId, false);
                if (company == null || !Objects.equals(company.getShId(), shId)) {
                    continue;
                }
                // 联系人关联查询不过滤 shId、退会与过期状态，需在当前协会按有效单位会籍收口。
                List<XhyMember> companyMembers = memberService.getByCompanyId(shId, companyId);
                boolean activeUnitMember = companyMembers != null && companyMembers.stream().anyMatch(m ->
                        !Boolean.TRUE.equals(m.getIsSettle())
                                && Boolean.TRUE.equals(memberService.memberNotExpired(Collections.singletonList(m))));
                if (activeUnitMember) {
                    companyIds.add(companyId);
                }
            }
        }
        return companyIds;
    }

    private boolean isManagedCompany(Integer shId, Long companyId, XhyPrincipal principal) {
        if (companyId == null || companyId <= 0) {
            return false;
        }
        XhyCompany company = companyService.findById(companyId, false);
        if (company == null || !Objects.equals(company.getShId(), shId)) {
            return false;
        }
        if (getManagedCompanyIds(shId, principal).contains(companyId)) {
            return true;
        }
        List<Long> adminIds = memberCompanyService.getAdminIds(shId, companyId);
        return adminIds != null && adminIds.contains(requirePrincipalUserId(principal));
    }

    private boolean isCompanyMemberOrAdmin(Integer shId, Long companyId, XhyPrincipal principal) {
        if (isManagedCompany(shId, companyId, principal)) {
            return true;
        }
        return memberUserSpi.belongsToCompany(shId, requirePrincipalUserId(principal), companyId);
    }

    private boolean canManageTargetUser(Integer shId, Long targetUserId, XhyPrincipal principal) {
        XhyUser targetUser = userService.getById(targetUserId);
        if (targetUser == null || Boolean.TRUE.equals(targetUser.getDeleted())
                || !Objects.equals(targetUser.getShId(), shId)) {
            return false;
        }
        Set<Long> managedCompanyIds = getManagedCompanyIds(shId, principal);
        if (managedCompanyIds.isEmpty()) {
            return false;
        }
        for (Long companyId : managedCompanyIds) {
            XhyCompany company = companyService.findById(companyId, false);
            if (company == null || !Objects.equals(company.getShId(), shId)) {
                continue;
            }
            if (Objects.equals(targetUser.getCompanyId(), companyId)
                    || memberUserSpi.belongsToCompany(shId, targetUserId, companyId)) {
                return true;
            }
        }
        return false;
    }

}
