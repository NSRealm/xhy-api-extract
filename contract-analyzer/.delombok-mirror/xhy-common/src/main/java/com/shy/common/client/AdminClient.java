package com.shy.common.client;

import com.shy.common.bo.*;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
import java.util.Map;

@FeignClient(value = "xhy-api", contextId = "adminClient", path = "/server/admin")
public interface AdminClient {

    @GetMapping("getByUserId")
    AdminBo getByUserId(@RequestParam Long userId);

    /**
     * 当前管理员是否拥有指定菜单。口径与 console 协会详情里的 rolePath 一致。
     */
    @GetMapping("hasMenu")
    Boolean hasMenu(@RequestParam Integer shId, @RequestParam Long userId,
                    @RequestParam Integer adminBranch, @RequestParam String parentRouting,
                    @RequestParam String routing);

    /**
     * 取管理员所在的秘书处部门 id 集合。
     * <p>
     * 供 xhy-declare-service 的项目申报列表做部门可见性过滤：空集合表示该管理员不属于任何部门，
     * 只应看到「不限部门 + 分支机构」的申报。
     */
    @GetMapping("listDeptIdsByUserId")
    List<Long> listDeptIdsByUserId(@RequestParam Integer shId, @RequestParam Long userId);

    /**
     * 取本协会全部未删除的秘书处部门 id。
     * <p>
     * 供 xhy-declare-service 保存项目申报时校验「管理部门」是否属于本协会，
     * 防止前端传入伪造/越权的部门 id。
     */
    @GetMapping("listDeptIds")
    List<Long> listDeptIds(@RequestParam Integer shId);

}
