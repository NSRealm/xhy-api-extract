package com.shy.db.service.impl;

import cn.hutool.core.exceptions.ValidateException;
import com.shy.db.dao.TkActivityPrizeMapper;
import com.shy.db.dao.TkActivityPrizeReduserMapper;
import com.shy.db.dao.TkActivityPrizeUserMapper;
import com.shy.db.dao.XhyActivityMapper;
import com.shy.db.entity.TkActivityPrize;
import com.shy.db.entity.TkActivityPrizeReduser;
import com.shy.db.entity.TkActivityPrizeUser;
import com.shy.db.entity.XhyActivity;
import com.shy.db.service.ActivityPrizeReduserService;
import com.shy.db.util.ZPExample;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2020/8/10
 */
@Service
public class ActivityPrizeReduserServiceImpl implements ActivityPrizeReduserService {

    @Autowired
    private TkActivityPrizeReduserMapper activityPrizeReduserMapper;

    // 中奖人数校验改为直查 TkActivityPrizeUserMapper：原 ActivityPrizeUserService.getCountByUserId 是
    // 同条件的纯 mapper 查询，直查可断开 ActivityPrizeUserService ⇄ ActivityPrizeReduserService 的循环依赖
    // （xhy Bean 循环依赖治理 #4049 环5）
    @Autowired
    private TkActivityPrizeUserMapper activityPrizeUserMapper;

    @Autowired
    private TkActivityPrizeMapper activityPrizeMapper;

    @Autowired
    private XhyActivityMapper activityMapper;

    /**
     * 管理端维护奖项红名单前，必须先确认活动、奖项都属于当前登录租户。
     */
    private void requireActivityAndPrize(Integer activityId, Integer prizeId, Integer shId) {
        if (activityId == null || prizeId == null || shId == null) {
            throw new ValidateException("活动或奖项不存在！");
        }
        XhyActivity activity = activityMapper.selectByPrimaryKeyWithTenant(activityId, shId);
        if (activity == null || Objects.equals(activity.getDeleted(), 1)) {
            throw new ValidateException("活动不存在！");
        }
        TkActivityPrize prize = activityPrizeMapper.selectByPrimaryKeyWithTenant(prizeId, shId);
        if (prize == null || Objects.equals(prize.getDeleted(), 1)
                || !Objects.equals(prize.getActivityId(), activityId)) {
            throw new ValidateException("奖项不存在！");
        }
    }

    @Override
    public List<Long> selectListByPrizeId(Integer shId, Integer prizeId) {
        ZPExample example = new ZPExample(TkActivityPrizeReduser.class);
        example.or().andEqualTo("shId", shId).andEqualTo("prizeId", prizeId).andEqualTo("deleted", 0);
        example.selectProperties("actUserId");
        return activityPrizeReduserMapper.selectByExample(example).stream().map(TkActivityPrizeReduser::getActUserId)
                .collect(Collectors.toList());
    }

    @Override
    public List<Long> selectUserIdListByActivityId(Integer shId, Integer activityId) {
        ZPExample example = new ZPExample(TkActivityPrizeReduser.class);
        example.or().andEqualTo("shId", shId).andEqualTo("activityId", activityId).andEqualTo("deleted", 0);
        example.selectProperties("actUserId");
        return activityPrizeReduserMapper.selectByExample(example).stream().map(TkActivityPrizeReduser::getActUserId)
                .collect(Collectors.toList());
    }

    @Override
    public void deleteByUserIdActivityId(Long actUserId, Integer shId, Integer activityId) {
        ZPExample example = new ZPExample(TkActivityPrizeReduser.class);
        example.or().andEqualTo("activityId", activityId).andEqualTo("actUserId", actUserId).andEqualTo("shId", shId)
                .andEqualTo("deleted", 0);
        TkActivityPrizeReduser record = new TkActivityPrizeReduser();
        record.setDeleted(1);
        activityPrizeReduserMapper.updateByExampleSelective(record, example);
    }

    @Override
    public List<TkActivityPrizeReduser> getList(int shId, int activityId) {
        ZPExample example = new ZPExample(TkActivityPrizeReduser.class);
        example.or().andEqualTo("shId", shId).andEqualTo("activityId", activityId).andEqualTo("deleted", 0);
        return activityPrizeReduserMapper.selectByExample(example);
    }

    @Override
    public int add(TkActivityPrizeReduser prize) {
        requireActivityAndPrize(prize.getActivityId(), prize.getPrizeId(), prize.getShId());
        // 与 ActivityPrizeUserService.getCountByUserId 等价：条件完全照搬（shId + activityId + deleted=0 + actUserId）
        ZPExample userExample = new ZPExample(TkActivityPrizeUser.class);
        userExample.or().andEqualTo("shId", prize.getShId()).andEqualTo("activityId", prize.getActivityId())
                .andEqualTo("deleted", 0).andEqualTo("actUserId", prize.getActUserId());
        int userCount = activityPrizeUserMapper.selectCountByExample(userExample);
        if (userCount > 0) {
            throw new ValidateException("该用户已中奖，无法添加！");
        }

        TkActivityPrizeReduser exist = selectByUserId(prize.getActUserId(), prize.getShId(), prize.getActivityId());

        if (null == exist) {
            prize.setDeleted(0);
            return activityPrizeReduserMapper.insertSelective(prize);
        } else {
            prize.setId(exist.getId());
            prize.setUpdateTime(new Date());
            prize.setDeleted(0);
            return activityPrizeReduserMapper.updateByPrimaryKeySelective(prize);
        }
    }

    private TkActivityPrizeReduser selectByUserId(Long userId, Integer shId, Integer activityId) {
        TkActivityPrizeReduser reduser = new TkActivityPrizeReduser();
        reduser.setShId(shId);
        reduser.setActivityId(activityId);
        reduser.setActUserId(userId);
        reduser.setDeleted(0);
        return activityPrizeReduserMapper.selectLimitOne(reduser, null, null);
    }

    @Override
    public int deleteLogic(Integer id, Integer shId) {
        TkActivityPrizeReduser oldRecord = activityPrizeReduserMapper.selectByPrimaryKeyWithTenant(id, shId);
        if (oldRecord == null || Objects.equals(oldRecord.getDeleted(), 1)) {
            throw new ValidateException("未找到记录！");
        }
        return activityPrizeReduserMapper.logicDeleteById(id);
    }

}
