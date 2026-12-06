package com.shy.wx.controller;

import com.shy.common.annotation.DesensitizationData;
import com.shy.common.dto.BizCardInfo;
import com.shy.common.dto.bizForm.CompanyFormDto;
import com.shy.common.dto.bizForm.MemberFormDto;
import com.shy.common.dto.bizForm.UserFormDto;
import com.shy.common.enums.Constants;
import com.shy.common.enums.CosFilePathEnum;
import com.shy.common.enums.FileSuffixEnum;
import com.shy.common.exception.AuthorityExpiredException;
import com.shy.common.exception.NeedLoginException;
import com.shy.common.mybatis.annotation.ApiDeprecated;
import com.shy.common.util.*;
import com.shy.db.bo.MemberDetail;
import com.shy.db.entity.TkChamber;
import com.shy.db.entity.ZpLogin;
import com.shy.db.service.ChamberService;
import com.shy.db.service.LoginService;
import com.shy.db.service.WxUserInfoService;
import com.shy.db.vo.ZpCompanyForMemberCard;
import io.swagger.v3.oas.annotations.Operation;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.Map;


@RestController
@RequestMapping("${minaCp.name}/wx")
public class WxacodeController {

    @Resource
    private COSClientUtils cosClientUtils;
    @Resource
    private WxUserInfoService wxUserInfoService;
    @Autowired
    private WxQrCodeUtil wxQrCodeUtil;
    @Resource
    private RedisUtil redisUtil;
    @Autowired
    private ChamberService chamberService;
    @Autowired
    private LoginService loginService;

    // 供求分享二维码图片
    @GetMapping("/supply/{id}/generateQrCode")
    @ApiDeprecated(version = "3.0.1")
    public Object getSupplyGenerateQrCode(@PathVariable(value = "id") Long id) {
        return ResponseUtil.levelUp();
    }

    // 相册分享二维码图片
    @GetMapping("/album/getGenerateQrCode")
    @ApiDeprecated(version = "3.0.1")
    public Object getAlbumGenerateQrCode(@RequestParam Integer shId, @RequestParam Integer id, @RequestParam Integer index,
                                         @RequestParam String path, @RequestParam Integer photoId) {
        return ResponseUtil.levelUp();
    }

    /**
     * 个人名片信息 --数据脱敏
     */
    @GetMapping("/userCardInfo")
    @DesensitizationData
    @Operation(summary = "个人名片信息 --数据脱敏")
    public Object getUserCard(@RequestParam Integer shId, @RequestParam(defaultValue = "0") Long userId, String shareKey, Long memberId,
                              @RequestParam(name = "wx_user_openid", required = false) String openId) {
        if (StringUtils.isNotBlank(openId)) {
            ZpLogin login = loginService.getByOpenId(shId, openId);
            if (login == null) {
                throw new AuthorityExpiredException();
            }
            //查看本人名片无需脱敏
            if (login.getUserId().equals(userId)) {
                if (memberId == null) {
                    memberId = login.getMemberId();
                }
                DesensitizationContextHolder.remove();
            }
        }
        if (StringUtils.isNotBlank(shareKey)) {
            Object uId = redisUtil.get(Constants.CARD_SHARE_KEY + shareKey);
            if (uId != null && uId.toString().equals(userId.toString())) {
                DesensitizationContextHolder.remove();
            }
        }

        ZpCompanyForMemberCard result = wxUserInfoService.getUserInfoForMemberCard(userId, shId, memberId);

        return ResponseUtil.ok(result);
    }

    //根据memberId跳转单位名片
    @GetMapping("/companyCard")
    @DesensitizationData
    public Object getCompanyCard(@RequestParam Integer shId, @RequestParam Long memberId) {
        Map<String, Object> info = wxUserInfoService.getCompanyCardInfo(shId, memberId);
        return ResponseUtil.ok(info);
    }

    //根据userId跳转单位名片
    @GetMapping("/getCompanyCardByUser")
    @DesensitizationData
    public Object getCompanyCardByUser(@RequestParam Integer shId, @RequestParam Long userId) {
        Map<String, Object> info = wxUserInfoService.getCompanyCardByUser(shId, userId);
        return ResponseUtil.ok(info);
    }

    //根据CompanyId跳转单位名片
    @GetMapping("/getCompanyCardByCompanyId")
    @DesensitizationData
    public Object getCompanyCardByCompanyId(@RequestParam Integer shId, @RequestParam Long companyId) {
        Map<String, Object> info = wxUserInfoService.getCompanyCardByCompanyId(shId, companyId);
        return ResponseUtil.ok(info);
    }

    // 更新会员名片
    @PostMapping("/update_member_card")
    @ApiDeprecated(version = "4.2")
    public Object updateMemberCard(@RequestParam Integer shId, BizCardInfo bizCardInfo,
                                   @RequestParam Long userId, @RequestParam Long companyId) {
        ZpLogin login = loginService.getByUserId(userId);
        if (login == null) {
            return ResponseUtil.unauthorized();
        }
        if (login.getUserId() == 0) {
            throw new NeedLoginException();
        }
        CompanyFormDto company = new CompanyFormDto();
        BeanUtils.copyProperties(bizCardInfo, company);
        MemberFormDto memberFormDto = new MemberFormDto();
        BeanUtils.copyProperties(bizCardInfo, memberFormDto);
        UserFormDto user = new UserFormDto();
        BeanUtils.copyProperties(bizCardInfo, user);

        memberFormDto.setMemberId(login.getMemberId());
        user.setUserId(userId);
        company.setCompanyId(companyId);

        int result = wxUserInfoService.updateMemberCard(user, company, memberFormDto, shId);
        return ResponseUtil.ok(result);
    }

    /**
     * userId 兼容老版本小程序，实际值为memberId
     * 会员信息 -- 编辑我的信息使用
     */
    @GetMapping("getMemberCardInfo")
    public Object getMemberCardInfo(@RequestParam Integer shId,
                                    @RequestParam(defaultValue = "1") Integer requestVersion,
                                    @RequestParam(name = "wx_user_openid") String openId) {
        return ResponseUtil.levelUp();
    }

    //编辑会员信息
    @PostMapping("updateMemberInfo")
    public Object updateMemberInfo(@RequestBody MemberDetail memberDetail) {
        return ResponseUtil.levelUp();
    }

    @GetMapping("/getWxCode")
    public Object getWxCode(@RequestParam Integer shId, @RequestParam String path, String sceneStr) {
        TkChamber chamber = chamberService.findById(shId);
        String accessToken = wxQrCodeUtil.getAccessToken(chamber.getAppid(), chamber.getSecret());
        byte[] bytes = wxQrCodeUtil.getQrCodeUnLimit(sceneStr, accessToken, path, false);
        String file = cosClientUtils.uploadFile(bytes, shId, CosFilePathEnum.QR_CODE, FileSuffixEnum.JPG);

        return ResponseUtil.ok(file);
    }

}
