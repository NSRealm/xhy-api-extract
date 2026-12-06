package com.shy.db.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.shy.db.dao.ZpIntendedUserMapper;
import com.shy.db.entity.XhyUser;
import com.shy.db.entity.ZpIntendedUser;
import com.shy.db.service.IntendedUserService;
import com.shy.db.spi.activity.ActivitySignUpBo;
import com.shy.db.spi.activity.ActivitySignUpReadSpi;
import com.shy.db.service.MemberService;
import com.shy.db.service.UserService;
import com.shy.db.service.MemberUserService;
import com.shy.db.util.ZPExample;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static com.shy.db.enums.UserTypeEnum.GUEST_OTHER;

@Service
public class IntendedUserServiceImpl implements IntendedUserService {

    @Autowired
    private ZpIntendedUserMapper zpIntendedUserMapper;
    @Autowired
    private UserService userService;
    @Autowired
    private MemberUserService MemberUserService;

    @Autowired
    private MemberService memberService;
    @Autowired
    private ActivitySignUpReadSpi activitySignUpReadSpi;

    @Override
    public void saveIntendedUser(Integer shId, Integer activityId, Long userId) {
        XhyUser user = MemberUserService.getByIdWithMemberInfo(userId);
        // 确保用户合法性
        if (user == null || !shId.equals(user.getShId())) {
            return;
        }
        ActivitySignUpBo activity = activitySignUpReadSpi.getSignUpInfo(shId, activityId.longValue());
        // 确保活动id合法
        if (activity == null) {
            return;
        }
        // 查询意向用户表中是否存在
        ZpIntendedUser theUser = getIntendedUser(shId, activityId, userId);
        if (theUser == null) {
            // 不存在插入一条
            insertUser(activityId, user);
        } else {
            zpIntendedUserMapper.updateClickNum(theUser.getId());
        }
    }

    /**
     * 插入一条意向用户记录
     *
     * @param activityId 活动id
     * @param user       用户
     */
    private void insertUser(Integer activityId, XhyUser user) {
        String jobName = user.getMemberInfos().isEmpty() ? GUEST_OTHER.getDesc() : user.getMemberInfos().get(0).getJobName();

        ZpIntendedUser newUser = new ZpIntendedUser();
        newUser.setShId(user.getShId());
        newUser.setActivityId(activityId);
        newUser.setUserId(user.getId());
        newUser.setUsername(user.getUsername());
        newUser.setJobName(jobName);
        newUser.setCompanyName(user.getCompanyName());
        newUser.setCompanyJob(user.getCompanyJob());
        newUser.setClickNum(1);
        newUser.setMobile(user.getMobile());
        zpIntendedUserMapper.insertSelective(newUser);
    }


    /**
     * 查询意向用户信息
     *
     * @param shId       商会id
     * @param activityId 活动id
     * @param userId     用户id
     */
    public ZpIntendedUser getIntendedUser(Integer shId, Integer activityId, Long userId) {
        ZPExample example = new ZPExample(ZpIntendedUser.class);
        example.and().andEqualTo("shId", shId).andEqualTo("activityId", activityId)
                .andEqualTo("userId", userId).andEqualTo("deleted", 0);
        return zpIntendedUserMapper.selectByExampleLimitOne(example);
    }


    @Override
    public Map<String, Object> pageSearch(int shId, Integer activityId, Integer page, Integer limit) {
        PageHelper.startPage(page, limit);
        ZPExample example = new ZPExample(ZpIntendedUser.class);
        example.and().andEqualTo("shId", shId).andEqualTo("activityId", activityId).andEqualTo("deleted", 0);
        example.setOrderByClause("create_time DESC");
        List<ZpIntendedUser> list = zpIntendedUserMapper.selectByExample(example);
        Map<String, Object> map = new HashMap<>(2);
        map.put("count", ((int) PageInfo.of(list).getTotal()));
        map.put("list", list);
        return map;
    }
}
