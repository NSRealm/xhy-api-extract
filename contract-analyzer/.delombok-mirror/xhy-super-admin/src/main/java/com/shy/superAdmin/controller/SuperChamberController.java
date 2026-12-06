package com.shy.superAdmin.controller;

import com.github.pagehelper.PageInfo;
import com.shy.common.annotation.Idempotent;
import com.shy.common.annotation.LoginInfo;
import com.shy.common.annotation.RequestUser;
import com.shy.common.auth.entity.AccessToken;
import com.shy.common.auth.entity.PrincipalType;
import com.shy.common.auth.entity.XhyPrincipal;
import com.shy.common.bo.ChamberBo;
import com.shy.common.entity.ApiPageInfo;
import com.shy.common.entity.ApiResult;
import com.shy.common.enums.Constants;
import com.shy.common.util.*;
import com.shy.common.client.InfoClient;
import com.shy.db.eleInvoice.dto.FavouredPolicyItem;
import com.shy.db.eleInvoice.util.NuoNuoEleInvoiceUtil;
import com.shy.db.entity.*;
import com.shy.db.service.*;
import com.shy.db.util.TokenGenerator;
import com.shy.db.vo.ChamberInfo;
import com.shy.db.vo.SupportRelationReqVo;
import com.shy.superAdmin.service.SuperChamberService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import me.chanjar.weixin.common.error.WxErrorException;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.security.NoSuchAlgorithmException;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author tanglc
 * 后台管理服务类
 */
@RestController
@RequestMapping("/superAdmin/chamber")
@Tag(name = "协会管理")
public class SuperChamberController {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(SuperChamberController.class);
    @Autowired
    private ChamberService chamberService;
    @Resource
    private SuperChamberService superChamberService;
    @Autowired
    private TokenGenerator tokenGenerator;
    @Autowired
    private DescribeCaptchaResult describeCaptchaResult;
    @Autowired
    private EleInvoiceService eleInvoiceService;
    @Autowired
    private RedisUtil redisUtil;
    @Autowired
    private XhyFddPrinterService printerService;
    @Autowired
    private AdminService adminService;
    @Autowired
    private TechSupportChamberService techSupportChamberService;
    @Autowired
    private ChamberBranchService chamberBranchService;

    @GetMapping("branchList")
    @Operation(summary = "分支机构列表")
    public Object branchList(@RequestParam Integer shId, String branchName) {
        return ResponseUtil.ok(chamberBranchService.getChamberBranches(shId, null, branchName));
    }

    /**
     * 查询协会列表
     * @param page 页码
     * @param limit 页面大小
     * @param chamberName 协会名称
     * @param cooperateStatus 合作状态
     * @param saleId 销售人员id
     * @param beforeContractExpireTime 最晚合同到期时间
     * @param principal 当前登录的用户id
     * @param supportId 技术支持id
     * @return
     */
    @Operation(summary = "协会列表")
    @GetMapping("/list")
    public Object getList(@RequestParam Integer page, @RequestParam Integer limit, @RequestParam(required = false) String chamberName, @RequestParam(required = false) Boolean cooperateStatus, @RequestParam(required = false) Boolean siteTransport, @RequestParam(required = false) Boolean filings, @RequestParam(required = false) Boolean buildStatus, @RequestParam(required = false) Long saleId, @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") Date beforeContractExpireTime, @LoginInfo XhyPrincipal principal, @RequestParam(required = false) Long supportId, @RequestParam(required = false) String sortBy) {
        Map<String, Object> map = superChamberService.getChamberList(chamberName, saleId, cooperateStatus, page, limit, beforeContractExpireTime, principal, supportId, siteTransport, filings, buildStatus, sortBy);
        return ResponseUtil.ok(map);
    }

    /**
     * 受限的协会列表 只返回基础信息
     * @param page
     * @param limit
     * @return
     */
    @Operation(summary = "受限的协会列表 只返回基础信息")
    @GetMapping("/listWithLimit")
    public ApiResult<ApiPageInfo<TkChamber>> ListWithLimit(@RequestParam(defaultValue = "1") Integer page, @RequestParam(defaultValue = "10") Integer limit, @RequestParam(required = false) String chamberName, @LoginInfo XhyPrincipal principal) {
        List<TkChamber> list = superChamberService.ListWithLimit(page, limit, chamberName, principal);
        ApiPageInfo<TkChamber> pageInfo = new ApiPageInfo<>(list, (int) PageInfo.of(list).getTotal());
        return ApiResult.ok(pageInfo);
    }

    @GetMapping("otherInfo")
    public Object otherInfo(@RequestParam Integer id) {
        ChamberInfo otherInfo = superChamberService.getOtherInfo(id);
        return ResponseUtil.ok(otherInfo);
    }

    @GetMapping("techSupportInfo")
    public Object techSupportInfo(@RequestParam Integer id) {
        //补充技术支持信息
        return ResponseUtil.ok(techSupportChamberService.batchSelect(Collections.singletonList(id)));
    }

    @Operation(summary = "协会跟进记录")
    @GetMapping("/followList")
    public Object followList(@RequestParam Integer shId, @RequestParam Integer page, @RequestParam Integer size, @RequestParam(required = false) String sortBy) {
        Map<String, Object> map = techSupportChamberService.followList(shId, page, size);
        return ResponseUtil.ok(map);
    }

    @Operation(summary = "添加协会跟进记录")
    @GetMapping("/addChamberFollow")
    public Object addChamberFollow(@RequestParam Integer shId, @RequestParam String content, @LoginInfo XhyPrincipal principal) {
        techSupportChamberService.addChamberFollow(shId, content, principal);
        return ResponseUtil.ok();
    }

    @Operation(summary = "协会列表")
    @GetMapping("/getAll")
    public Object getAll(@RequestParam(required = false) String chamberName) {
        Map<String, Object> map = superChamberService.getAll(chamberName);
        return ResponseUtil.ok(map);
    }

    @PostMapping("updateCooperateStatus")
    public Object updateCooperateStatus(@RequestParam Integer id, @RequestParam Boolean cooperateStatus) {
        //修改合作状态
        superChamberService.updateCooperateStatus(id, cooperateStatus);
        return ResponseUtil.ok();
    }

    @PostMapping("updateSiteTransport")
    public Object updateSiteTransport(@RequestParam Integer id, @RequestParam Boolean siteTransport) {
        superChamberService.updateSiteTransport(id, siteTransport);
        return ResponseUtil.ok();
    }

    @PostMapping("updateFilings")
    public Object updateFilings(@RequestParam Integer id, @RequestParam Boolean filings) {
        superChamberService.updateFilings(id, filings);
        return ResponseUtil.ok();
    }

    @PostMapping("updateBuildStatus")
    public Object updateBuildStatus(@RequestParam Integer id, @RequestParam Boolean buildStatus) {
        superChamberService.updateBuildStatus(id, buildStatus);
        return ResponseUtil.ok();
    }

    // 新的登入需要token
    @PostMapping("/login")
    public Object getLogin(@RequestParam Integer shId, @RequestParam String mobile, @RequestParam String username, @RequestParam String password, @RequestParam String ticket, @RequestParam String randStr, HttpServletRequest request) {
        if (shId != 0) {
            return ResponseUtil.badArgument();
        }
        //校验滑动验证
        describeCaptchaResult.checkSlid(ticket, randStr, 2);
        String newpassword = null;
        try {
            newpassword = Md5Util.encoderByMd5(password);
        } catch (NoSuchAlgorithmException e) {
            log.error("", e);
        }
        XhyAdmin adminUser = adminService.getSuperAdminByMobileAndPassword(mobile, newpassword);
        if (null == adminUser || !adminUser.getUsername().equals(username)) {
            return ResponseUtil.fail(-1, "找不到管理员信息,仔细检查账号密码手机号");
        }
        Map<String, Object> map = new HashMap<>(2);
        map.put("chamber", adminUser);
        AccessToken accessToken = tokenGenerator.getToken(adminUser.getId(), PrincipalType.ADMIN);
        map.put("token", accessToken.getTokenValue());
        map.put("z-token", AESUtil.aesEncrypt(adminUser.getShId().toString()));
        return ResponseUtil.ok(map);
    }

    /**
     * @param
     * @param id
     * @return
     * @desc 查看详情
     */
    @Operation(summary = "查询协会详情")
    @PostMapping("/detail")
    public Object getDetail(@RequestParam Integer id) {
        return ResponseUtil.ok(chamberService.getDetail(id));
    }

    /**
     * 添加协会
     * @param chamber 协会信息
     * @param principal 操作用户id
     * @return
     * @throws Exception
     */
    @PostMapping("/add")
    @Idempotent
    public Object addChamber(@RequestBody ChamberBo chamber, @LoginInfo XhyPrincipal principal) throws Exception {
        if (StringUtils.isBlank(chamber.getName())) {
            return ResponseUtil.badArgument();
        }
        Integer shId = chamberService.addChamber(chamber, principal);
        return ResponseUtil.ok(shId);
    }

    /**
     * 保存协会信息
     * @param chamber
     * @return
     */
    @PostMapping("/update_chamber")
    @Operation(summary = "保存协会信息")
    public Object update(@RequestBody ChamberInfo chamber) {
        if (chamber.getId() == null) {
            return ResponseUtil.fail(456, "id不能为空");
        }
        chamberService.update(chamber);
        return ResponseUtil.ok();
    }

    @PostMapping("/delete")
    public Object delete(@RequestParam Integer id) {
        superChamberService.delete(id);
        return ResponseUtil.ok();
    }

    @GetMapping("/getWxCode")
    @Operation(summary = "生成小程序码或QR码")
    public Object getWxCode(@RequestParam Integer shId, @RequestParam String path, @RequestParam(required = false, defaultValue = WxQrCodeUtil.CODE_TYPE_WXACODE) String codeType) {
        return ResponseUtil.ok(superChamberService.createWxCode(shId, path, codeType));
    }

    @GetMapping("getProductCodeTree")
    @Operation(summary = "获取税收编码")
    public Object getProductCodeTree() {
        return ResponseUtil.ok(redisUtil.get(Constants.INVOICE_PRODUCT_TREE));
    }

    @GetMapping("getFavouredPolicy")
    @Operation(summary = "获取税收优惠策略")
    public Object getFavouredPolicy(@RequestParam Integer thirdType) {
        return ResponseUtil.ok(FavouredPolicyItem.getPolicies(thirdType));
    }

    @PostMapping("insertOrUpdateElecInvoice")
    @Operation(summary = "添加或更新电子发票信息")
    public Object insertOrUpdateEleInvoice(@RequestBody XhyEleInvoiceInfo eleInvoice) {
        Integer id = eleInvoiceService.insertOrUpdate(eleInvoice);
        return ResponseUtil.ok(id);
    }

    @GetMapping("getElecInvoice")
    @Operation(summary = "获取电子发票信息")
    public Object getEleInvoice(@RequestParam Integer shId) {
        XhyEleInvoiceInfo eleInvoice = eleInvoiceService.getByShId(shId);
        return ResponseUtil.ok(eleInvoice);
    }

    @GetMapping("getEleAuthUrl")
    @Operation(summary = "获取诺诺电子发票授权地址")
    public Object getAuthUrl(@RequestParam Integer shId) {
        String authUrl = NuoNuoEleInvoiceUtil.getAuthUrl(shId);
        return ResponseUtil.ok(authUrl);
    }

    @PostMapping("insertOrUpdatePrinter")
    @Operation(summary = "添加或更新打印机信息")
    public Object insertOrUpdatePrinter(@RequestBody XhyFddPrinter printer) {
        printerService.addOrUpdatePrinter(printer);
        return ResponseUtil.ok();
    }

    @GetMapping("getPrinter")
    @Operation(summary = "获取打印机信息")
    public Object getPrinter(@RequestParam Integer shId) {
        XhyFddPrinter printer = printerService.getByShId(shId, false);
        return ResponseUtil.ok(printer);
    }

    @PostMapping("/addSupportRelation")
    @Operation(summary = "添加协会和技术支持关联")
    public ApiResult<Boolean> addSupportRelation(@RequestBody @Validated(Valid.Create.class) SupportRelationReqVo reqVo) {
        return ApiResult.ok(techSupportChamberService.batchInsert(reqVo));
    }
}
