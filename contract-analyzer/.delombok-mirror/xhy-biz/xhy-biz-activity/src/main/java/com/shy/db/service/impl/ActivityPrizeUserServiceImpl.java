package com.shy.db.service.impl;

import cn.hutool.core.exceptions.ValidateException;
import com.google.common.collect.Lists;
import com.shy.common.enums.CosFilePathEnum;
import com.shy.common.enums.FileSuffixEnum;
import com.shy.common.mybatis.annotation.DataSource;
import com.shy.common.mybatis.enums.DataSourceType;
import com.shy.common.util.AssertUtils;
import com.shy.common.util.COSClientUtils;
import com.shy.db.vo.ActivityUserVo;
import com.shy.db.dao.TkActivityPrizeMapper;
import com.shy.db.dao.TkActivityPrizeUserMapper;
import com.shy.db.dao.XhySignUpUserMapper;
import com.shy.db.entity.*;
import com.shy.db.service.*;
import com.shy.common.export.excel.ExcelUtils;
import com.shy.db.util.ZPExample;
import com.shy.db.vo.PrizeItemVo;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tk.mybatis.mapper.entity.Example;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2020/8/10
 */
@Service
public class ActivityPrizeUserServiceImpl implements ActivityPrizeUserService {

    @Autowired
    private TkActivityPrizeUserMapper activityPrizeUserMapper;
    @Autowired
    private ActivityPrizeReduserService activityPrizeReduserService;
    @Autowired
    private ActivityUserService signUpUserService;
    @Resource
    private TkActivityPrizeMapper activityPrizeMapper;
    @Autowired
    private XhySignUpUserMapper activityUserMapper;
    @Autowired
    private UserService userService;
    @Autowired
    private SignUpInfoService signUpInfoService;
    @Autowired
    private COSClientUtils cosClientUtils;

    @Override
    public List<TkActivityPrizeUser> getList(int shId, int activityId, int prizeId) {
        return activityPrizeUserMapper.getListWithSignUpUser(shId, activityId, prizeId);
    }

    @Override
    public List<TkActivityPrizeUser> getListAll(int shId, int activityId) {
        return activityPrizeUserMapper.getListWithSignUpUser(shId, activityId, null);
    }

    @Override
    public int getCountByUserId(Integer shId, Integer activityId, Long actUserId) {
        ZPExample example = new ZPExample(TkActivityPrizeUser.class);
        example.or().andEqualTo("shId", shId).andEqualTo("activityId", activityId)
                .andEqualTo("deleted", 0).andEqualTo("actUserId", actUserId);
        return activityPrizeUserMapper.selectCountByExample(example);
    }

    @Override
    public List<TkActivityPrize> getByActUserId(Integer activityId, Long actUserId) {
        return activityPrizeUserMapper.getByActUserId(activityId, actUserId);
    }

    @Override
    public TkActivityPrizeUser getPrizeUserInfo(Integer shId, Long myUserId, Integer activityId, boolean withPrizeName) {
        ZPExample example = new ZPExample(TkActivityPrizeUser.class);
        example.or().andEqualTo("activityId", activityId)
                .andEqualTo("deleted", 0).andEqualTo("userId", myUserId);
        TkActivityPrizeUser prizeUser = activityPrizeUserMapper.selectByExampleLimitOne(example);
        if(prizeUser == null){
            throw new ValidateException("没有领奖信息");
        }
        if(withPrizeName){
            TkActivityPrize prize = activityPrizeMapper.selectByPrimaryKey(prizeUser.getPrizeId());
            if(prize == null || prize.getDeleted() == 1){
                throw new ValidateException("奖品不存在");
            }
            prizeUser.setPrizeName(prize.getPrizeName());
            prizeUser.setPrizeImage(prize.getPrizeImage());
            prizeUser.setPrizeLevel(prize.getPrizeLevel());
        }
        return prizeUser;
    }

    @Override
    public void receivePrize(Integer shId, Long myUserId, Integer activityId) {
        TkActivityPrizeUser prizeUser = getPrizeUserInfo(shId, myUserId, activityId, false);
        if(prizeUser.getReceiveTime() != null){
            throw new ValidateException("已经领取过，请不要重复领取！");
        }
        prizeUser.setReceiveTime(new Date());
        activityPrizeUserMapper.updateByPrimaryKeySelective(prizeUser);
    }

    @Override
    public String exportResult(Integer activityId, String prizeLevel, Integer shId) {
        List<PrizeItemVo> prizeUseList = findPrizeUseList(activityId, prizeLevel, shId);
        if (prizeUseList.isEmpty()) {
            throw new ValidateException("暂无数据可导出！");
        }
        byte[] bytes = ExcelUtils.writeExcel(prizeUseList, "中奖记录", null, PrizeItemVo.class);
        return cosClientUtils.uploadFile(bytes, prizeUseList.get(0).getShId(), CosFilePathEnum.EXCEL, FileSuffixEnum.XLSX);
    }

    @Override
    public TkActivityPrizeUser getUserPrizeInfo(Integer shId, Integer prizeUserId) {
        TkActivityPrizeUser prizeUser = activityPrizeUserMapper.selectByPrimaryKey(prizeUserId);
        AssertUtils.error(prizeUser == null, "未找到中奖信息！");
        TkActivityPrize prize = activityPrizeMapper.selectByPrimaryKey(prizeUser.getPrizeId());
        AssertUtils.error(prize == null, "未找到奖品信息！");
        prizeUser.setPrizeName(prize.getPrizeName());
        prizeUser.setPrizeImage(prize.getPrizeImage());
        prizeUser.setPrizeLevel(prize.getPrizeLevel());
        return prizeUser;
    }

    @Override
    public void receivePrize(Integer shId, Integer prizeUserId) {
        TkActivityPrizeUser prizeUser = new TkActivityPrizeUser();
        prizeUser.setId(prizeUserId);
        prizeUser.setReceiveTime(new Date());
        prizeUser.setUpdateTime(new Date());
        activityPrizeUserMapper.updateByPrimaryKeySelective(prizeUser);
    }

    @Override
    public int deleteLogic(Integer id, Integer shId) {
        TkActivityPrizeUser oldRecord = activityPrizeUserMapper.selectByPrimaryKeyWithTenant(id, shId);
        if (oldRecord == null || Objects.equals(oldRecord.getDeleted(), 1)) {
            throw new ValidateException("未找到中奖信息！");
        }
        TkActivityPrizeUser activityPrizeUser = new TkActivityPrizeUser();
        activityPrizeUser.setId(id);
        activityPrizeUser.setDeleted(1);
        return activityPrizeUserMapper.updateByPrimaryKeySelective(activityPrizeUser);
    }

    public List<Long> findUserIdByActivityId(Integer shId, Integer activityId) {
        ZPExample example = new ZPExample(TkActivityPrizeUser.class);
        example.or().andEqualTo("shId", shId).andEqualTo("activityId", activityId).andEqualTo("deleted", 0);
        example.selectProperties("actUserId");
        return activityPrizeUserMapper.selectByExample(example).stream().map(TkActivityPrizeUser::getActUserId).collect(Collectors.toList());
    }

    @Override
    public List<Map<String, Object>> findPrizeUserNum(Boolean isMember, Integer activityId, Integer shId) {
        return activityPrizeUserMapper.findPrizeUserNum(isMember, activityId, shId);
    }

    @Override
    public List<PrizeItemVo> findPrizeUseList(Integer activityId, String prizeLevel, Integer shId) {
        return activityPrizeUserMapper.findPrizeUseList(activityId, prizeLevel, shId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    @DataSource(DataSourceType.WRITE)
    public List<TkActivityPrizeUser> getPrizeUserListBatch(TkActivityPrizeUser prizeUser, Integer reserveNum, String agendaNum) {
        Integer shId = prizeUser.getShId();
        Integer prizeId = prizeUser.getPrizeId();
        Integer activityId = prizeUser.getActivityId();
        String prizeLevel = prizeUser.getPrizeLevel();
        //已中奖人数
        int prizedCount = getPrizedCount(shId, prizeId, activityId);

        TkActivityPrize prize = activityPrizeMapper.selectByPrimaryKeyWithTenant(prizeId, shId);
        if (null == prize || Objects.equals(prize.getDeleted(), 1)
                || !Objects.equals(prize.getActivityId(), activityId)) {
            return Lists.newArrayList();
        }

        int remainCount = prize.getPrizeCount() - prizedCount;
        if (remainCount == 0) {
            return Lists.newArrayList();
        }

        if (prize.getBatchLottery() == null) {
            prize.setBatchLottery(1);
        } else {
            prize.setBatchLottery(Math.min(remainCount, prize.getBatchLottery()));
        }
        List<Long> boundUserIds = filtrateUserByAgendaId(shId, activityId, agendaNum);
        List<TkActivityPrizeUser> list = new ArrayList<>();

        // 获取当前活动所有中过奖的用户id
        Set<Long> userIds = new HashSet<>(findUserIdByActivityIdAndPrizeId(shId, activityId, null));
        // 获取活动报名已签到的人员id
        List<Long> signUpUserIds = signUpUserService.getCheckUserList(shId, activityId, null).stream()
                .map(ActivityUserVo::getUserId)
                .collect(Collectors.toList());
        for (int i = 0; i < prize.getBatchLottery(); i++) {
            TkActivityPrizeUser user = getPrizeUserForEach(prizeLevel, shId, activityId, prizeId, reserveNum,
                    boundUserIds, agendaNum, userIds.size() == signUpUserIds.size());
            if (null != user) {
                list.add(user);
                userIds.add(user.getActUserId());
            }
        }
        return list;
    }

    //根据议程id获取到参与该活动议程的人员的userId，过滤出包含这些userId的签到人员id返回
    private List<Long> filtrateUserByAgendaId(Integer shId, Integer activityId, String agendaNum) {
        List<Long> userIdList = new ArrayList<>();
        XhySignUpInfo signUpInfo = signUpInfoService.getSignUpInfoBySubjectIdAndShId(shId, activityId.longValue());
        if (!StringUtils.isBlank(agendaNum)) {
            String[] agendaId = agendaNum.split(",");
            for (String s : agendaId) {
                List<XhySignUpUser> list = activityUserMapper.getListByAgendaId(shId, signUpInfo.getId(), Long.parseLong(s));
                if (list.isEmpty()) {
                    continue;
                }
                list.forEach(e -> userIdList.add(e.getId()));
            }
        }
        return userIdList.stream().filter(Objects::nonNull).collect(Collectors.toList());
    }

    private int getPrizedCount(Integer shId, Integer prizeId, Integer activityId) {
        TkActivityPrizeUser record = new TkActivityPrizeUser();
        record.setShId(shId);
        record.setPrizeId(prizeId);
        record.setActivityId(activityId);
        record.setDeleted(0);
        return activityPrizeUserMapper.selectCount(record);
    }

    public TkActivityPrizeUser getPrizeUserForEach(String prizeLevel, Integer shId, Integer activityId,
                                                   Integer prizeId, Integer reserveNum, List<Long> boundUserIds,
                                                   String agendaNum, boolean isRepeat) {
        //奖项红名单
        List<Long> list = signUpUserService.selectCheckUserIdList(shId, activityId, reserveNum > 0);

        //当该抽奖绑定了议程时，根据参加了该议程的报名者过滤待中奖的人
        if (!StringUtils.isBlank(agendaNum)) {
            list = list.stream().filter(boundUserIds::contains).collect(Collectors.toList());
        }

        List<Long> redList = activityPrizeReduserService.selectListByPrizeId(shId, prizeId);
        //红名单已抽完或未设置红名单
        if (!redList.isEmpty()) {
            //获取参与抽奖人员列表
            list = redList;
        } else {
            //移除别的奖项的中奖红名单
            List<Long> userIdList = activityPrizeReduserService.selectUserIdListByActivityId(shId, activityId);
            list.removeAll(userIdList);
        }
        // isRepeat代表是否可以重复抽奖
        list.removeAll(findUserIdByActivityIdAndPrizeId(shId, activityId, isRepeat ? prizeId : null));

        if (list.isEmpty()) {
            return null;
        }

        Random random = new Random();
        int n = random.nextInt(list.size());
        Long actUserId = list.get(n);

        TkActivityPrizeUser prizeUser = new TkActivityPrizeUser();
        prizeUser.setShId(shId);
        prizeUser.setActivityId(activityId);
        prizeUser.setPrizeId(prizeId);
        prizeUser.setDeleted(0);
        prizeUser.setCancel(0);
        prizeUser.setActUserId(actUserId);
        prizeUser.setPrizeLevel(prizeLevel);
        prizeUser.setReserveNum(reserveNum);

        // 中奖姓名使用本场报名资料，头像仍取用户头像。
        XhySignUpUser activityUser = signUpUserService.getById(actUserId);
        if (null != activityUser) {
            prizeUser.setUserId(activityUser.getUserId());
            prizeUser.setUsername(activityUser.getUsername());
            XhyUser user = userService.getById(activityUser.getUserId());
            if (user != null) {
                prizeUser.setUserImage(user.getOwnAvatar());
            }
        }

        activityPrizeUserMapper.insertSelective(prizeUser);
        //删除红名单
        activityPrizeReduserService.deleteByUserIdActivityId(actUserId, shId, activityId);
        return prizeUser;
    }

    public List<Long> findUserIdByActivityIdAndPrizeId(Integer shId, Integer activityId, Integer prizeId) {
        ZPExample example = new ZPExample(TkActivityPrizeUser.class);
        Example.Criteria criteria = example.or()
                .andEqualTo("shId", shId)
                .andEqualTo("activityId", activityId)
                .andEqualTo("deleted", 0);
        if (prizeId != null) {
            criteria.andEqualTo("prizeId", prizeId);
        }
        example.selectProperties("actUserId");
        return activityPrizeUserMapper.selectByExample(example).stream().map(TkActivityPrizeUser::getActUserId).collect(Collectors.toList());
    }
}
