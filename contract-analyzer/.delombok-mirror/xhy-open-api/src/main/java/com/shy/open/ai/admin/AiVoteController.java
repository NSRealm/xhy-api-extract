package com.shy.open.ai.admin;

import com.shy.common.util.ResponseUtil;
import com.shy.db.dto.VoteAddByGroupNameDto;
import com.shy.db.entity.XhyAdmin;
import com.shy.db.service.AdminService;
import com.shy.db.service.VoteService;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 议事表决开放接口（供龙虾按已确定的分组名称批量创建事项，不提供分组列表）
 */
@RestController
@RequestMapping("open/ai/vote")
public class AiVoteController {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(AiVoteController.class);
    @Autowired
    private VoteService voteService;
    @Autowired
    private AdminService adminService;

    @PostMapping("addVotes")
    @Operation(summary = "按已确定的分组名称批量创建普通议事表决事项")
    public Object addVotes(@RequestParam String appKey, @RequestBody VoteAddByGroupNameDto dto) {
        XhyAdmin admin = adminService.getByAppKey(appKey);
        // shId 只取 appKey 对应管理员所属协会，不信客户端传入
        return ResponseUtil.ok(voteService.addVotesByGroupName(admin.getShId(), dto));
    }
}
