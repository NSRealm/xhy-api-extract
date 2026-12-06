package com.shy.admin.controller;

import com.google.common.collect.Maps;
import com.shy.common.annotation.*;
import com.shy.common.auth.entity.XhyPrincipal;
import com.shy.common.enums.AdminOperateEnum;
import com.shy.common.enums.AuditSubjectOperateEnum;
import com.shy.common.enums.WxCodeTypeEnum;
import com.shy.common.util.ResponseUtil;
import com.shy.db.dto.ActivityBatchManageDto;
import com.shy.db.dto.AuditDto;
import com.shy.db.entity.*;
import com.shy.db.service.*;
import com.shy.db.vo.ActivityDetailVo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.io.IOException;
import java.util.*;

@RestController
@RequestMapping("/admin/activity")
@Tag(name = "活动api")
public class AdminActivityController {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(AdminActivityController.class);
    @Resource
    private ActivityService activityService;
    @Autowired
    private AlbumService albumService;
    @Autowired
    private ActivityWxacodeService wxCodeService;
    @Autowired
    private ArticleInteractiveService articleInteractiveService;
    @Resource
    private com.shy.db.service.ActivityBoardService activityBoardService;

    @GetMapping("/list")
    @Operation(summary = "活动列表")
    public Object getList(@Parameter(description = "租户id，取自登录令牌") @RequestShId Integer shId, @Parameter(description = "分会id") @RequestParam(required = false) Integer branchId, @Parameter(description = "分页页码") @RequestParam(defaultValue = "1") Integer page, @Parameter(description = "分页大小") @RequestParam(defaultValue = "10") Integer limit, @RequestParam(required = false) String title, @RequestParam(required = false) Integer classificationId, @RequestParam(required = false) Integer type, @RequestParam(required = false) Boolean allowDonate, @RequestParam(required = false) Integer publishStatus, @Parameter(description = "活动时间开始年份（特殊值9999代表查询活动时间为空的记录）") @RequestParam(required = false) String year, @Parameter(description = "活动状态（-1已驳回 0审核中 1未发布 2等待报名 3报名中 4准备中 5进行中 6已结束）") @RequestParam(required = false) Integer status, @Parameter(description = "是否只看我创建的活动") @RequestParam(required = false) Boolean myActivity, @LoginInfo XhyPrincipal principal) {
        Map<String, Object> map = activityService.getList(shId, branchId, allowDonate, title, publishStatus, page, limit, classificationId, type, year, status, principal, myActivity);
        return ResponseUtil.ok(map);
    }

    @GetMapping("/{id}/detailV3")
    @Operation(summary = "活动详情（双轨 VO）")
    public Object getDetailV3(@PathVariable("id") Integer id, @RequestShId Integer shId) {
        ActivityDetailVo vo = activityService.getDetailVo(id, shId);
        return ResponseUtil.ok(vo);
    }

    @PostMapping("/{id}/onTop")
    public Object onTop(@PathVariable("id") Integer id, @RequestShId Integer shId, @RequestParam Boolean onTop) {
        activityService.onTop(id, shId, onTop);
        return ResponseUtil.ok();
    }

    @Operation(summary = "上/下热门")
    @PostMapping("/{id}/onHot")
    public Object onHot(@PathVariable("id") Integer id, @RequestShId Integer shId, @RequestParam Boolean onHot) {
        activityService.onHot(id, shId, onHot);
        return ResponseUtil.ok();
    }

    /**
     * @param shId
     * @return
     * @desc 删除
     */
    @PostMapping("/{id}/delete")
    @AdminOperateLog(AdminOperateEnum.DELETE_ACTIVITY)
    public Object delete(@OperateLogParam @PathVariable("id") Integer id, @RequestShId Integer shId) {
        int num = activityService.delete(id, shId);
        return ResponseUtil.ok(num);
    }

    /**
     * @param shId
     * @return
     * @desc 取消活动
     */
    @PostMapping("/{id}/cancel")
    public Object cancel(@PathVariable("id") Integer id, @RequestShId Integer shId) {
        int num = activityService.cancel(id, shId);
        return ResponseUtil.ok("成功条数", num);
    }

    /**
     * @param shId
     * @return
     * @desc 恢复活动
     */
    @PostMapping("/{id}/notCancel")
    public Object notCancel(@PathVariable("id") Integer id, @RequestShId Integer shId) {
        int num = activityService.notCancel(id, shId);
        return ResponseUtil.ok(num);
    }

    @PostMapping("add_v3")
    @AdminOperateLog(AdminOperateEnum.PUBLISH_ACTIVITY)
    @AuditOperate(AuditSubjectOperateEnum.ACTIVITY_ADD)
    public Object addActivityWithAgendaListNew(@OperateLogParam @Validated @RequestBody XhyActivity activity, @RequestShId Integer shId, @RequestUser Long userId) {
        // 租户取自登录上下文，避免请求体把活动创建到其他协会
        activity.setShId(shId);
        // 设置创建人id
        activity.setCreateUserId(userId);
        //创建活动(并增加议程)，入库逻辑。
        int id = activityService.addActivityWithAgenda(activity, null);
        Map<String, Object> map = new HashMap<>();
        map.put("id", id);
        map.put("messageNotice", 0);
        return ResponseUtil.ok(map);
    }

    /**
     * 获取 活动的审核记录
     * auditStatus 不带返回全部 -1:已驳回 0:待审核 1:已发布
     */
    @GetMapping("auditList")
    @Operation(summary = "文章审核列表分页查询")
    public Object auditList(@RequestShId Integer shId, @RequestParam(required = false) Integer auditStatus, @RequestParam(defaultValue = "1") Integer page, @RequestParam(defaultValue = "10") Integer size) {
        Map<String, Object> auditList = activityService.getAuditList(shId, auditStatus, page, size);
        return ResponseUtil.ok(auditList);
    }

    /**
     * 审核 活动
     */
    @PostMapping("audit")
    @AuditOperate(AuditSubjectOperateEnum.ACTIVITY_AUDIT)
    public Object audit(AuditDto auditDto, @RequestShId Integer shId) {
        activityService.auditActivity(auditDto.getActivityId().intValue(), shId, auditDto.getAuditStatus(), auditDto.getRejectReason());
        return ResponseUtil.ok();
    }

    @GetMapping("groupList")
    @Operation(summary = "赛事分组列表")
    public Object groupList(@RequestShId Integer shId, @RequestParam Long suId) {
        List<XhySignUpGroup> groupList = activityService.getGroupList(suId, shId);
        return ResponseUtil.ok(groupList);
    }

    @PostMapping("group/create")
    @Operation(summary = "创建赛事分组")
    public Object createGroup(@RequestShId Integer shId, @RequestBody @Validated XhySignUpGroup group) {
        group.setShId(shId);
        activityService.createGroup(group);
        return ResponseUtil.ok();
    }

    @PostMapping("group/update")
    @Operation(summary = "编辑赛事分组")
    public Object updateGroup(@RequestShId Integer shId, @RequestBody @Validated XhySignUpGroup group) {
        group.setShId(shId);
        activityService.updateGroup(group);
        return ResponseUtil.ok();
    }

    @PostMapping("group/delete")
    @Operation(summary = "删除赛事分组")
    public Object deleteGroup(@RequestShId Integer shId, @RequestParam Long groupId) {
        activityService.deleteGroup(groupId, shId);
        return ResponseUtil.ok();
    }

    /**
     * @return
     * @desc 更新
     */
    @PostMapping("/update")
    @AdminOperateLog(AdminOperateEnum.EDIT_ACTIVITY)
    @AuditOperate(AuditSubjectOperateEnum.ACTIVITY_UPDATE)
    public Object update(@OperateLogParam @Validated @RequestBody XhyActivity record, @RequestShId Integer shId) {
        if (record.getId() == null) {
            return ResponseUtil.badArgument();
        }
        // 租户取自登录上下文，禁止通过请求体修改其他协会活动
        record.setShId(shId);
        Map<String, Object> map = activityService.update(record);
        if (map == null) {
            return ResponseUtil.fail(447, "活动不存在！");
        }
        return ResponseUtil.ok(map);
    }

    @PostMapping("/batchUpdateManage")
    public Object batchUpdateManage(@RequestShId Integer shId, @Validated @RequestBody ActivityBatchManageDto dto) {
        dto.setShId(shId);
        activityService.batchUpdateManage(dto);
        return ResponseUtil.ok();
    }

    @PostMapping("live/updatePhotoTime")
    public Object updatePhotoTime(@RequestShId Integer shId, @RequestParam Integer activityId, Date photoStartTime, Date photoEndTime, String liveImg) {
        activityService.updatePhotoTime(activityId, shId, photoStartTime, photoEndTime, liveImg);
        return ResponseUtil.ok();
    }

    @PostMapping("live/updateVoteGroup")
    @Operation(summary = "修改表决分组")
    public Object updateVoteGroup(@RequestShId Integer shId, @RequestParam Integer activityId, @RequestParam Long groupId) {
        activityService.updateVoteGroup(shId, activityId, groupId);
        return ResponseUtil.ok();
    }

    @GetMapping("live/voteList")
    @Operation(summary = "现场表决列表")
    public Object getList(@RequestShId Integer shId, @RequestParam Integer activityId) {
        List<ZpVote> voteInfo = activityService.getVoteInfo(shId, activityId);
        return ResponseUtil.ok(voteInfo);
    }

    @GetMapping("live/voteCode")
    @Operation(summary = "现场表决列表")
    public Object getVoteCode(@RequestShId Integer shId, @RequestParam Integer activityId) {
        String voteCode = activityService.getVoteCode(shId, activityId);
        return ResponseUtil.ok(voteCode);
    }

    @GetMapping("getLiveImg")
    public Object getLiveImg(@RequestShId Integer shId, @RequestParam Integer activityId) {
        XhyActivity activity = activityService.getByIdAndShId(activityId, shId);
        if (activity == null) {
            return ResponseUtil.ok();
        }
        HashMap<Object, Object> map = Maps.newHashMap();
        map.put("liveImg", activity.getLiveImg());
        map.put("photoStartTime", activity.getPhotoStartTime());
        map.put("photoEndTime", activity.getPhotoEndTime());
        return ResponseUtil.ok(map);
    }

    @PostMapping("online")
    public Object online(@RequestShId Integer shId, @RequestParam Integer activityId, @RequestParam(defaultValue = "1") Integer publishStatus) {
        activityService.online(activityId, shId, publishStatus);
        return ResponseUtil.ok();
    }

    /**
     * 修改通行证配置
     */
    @PostMapping("updateSignUpCardConfig")
    public Object updateSignUpCardConfig(@RequestShId Integer shId, @RequestParam Integer activityId, String signUpCardConfig) {
        activityService.updateSignUpCardConfig(activityId, shId, signUpCardConfig);
        return ResponseUtil.ok();
    }

    @GetMapping("photoShow")
    public Object photoShow(@RequestShId Integer shId, @RequestParam Integer activityId, @RequestParam(defaultValue = "1") Integer page, @RequestParam(defaultValue = "10") Integer size) {
        XhyActivity activity = activityService.getByIdAndShId(activityId, shId);
        if (activity == null) {
            return ResponseUtil.ok();
        }
        if (activity.getPhotoStartTime() == null || activity.getPhotoEndTime() == null) {
            return ResponseUtil.ok();
        }
        HashMap<Object, Object> photos = albumService.getAllPhotosByTime(activity.getShId(), activity.getPhotoStartTime(), activity.getPhotoEndTime(), page, size);
        return ResponseUtil.ok(photos);
    }

    @PostMapping("/updateActivityViewDisplay")
    public Object updateActivityViewDisplay(@RequestParam Integer id, @RequestShId Integer shId, @RequestParam Integer viewDisplay) {
        articleInteractiveService.updateInteractiveDisplay(id.longValue(), shId, viewDisplay, 3, null);
        return ResponseUtil.ok();
    }

    /**
     * 活动复制
     *
     * @param activityId 要复制的活动id
     */
    @GetMapping("/copyActivity")
    @Idempotent(uniqSufIdx = {1})
    public Object copyActivity(@RequestShId Integer shId, @RequestParam(name = "id") Integer activityId) {
        activityService.copyActivity(activityId, shId);
        return ResponseUtil.ok();
    }

    @PostMapping("importRaceResults")
    @Operation(summary = "导入赛事成绩预检", parameters = {@Parameter(description = "活动Id", name = "activityId"), @Parameter(description = "是否覆盖数据，默认不覆盖", name = "cover")})
    public Object importRaceResults(@RequestShId Integer shId, @RequestParam Integer activityId, @RequestParam(defaultValue = "false") Boolean cover, @RequestPart MultipartFile file) throws IOException {
        Map<String, Object> map = activityService.importRaceResults(activityId, shId, file, cover);
        if (map.isEmpty()) {
            return ResponseUtil.ok(map);
        } else {
            return ResponseUtil.fail(456, map);
        }
    }

    @PostMapping("importRaceResultsData")
    @Operation(summary = "导入赛事成绩数据", parameters = {@Parameter(description = "redis的键，用来查询要导入的数据", name = "importDataKey")})
    public Object importRaceResultsData(@RequestShId Integer shId, @RequestParam String importDataKey) {
        int size = activityService.importRaceResultsData(importDataKey, shId);
        return ResponseUtil.ok(size);
    }

    @GetMapping("getSignUpCode")
    @Operation(summary = "获取报名二维码")
    public Object getSignUpCode(@RequestShId Integer shId, @RequestParam Integer activityId) {
        if (activityService.getByIdAndShId(activityId, shId) == null) {
            return ResponseUtil.badArgument();
        }
        TkActivityWxacode code = wxCodeService.genCode(shId, WxCodeTypeEnum.WX_CODE_ACTIVITY.getKey(), Long.valueOf(activityId));
        return ResponseUtil.ok(code.getRegisterCode());
    }

    @GetMapping("getPrinterSetting")
    @Operation(summary = "获取活动打印配置")
    public Object getPrinterSetting(@RequestShId Integer shId, @RequestParam Integer activityId) {
        XhyActivityPrinterSetting printerSetting = activityService.getPrinterSetting(shId, activityId);
        return ResponseUtil.ok(printerSetting);
    }

    @PostMapping("savePrinterSetting")
    @Operation(summary = "保存活动打印配置")
    public Object savePrinterSetting(@RequestShId Integer shId, @RequestBody XhyActivityPrinterSetting printerSetting) {
        // 租户取自登录上下文，避免客户端指定其他协会
        printerSetting.setShId(shId);
        if (activityService.getByIdAndShId(printerSetting.getActivityId(), shId) == null) {
            return ResponseUtil.badArgument();
        }
        activityService.savePrinterSetting(printerSetting);
        return ResponseUtil.ok();
    }

    /**
     * 活动看板 - 报名请求
     * <p>返回原始请求/放弃/待审核/成功/取消等计数，及渠道来源、报名方式两个饼图数据；
     * 同时回传 hasPay 供前端决定是否展示"报名缴费" tab</p>
     */
    @GetMapping("/board/signUp")
    @Operation(summary = "活动看板-报名请求")
    public Object getBoardSignUp(@Parameter(description = "协会id") @RequestShId Integer shId, @Parameter(description = "活动id") @RequestParam Integer activityId) {
        return ResponseUtil.ok(activityBoardService.getSignUpBoard(shId, activityId));
    }

    /**
     * 活动看板 - 报名缴费
     */
    @GetMapping("/board/pay")
    @Operation(summary = "活动看板-报名缴费")
    public Object getBoardPay(@Parameter(description = "协会id") @RequestShId Integer shId, @Parameter(description = "活动id") @RequestParam Integer activityId) {
        return ResponseUtil.ok(activityBoardService.getPayBoard(shId, activityId));
    }

    /**
     * 活动看板 - 报名缴费订单明细（与看板统计同口径，不走通用订单列表筛选）
     */
    @GetMapping("/board/payOrders")
    @Operation(summary = "活动看板-报名缴费订单列表", parameters = {@Parameter(name = "boardPayPreset", description = "total|success|cancel|else|invoiced|toInvoice")})
    public Object getBoardPayOrders(@Parameter(description = "协会id") @RequestShId Integer shId, @Parameter(description = "活动id") @RequestParam Integer activityId, @RequestParam(required = false, defaultValue = "total") String boardPayPreset, @RequestParam(required = false) String keyword, @RequestParam(defaultValue = "1") Integer page, @RequestParam(defaultValue = "10") Integer size) {
        return ResponseUtil.ok(activityBoardService.getPayOrderList(shId, activityId, boardPayPreset, keyword, page, size));
    }

    /**
     * 活动看板 - 参会人员
     */
    @GetMapping("/board/attendee")
    @Operation(summary = "活动看板-参会人员")
    public Object getBoardAttendee(@Parameter(description = "协会id") @RequestShId Integer shId, @Parameter(description = "活动id") @RequestParam Integer activityId) {
        return ResponseUtil.ok(activityBoardService.getAttendeeBoard(shId, activityId));
    }
}
