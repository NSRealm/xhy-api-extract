package com.shy.wx.controller;

import cn.hutool.core.exceptions.ValidateException;
import com.github.pagehelper.PageInfo;
import com.shy.common.annotation.DesensitizationData;
import com.shy.common.annotation.Idempotent;
import com.shy.common.annotation.RequestUser;
import com.shy.common.bo.FieldSearchConditionBo;
import com.shy.common.dto.CertLevelInfo;
import com.shy.common.entity.RegionInfo;
import com.shy.common.enums.SubjectEnum;
import com.shy.common.exception.AuthorityExpiredException;
import com.shy.common.mybatis.annotation.ApiDeprecated;
import com.shy.common.util.ResponseUtil;
import com.shy.common.util.Valid;
import com.shy.common.vo.SearchFieldVo;
import com.shy.db.dto.CertDetail;
import com.shy.db.dto.MemberCertDto;
import com.shy.db.entity.*;
import com.shy.db.service.*;
import com.shy.db.spi.order.ShipAddressCmd;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2021/10/27
 */
@RequestMapping("${minaCp.name}/wx/cert")
@RestController
public class WxCertController {

    @Autowired
    private CertService certService;
    @Autowired
    private MemberCertService memberCertService;
    @Autowired
    private LoginService loginService;
    @Autowired
    private MemberService memberService;
    @Autowired
    private RegionService regionService;
    @Autowired
    private FieldSearchService fieldSearchService;

    @GetMapping("certList")
    @Operation(summary = "可上传的证书列表")
    public Object certList(@RequestParam Integer shId, Integer type) {
        List<ZpCert> cert = certService.getEnableUploadCerts(shId, type);
        return ResponseUtil.ok(cert);
    }

    @GetMapping("memberCerts")
    public Object memberCerts() {
        return ResponseUtil.levelUp();
    }

    /**
     * 证书中心改版新接口，查询所有证书
     *
     * @since 2.7.6
     */
    @GetMapping("memberCertList")
    @DesensitizationData
    @Operation(summary = "查询所有证书")
    public Object memberCertsForCertCenter(@RequestParam Integer shId, @RequestParam(defaultValue = "1") Integer page,
                                           @RequestParam(defaultValue = "10") Integer size,
                                           String keyword, Integer classificationId, Integer certId,
                                           @RequestParam(defaultValue = "1") Integer version) {
        if (version == 1) {
            return ResponseUtil.levelUp();
        }
        List<ZpMemberCert> memberCerts = certService.getMemberCertsForWxCertCenter(shId, keyword, classificationId, page, size, certId);
        Map<String, Object> map = new HashMap<>(2);
        map.put("list", memberCerts);
        map.put("size", PageInfo.of(memberCerts).getTotal());
        return ResponseUtil.ok(map);
    }

    @PostMapping("createMemberCert")
    @Operation(summary = "添加会员证书")
    @Idempotent
    public Object createMemberCert(@RequestBody @Validated(Valid.Create.class) MemberCertDto certDto) throws IllegalAccessException {
        if (certDto.getUserId() == null) {
            certDto.setUserId(certDto.getUploadUser());
        }
        if (certDto.getUserId() == null) {
            throw new ValidateException("创建失败，userId不能为空！");
        }
        ZpLogin login = loginService.getByUserId(certDto.getUserId());
        if (login == null) {
            throw new AuthorityExpiredException();
        }
        if (login.getMemberId() > 0) {
            XhyMember xhyMember = memberService.getMemberById(login.getMemberId());
            certDto.setCompanyId(xhyMember.getCompanyId());
            certDto.setMemberId(login.getMemberId());
        }

        ZpMemberCert mc = certService.createMemberCert(certDto, false);
        certService.setQrCode(mc);
        return ResponseUtil.ok(mc.getId());
    }

    @PostMapping("disposeMemberCertPreview")
    public Object disposeMemberCertPreview() {
        return ResponseUtil.levelUp();
    }

    @PostMapping("deleteMemberCert")
    @Operation(summary = "删除会员证书")
    public Object deleteMemberCert(@RequestParam Long id, @RequestParam(name = "xh_id") Integer shId) {
        certService.deleteMemberCertById(shId, id, false, null);
        return ResponseUtil.ok();
    }

    @PostMapping("deleteMemberCerts")
    @Operation(summary = "批量删除会员证书")
    public Object deleteMemberCerts() {
        return ResponseUtil.unSupport();
    }

    @PostMapping("updateMemberCert")
    @Operation(summary = "修改会员证书")
    @Idempotent
    public Object updateMemberCert(@RequestBody @Validated(Valid.Update.class) MemberCertDto memberCert, @RequestUser Long userId) {
        Long mcId = certService.updateMemberCert(memberCert, false, userId);
        return ResponseUtil.ok(mcId);
    }

    @PostMapping("saveCertImg")
    @Operation(summary = "保存证书图片")
    public Object saveCertImg(@RequestParam Long memberCertId, @RequestParam String certImg) {
        certService.saveCertImg(memberCertId, certImg);
        return ResponseUtil.ok();
    }

    @GetMapping("genCertQrCode")
    public Object genCertQrCode(@RequestParam Long memberCertId) {
        String code = certService.genCertQrCode(memberCertId);
        return ResponseUtil.ok(code);
    }

    @GetMapping("getCertLevelInfo")
    @Operation(summary = "根据身份证号获取证书等级")
    public Object getCertLevelInfo(@RequestParam Integer shId, @RequestParam Integer certId, @RequestParam String idCard) {
        CertLevelInfo certLevelInfo = certService.getCertLevelInfo(shId, certId, idCard);
        return ResponseUtil.ok(certLevelInfo);
    }

    @GetMapping("searchCert")
    @Operation(summary="根据证书编号或者身份证号码获取搜索证书")
    @DesensitizationData
    public Object searchCert(@RequestParam(required = false)  String certNo,
                             @RequestParam(required = false)  String idCard,
                             @RequestParam(required = false)  String username,
                             @RequestParam  Integer shId,
                             @RequestParam(required = false, defaultValue = "2")  Integer searchType,
                             @RequestParam(required = false)  String companyName,
                             @RequestParam(required = false) Integer certId) {
        return ResponseUtil.ok(certService.searchCert(certNo, idCard, shId, companyName, username, searchType, certId));
    }

    @GetMapping("enableSearchList")
    @Operation(summary = "可搜索的证书模版/分类", parameters = {
            @Parameter(name = "subjectType", description = "搜索类型 16证书模板 34证书分类")
    })
    public Object enableSearchList(@RequestParam Integer shId, @RequestParam Integer subjectType) {
        return ResponseUtil.ok(fieldSearchService.getEnableSearchList(shId, subjectType));
    }

    @GetMapping("cert/conditions")
    @Operation(summary = "获取证书/分类已配置的搜索条件")
    public Object conditions(@RequestParam(name = "xh_id") Integer shId,
                             @RequestParam(required = false) Integer certId,
                             @RequestParam(required = false) Long subjectId,
                             @RequestParam(required = false) Integer subjectType) {
        if (subjectType != null && subjectId != null) {
            // type 34: 按分类查询搜索条件
            List<FieldSearchConditionBo> conditions = fieldSearchService.getConditions(shId, subjectId, subjectType);
            return ResponseUtil.ok(conditions);
        }
        // type 16: 按证书模板查询搜索条件（兼容原有逻辑）
        List<FieldSearchConditionBo> conditions = fieldSearchService.getConditions(shId, certId.longValue(), SubjectEnum.CERT.getSubjectType());
        return ResponseUtil.ok(conditions);
    }

    @PostMapping("searchByCondition")
    @Operation(summary="动态条件搜索证书")
    @DesensitizationData
    public Object searchByCondition(@RequestBody List<SearchFieldVo> conditions, @RequestParam Integer certId, @RequestParam Integer page,
                                    @RequestParam Integer size, @RequestParam(name = "xh_id") Integer shId) {
        Map<String, Object> result = certService.searchCertByCondition(shId, conditions, certId, page, size);
        return ResponseUtil.ok(result);
    }

    @PostMapping("searchByClassification")
    @Operation(summary = "根据证书分类配置的动态条件搜索证书", parameters = {
            @Parameter(name = "conditions", description = "字段查询条件"),
            @Parameter(name = "subjectId", description = "分类id"),
            @Parameter(name = "certId", description = "证书模板id")
    })
    @DesensitizationData
    public Object searchByClassification(@RequestParam(name = "xh_id") Integer shId, @RequestBody List<SearchFieldVo> conditions,
                                         @RequestParam Long subjectId, @RequestParam(required = false) Integer certId,
                                         @RequestParam Integer page, @RequestParam Integer size) {
        Map<String, Object> result = certService.searchByClassification(shId, conditions, subjectId, page, size, certId);
        return ResponseUtil.ok(result);
    }

    @GetMapping("searchTemplateByClassification")
    @Operation(summary = "根据证书分类获取证书模板", parameters = {
            @Parameter(name = "classificationId", description = "分类id")
    })
    @DesensitizationData
    public Object searchTemplateByClassification(@RequestParam(name = "xh_id") Integer shId,
                                                @RequestParam Integer classificationId) {
        // 与官网一致：只返回「开启查询」的模板；shId 参与过滤，避免按别家的分类 id 拉到模板
        List<ZpCert> certList = certService.getQueryableCertByClassification(shId, classificationId);
        return ResponseUtil.ok(certList);
    }


    @PostMapping("associateCertMobile")
    @Operation(summary = "关联证书和手机号")
    public Object associateCertMobile(@RequestParam Integer shId, @RequestParam Long id, String mobile, String username) {
        certService.associateCertMobile(shId, id, mobile, username);
        return ResponseUtil.ok();
    }

    @GetMapping("getMcByUserId")
    @Operation(summary = "我的证书")
    @DesensitizationData
    public Object getMemberCertByUserId(@RequestParam Long userId, Integer certType, @RequestParam(required = false) String certName,
                                        @RequestParam(required = false) String certNo, @RequestParam(required = false) String username,
                                        @RequestParam(defaultValue = "1") Integer page, Long companyId, Integer certId,
                                        @RequestParam(defaultValue = "10") Integer size) {
        ZpLogin login = loginService.getByUserId(userId);
        if (login == null) {
            throw new AuthorityExpiredException();
        }
        if (login.getMemberId() > 0) {
            XhyMember member = memberService.getMemberById(login.getMemberId());
            if (member != null) {
                companyId = member.getCompanyId();
            }
        }
        Map<String, Object> map = certService.getMemberCertByUserId(userId, companyId, certType, page, size, certName, certNo, username, certId, null);
        return ResponseUtil.ok(map);
    }

    @GetMapping("existTabs")
    @Operation(summary = "可展示的证书类别")
    public Object existTabs(@RequestUser Long userId) {
        Map<String, Boolean> tabs = memberCertService.existCertTabs(userId);
        return ResponseUtil.ok(tabs);
    }

    @GetMapping("certDetailV2")
    @Operation(summary = "证书详情")
    public Object certDetailV2(@RequestParam Long memberCertId, @RequestUser(false) Long myUserId) {
        CertDetail certDetail = certService.getCertDetail(memberCertId, myUserId, false);
        return ResponseUtil.ok(certDetail);
    }

    @GetMapping("outerCertDetail")
    @Operation(summary = "外部查询的证书详情，即不显示隐藏的字段")
    public Object outerCertDetail(@RequestParam Long memberCertId) {
        CertDetail certDetail = certService.getCertDetail(memberCertId, 0L, true);
        return ResponseUtil.ok(certDetail);
    }

    @GetMapping("permitDetail")
    @Operation(summary = "会员证书列表单条记录的许可详情，用于证书编辑")
    public Object permitDetail(@RequestParam Long memberCertId, Long myUserId) {
        return ResponseUtil.unSupport();
    }

    @GetMapping("certImgData")
    @Operation(summary = "获取生成电子档证书图片所需的数据")
    public Object certImgData(@RequestParam Long memberCertId, Long myUserId) {
        return ResponseUtil.unSupport();
    }


    @GetMapping("judgeCertIsRedundant")
    public Object judgeCertIsRedundant(@RequestParam Integer shId, @RequestParam Integer certId,
                                       @RequestParam(defaultValue = "false") Boolean isUpdate, String idCard,
                                       String companyName, Long memberCertId) {
        Map<String, Object> map = certService.judgeCertIsRedundant(shId, certId, idCard, companyName, memberCertId);
        return ResponseUtil.ok(map);
    }

    @GetMapping("getCertApplyStatus")
    @Operation(summary = "获取证书申领状态")
    public Object getCertApplyMcId(@RequestParam Long mcId) {
        ZpMemberCert memberCert = certService.getMemberCertByMcId(mcId);
        ZpCert cert = certService.getCertById(memberCert.getCertId());
        return ResponseUtil.ok(cert.getApplyEnable() ? 0 : -1);
    }

    @GetMapping("getCertApplyFee")
    @Operation(summary = "获取待申领证书的费用")
    public Object getCertApplyFee(@RequestParam Long mcId) {
        BigDecimal certFee = certService.getMemberCertFee(mcId);
        return ResponseUtil.ok(certFee);
    }

    @PostMapping("freeApply")
    @Operation(summary = "免费申领证书")
    public Object freeApply(@RequestBody ShipAddressCmd address, @RequestUser Long userId) {
        certService.freeApply(address, userId);
        return ResponseUtil.ok();
    }

    @GetMapping("certMap")
    @Operation(summary = "证书地图")
    public Object certMap(@RequestParam Integer shId, @RequestParam Integer certId, String keyword, Integer regionCode,
                          @RequestParam Integer page, @RequestParam Integer size) {
        Map<String, Object> certMap = certService.getCertMap(shId, certId, page, size, keyword, regionCode);
        return ResponseUtil.ok(certMap);
    }

    @GetMapping("getRegionForCertMap")
    @Operation(summary = "区域列表")
    public Object getRegionForCertMap(@RequestParam Integer shId, Integer certId) {
        List<RegionInfo> regionList = certService.getRegionForCertMap(shId, certId);
        return ResponseUtil.ok(regionList);
    }

    @GetMapping("getCertLevelPages")
    @Operation(summary = "获取证书等级对应的page")
    public Object getCertLevelPages() {
        return ResponseUtil.levelUp();
    }

    @GetMapping("getMcByUserIdAndCertId")
    @Operation(summary = "获取用户证书")
    public Object getMcByUserIdAndCertId(@RequestUser Long userId, @RequestParam Integer certId) {
        List<ZpMemberCert> memberCertList = certService.getMcByUserIdAndCertId(userId, certId);
        return ResponseUtil.ok(memberCertList);
    }

    @GetMapping("applyRecords")
    @Operation(summary = "证书申领记录")
    public Object applyRecords(@RequestParam Integer shId, @RequestUser Long userId, @RequestParam Long mcId) {
        List<XhyCertApply> applyList = certService.getApplyRecordsByMcId(shId, userId, mcId);
        return ResponseUtil.ok(applyList);
    }

    @GetMapping("certPdf")
    @Idempotent(uniqSufIdx = {1})
    @Operation(summary = "获取证书pdf版")
    public Object certPdf(@RequestParam Integer shId,@RequestParam Long memberCertId){
        String certPdf = certService.getCertPdf(shId, memberCertId);
        return ResponseUtil.ok(certPdf);
    }

    @GetMapping("permitList")
    @Operation(summary = "证书许可列表，包含许可等级")
    @ApiDeprecated(version = "3.2.2")
    public Object permitList(@RequestParam Integer certId) {
        return ResponseUtil.levelUp();
    }

    @GetMapping("certDetail")
    @Operation(summary = "证书详情")
    @ApiDeprecated(version = "3.2.2")
    public Object certDetail(@RequestParam Long memberCertId, @RequestUser(false) Long myUserId) {
        return ResponseUtil.levelUp();
    }

    @GetMapping("certTemplateList")
    @Operation(summary = "证书模板列表", description = "获取指定商会下的证书模板列表，可按类型、关键字筛选",
        parameters = {
            @Parameter(name = "shId", description = "商会ID", required = true),
            @Parameter(name = "type", description = "证书类型 1企业证书 2人员证书，可为空"),
            @Parameter(name = "keyword", description = "搜索关键字，可为空")
        })
    public Object certTemplateList(@RequestParam Integer shId,
                           @RequestParam(required = false) Integer type,
                           @RequestParam(required = false) String keyword) {
        List<ZpCert> cert = certService.getQueryableCertByShId(shId, type, keyword);
        return ResponseUtil.ok(cert);
    }

    @GetMapping("getEffectiveMemberCert")
    @Operation(summary = "获取有效的证书")
    public Object getEffectiveMemberCert(@RequestParam Integer certId, @RequestUser Long userId) {
        List<ZpMemberCert> memberCertList = certService.getEffectiveMemberCert(certId, userId);
        return ResponseUtil.ok(memberCertList);
    }

}
