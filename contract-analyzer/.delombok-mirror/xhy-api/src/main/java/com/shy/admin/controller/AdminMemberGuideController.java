package com.shy.admin.controller;

import com.github.pagehelper.PageInfo;
import com.shy.common.annotation.RequestShId;
import com.shy.common.util.ResponseUtil;
import com.shy.common.util.Valid;
import com.shy.db.entity.TkMemberGuide;
import com.shy.db.service.JobService;
import com.shy.db.service.MemberGuideService;
import com.shy.db.vo.JobMemberList;
import com.shy.db.vo.WxMemberGuide;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author PC
 */
@RestController
@RequestMapping("/admin/member_guide")
@Tag(name = "会员风采管理")
public class AdminMemberGuideController {

    @Resource
    private MemberGuideService memberGuideService;

    @Resource
    private JobService jobService;

    @GetMapping("/getJobList")
    @Operation(summary = "搜索会员")
    public Object getJobList(@RequestShId Integer shId, Integer branchId, @RequestParam String keyword,
                             Integer memberType, @RequestParam(required = false) Long memberId) {
        List<JobMemberList> list = jobService.getJobMembers(shId, branchId, keyword, memberType, memberId);
        return ResponseUtil.ok(list);
    }

    @GetMapping("/list")
    @Operation(summary = "获取会员风采列表")
    public Object getList(@RequestShId Integer shId, String name, @RequestParam(defaultValue = "1") Integer page, Integer online,
                          @RequestParam(defaultValue = "0") Integer branchId, @RequestParam(defaultValue = "10") Integer limit) {
        List<WxMemberGuide> memberGuides = memberGuideService.getMemberGuides(shId, null, branchId, page, limit, online, name);

        Map<String, Object> map = new HashMap<>(2);
        map.put("list", memberGuides);
        map.put("count", ((int) PageInfo.of(memberGuides).getTotal()));

        return ResponseUtil.ok(map);
    }

    /**
     * @desc 【风采】查看详情
     */
    @GetMapping("/{id}/detail")
    @Operation(summary = "会员风采详情")
    public Object getDetail(@PathVariable(value = "id") Integer id, @RequestShId Integer shId) {
        TkMemberGuide guide = memberGuideService.getDetail(shId, id);
        return ResponseUtil.ok(guide);
    }

    /**
     * @desc 根据userid查看详情
     */
    @GetMapping("/{user_id}/userDetail")
    @Operation(summary = "根据userid查看详情")
    public Object getUserDetail(@PathVariable(value = "user_id") Long memberId, @RequestShId Integer shId) {
        TkMemberGuide memberGuide = memberGuideService.getByMemberId(memberId, shId, null);
        return ResponseUtil.ok(memberGuide);
    }

    /**
     * @desc 删除
     */
    @PostMapping("/{id}/delete")
    @Operation(summary = "删除会员风采")
    public Object delete(@RequestShId Integer shId, @PathVariable(value = "id") Integer id) {
        memberGuideService.delete(id, shId);
        return ResponseUtil.ok();
    }

    /**
     * @desc 添加
     */
    @PostMapping("/add")
    @Operation(summary = "添加会员风采")
    public Object add(@RequestShId Integer shId, @Validated(Valid.Create.class) TkMemberGuide mem) {
        // 添加会员风采以登录租户为准，忽略请求体传入的 shId
        mem.setShId(shId);
        memberGuideService.insert(mem);
        return ResponseUtil.ok();
    }

    @PostMapping("/online")
    @Operation(summary = "修改会员风采上下线状态")
    public Object online(@RequestShId Integer shId, @RequestParam Integer id, @RequestParam Integer online) {
        int num = memberGuideService.online(id, online, shId);
        return ResponseUtil.ok(num);
    }

    /**
     * @desc 编辑
     */
    @PostMapping("/update")
    @Operation(summary = "修改会员风采")
    public Object update(@RequestShId Integer shId, TkMemberGuide guide) {
        if (guide.getId() == null) {
            return ResponseUtil.badArgument();
        }
        // 修改前按 id + 登录租户校验归属
        guide.setShId(shId);
        memberGuideService.update(guide, shId);
        return ResponseUtil.ok();
    }

    @PostMapping("/updateSort")
    @Operation(summary = "修改会员风采的排序号")
    public Object updateSort(@RequestShId Integer shId, @RequestParam Integer id, @RequestParam Integer sortOrder, Integer branchId) {
        if (sortOrder < 0) {
            return ResponseUtil.badArgumentValue();
        }
        memberGuideService.updateSort(id, sortOrder, branchId, shId);
        return ResponseUtil.ok();
    }

    @PostMapping("batchCreateMemberGuide")
    @Operation(summary = "批量生成会员风采")
    public Object batchCreateMemberGuide(@RequestShId Integer shId, @RequestParam(defaultValue = "0") Integer branchId, Integer jobId) {
        memberGuideService.batchCreateMemberGuide(shId, branchId, jobId);
        return ResponseUtil.ok();
    }

    @PostMapping("batchPublish")
    @Operation(summary="批量上下线")
    public Object guideBatchPublish( @RequestShId Integer shId,
                                     @RequestParam List<Integer> ids,
                                     @RequestParam Boolean publishStatus) {
        memberGuideService.batchPublish(shId, ids, publishStatus);
        return ResponseUtil.ok();
    }

    @PostMapping("batchDelete")
    @Operation(summary="批量删除")
    public Object batchDelete( @RequestShId Integer shId,
                               @RequestParam List<Integer> ids) {
        memberGuideService.deleteByIds(shId, ids);
        return ResponseUtil.ok();
    }

    @PostMapping("sortOrderSorts")
    @Operation(summary = "重新整理会员风采排序")
    public Object sortOrderSorts(@RequestShId Integer shId) {
        memberGuideService.sortOrderSorts(shId);
        return ResponseUtil.ok();
    }
}
