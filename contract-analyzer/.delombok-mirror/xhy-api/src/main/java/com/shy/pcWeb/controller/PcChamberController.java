package com.shy.pcWeb.controller;

import com.shy.common.enums.ClassificationTypeEnum;
import com.shy.common.util.ResponseUtil;
import com.shy.db.entity.TkChamber;
import com.shy.db.entity.TkChamberBranch;
import com.shy.db.entity.XhyClassification;
import com.shy.db.entity.XhyGlobalConfig;
import com.shy.db.service.*;
import com.shy.pcWeb.config.anno.DomainMapping;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * @author lxl
 * @Description
 * @createTime 2023年08月17日 15:36:00
 */
@RestController
@RequestMapping("pcWeb/chamber")
@Tag(name= "官网协会相关信息api")
public class PcChamberController {

    @Autowired
    private ChamberService chamberService;
    @Autowired
    private ChamberConfigService chamberConfigService;
    @Autowired
    private ChamberBranchService chamberBranchService;
    @Autowired
    private MemberService memberService;
    @Autowired
    private ClassificationService classificationService;
    @Autowired
    private WxOpenApiService wxOpenApiService;

    @GetMapping("detail")
    @Operation(summary = "协会详情")
    public Object chamberDetail(@DomainMapping Integer mappingShId){
        TkChamber chamber = chamberService.findById(mappingShId);
        if (chamber == null) {
            return ResponseUtil.ok();
        }
        chamber.setAppid(null);
        chamber.setSecret(null);

        return ResponseUtil.ok(chamber);
    }

    @GetMapping("accessMemberType")
    @Operation(summary = "可申请的会员类型")
    public Object accessMemberType(@DomainMapping Integer mappingShId){
        XhyGlobalConfig chamberSetting = chamberConfigService.getGlobalConfig(mappingShId);
        if (chamberSetting == null) {
            return ResponseUtil.ok();
        }
        return ResponseUtil.ok(chamberSetting.getAccessMemberType());
    }

    @GetMapping("branchColumnConfig")
    @Operation(summary = "分支机构栏目配置")
    public Object branchColumnConfig(@DomainMapping Integer mappingShId,
                                     @RequestParam(required = false) Integer branchId) {
        XhyGlobalConfig globalConfig = chamberConfigService.getGlobalConfig(mappingShId);
        if (globalConfig == null) {
            return ResponseUtil.ok();
        }
        //处理分支机构栏目 存在动态则添加分支机构所有栏目
        if(branchId != null){
            chamberConfigService.dealBranchColumnsConfig(globalConfig, mappingShId, branchId);
        }

        return ResponseUtil.ok(globalConfig.getBranchColumnConfig());
    }

    @GetMapping("globalConfig")
    @Operation(summary = "全局配置")
    public Object globalConfig(@DomainMapping Integer mappingShId) {
        return ResponseUtil.ok(chamberConfigService.getGlobalConfig(mappingShId));
    }

    @GetMapping("waterMarkConfig")
    @Operation(summary = "图片水印配置")
    public Object waterMarkConfig(@DomainMapping Integer mappingShId) {
        XhyGlobalConfig chamberSetting = chamberConfigService.getGlobalConfig(mappingShId);
        if (chamberSetting == null) {
            return ResponseUtil.ok();
        }

        return ResponseUtil.ok(chamberSetting.getWaterMarkConfig());
    }

    @GetMapping("applyCode")
    @Operation(summary = "获取入会小程序码，如果没有则生成")
    public Object applyCode(@DomainMapping Integer mappingShId){
        String applyCode = chamberService.getApplyCode(mappingShId);
        return ResponseUtil.ok(applyCode);
    }

    /**
     * url 是微信里当前页的完整地址（不含 #），不是本接口自己的地址。
     * 不加 @DomainMapping：预览域名不在站点表里，选哪个公众号由 url 的 host 决定。
     */
    @GetMapping("jsSdkConfig")
    @Operation(summary = "官网 JS-SDK 分享签名")
    public Object jsSdkConfig(@RequestParam(required = false) String url) {
        return ResponseUtil.ok(wxOpenApiService.createJsSdkSignature(url));
    }

    @GetMapping("/branchList")
    @Operation(summary = "分支机构列表")
    public Object getBranchList(@DomainMapping Integer mappingShId, Integer tagId) {
        List<TkChamberBranch> list = chamberBranchService.getListByTagId(mappingShId, tagId);

        return ResponseUtil.ok(list);
    }

    @GetMapping("memberCount")
    public Object memberCount(@DomainMapping Integer mappingShId){
        Object count = memberService.getMemberCountByCache(mappingShId);
        return ResponseUtil.ok(count);
    }

    @GetMapping("branchTags")
    public Object branchTags(@DomainMapping Integer mappingShId){
        List<XhyClassification> tagList = classificationService.getListByType(mappingShId, ClassificationTypeEnum.BRANCH.getType(), true);
        return ResponseUtil.ok(tagList);
    }

}
