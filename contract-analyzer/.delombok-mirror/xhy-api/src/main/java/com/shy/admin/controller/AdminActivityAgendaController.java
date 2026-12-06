package com.shy.admin.controller;

import com.shy.admin.aop.AdminPerm;
import com.shy.common.annotation.RequestShId;
import com.shy.common.util.ResponseUtil;
import com.shy.common.util.Valid;
import com.shy.db.entity.TkActivityAgenda;
import com.shy.db.entity.XhyActivityRoundInfo;
import com.shy.db.entity.ZpActivityAgendaUser;
import com.shy.db.service.ActivityAgendaService;
import com.shy.db.service.SignUpUserService;
import com.shy.db.service.XhyActivityRaceRoundService;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/admin/activity")
public class AdminActivityAgendaController {

    @Resource
    private ActivityAgendaService activityAgendaService;
    @Autowired
    private SignUpUserService signUpUserService;
    @Autowired
    private XhyActivityRaceRoundService activityRaceRoundService;

    @GetMapping("/agenda_list")
    public Object getList(@RequestShId Integer shId, @RequestParam Integer activityId) {
        Map<String, Object> map = activityAgendaService.getList(shId, activityId);
        return ResponseUtil.ok(map);
    }

    @GetMapping("needChosenAgenda")
    public Object needChosenAgenda(@RequestShId Integer shId, @RequestParam Integer activityId) {
        List<TkActivityAgenda> needChosenAgenda = activityAgendaService.getNeedChosenAgenda(activityId, shId);
        return ResponseUtil.ok(needChosenAgenda);
    }

    @PostMapping("/agenda_add")
    public Object add(@Validated(Valid.Create.class) TkActivityAgenda record, @RequestShId Integer shId) {
        record.setShId(shId);
        Long id = activityAgendaService.add(record);
        return ResponseUtil.ok(id);
    }

    @PostMapping("/agenda_update")
    public Object update(@Validated(Valid.Update.class) TkActivityAgenda record, @RequestShId Integer shId) {
        record.setShId(shId);
        activityAgendaService.update(record);
        activityAgendaService.updateAgendaTime(record);
        return ResponseUtil.ok();
    }

    @PostMapping("/agenda_delete")
    public Object delete(@RequestParam Long id, @RequestShId Integer shId) {
        int result = activityAgendaService.delete(id, shId);
        return ResponseUtil.ok(result);
    }

    // 上移
    @PostMapping("/agenda_moveUp")
    public Object moveUp(TkActivityAgenda record, @RequestShId Integer shId) {
        if (record.getId() == null) {
            return ResponseUtil.badArgument();
        }
        record.setShId(shId);

        activityAgendaService.moveUp(shId, record.getId());
        return ResponseUtil.ok();
    }

    // 下移
    @PostMapping("/agenda_moveDown")
    public Object moveDown(TkActivityAgenda record, @RequestShId Integer shId) {
        if (record.getId() == null) {
            return ResponseUtil.badArgument();
        }
        record.setShId(shId);

        activityAgendaService.moveDown(shId, record.getId());
        return ResponseUtil.ok();
    }

    /**
     * 按日程时间一键排序；活动发布入口同时承载编辑，沿用该入口的角色授权。
     */
    @AdminPerm(route = "/activitySet/ChamberActivity")
    @PostMapping("/agenda_sortByTime")
    public Object sortByTime(@RequestShId Integer shId, @RequestParam Integer activityId, Integer direction) {
        return ResponseUtil.ok(activityAgendaService.updateAgendaSortByTime(shId, activityId, direction));
    }

    @GetMapping("agendaUsers")
    @Operation(summary = "赛事成绩列表")
    public Object agendaUsers(@RequestParam Long suId, Long agendaId,
                               @RequestParam(required = false) Long groupId,
                              @RequestParam Integer page, @RequestParam Integer size,
                               @RequestParam(required = false) String sortBy,
                               @RequestShId Integer shId) {
        // 报名人员必须属于当前租户，避免用其他协会的 suId 读取赛事成绩。
        if (signUpUserService.getByIdAndShId(suId, shId) == null) {
            return ResponseUtil.fail(456, "报名人员不存在！");
        }
        // 议程同样必须先校验归属，否则可用本协会 suId 拼其他协会的 agendaId。
        if (agendaId != null) {
            TkActivityAgenda agenda = activityAgendaService.getDetail(agendaId, shId);
            if (agenda == null || Integer.valueOf(1).equals(agenda.getDeleted())) {
                return ResponseUtil.fail(456, "议程不存在！");
            }
        }
        Map<String, Object> agendaUsers = signUpUserService.getAgendaUsers(suId, agendaId, groupId, page, size, sortBy);
        return ResponseUtil.ok(agendaUsers);
    }

    @PostMapping("updateAgendaUser")
    @Operation(summary = "编辑赛事成绩")
    public Object updateAgendaUser(@RequestBody ZpActivityAgendaUser agendaUser) {
        activityAgendaService.updateAgendaUser(agendaUser);
        return ResponseUtil.ok();
    }

    @GetMapping("getActivityRoundInfoList")
    @Operation(summary = "获取活动赛事某个分组的轮次信息")
    public Object getActivityRoundInfoList( @RequestShId Integer shId,
                                            @RequestParam Integer activityId,
                                            @RequestParam Long groupId) {
        List<XhyActivityRoundInfo> list = activityRaceRoundService.getActivityRoundInfoList(shId, activityId, groupId);
        return ResponseUtil.ok(list);
    }

    @GetMapping("getActivityMatchTableList")
    @Operation(summary = "获取活动赛事对阵表列表")
    public Object getActivityMatchTableList( @RequestShId Integer shId,
                                             @RequestParam Integer activityId,
                                             @RequestParam Long groupId,
                                             @RequestParam Integer roundNum,
                                             @RequestParam Integer page,
                                             @RequestParam Integer size) {
        Map<String, Object> map = activityRaceRoundService.getActivityMatchTableList(shId, activityId, groupId, roundNum, page, size);
        return ResponseUtil.ok(map);
    }

    @PostMapping("importMatchTable")
    @Operation(summary="导入对阵表")
    public Object importMatchTable( @RequestShId Integer shId,
                                    @RequestParam Integer activityId,
                                    @RequestParam Long groupId,
                                    @RequestParam Integer roundNum,
                                    @RequestPart MultipartFile file) {
        Map<String, Object> map = activityRaceRoundService.importMatchTable(shId, activityId, groupId, roundNum, file);
        return ResponseUtil.ok(map);
    }

}
