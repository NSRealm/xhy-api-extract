package com.shy.minaAdmin.controller;

import com.shy.common.annotation.RequestUser;
import com.shy.common.util.ResponseUtil;
import com.shy.common.util.Valid;
import com.shy.db.bo.SignUpSearchBo;
import com.shy.db.dto.GivenTicketDto;
import com.shy.db.dto.MultiFeeDto;
import com.shy.db.entity.XhySignUpFee;
import com.shy.db.entity.XhySignUpInfo;
import com.shy.db.entity.XhySignUpUser;
import com.shy.db.service.*;
import com.shy.common.event.SignUpCompanyCodeEvent;
import cn.hutool.extra.spring.SpringUtil;
import com.shy.db.vo.RegistrationItem;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.net.MalformedURLException;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * @author lxl
 * @Description 报名相关api
 * @createTime 2023年02月21日 09:52:00
 */
@RestController
@RequestMapping("minaAdmin/signUp")
@Tag(name= "报名相关api")
public class MinaAdminSignUpController {

    @Autowired
    private SignUpInfoService signUpInfoService;
    @Autowired
    private SignUpRequestService signUpRequestService;
    @Autowired
    private SignUpUserService signUpUserService;
    @Autowired
    private ActivityUserService activityUserService;
    @Autowired
    private TrainingService trainingService;
    @Autowired
    private ExaminationService examinationService;
    @Autowired
    private SignUpCardShowService signUpCardShowService;
    @Autowired
    private ActivityService activityService;

    @GetMapping("feeList")
    @Operation(summary = "报名费用列表",parameters = {
            @Parameter(name = "suId", description = "signUpInfo的主键id")
    })
    public Object feeList(@RequestParam Long suId, @RequestParam Integer shId) {
        List<XhySignUpFee> feeList = signUpInfoService.getFeeList(suId, shId);
        return ResponseUtil.ok(feeList);
    }

    @PostMapping("createFee")
    @Operation(summary = "创建报名费用")
    public Object createFee(@Validated(Valid.Create.class) XhySignUpFee fee) {
        signUpInfoService.createFee(fee);
        return ResponseUtil.ok();
    }

    @PostMapping("updateFee")
    @Operation(summary = "编辑报名费用")
    public Object updateFee(@Validated(Valid.Update.class) XhySignUpFee fee) {
        signUpInfoService.updateFee(fee);
        return ResponseUtil.ok();
    }

    @GetMapping("lastSignInfos")
    @Operation(summary = "最近的十条报名事项",parameters = {
            @Parameter(name = "shId", description = "shId"),
            @Parameter(name = "type", description = "报名事项类型 1活动 2培训 3考试")
    })
    public Object lastSignInfos(@RequestParam Integer shId, Integer type) {
        List<XhySignUpInfo> signUpInfoList = signUpInfoService.lastSignInfos(shId, type, null);
        return ResponseUtil.ok(signUpInfoList);
    }

    @GetMapping("signInfoList")
    @Operation(summary = "报名事项列表，用于搜索选定", parameters = {
            @Parameter(name = "shId", description = "shId"),
            @Parameter(name = "type", description = "报名事项类型 1活动 2培训 3考试"),
            @Parameter(name = "title", description = "搜索报名事项的关键字")
    })
    public Object signInfoList(@RequestParam Integer shId, String title, Integer type) {
        List<XhySignUpInfo> signUpInfoList = signUpInfoService.lastSignInfos(shId, type, title);
        return ResponseUtil.ok(signUpInfoList);
    }

    @GetMapping("signInfo")
    @Operation(summary = "报名配置详情",parameters = {
            @Parameter(name = "shId", description = "shId"),
            @Parameter(name = "type", description = "报名事项类型 1活动 2培训 3考试"),
            @Parameter(name = "subjectId", description = "培训/考试id")
    })
    public Object signInfoList(@RequestParam Long subjectId, Integer type) {
        XhySignUpInfo signUpInfo = signUpInfoService.getSignUpInfoBySubjectIdAndType(subjectId, type);
        return ResponseUtil.ok(signUpInfo);
    }

    /**
     * 报名审核列表
     */
    @GetMapping("requestList")
    @Operation(summary = "报名审核列表",parameters = {
            @Parameter(name = "suId", description = "搜索报名事项后选择的id"),
            @Parameter(name = "keyword", description = "搜索单位名称或姓名的关键字"),
            @Parameter(name = "type", description = "事项类型 1活动 2培训 3考试"),
            @Parameter(name = "auditStatus", description = "审核状态"),
            @Parameter(name = "feeId", description = "票种id")
    })
    public Object requestList(Long suId, String keyword, @RequestParam(defaultValue = "1") Integer keyType,
                              @RequestParam Integer shId, Integer auditStatus, Integer type, Long feeId,
                              @RequestParam(defaultValue = "1") Integer page, @RequestParam(defaultValue = "10") Integer size) {
        Map<String, Object> map = signUpRequestService.requestList(suId, keyword, shId, page, size, auditStatus, type, keyType, feeId);
        return ResponseUtil.ok(map);
    }

    /**
     * 导出待审核的活动记录
     */
    @GetMapping("exportRequestList")
    @Operation(summary = "导出报名审核列表",parameters = {
            @Parameter(name = "suId", description = "搜索报名事项后选择的id"),
            @Parameter(name = "keyword", description = "搜索单位名称或姓名的关键字"),
            @Parameter(name = "type", description = "事项类型 1活动 2培训 3考试"),
            @Parameter(name = "auditStatus", description = "审核状态"),
            @Parameter(name = "feeId", description = "票种id")
    })
    public Object exportRequestList(Long suId, String keyword, @RequestParam Integer shId, Integer auditStatus, Integer type, Integer keyType, Long feeId) {
        String url = signUpRequestService.exportActivityFeeAuditing(suId, keyword, shId, auditStatus, type, keyType, feeId);
        return ResponseUtil.ok(url);
    }

    @GetMapping("/exportSignUpUser")
    @Operation(summary = "导出报名人员列表")
    public Object exportActivityUserList(@RequestParam Integer shId, Long suId) throws MalformedURLException {
        if (suId == null) {
            return ResponseUtil.fail(456, "请先选择需要导出的报名事项！");
        }
        XhySignUpInfo signUpInfo = signUpInfoService.getSignUpInfoById(suId);
        if (signUpInfo == null) {
            return ResponseUtil.fail(456, "未找到导出事项的报名配置！");
        }
        String path;
        if (signUpInfo.getType() == 1) {
            SignUpSearchBo searchBo = new SignUpSearchBo();
            searchBo.setShId(shId);
            searchBo.setActivityId(signUpInfo.getSubjectId().intValue());
            searchBo.setRegistrationStatus(1);
            searchBo.setNeedAttachments(false);
            searchBo.setSuId(signUpInfo.getId());
            path = activityUserService.activityUserListForExport(searchBo, null, true);
        } else if (signUpInfo.getType() == 2) {
            path = trainingService.exportUsers(signUpInfo.getSubjectId());
        } else {
            path = examinationService.exportUsers(signUpInfo.getSubjectId());
        }
        return ResponseUtil.ok(path);
    }

    /**
     * 报名请求审核
     */
    @PostMapping("auditRequest")
    @Operation(summary = "报名请求审核",parameters = {
            @Parameter(name = "requestId", description = "报名请求的id"),
            @Parameter(name = "auditStatus", description = "审核状态")
    })
    public Object auditRequest(@RequestParam Long requestId, @RequestParam(defaultValue = "1") Integer auditStatus, String note,
                               @RequestUser Long optUserId) {
        signUpUserService.auditRequest(requestId, auditStatus, note, optUserId);

        return ResponseUtil.ok();
    }

    /**
     * 取消报名
     */
    @PostMapping("cancelRequest")
    @Operation(summary = "取消报名",parameters = {
            @Parameter(name = "requestId", description = "报名请求的id")
    })
    public Object cancelRequest(@RequestParam Long requestId) {
        signUpUserService.cancelRegistrationAll(requestId, -1L);
        return ResponseUtil.ok();
    }


    @GetMapping("signUpDetail")
    @Operation(summary = "报名请求详情")
    public Object signUpDetail(@RequestParam Long requestId,
                                @RequestParam(defaultValue = "1") Integer pageNum,
                                @RequestParam(defaultValue = "10") Integer pageSize) {
        RegistrationItem registrationItem = signUpUserService.getRegistrationItem(requestId, pageNum, pageSize);
        return ResponseUtil.ok(registrationItem);
    }

    @PostMapping("deleteSignRequest")
    @Operation(summary = "删除报名请求")
    public Object deleteSignRequest(@RequestParam Long requestId) {
        signUpUserService.deleteSignRequest(requestId);
        return ResponseUtil.ok();
    }

    @PostMapping("/signUpByAdmin")
    @Operation(summary = "代报名")
    public Object signUpByAdmin(@Validated @RequestBody XhySignUpUser signUpUser) {
        return ResponseUtil.unSupport();
    }

    @GetMapping("getGroupByIdCard")
    @Operation(summary = "根据身份证获取赛事组别")
    public Object getGroupByIdCard(@RequestParam String idCard,@RequestParam Long suId){
        List<Long> group = activityService.getGroupByIdCard(idCard, suId);
        return ResponseUtil.ok(group);
    }

    @PostMapping("toPassCardShow")
    @Operation(summary = "添加/隐藏报名字段到通行证")
    public Object addToPassCardShow(@RequestParam Long suId,
                                    @RequestParam Long questionId,
                                    @RequestParam(defaultValue = "true") Boolean show,
                                    @RequestParam(defaultValue = "false") Boolean starstate) {
        signUpCardShowService.addToPassCardShow(suId, questionId, show, starstate);
        return ResponseUtil.ok();
    }

    @GetMapping("passCardShowIds")
    @Operation(summary = "获取通行证展示的报名字段id")
    public Object passCardShowIds(@RequestParam Long suId) {
        List<Long> passCardShowIds = signUpCardShowService.getPassCardShowIdsStar(suId);
        return ResponseUtil.ok(passCardShowIds);
    }

    @PostMapping("givenTicket")
    @Operation(summary = "赠送企业码")
    public Object givenTicket(@RequestParam Integer shId, @RequestParam Long suId, @RequestParam Long feeId,
                              @RequestParam List<Long> userIds, @RequestParam Integer codeNum, @RequestParam String remark) {
        MultiFeeDto fee = new MultiFeeDto();
        fee.setFeeId(feeId);
        fee.setBuyNum(1);

        List<Long> codeIds = signUpUserService.givenTicket(suId, Collections.singletonList(fee), userIds, codeNum, remark);
        //异步生成企业码
        SpringUtil.publishEvent(new SignUpCompanyCodeEvent(shId, suId, codeIds, false));
        return ResponseUtil.ok();
    }

    @PostMapping("batchGivenTicket")
    @Operation(summary = "批量赠送企业码")
    public Object batchGivenTicket(@RequestBody GivenTicketDto dto) {
        MultiFeeDto fee = new MultiFeeDto();
        fee.setFeeId(dto.getFeeId());
        fee.setBuyNum(1);

        List<Long> codeIds = signUpUserService.batchGivenTicket(dto.getSuId(), Collections.singletonList(fee), dto.getTicketGivenBos(), dto.getRemark());
        //异步生成企业码
        SpringUtil.publishEvent(new SignUpCompanyCodeEvent(dto.getShId(), dto.getSuId(), codeIds, false));
        return ResponseUtil.ok();
    }

    @GetMapping("givenList")
    @Operation(summary = "企业码列表",parameters = {
            @Parameter(name = "suId", description = "报名id"),
            @Parameter(name = "keyword", description = "搜索关键字"),
            @Parameter(name = "buyType", description = "类型 1赠送 2购买")
    })
    public Object givenList(@RequestParam Integer shId, Long suId, @RequestParam Integer page, String keyword,
                            @RequestParam Integer size, Integer buyType, Integer type) {
        Map<String, Object> map = signUpUserService.getGivenList(shId, suId, page, size, buyType, keyword, type);
        return ResponseUtil.ok(map);
    }

    @GetMapping("getSignUsersByCompanyName")
    @Operation(summary = "查询报名事项中同单位人员")
    public Object getSignUsersByCompanyName(@RequestParam Long suId, @RequestParam String companyName,@RequestParam Integer page,
                                            @RequestParam Integer size) {
        if (StringUtils.isBlank(companyName)) {
            return ResponseUtil.fail(456, "单位名称不能为空！");
        }
        Map<String, Object> map = signUpUserService.getSignUsersByCompanyName(suId, companyName, page, size);
        return ResponseUtil.ok(map);
    }

}
