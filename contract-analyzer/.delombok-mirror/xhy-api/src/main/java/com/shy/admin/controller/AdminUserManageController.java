package com.shy.admin.controller;

import com.shy.common.annotation.OpLogAnnotation;
import com.shy.common.annotation.AdminOperateLog;
import com.shy.common.annotation.OperateLogParam;
import com.shy.common.annotation.RequestShId;
import com.shy.admin.aop.AdminPerm;
import com.shy.common.bo.FormPageBo;
import com.shy.common.dto.bizForm.CompanyFormDto;
import com.shy.common.dto.bizForm.UserFormDto;
import com.shy.common.dto.export.CompanyExportDto;
import com.shy.common.enums.AdminOperateEnum;
import com.shy.common.enums.OpEnum;
import com.shy.common.enums.SubjectEnum;
import com.shy.common.export.TaskTypeEnum;
import com.shy.common.util.JsonUtils;
import com.shy.common.util.ResponseUtil;
import com.shy.db.bo.UserSearchBo;
import com.shy.db.entity.XhyCompany;
import com.shy.db.service.*;
import com.shy.db.vo.UserManageVo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import com.shy.db.service.MemberUserService;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.io.IOException;
import java.util.List;
import java.util.Map;

import static com.shy.common.annotation.OpLogAnnotation.OpLogTypeEnum.EDIT_PERSON_INFO;

/**
 * @description 用户管理
 * @since 2.8.0
 */
@RestController
@RequestMapping("/admin/user/manage")
@Tag(name= "用户管理")
public class AdminUserManageController {

    @Autowired
    private UserService userService;
    @Autowired
    private MemberUserService MemberUserService;

    @Autowired
    private CompanyService companyService;
    @Autowired
    private CompanyQueryService companyQueryService;
    @Autowired
    private FormService formService;
    @Resource
    private ExportTaskService exportTaskService;

    @PostMapping("getPersonList")
    @Operation(summary = "获取用户管理个人列表")
    public Object getPersonList(@RequestBody @Validated UserSearchBo userSearchBo) {
        Map<String, Object> map = MemberUserService.getPersonList(userSearchBo);
        return ResponseUtil.ok(map);
    }

    @GetMapping("getUserInfo")
    @Operation(summary = "获取个人信息")
    public Object getUserInfo(@RequestShId Integer shId, @RequestParam Long userId) {
        return ResponseUtil.ok(userService.getByIdAndShId(userId, shId));
    }

    @PostMapping("/updateAvatar")
    @Operation(summary = "修改用户头像")
    public Object updateAvatar(@RequestShId Integer shId, @RequestParam Long userId, @RequestParam String avatarUrl) {
        userService.updateAvatar(shId, userId, avatarUrl);
        return ResponseUtil.ok();
    }

    @GetMapping("getCompanyList")
    @Operation(summary = "获取单位列表")
    public Object getCompanyList(@RequestShId Integer shId, String keyword, @RequestParam(defaultValue = "1") Integer page,
                                 @RequestParam(defaultValue = "10") Integer size, String fieldValue) {
        Map<String, Object> map = MemberUserService.getCompanyList(shId, keyword, null, page, size, fieldValue);
        return ResponseUtil.ok(map);
    }

    @GetMapping("getCompanyDetail")
    @Operation(summary = "根据companyId获取单位详情")
    public Object getCompanyDetail(@RequestShId Integer shId, @RequestParam Long companyId) {
        XhyCompany company = companyQueryService.findByIdAndShId(companyId, shId);
        return ResponseUtil.ok(company);
    }

    @PostMapping("changeCompanyAdmin")
    @Operation(summary = "更换单位管理员")
    public Object changeCompanyAdmin(@RequestShId Integer shId, @RequestParam Long companyId, @RequestParam Long userId) {
        MemberUserService.changeCompanyAdmin(shId, companyId, userId);
        return ResponseUtil.ok();
    }

    @PostMapping("markReception")
    @Operation(summary = "设置接待员")
    public Object markReception(@RequestShId Integer shId, Long userId, @RequestParam Long companyId) {
        userService.markReception(shId, userId, companyId);
        return ResponseUtil.ok();
    }

    @PostMapping("updatePersonInfo")
    @AdminPerm("userList.edit")
    @Operation(summary = "添加或修改个人信息")
    @OpLogAnnotation(EDIT_PERSON_INFO)
    public Object updatePersonInfo(@RequestBody UserFormDto user) {
        userService.updatePersonInfo(user, OpEnum.SYSTEM_ADMIN.getCode(), false, true);
        return ResponseUtil.ok();
    }

    @GetMapping("userFields")
    @Operation(summary="获取用户字段及其值")
    public Object userFields( @RequestShId Integer shId, Long userId) {
        List<FormPageBo> formPageBos = formService.getUserPagesWithAnswer(shId, userId, false);
        return ResponseUtil.ok(formPageBos);
    }

    @PostMapping("updateCompanyInfo")
    @AdminPerm("companyList.edit")
    @Operation(summary = "添加或修改单位信息")
    public Object updateCompanyInfo(@RequestBody CompanyFormDto company) {
        companyService.upsertCompanyInfo(company, OpEnum.SYSTEM_ADMIN.getCode());
        return ResponseUtil.ok();
    }

    @GetMapping("companyFields")
    @Operation(summary = "获取单位字段及其值")
    public Object companyFields(@RequestShId Integer shId, Long companyId) {
        List<FormPageBo> formPageBos = formService.getCompanyPagesWithAnswer(shId, companyId, false);
        return ResponseUtil.ok(formPageBos);
    }

    @PostMapping("deletePerson")
    @AdminOperateLog(AdminOperateEnum.DELETE_PERSON)
    public Object deletePerson(@RequestShId Integer shId, @OperateLogParam @RequestParam Long userId, String mobile) {
        MemberUserService.deletePersonInfo(userId, shId, mobile);
        return ResponseUtil.ok();
    }

    @PostMapping("deleteCompany")
    @AdminOperateLog(AdminOperateEnum.DELETE_COMPANY)
    public Object deleteCompany(@RequestShId Integer shId, @OperateLogParam @RequestParam Long companyId) {
        MemberUserService.deleteCompanyInfo(companyId, shId);
        return ResponseUtil.ok();
    }

    @PostMapping("exportPersonList")
    @Operation(summary = "导出个人列表")
    public Object exportPersonList(@RequestBody @Validated UserSearchBo userSearchBo, HttpServletRequest request) {
        exportTaskService.addTask(userSearchBo.getShId(), JsonUtils.objectToJson(userSearchBo), userSearchBo.getExportTitle(), TaskTypeEnum.USER_EXPORT, request);
        return ResponseUtil.ok();
    }

    @GetMapping("exportCompanyList")
    @Operation(summary = "导出单位列表")
    public Object exportCompanyList(@RequestShId Integer shId, @Validated CompanyExportDto companyExportDto, HttpServletRequest request) {
        // 导出参数走 query 绑定，不经过请求体 advice，显式写入当前租户
        companyExportDto.setShId(shId);
        exportTaskService.addTask(companyExportDto.getShId(), JsonUtils.objectToJson(companyExportDto), companyExportDto.getExportTitle(), TaskTypeEnum.COMPANY_EXPORT, request);
        return ResponseUtil.ok();
    }

    /**
     * 获取用户关联的单位名称
     *
     * @param shId   商会id
     * @param userId 用户id
     */
    @GetMapping("getAssociatedCompanyName")
    @Operation(summary = "获取用户关联的单位名称")
    public Object getAssociatedCompanyName( @RequestShId Integer shId,
                                            @RequestParam Long userId) {
        String companyName = userService.getAssociatedCompanyName(shId, userId);
        return ResponseUtil.ok(companyName);
    }

    /**
     * 获取用户关联的companyId
     *
     * @param shId   商会id
     * @param userId 用户id
     */
    @GetMapping("getAssociatedCompanyId")
    @Operation(summary = "获取用户关联的companyId")
    public Object getAssociatedCompanyId( @RequestShId Integer shId,
                                          @RequestParam Long userId) {
        Long companyId = userService.getAssociatedCompanyId(shId, userId);
        return ResponseUtil.ok(companyId);
    }

    /**
     * 获取用于关联的单位列表
     *
     * @param shId    商会id
     * @param keyword 关键字
     * @return 单位列表
     */
    @GetMapping("getCompanyListForSelect")
    @Operation(summary = "获取用于关联的单位列表")
    public Object getCompanyListForSelect( @RequestShId Integer shId,
                                           @RequestParam(required = false) String keyword) {
        List<UserManageVo> list = MemberUserService.getCompanyListForSelect(shId, keyword);
        return ResponseUtil.ok(list);
    }

    /**
     * 关联用户成为单位员工
     *
     * @param shId        商会id
     * @param userId      用户id
     * @param companyName 单位名称
     */
    @PostMapping("associateUser")
    @Operation(summary = "关联用户成为单位员工")
    public Object associateUser( @RequestShId Integer shId,
                                 @RequestParam Long userId,
                                 @RequestParam String companyName) {
        userService.associateUser(shId, userId, companyName);
        return ResponseUtil.ok();
    }

    @GetMapping("user/excelTemplate")
    @Operation(summary = "获取用户导入模板")
    public Object userExcelTemplate(@RequestShId Integer shId){
        String excelTemplate = userService.getUserExcelTemplate(shId, SubjectEnum.PERSON_FIELD_FORM);
        return ResponseUtil.ok(excelTemplate);
    }

    @PostMapping("user/importPreview")
    @Operation(summary = "用户导入预检")
    public Object importPreview(@RequestShId Integer shId,
                                @RequestPart MultipartFile file) throws IOException {
        Map<String, Object> map = userService.importPreview(shId, file);
        return ResponseUtil.ok(map);
    }

    @PostMapping("user/import")
    @Operation(summary = "用户导入")
    public Object importUser(@RequestShId Integer shId, @RequestParam String impKey) {
        Map<String, Object> map = userService.importUser(impKey, shId);
        return ResponseUtil.ok(map);
    }

    @GetMapping("company/excelTemplate")
    @Operation(summary = "获取单位导入模板")
    public Object companyExcelTemplate(@RequestShId Integer shId){
        String excelTemplate = userService.getUserExcelTemplate(shId, SubjectEnum.COMPANY_FIELD_FORM);
        return ResponseUtil.ok(excelTemplate);
    }

    @PostMapping("company/importPreview")
    @Operation(summary = "单位导入预检")
    public Object companyImportPreview(@RequestShId Integer shId,
                                @RequestPart MultipartFile file) throws IOException {
        Map<String, Object> map = companyService.importPreview(shId, file);
        return ResponseUtil.ok(map);
    }

    @PostMapping("company/import")
    @Operation(summary = "单位导入")
    public Object importCompany(@RequestShId Integer shId, @RequestParam String impKey) {
        Map<String, Object> map = companyService.importCompany(impKey, shId);
        return ResponseUtil.ok(map);
    }

    @PostMapping("company/updateInitPwd")
    @Operation(summary = "修改单位初始化密码")
    public Object updateInitPwd(@RequestShId Integer shId,@RequestParam String pwd){
        companyService.updateInitPwd(shId, pwd);
        return ResponseUtil.ok();
    }

    @PostMapping("company/resetPwd")
    @Operation(summary = "重置单位密码")
    public Object resetPwd(@RequestParam Long companyId,@RequestParam String pwd){
        companyService.resetPwd(companyId, pwd);
        return ResponseUtil.ok();
    }

    @PostMapping("user/updateInitPwd")
    @AdminPerm("userList.initialPassword")
    @Operation(summary = "修改个人初始化密码")
    public Object updateUserInitPwd(@RequestShId Integer shId,@RequestParam String pwd){
        userService.updateInitPwd(shId, pwd);
        return ResponseUtil.ok();
    }

    @PostMapping("user/resetPwd")
    @Operation(summary = "重置个人密码")
    public Object resetUserPwd(@RequestParam Long userId,@RequestParam String pwd){
        userService.resetPwd(userId, pwd);
        return ResponseUtil.ok();
    }

}
