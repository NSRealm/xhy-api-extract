package com.shy.wx.controller;

import com.shy.common.annotation.LoginInfo;
import com.shy.common.annotation.RequestUser;
import com.shy.common.auth.entity.XhyPrincipal;
import com.shy.common.enums.ClassificationTypeEnum;
import com.shy.common.mybatis.annotation.ApiDeprecated;
import com.shy.common.util.ResponseUtil;
import com.shy.db.entity.ZpSpecialFile;
import com.shy.db.service.ClassificationService;
import com.shy.db.service.SpecialFileService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.Map;

@Tag(name= "内参api接口")
@RestController
@RequestMapping("${minaCp.name}/wx/specialFile")
public class WxSpecialFileController {

    @Resource
    private SpecialFileService specialFileService;
    @Resource
    private ClassificationService classificationService;

    @GetMapping("/list")
    public Object getList(@RequestParam Integer shId, @RequestParam(defaultValue = "1") Integer page,
                          @RequestParam(defaultValue = "10") Integer size,
                          @RequestParam(name = "wx_user_openid", defaultValue = "0") String openId) {
        return ResponseUtil.levelUp();
    }

    /**
     * 列表不带文件url
     *
     * @return
     */
    @GetMapping("/getListWithRoleCode")
    public Object getListWithRoleCode(@RequestParam Integer shId, @RequestParam(defaultValue = "1") Integer page,
                                      @RequestParam(defaultValue = "10") Integer size,
                                      @LoginInfo XhyPrincipal principal,
                                      @RequestParam(required = false)  Integer tagId,
                                      @RequestParam(required = false) String keyword) {
        Map<String, Object> map = specialFileService.getListWithRoleCode(shId, page, size, principal, tagId, keyword);
        return ResponseUtil.ok(map);
    }

    @GetMapping("/getTagList")
    @Operation(summary="获取文件库分类")
    public Object getBranchClassList(@RequestParam Integer shId,
                                     @RequestParam(defaultValue = "1") Integer page,
                                     @RequestParam(defaultValue = "0") Integer limit) {
        Map<String, Object> map = classificationService.getListWithTotal(shId, ClassificationTypeEnum.SPECIAL_FILE.getType(), page, limit);
        return ResponseUtil.ok(map);
    }

    @GetMapping("/read")
    @ApiDeprecated(version = "3.0.0")
    public Object read() {
        return ResponseUtil.levelUp();
    }

    @GetMapping("/fileDetail")
    public Object fileDetail(@RequestParam Integer shId, @RequestParam Integer id,
                       @LoginInfo XhyPrincipal principal) {
        ZpSpecialFile file = specialFileService.read(shId, id, principal.getMemberId(), principal.getUserId());
        return ResponseUtil.ok(file);
    }

}
