package com.shy.db.service.impl;

import cn.hutool.core.exceptions.ValidateException;
import com.shy.common.itfc.SortDragEnable;
import com.shy.common.util.AssertUtils;
import com.shy.db.dao.TkActivityPrizeMapper;
import com.shy.db.dao.TkActivityPrizeReduserMapper;
import com.shy.db.dao.TkActivityPrizeUserMapper;
import com.shy.db.dao.XhyActivityMapper;
import com.shy.db.entity.TkActivityPrize;
import com.shy.db.entity.TkActivityPrizeReduser;
import com.shy.db.entity.TkActivityPrizeUser;
import com.shy.db.entity.XhyActivity;
import com.shy.db.service.ActivityPrizeService;
import com.shy.db.util.ZPExample;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2020/8/10
 */
@Service
public class ActivityPrizeServiceImpl implements ActivityPrizeService, SortDragEnable {

    @Autowired
    private TkActivityPrizeMapper activityPrizeMapper;

    @Autowired
    private TkActivityPrizeUserMapper prizeUserMapper;

    @Autowired
    private TkActivityPrizeReduserMapper prizeReduserMapper;

    @Autowired
    private XhyActivityMapper activityMapper;

    /**
     * 管理端维护奖项前先确认活动属于当前登录租户，避免仅凭 activityId 跨协会写入或排序。
     */
    private void requireActivity(Integer activityId, Integer shId) {
        if (activityId == null || shId == null) {
            throw new ValidateException("活动不存在！");
        }
        XhyActivity activity = activityMapper.selectByPrimaryKeyWithTenant(activityId, shId);
        if (activity == null || Objects.equals(activity.getDeleted(), 1)) {
            throw new ValidateException("活动不存在！");
        }
    }

    @Override
    public List<TkActivityPrize> getList(int shId, int activityId) {
        ZPExample example = new ZPExample(TkActivityPrize.class);
        example.or().andEqualTo("shId", shId).andEqualTo("activityId", activityId).andEqualTo("deleted", 0);
        example.setOrderByClause("sort_order");
        return activityPrizeMapper.selectByExample(example);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public int add(TkActivityPrize prize) {
        requireActivity(prize.getActivityId(), prize.getShId());
        if (prize.getBatchLottery() > Math.min(prize.getPrizeCount(), 32)) {
            throw new ValidateException("批量抽奖人数不合法！");
        }
        // 插入之前，把下面的数据sortOrder移动一位
        activityPrizeMapper.updateSortOder(prize.getShId(), prize.getActivityId(), prize.getSortOrder(), 1);
        prize.setDeleted(0);
        return activityPrizeMapper.insertSelective(prize);
    }

    @Override
    public int update(TkActivityPrize prize) {
        TkActivityPrize oldPrize = activityPrizeMapper.selectByPrimaryKeyWithTenant(prize.getId(), prize.getShId());
        if (oldPrize == null || Objects.equals(oldPrize.getDeleted(), 1)) {
            throw new ValidateException("未找到奖品信息！");
        }
        requireActivity(prize.getActivityId() == null ? oldPrize.getActivityId() : prize.getActivityId(), prize.getShId());
        // 奖项所属活动不允许通过编辑接口漂移，避免把已有奖项挂到其他活动。
        prize.setActivityId(oldPrize.getActivityId());
        activityPrizeMapper.updateByPrimaryKeySelective(prize);
        if (prize.getWorth() == null) {
            activityPrizeMapper.setWorthNull(prize.getId());
        }
        return 1;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public int deleteLogic(Integer id, Integer shId) {
        TkActivityPrize prize = activityPrizeMapper.selectByPrimaryKeyWithTenant(id, shId);
        if (null == prize || Objects.equals(prize.getDeleted(), 1)) {
            throw new ValidateException("未找到记录！");
        }
        int num = deleteById(id);
        // 删除时移动下面的数据上来
        if (num < 1) {
            throw new ValidateException("未找到记录或已被删除");
        }
        activityPrizeMapper.updateSortOder(shId, prize.getActivityId(), prize.getSortOrder(), -1);
        Integer prizeId = prize.getId();
        //删除奖项的时候连带中奖记录和白名单一起删掉
        deletePrizeUserByPrizeId(prizeId, prize.getActivityId(), shId);
        deletePrizeRedUserByPrizeId(prizeId, prize.getActivityId(), shId);

        return num;
    }

    private void deletePrizeRedUserByPrizeId(Integer prizeId, Integer activityId, Integer shId) {
        TkActivityPrizeReduser reduser = new TkActivityPrizeReduser();
        reduser.setUpdateTime(new Date());
        reduser.setDeleted(1);
        ZPExample example = new ZPExample(TkActivityPrizeReduser.class);
        example.or().andEqualTo("prizeId", prizeId).andEqualTo("activityId", activityId)
                .andEqualTo("shId", shId);
        prizeReduserMapper.updateByExampleSelective(reduser, example);
    }

    private void deletePrizeUserByPrizeId(Integer prizeId, Integer activityId, Integer shId) {
        TkActivityPrizeUser prizeUser = new TkActivityPrizeUser();
        prizeUser.setUpdateTime(new Date());
        prizeUser.setDeleted(1);
        ZPExample example = new ZPExample(TkActivityPrizeUser.class);
        example.or().andEqualTo("prizeId", prizeId).andEqualTo("activityId", activityId)
                .andEqualTo("shId", shId);
        prizeUserMapper.updateByExampleSelective(prizeUser, example);
    }

    private int deleteById(Integer id) {
        TkActivityPrize activityPrize = new TkActivityPrize();
        activityPrize.setId(id);
        activityPrize.setDeleted(1);
        return activityPrizeMapper.updateByPrimaryKeySelective(activityPrize);
    }

    @Override
    public TkActivityPrize getDetail(Integer id) {
        return activityPrizeMapper.selectByPrimaryKey(id);
    }

    @Override
    public void move(Integer id, Integer sortOrder, Integer shId) {
        TkActivityPrize activityPrize = activityPrizeMapper.selectByPrimaryKeyWithTenant(id, shId);
        AssertUtils.error(activityPrize == null || Objects.equals(activityPrize.getDeleted(), 1), "未找到奖品信息！");
        List<TkActivityPrize> prizeList = getList(activityPrize.getShId(), activityPrize.getActivityId());
        arrangeSort(prizeList, sortOrder, id);
        activityPrizeMapper.batchUpdateSelective(prizeList);
    }
}
