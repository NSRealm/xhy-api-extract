package com.shy.db.service.impl;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.exceptions.ValidateException;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.shy.common.enums.CosFilePathEnum;
import com.shy.common.enums.FileSuffixEnum;
import com.shy.common.enums.UserPointEnum;
import com.shy.common.export.excel.ExcelUtils;
import com.shy.common.util.COSClientUtils;
import com.shy.common.util.SequenceUtils;
import com.shy.db.bo.ActivityDonateExport;
import com.shy.db.dao.TkActivityDonateMapper;
import com.shy.db.dao.XhyActivityMapper;
import com.shy.db.entity.TkActivityDonate;
import com.shy.db.entity.TkPayNotify;
import com.shy.db.entity.XhyActivity;
import com.shy.db.entity.XhyUser;
import com.shy.db.service.ActivityDonateService;
import com.shy.db.service.UserPointAutoGrantService;
import com.shy.db.service.UserService;
import com.shy.db.service.MemberUserService;
import com.shy.db.vo.ZpActivityDonateUserNameList;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2020/8/18
 */
@Service
public class ActivityDonateServiceImpl implements ActivityDonateService {

    @Autowired
    private UserPointAutoGrantService userPointAutoGrantService;
    @Autowired
    private MemberUserService memberUserService;
    @Autowired
    private TkActivityDonateMapper activityDonateMapper;
    @Resource
    private UserService userService;
    @Autowired
    private XhyActivityMapper activityMapper;
    @Autowired
    private COSClientUtils cosClientUtils;

    @Override
    public Map<String, Object> getDonateList(Integer shId, Integer activityId, int page, int rows, Integer confirmStatus) {
        PageHelper.startPage(page, rows);

        List<ZpActivityDonateUserNameList> list = selectActivityDonateUserForReport(activityId, shId, confirmStatus);

        Map<String, Object> map = new HashMap<>();
        map.put("list", list);
        map.put("count", (int) PageInfo.of(list).getTotal());
        return map;
    }

    @Override
    public int delete(Integer id, Integer shId) {
        // 管理端删除捐赠记录时先按登录租户校验，避免仅凭主键删除其他协会数据。
        if (shId != null) {
            TkActivityDonate oldRecord = activityDonateMapper.selectByPrimaryKeyWithTenant(id, shId);
            if (oldRecord == null || Integer.valueOf(1).equals(oldRecord.getDeleted())) {
                throw new ValidateException("未找到记录！");
            }
        }
        return activityDonateMapper.logicDeleteById(id);
    }

    @Override
    public int update(TkActivityDonate act) {
        TkActivityDonate oldRecord = act.getShId() == null
                ? activityDonateMapper.selectByPrimaryKey(act.getId())
                : activityDonateMapper.selectByPrimaryKeyWithTenant(act.getId(), act.getShId());
        if (null == oldRecord || Integer.valueOf(1).equals(oldRecord.getDeleted())) {
            throw new ValidateException("未找到记录！");
        }
        act.setShId(oldRecord.getShId());
        requireActivity(act.getActivityId(), act.getShId());
        // 管理端修改时若带上用户，必须同样是当前租户的用户，避免把捐赠记录改挂到其他协会用户。
        if (act.getUserId() != null) {
            XhyUser user = memberUserService.getByIdWithMemberInfo(act.getUserId());
            if (user == null || !Objects.equals(user.getShId(), act.getShId())) {
                throw new ValidateException("未找到用户信息！");
            }
        }

        Integer oldStatus = oldRecord.getConfirmStatus();
        Integer newStatus = act.getConfirmStatus();

        int result = activityDonateMapper.updateByPrimaryKeySelective(act);

        if (null != newStatus && !Objects.equals(oldStatus, newStatus) && newStatus == 1) {
            // 添加到头条
//            homeHeadlineService.addDonateToHeadline(act.getShId(), act.getActivityId(), act.getUserId(),
//                    act.getTotalValue().setScale(2, RoundingMode.HALF_UP).toString(),
//                    act.getNote());
        }

        return result;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public int add(TkActivityDonate donate) {
        Integer shId = donate.getShId();
        Long userId = donate.getUserId();
        requireActivity(donate.getActivityId(), shId);

        donate.setDeleted(0);
        donate.setConfirmStatus(1);

        int id;
        XhyUser user = null;
        if (userId != null) {
            user = memberUserService.getByIdWithMemberInfo(userId);
            if (null == user || !Objects.equals(user.getShId(), shId)) {
                throw new ValidateException("未找到用户信息！");
            }
            donate.setMemberId(user.getMemberId());
            activityDonateMapper.insertSelective(donate);
            id = donate.getId();
        } else {
            XhyUser exist = userService.getExistMobile(shId, donate.getMobile(), null);
            if (exist == null) {
                exist = new XhyUser();
                BeanUtils.copyProperties(donate, exist);
                exist.setId(SequenceUtils.getLongSequence());
                exist.setCreateTime(new Date());
                userService.insertUserWithFieldAnswer(shId, exist);
            } else {
                Long existId = exist.getId();
                BeanUtils.copyProperties(donate, exist);
                exist.setUpdateTime(new Date());
                exist.setId(existId);
                userService.updateWithFields(shId, exist);
            }
            donate.setUserId(exist.getId());
            activityDonateMapper.insertSelective(donate);
            id = donate.getId();
        }
        // 赞助的金额和积分值
//        float money = (donate.getTotalValue()).floatValue();
//        float point = money / 100;
//        if (point < 1) {
//            return id;
//        }
        // 添加贡献度积分值
        userPointAutoGrantService.addUserPoint(shId, user == null ? null : user.getMemberId(), user == null ? 0L : user.getId(),
                donate.getActivityId().longValue(), UserPointEnum.DONATE);

        // 添加到头条
//        homeHeadlineService.addDonateToHeadline(shId, donate.getActivityId(), donate.getUserId(),
//                donate.getTotalValue().setScale(2, RoundingMode.HALF_UP).toString(), donate.getNote());
        return id;
    }

    @Override
    public List<ZpActivityDonateUserNameList> selectActivityDonateUserForReport(Integer activityId, Integer shId, Integer confirmStatus) {
        return activityDonateMapper.getDonateListByActivityId(shId, activityId, confirmStatus);
    }

    @Override
    public void addUserInfoToActivityDonate(XhyUser user, TkPayNotify payNotify) {
        TkActivityDonate donate = new TkActivityDonate();
        donate.setShId(payNotify.getShId());
        donate.setDeleted(0);
        donate.setActivityId(Integer.parseInt(payNotify.getOrderSn()));
        donate.setTotalValue(payNotify.getTotalFee());
        donate.setUserId(user.getId());
        donate.setMemberId(payNotify.getMemberId());
        donate.setPayType(1);
        donate.setNote(payNotify.getNote());
        donate.setOutTradeNo(payNotify.getOutTradeNo());
        donate.setConfirmStatus(1);
        activityDonateMapper.insertSelective(donate);
    }

    @Override
    public String export(Integer shId, Integer activityId) {
        List<ZpActivityDonateUserNameList> donateList = selectActivityDonateUserForReport(activityId, shId, null);
        List<ActivityDonateExport> exportList = donateList.stream().map(e -> {
            ActivityDonateExport donateExport = new ActivityDonateExport();
            BeanUtils.copyProperties(e, donateExport);
            donateExport.setTotalValue(e.getTotalValue().toString() + "元");
            donateExport.setCreateTime(DateUtil.formatDate(e.getCreateTime()));
            donateExport.setConfirmStatus(e.getConfirmStatus() == 1 ? "已确认" : "未确认");
            donateExport.setPayType(e.getPayType() == 3 ? "人工转账" : e.getPayType() == 1 ? "微信支付" : "物资捐赠");
            return donateExport;
        }).collect(Collectors.toList());
        XhyActivity activity = activityMapper.selectByPrimaryKey(activityId);

        byte[] bytes = ExcelUtils.writeExcel(exportList, activity.getTitle() + "-捐款记录", null, ActivityDonateExport.class);
        return cosClientUtils.uploadFile(bytes, shId, activity.getTitle(), CosFilePathEnum.EXCEL, FileSuffixEnum.XLSX);
    }

    @Override
    public TkActivityDonate getById(Integer id) {
        return activityDonateMapper.selectByPrimaryKey(id);
    }

    /**
     * 校验捐赠所属活动与登录租户一致，防止请求体传入其他协会的活动主键。
     */
    private void requireActivity(Integer activityId, Integer shId) {
        if (activityId != null && shId != null) {
            XhyActivity activity = activityMapper.selectByPrimaryKeyWithTenant(activityId, shId);
            if (activity == null || Objects.equals(activity.getDeleted(), 1)) {
                throw new ValidateException("活动不存在！");
            }
        }
    }

}
