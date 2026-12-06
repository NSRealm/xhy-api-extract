package com.shy.wx.controller;

import com.shy.common.annotation.OpLogAnnotation;
import com.shy.common.bo.FormFieldBo;
import com.shy.common.dto.CompanyPractitionerDto;
import com.shy.common.dto.MemberFullInfoDto;
import com.shy.common.dto.UserFullDto;
import com.shy.common.dto.bizForm.CompanyFormDto;
import com.shy.common.enums.OpEnum;
import com.shy.common.mybatis.annotation.ApiDeprecated;
import com.shy.common.util.*;
import com.shy.db.bo.MemberDetail;
import com.shy.db.entity.XhyUser;
import com.shy.db.service.*;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import com.shy.db.service.MemberUserService;

import java.util.Collections;
import java.util.List;
import java.util.Map;

import static com.shy.common.annotation.OpLogAnnotation.OpLogTypeEnum.*;

@RestController
@RequestMapping("${minaCp.name}/wx/user")
public class WxUserOldApiController {

    @Autowired
    private UserService userService;
    @Autowired
    private MemberUserService MemberUserService;

    @Autowired
    private MemberService memberService;
    @Autowired
    private FormService formService;
    @Autowired
    private CompanyService companyService;
    @Autowired
    private ExpertService expertService;

    @PostMapping("/sysLogin")
    @Deprecated
    public Object sysLogin() {
        return ResponseUtil.levelUp();
    }

    @GetMapping("getUsersByMobile")
    @ApiDeprecated(version = "3.1.8")
    public Object getUsersByMobile(@RequestParam String mobile, @RequestParam Integer shId) {
        XhyUser user = MemberUserService.getOneByMobile(shId, mobile);
        return ResponseUtil.ok(Collections.singletonList(user));
    }

    @GetMapping("/mobile_jobName")
    public Object selectMobileByName() {
        return ResponseUtil.levelUp();
    }

    @PostMapping("updateMemberUser")
    @ApiDeprecated(version = "3.1.4")
    public Object updateMemberUser(@Validated(Valid.Update.class) XhyUser user) {
        if (user.getMemberId() == null || user.getMemberId() == 0) {
            return ResponseUtil.ok();
        }
        //编辑联系人
        return ResponseUtil.levelUp();
    }

    @PostMapping("deleteMemberUser")
    public Object deleteMemberUser(@RequestParam Long muId, @RequestParam Long memberId) {
        return ResponseUtil.levelUp();
    }

    @PostMapping("createMemberUser")
    @Operation(summary = "添加联系人")
    public Object createMemberUser(@Validated(Valid.Create.class) XhyUser user,
                                   @RequestParam(name = "wx_user_openid") String openId) {
        return ResponseUtil.levelUp();
    }

    /**
     * 小程序获取拓展字段
     */
    @GetMapping("getExpandFieldList")
    @ApiDeprecated(version = "2.8.8")
    public Object getExpandFieldList( @RequestParam Integer xhId,
                                     @RequestParam(required = false) Long memberId,
                                      @RequestParam(defaultValue = "0") Integer memberType,
                                      @RequestParam(defaultValue = "0") Integer fieldType,
                                      @RequestParam(required = false) Integer userInfoShow) {
        return ResponseUtil.levelUp();
    }

    /**
     * 小程序 获取 拓展字段的值
     */
    @GetMapping("getExpandFieldValue")
    @ApiDeprecated(version = "2.8.8")
    public Object getExpandFieldValue(@RequestParam Integer xhId, @RequestParam Long memberId) {
        return ResponseUtil.levelUp();
    }

    @GetMapping("getExpandFieldWithValues")
    @ApiDeprecated(version = "2.8.8")
    public Object getExpandFieldWithValues( @RequestParam Integer xhId,
                                            @RequestParam Long memberId) {
        return ResponseUtil.levelUp();
    }

    /**
     * 小程序保存拓展字段
     */
    @PostMapping("updateExpandFieldValue")
    @ApiDeprecated(version = "2.8.8")
    public Object updateExpandFieldValue() {
        return ResponseUtil.levelUp();
    }

    /**
     * 用户根据字段类型获取拓展字段的值
     */
    @GetMapping("getExtendFieldValuesByType")
    @Operation(summary="用户根据字段类型获取拓展字段的值")
    @ApiDeprecated(version = "2.8.8")
    public Object getExtendFieldValuesByType( @RequestParam(name = "xh_id") Integer shId,
                                              @RequestParam(name = "myMemberId", required = false) Long memberId,
                                              @RequestParam(name = "companyId", required = false) Long companyId,
                                              @RequestParam(name = "myUserId", required = false) Long userId,
                                              @RequestParam(defaultValue = "1") Integer fieldType) {
        return ResponseUtil.levelUp();
    }

    /**
     * 根据主体id保存拓展字段的值
     *
     */
    @PostMapping("updateExpandValueBySubId")
    @Operation(summary="根据主体id保存拓展字段的值")
    @ApiDeprecated(version = "2.8.8")
    public Object updateExpandValueBySubId() {
        return ResponseUtil.levelUp();
    }


    /**
     * 根据商会 id 获取模板字段
     *
     * @param shId 商会id
     */
    @GetMapping("getMemberFields")
    @Operation(summary="获取默认字段")
    @ApiDeprecated(version = "unKnow")
    public Object getMemberFields(@RequestParam Integer shId,
                                  @RequestParam(required = false) Long memberId,
                                   @RequestParam(required = false) Integer userInfoShow) {
        return ResponseUtil.levelUp();
    }

    /**
     * 获取特定类型的默认字段及答案
     */
    @GetMapping("getStaticFieldsByType")
    @Operation(summary="获取特定类型的默认字段及答案")
    @ApiDeprecated(version = "3.1.1")
    public Object getStaticFieldsByType( @RequestParam(name = "xh_id") Integer shId,
                                         @RequestParam(name = "memberId", required = false) Long memberId,
                                         @RequestParam(name = "companyId", required = false) Long companyId,
                                         @RequestParam(name = "myUserId", required = false) Long userId,
                                         @RequestParam(defaultValue = "3") Integer fieldType) {
        return ResponseUtil.levelUp();
    }

    /**
     * 用户更新默认字段的值
     */
    @PostMapping("updateStaticFieldValues")
    @Operation(summary="用户更新默认字段的值")
    @ApiDeprecated(version = "3.1.1")
    public Object updateStaticFieldValues(@RequestBody MemberDetail memberDetail,
                                           @RequestParam(name = "xh_id") Integer xhId,
                                           @RequestParam(name = "myMemberId", required = false) Long memberId) {
        return ResponseUtil.levelUp();
    }

    @GetMapping("userFields")
    @ApiDeprecated(version = "3.2.3")
    public Object userFields(@RequestParam Long userId,@RequestParam Integer shId){
        Map<Long, List<List<FormFieldBo>>> userFields = userService.getUserFields(shId, userId, true);
        return ResponseUtil.ok(userFields);
    }

    @GetMapping("expertFields")
    @ApiDeprecated(version = "3.2.3")
    public Object expertFields(@RequestParam Long userId,@RequestParam Integer shId){
        Map<Long, List<List<FormFieldBo>>> expertFields = expertService.getExpertFieldMap(shId, userId);
        return ResponseUtil.ok(expertFields);
    }

    @GetMapping("companyFields")
    @ApiDeprecated(version = "3.2.3")
    public Object companyFields(@RequestParam Long companyId,@RequestParam Integer shId){
        Map<Long, List<List<FormFieldBo>>> companyFields = companyService.getCompanyFields(shId, companyId, true);
        return ResponseUtil.ok(companyFields);
    }

    @GetMapping("memberFields")
    @Operation(summary="获取会员字段")
    @ApiDeprecated(version = "3.2.3")
    public Object memberFields(@RequestParam Integer shId, @RequestParam Long memberId) {
        Map<Long, Map<Long, List<List<FormFieldBo>>>> fields = memberService.memberAllFields(shId, memberId, true);
        return ResponseUtil.ok(fields);
    }

    @PostMapping("updatePerson")
    @Operation(summary = "添加或修改个人信息-包含从业信息")
    @OpLogAnnotation(EDIT_PERSON_INFO)
    @ApiDeprecated(version = "3.2.3")
    public Object updatePersonInfo(@RequestBody UserFullDto user, @RequestParam(defaultValue = "compAdmin") String op) {
        userService.updatePersonInfoWithExpert(user, op, false);
        return ResponseUtil.ok(user.getUser().getUserId());
    }

    @PostMapping("updateCompanyInfo")
    @Operation(summary="修改单位信息-包含从业信息")
    @OpLogAnnotation(EDIT_COMPANY_INFO)
    @ApiDeprecated(version = "3.2.2")
    public Object updateCompanyInfo(@RequestBody @Validated CompanyPractitionerDto companyFormDto, @RequestParam(defaultValue = "compAdmin") String op) {
        companyFormDto.getCompany().setShId(companyFormDto.getShId());
        companyService.upsertCompanyInfo(companyFormDto.getCompany(), op);
        return ResponseUtil.ok();
    }

    @PostMapping("updateCompanyInfoNew")
    @Operation(summary="修改单位信息")
    @OpLogAnnotation(EDIT_COMPANY_INFO)
    @ApiDeprecated(version = "3.2.3")
    public Object updateCompanyInfo(@RequestBody @Validated CompanyFormDto companyFormDto, @RequestParam(defaultValue = "compAdmin") String op) {
        companyService.upsertCompanyInfo(companyFormDto, op);
        return ResponseUtil.ok();
    }


    @PostMapping("updateMemberInfo")
    @Operation(summary="修改会员信息")
    @OpLogAnnotation(EDIT_MEMBER_INFO)
    @ApiDeprecated(version = "3.2.3")
    public Object updateMemberInfo(@RequestBody @Validated MemberFullInfoDto memberFullInfoDto) {
        return ResponseUtil.levelUp();
    }

    @GetMapping("getImproveFieldConfig")
    @Operation(summary="获取完善信息字段配置")
    @ApiDeprecated(version = "3.1.3")
    public Object getImproveFieldConfig(@RequestParam Integer shId){
        return ResponseUtil.ok(formService.getImproveFieldConfig(shId));
    }

}
