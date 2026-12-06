package com.shy.server;

import com.shy.common.bo.CompanyBo;
import com.shy.common.bo.UserBo;
import com.shy.common.util.SequenceUtils;
import com.shy.common.vo.ExpertReviewVo;
import com.shy.common.vo.ExpertSimpleInfo;
import com.shy.db.entity.*;
import com.shy.db.service.ChamberService;
import com.shy.db.service.ExpertService;
import com.shy.db.service.LoginService;
import com.shy.db.service.UserService;
import com.shy.db.service.MemberUserService;
import org.apache.ibatis.annotations.Param;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/server/user")
public class UserServer {
    @Autowired
    private MemberUserService MemberUserService;



    @Resource
    private UserService userService;
    @Resource
    private ChamberService chamberService;
    @Resource
    private ExpertService expertService;
    @Resource
    private LoginService loginService;

    @PostMapping("addUserIfNotPresent")
    public Long addUserIfNotPresent(@RequestParam Integer shId, @RequestParam String username, @RequestParam String mobile){
        XhyUser user = MemberUserService.getOneByMobile(shId, mobile);
        if (user != null) {
            return user.getId();
        }
        user = new XhyUser();
        user.setUsername(username);
        user.setMobile(mobile);
        user.setShId(shId);
        user.setId(SequenceUtils.getLongSequence());
        userService.insertUserWithFieldAnswer(shId, user);
        return user.getId();
    }

    @GetMapping("/findById")
    public XhyUser findById(@RequestParam Long userId) {
        return userService.getById(userId);
    }

    @GetMapping("/findByMobiles")
    public List<XhyUser> findByMobiles(@RequestParam Integer shId, @RequestParam(name = "mobiles") List<String> mobiles) {
        return MemberUserService.getListByMobiles(shId, mobiles, true);
    }

    @GetMapping("/getChamber")
    public TkChamber getChamber(@RequestParam Integer shId) {
        return chamberService.findById(shId);
    }

    @GetMapping("/getExpertsByShId")
    public List<ExpertSimpleInfo> getExpertsByShId(@RequestParam Integer shId, String keyword) {
        return expertService.getExpertsByShId(shId, keyword);
    }

    @GetMapping("/getExpertReviewsByIds")
    public List<ExpertReviewVo> getExpertReviewsByIds(@RequestParam Integer shId, @RequestParam(name = "expertIds") List<Long> expertIds) {
        return expertService.getExpertReviewsByIds(shId, expertIds);
    }

    @GetMapping("/getExpertInfoByUserId")
    public ZpExpertInfo getExpertInfoByUserId(@RequestParam Long userId) {
        return expertService.getByUserId(userId);
    }

    @GetMapping("/getByIds")
    public Map<Long, XhyUser> getByIds(@RequestParam Integer shId,@RequestParam(required = false) List<Long> userIds) {
        return MemberUserService.getByIds(userIds);
    }

    @GetMapping("/findLoginByUserId")
    public ZpLogin findLoginByUserId(@RequestParam Long userId){
        return loginService.getByUserId(userId);
    }

    @GetMapping("/findLoginByOpenId")
    public ZpLogin findLoginByOpenId(@Param("shId") Integer shId, @Param("openId") String openId){
        return loginService.getByOpenId(shId, openId);
    }

    /**
     * 校验用户是否为单位管理员 是则返回单位信息 否则返回null
     */
    @GetMapping("checkIsCompanyAdmin")
    public XhyCompany checkIsCompanyAdmin(@RequestParam Long userId){
        return MemberUserService.checkIsCompanyAdmin(userId);
    }

    /**
     * 根据companyId获取用户
     */
    @GetMapping("getByCompanyId")
    public List<XhyUser> getByCompanyId(@RequestParam Integer shId, @RequestParam Long companyId){
        return userService.getCompanyUser(shId, companyId, null);
    }

}
