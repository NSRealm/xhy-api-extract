package com.shy.db.activity.spi;

import com.shy.common.bo.ActivityResourceMsgBo;
import com.shy.common.util.MeetingSeatNoUtil;
import com.shy.db.dao.XhyActivityMapper;
import com.shy.db.dao.XhyMeetingSeatLayoutMapper;
import com.shy.db.dao.XhyMeetingSeatMapper;
import com.shy.db.dao.ZpActivityResourceMapper;
import com.shy.db.dao.ZpActivityResourceUserMapper;
import com.shy.db.entity.XhyActivity;
import com.shy.db.entity.XhyMeetingSeatLayout;
import com.shy.db.entity.ZpActivityResource;
import com.shy.db.spi.activity.ActivityPayInfo;
import com.shy.db.spi.activity.ActivityResourceReadSpi;
import com.shy.db.spi.receipt.ReceiptResourceVarSpi;
import com.shy.db.vo.ActivityResourceMsgVo;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ActivityResourceReadSpiImpl implements ActivityResourceReadSpi, ReceiptResourceVarSpi {

    @Autowired
    private ZpActivityResourceUserMapper zpActivityResourceUserMapper;
    @Autowired
    private XhyMeetingSeatMapper xhyMeetingSeatMapper;
    @Autowired
    private XhyMeetingSeatLayoutMapper xhyMeetingSeatLayoutMapper;
    @Autowired
    private ZpActivityResourceMapper zpActivityResourceMapper;
    @Autowired
    private XhyActivityMapper xhyActivityMapper;

    @Override
    public List<ActivityResourceMsgBo> getMsgVarInfo(Integer shId, Integer resourceId) {
        if (shId == null || resourceId == null) {
            return Collections.emptyList();
        }
        List<ActivityResourceMsgVo> vos = zpActivityResourceUserMapper.getMsgVarInfo(shId, resourceId);
        if (vos == null || vos.isEmpty()) {
            return Collections.emptyList();
        }
        return vos.stream().map(this::toBo).collect(Collectors.toList());
    }

    @Override
    public List<ActivityResourceMsgBo> getMeetingSeatMsgVarInfo(Integer shId, Integer activityId) {
        if (shId == null || activityId == null) {
            return Collections.emptyList();
        }
        List<ActivityResourceMsgVo> vos = xhyMeetingSeatMapper.getMsgVarInfo(shId, activityId);
        if (vos == null || vos.isEmpty()) {
            return Collections.emptyList();
        }
        XhyMeetingSeatLayout layout = getMeetingSeatLayout(shId, activityId);
        int totalCol = layout != null && layout.getColNum() != null ? layout.getColNum() : 0;
        Integer colOrderType = layout != null ? layout.getColOrderType() : MeetingSeatNoUtil.COL_ORDER_LEFT_TO_RIGHT;
        for (ActivityResourceMsgVo vo : vos) {
            if (vo.getRowNum() != null && vo.getColNum() != null) {
                vo.setTableName(vo.getRowNum() + "排");
                int colNum = totalCol > 0 ? totalCol : vo.getColNum();
                vo.setGroupNo(MeetingSeatNoUtil.formatSeatNoLabel(vo.getColNum(), colNum, colOrderType));
            }
        }
        return vos.stream().map(this::toBo).collect(Collectors.toList());
    }

    private XhyMeetingSeatLayout getMeetingSeatLayout(Integer shId, Integer activityId) {
        return xhyMeetingSeatLayoutMapper.selectByActivity(shId, activityId);
    }

    @Override
    public String getActivityTitleByResourceId(Integer shId, Integer resourceId) {
        if (shId == null || resourceId == null) {
            return null;
        }
        ZpActivityResource resource = zpActivityResourceMapper.selectByPrimaryKey(resourceId);
        if (resource == null || !shId.equals(resource.getShId())) {
            return null;
        }
        return getActivityTitleByActivityId(shId, resource.getActivityId());
    }

    @Override
    public String getActivityTitleByActivityId(Integer shId, Integer activityId) {
        if (shId == null || activityId == null) {
            return null;
        }
        XhyActivity activity = xhyActivityMapper.selectByPrimaryKey(activityId);
        if (activity == null || !shId.equals(activity.getShId())) {
            return null;
        }
        return activity.getTitle();
    }

    @Override
    public ActivityPayInfo getActivityPayInfo(Integer shId, Integer activityId) {
        if (shId == null || activityId == null) {
            return null;
        }
        XhyActivity activity = xhyActivityMapper.selectByPrimaryKey(activityId);
        // 商会归属校验：跨商会传入的活动 id 一律视为不存在
        if (activity == null || !shId.equals(activity.getShId())) {
            return null;
        }
        ActivityPayInfo info = new ActivityPayInfo();
        info.setBranchId(activity.getBranchId());
        info.setActivityEndTime(activity.getActivityEndTime());
        return info;
    }

    private ActivityResourceMsgBo toBo(ActivityResourceMsgVo vo) {
        ActivityResourceMsgBo bo = new ActivityResourceMsgBo();
        BeanUtils.copyProperties(vo, bo);
        return bo;
    }

    /**
     * 回执消息资源标题解析（SPI 注册分发）：按 paramCode 分派到本域两种资源维度
     */
    @Override
    public String resolveTitle(Integer shId, String paramCode, Integer paramId) {
        if (ReceiptResourceVarSpi.CODE_ACTIVITY_RESOURCE.equalsIgnoreCase(paramCode)) {
            return getActivityTitleByResourceId(shId, paramId);
        }
        if (ReceiptResourceVarSpi.CODE_MEETING_SEAT.equalsIgnoreCase(paramCode)) {
            return getActivityTitleByActivityId(shId, paramId);
        }
        return null;
    }

    /**
     * 回执消息资源变量列表解析（SPI 注册分发）：按 paramCode 分派到本域两种资源维度
     */
    @Override
    public List<ActivityResourceMsgBo> resolveVarList(Integer shId, String paramCode, Integer paramId) {
        if (ReceiptResourceVarSpi.CODE_ACTIVITY_RESOURCE.equalsIgnoreCase(paramCode)) {
            return getMsgVarInfo(shId, paramId);
        }
        if (ReceiptResourceVarSpi.CODE_MEETING_SEAT.equalsIgnoreCase(paramCode)) {
            return getMeetingSeatMsgVarInfo(shId, paramId);
        }
        return Collections.emptyList();
    }
}
