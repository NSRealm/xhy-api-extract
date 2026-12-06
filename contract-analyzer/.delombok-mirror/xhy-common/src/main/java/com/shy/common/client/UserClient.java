package com.shy.common.client;

import com.shy.common.bo.*;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
import java.util.Map;

@FeignClient(value = "xhy-api", contextId = "userClient", path = "/server/user")
public interface UserClient {

    @GetMapping("findById")
    UserBo findById(@RequestParam Long userId);

    @GetMapping("getChamber")
    ChamberBo getChamber(@RequestParam Integer shId);

    @GetMapping("findByMobiles")
    List<UserBo> findByMobiles(@RequestParam Integer shId, @RequestParam(name = "mobiles") List<String> mobiles);

    @GetMapping("findLoginByUserId")
    LoginBo findLoginByUserId(@RequestParam Long userId);

    @GetMapping("findLoginByOpenId")
    LoginBo findLoginByOpenId(@RequestParam Integer shId, @RequestParam String openId);

    @GetMapping("getByIds")
    Map<Long, UserBo> getByIds(@RequestParam Integer shId, @RequestParam List<Long> userIds);

    @GetMapping("getExpertInfoByUserId")
    ExpertInfoBo getExpertInfoByUserId(@RequestParam Long userId);

    @PostMapping("addUserIfNotPresent")
    Long addUserIfNotPresent(@RequestParam Integer shId, @RequestParam String username, @RequestParam String mobile);

    /**
     * 校验用户是否为单位管理员 是则返回单位信息 否则返回null
     */
    @GetMapping("checkIsCompanyAdmin")
    CompanyBo checkIsCompanyAdmin(@RequestParam Long userId);

    /**
     * 根据companyId获取用户
     */
    @GetMapping("getByCompanyId")
    List<UserBo> getByCompanyId(@RequestParam Integer shId, @RequestParam Long companyId);

}
