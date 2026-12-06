package com.shy.admin.controller;

import com.shy.common.annotation.RequestShId;
import com.shy.common.util.ResponseUtil;
import com.shy.common.util.Valid;
import com.shy.db.entity.ZpChamberSessionSetting;
import com.shy.db.entity.ZpMemberSession;
import com.shy.db.service.ChamberSessionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2021/2/23
 */
@RestController
@RequestMapping("/admin/chamberSession")
@Tag(name = "历届会员管理")
public class AdminChamberSessionController {

    @Autowired
    private ChamberSessionService chamberSessionService;

    @PostMapping("/create")
    @Operation(summary = "创建届")
    public Object create(@RequestShId Integer shId, @RequestBody @Validated ZpChamberSessionSetting session) {
        // 届设置归属以登录租户为准
        session.setShId(shId);
        ZpChamberSessionSetting conflictSession = chamberSessionService.getConflictSession(session);
        if (conflictSession != null) {
            return ResponseUtil.fail(456, "时间设置与第" + conflictSession.getSessionNum() + "届有冲突!");
        }
        chamberSessionService.insert(session);
        return ResponseUtil.ok();
    }

    @GetMapping("/list")
    @Operation(summary = "获取届列表，分页")
    public Object list(@RequestShId Integer shId, @RequestParam(defaultValue = "1") Integer page,
                       @RequestParam(defaultValue = "10") Integer size) {
        Map<String, Object> list = chamberSessionService.getList(shId, page, size);
        return ResponseUtil.ok(list);
    }

    @PostMapping("update")
    @Operation(summary = "修改届")
    public Object update(@RequestShId Integer shId, @RequestBody @Validated(Valid.Update.class) ZpChamberSessionSetting session) {
        session.setShId(shId);
        ZpChamberSessionSetting conflictSession = chamberSessionService.getConflictSession(session);
        if (conflictSession != null) {
            return ResponseUtil.fail(456, "时间设置与第" + conflictSession.getSessionNum() + "届有冲突!");
        }
        chamberSessionService.update(session, shId);
        return ResponseUtil.ok();
    }

    @PostMapping("delete")
    @Operation(summary = "删除届")
    public Object delete(@RequestShId Integer shId, @RequestParam Integer sessionId) {
        ZpChamberSessionSetting session = new ZpChamberSessionSetting();
        session.setId(sessionId);
        session.setDeleted(true);
        chamberSessionService.update(session, shId);
        return ResponseUtil.ok();
    }

    @GetMapping("members")
    @Operation(summary = "获取某届的会员，分页")
    public Object members(@RequestShId Integer shId, Integer sessionNum, @RequestParam(defaultValue = "1") Integer page,
                          @RequestParam(defaultValue = "10") Integer size, String username) {
        if (sessionNum == null) {
            return ResponseUtil.ok();
        }
        Map<String, Object> members = chamberSessionService.getMembers(shId, sessionNum, username, page, size);
        return ResponseUtil.ok(members);
    }

    @PostMapping("changeSession")
    @Operation(summary = "发起换届")
    public Object changeSession(@RequestShId Integer shId, @RequestParam Integer sessionId) {
        chamberSessionService.changeSession(shId, sessionId);
        return ResponseUtil.ok();
    }

    /**
     * 添加一个历届会员的固定字段信息
     *
     * @param zpMemberSession 历届会员固定字段信息
     * @return memberId，用来给拓展字段做标识，如果系统中存在改会员则用系统中的memberId，不存在则随机生成一个
     */
    @PostMapping("addSession")
    @Operation(summary = "添加一个历届会员")
    public Object addSession(@RequestShId Integer shId, @RequestBody ZpMemberSession zpMemberSession) {
        zpMemberSession.setShId(shId);
        Long memberId = chamberSessionService.addChamberSession(zpMemberSession, shId);
        return ResponseUtil.ok(memberId);
    }

    /**
     * 修改历届备注
     */
    @PostMapping("updateSessionNote")
    @Operation(summary = "修改历届备注")
    public Object updateSessionNote(@RequestShId Integer shId, @RequestParam Long id, @RequestParam String note) {
        chamberSessionService.updateSessionNote(id, note, shId);
        return ResponseUtil.ok();
    }

    /**
     * 逻辑删除一个历届会员及其拓展字段信息
     *
     * @param memberSessionId 某历届会员的主键id
     * @param shId            shId
     * @param memberId        memberId
     * @param sessionNum      届数
     * @return 200
     */
    @PostMapping("deleteSession")
    @Operation(summary = "删除一个历届会员及其拓展字段信息")
    public Object deleteSession(@RequestParam Long memberSessionId, @RequestShId Integer shId, @RequestParam Long memberId, @RequestParam Integer sessionNum) {
        chamberSessionService.deleteChamberSession(memberSessionId, shId, memberId, sessionNum);
        return ResponseUtil.ok();
    }

    /**
     * 修改一个历届会员的固定字段信息
     *
     * @param zpMemberSession 历届会员的固定字段
     * @return 200
     */
    @PostMapping("updateSession")
    @Operation(summary = "修改一个历届会员的固定字段信息")
    public Object updateSession(@RequestShId Integer shId, @RequestBody ZpMemberSession zpMemberSession) {
        zpMemberSession.setShId(shId);
        chamberSessionService.updateChamberSession(zpMemberSession, shId);
        return ResponseUtil.ok();
    }

    /**
     * 获取历届会员详情
     *
     * @param shId            shId
     * @param memberSessionId 某条历届会员记录的主键id
     * @return 返回包括固定字段和拓展字段的历届会员的详情
     */
    @GetMapping("sessionDetail")
    @Operation(summary = "获取历届会员详情")
    public Object sessionDetail(@RequestShId Integer shId, @RequestParam Long memberSessionId) {
        Map<String, Object> detail = chamberSessionService.getDetail(shId, memberSessionId);
        return ResponseUtil.ok(detail);
    }

    /**
     * 导入历届会员前的预检
     *
     * @param shId       shId
     * @param sessionNum 届数
     * @param file       要导入的文件
     * @return redis的key，可以获取预检时整理出的数据
     * @throws IOException
     */
    @PostMapping("importPreview")
    @Operation(summary = "导入历届会员前的预检")
    public Object importSessionFilePreview(@RequestShId Integer shId, @RequestParam Integer sessionNum, @RequestParam MultipartFile file) throws IOException {
        Map<String, Object> map = chamberSessionService.importSessionFilePreview(shId, sessionNum, file);
        return ResponseUtil.ok(map);
    }

    /**
     * 导入历届会员
     *
     * @param filePath   文件路径，作redis的key用，可以获取预检时整理出的导入数据
     * @param shId       shId
     * @param sessionNum 届数
     * @return 导入的数据的相关信息，如导入数据的条数
     */
    @PostMapping("import")
    @Operation(summary = "导入历届会员")
    public Object importSessionFile(@RequestParam String filePath, @RequestShId Integer shId, @RequestParam Integer sessionNum) {
        String importCount = chamberSessionService.importSessionFile(filePath, shId, sessionNum);
        Map<String, Object> map = new HashMap<>();
        map.put("importCount", importCount);
        return ResponseUtil.ok(map);
    }

    /**
     * 导出历届会员
     *
     * @param shId       shId
     * @param sessionNum 届数
     * @return 导出的文件的文件路径
     */
    @GetMapping("exportMemberSession")
    @Operation(summary = "导出历届会员")
    public Object exportMemberSession(@RequestShId Integer shId, @RequestParam Integer sessionNum) {
        String filePath = chamberSessionService.exportMemberSession(shId, sessionNum);
        return ResponseUtil.ok(filePath);
    }
}
