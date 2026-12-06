package com.shy.admin.controller;

import com.shy.common.annotation.RequestShId;
import com.shy.common.util.ResponseUtil;
import com.shy.db.dto.ElectionDto;
import com.shy.db.dto.ElectionUserDto;
import com.shy.db.entity.XhyElection;
import com.shy.db.entity.XhyElectionOptions;
import com.shy.db.entity.XhyElectionSubject;
import com.shy.db.entity.XhyElectionUser;
import com.shy.db.service.ElectionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

@RestController
@RequestMapping("/admin/election")
public class AdminElectionController {

    @Resource
    private ElectionService electionService;

    @GetMapping("/list")
    @Operation(summary="选举列表")
    public Object list(@RequestShId Integer shId, @RequestParam(defaultValue = "1") Integer page, @RequestParam(defaultValue = "10") Integer size) {
        return ResponseUtil.ok(electionService.getList(shId, page, size));
    }

    @GetMapping("/detail")
    @Operation(summary="详情")
    public Object detail(@RequestShId Integer shId, @RequestParam Long id, Long recordId) {
        return ResponseUtil.ok(electionService.getDetail(id, recordId, shId));
    }

    @PostMapping("/create")
    @Operation(summary="创建选举")
    public Object create(@RequestBody ElectionDto electionDto) {
        electionService.create(electionDto);
        return ResponseUtil.ok();
    }

    @GetMapping("/sendMessage")
    @Operation(summary="发送通知消息")
    public Object sendMessage(@RequestShId Integer shId, @RequestParam Long electionId) {
        electionService.sendMessage(shId, electionId);
        return ResponseUtil.ok();
    }

    @PostMapping("/copy")
    @Operation(summary="复制选举")
    public Object copy(@RequestShId Integer shId, @RequestParam Long electionId) {
        electionService.copy(electionId, shId);
        return ResponseUtil.ok();
    }

    @PostMapping("/delete")
    @Operation(summary="删除选举")
    public Object delete(@RequestShId Integer shId, @RequestParam Long electionId) {
        electionService.delete(electionId, shId);
        return ResponseUtil.ok();
    }

    @PostMapping("/saveElection")
    @Operation(summary="修改选举")
    public Object saveElection(@RequestBody @Validated XhyElection election) {
        electionService.saveElection(election);
        return ResponseUtil.ok();
    }

    @PostMapping("/saveElectionUser")
    @Operation(summary="保存选举用户")
    public Object saveElectionUser(@RequestBody @Validated XhyElectionUser electionUser) {
        return ResponseUtil.ok(electionService.saveElectionUser(electionUser));
    }

    @PostMapping("/saveElectionUsers")
    @Operation(summary="保存选举用户")
    public Object saveElectionUsers(@RequestBody @Validated ElectionUserDto electionUserDto) {
        electionService.saveElectionUsers(electionUserDto);
        return ResponseUtil.ok();
    }

    @PostMapping("/saveElectionOptions")
    @Operation(summary="保存选票类型")
    public Object saveElectionOptions(@RequestBody @Validated XhyElectionOptions electionOptions) {
        return ResponseUtil.ok(electionService.saveElectionOptions(electionOptions));
    }

    @PostMapping("/saveElectionSubject")
    @Operation(summary="保存候选对象")
    public Object saveElectionSubject(@RequestBody @Validated XhyElectionSubject electionSubject) {
        return ResponseUtil.ok(electionService.saveElectionSubject(electionSubject));
    }

    @PostMapping("/deleteElectionUser")
    @Operation(summary="删除选举用户")
    public Object deleteElectionUser(@RequestShId Integer shId, @RequestParam Long id) {
        electionService.deleteElectionUser(id, shId);
        return ResponseUtil.ok();
    }

    @PostMapping("/deleteElectionOptions")
    @Operation(summary="删除选票类型")
    public Object deleteElectionOptions(@RequestShId Integer shId, @RequestParam Long id) {
        electionService.deleteElectionOptions(id, shId);
        return ResponseUtil.ok();
    }

    @PostMapping("/deleteElectionSubject")
    @Operation(summary="删除候选对象")
    public Object deleteElectionSubject(@RequestShId Integer shId, @RequestParam Long id) {
        electionService.deleteElectionSubject(id, shId);
        return ResponseUtil.ok();
    }

    @GetMapping("/result")
    @Operation(summary="选举结果")
    public Object result(@RequestShId Integer shId, @RequestParam Long id) {
        return ResponseUtil.ok(electionService.result(shId, id));
    }

    @GetMapping("/export")
    @Operation(summary="选举结果导出")
    public Object export(@RequestShId Integer shId, @RequestParam Long id) {
        return ResponseUtil.ok(electionService.export(shId, id));
    }

    @GetMapping("/updateIsLimitUser")
    @Operation(summary="更新是否限制人员", parameters = {
            @Parameter(name = "electionId", description = "选举id"),
            @Parameter(name = "isLimitUser", description = "是否限制人员")
    })
    public Object updateIsLimitUser(@RequestShId Integer shId, @RequestParam Long electionId, @RequestParam Boolean isLimitUser) {
        XhyElection election = new XhyElection();
        election.setIsLimitUser(isLimitUser);
        election.setId(electionId);
        election.setShId(shId);
        electionService.saveElection(election);
        return ResponseUtil.ok();
    }

}
