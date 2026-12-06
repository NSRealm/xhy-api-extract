package com.shy.open.ai.admin;

import com.shy.common.dto.ProcessDetail;
import com.shy.common.process.dto.ProcessAuditDto;
import com.shy.common.process.vo.ProcessToDoVo;
import com.shy.common.util.ResponseUtil;
import com.shy.db.entity.XhyAdmin;
import com.shy.db.entity.XhyProcess;
import com.shy.db.service.AdminService;
import com.shy.db.service.ProcessService;
import com.shy.open.ai.dto.AiProcessDetailVo;
import com.shy.open.ai.dto.AiProcessTodoItemVo;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author lxl
 * @Description 待办相关开放接口
 * @createTime 2026年02月27日 09:29:00
 */
@RestController
@RequestMapping("open/ai/process")
public class AiProcessController {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(AiProcessController.class);
    @Autowired
    private ProcessService processService;
    @Autowired
    private AdminService adminService;

    @GetMapping("getMyTodo")
    @Operation(summary = "获取我的待办")
    public Object getMyTodo(@RequestParam String appKey) {
        XhyAdmin admin = adminService.getByAppKey(appKey);
        List<ProcessToDoVo> list = processService.getMyTodo(admin);
        List<AiProcessTodoItemVo> slim = list.stream().map(AiProcessTodoItemVo::from).collect(Collectors.toList());
        return ResponseUtil.ok(slim);
    }

    @GetMapping("processDetail")
    @Operation(summary = "待办流程详情")
    public Object processDetail(@RequestParam String appKey, @RequestParam Long processId) {
        XhyAdmin admin = adminService.getByAppKey(appKey);
        ProcessDetail raw = processService.processDetail(processId, admin.getUserId());
        return ResponseUtil.ok(AiProcessDetailVo.from(raw));
    }

    @PostMapping("audit")
    @Operation(summary = "处理待办")
    public Object audit(@RequestParam String appKey, @RequestParam Long processId, @RequestParam String remark, @RequestParam Integer auditStatus) {
        XhyAdmin admin = adminService.getByAppKey(appKey);
        processService.audit(new ProcessAuditDto(processId, admin.getUserId(), auditStatus, remark));
        return ResponseUtil.ok();
    }
}
