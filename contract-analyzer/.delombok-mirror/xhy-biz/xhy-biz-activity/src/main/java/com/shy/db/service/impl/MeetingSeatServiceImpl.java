package com.shy.db.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.ExcelWriter;
import com.alibaba.excel.write.metadata.WriteSheet;
import com.alibaba.excel.write.metadata.WriteTable;
import com.alibaba.excel.write.style.column.SimpleColumnWidthStyleStrategy;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.google.common.collect.Maps;
import com.shy.common.enums.CosFilePathEnum;
import com.shy.common.enums.FileSuffixEnum;
import com.shy.common.exception.BizException;
import com.shy.common.util.AssertUtils;
import com.shy.common.util.COSClientUtils;
import com.shy.common.util.MeetingSeatNoUtil;
import com.shy.common.util.SequenceUtils;
import com.shy.db.dao.XhyMeetingSeatLayoutMapper;
import com.shy.db.dao.XhyMeetingSeatMapper;
import com.shy.db.dao.XhyActivityMapper;
import com.shy.db.dao.XhySignUpUserMapper;
import com.shy.db.dto.MeetingSeatExportData;
import com.shy.db.entity.XhyActivity;
import com.shy.db.entity.XhyMeetingSeat;
import com.shy.db.entity.XhyMeetingSeatLayout;
import com.shy.db.entity.XhySignUpInfo;
import com.shy.db.entity.XhySignUpUser;
import com.shy.db.service.*;
import com.shy.db.util.ZPExample;
import com.shy.db.vo.ActivityBanquetCustomer;
import com.shy.db.vo.ReceiptSendUserVO;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import javax.annotation.Resource;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.*;

/**
 * 会议排座服务实现类
 *
 * @author lxl
 */
@Service
public class MeetingSeatServiceImpl implements MeetingSeatService {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(MeetingSeatServiceImpl.class);
    @Resource
    private XhyMeetingSeatLayoutMapper layoutMapper;
    @Resource
    private XhyMeetingSeatMapper seatMapper;
    @Resource
    private SignUpInfoService signUpInfoService;
    @Resource
    private ActivityTagService activityTagService;
    @Resource
    private XhyActivityMapper activityMapper;
    @Resource
    private XhySignUpUserMapper signUpUserMapper;
    @Resource
    private COSClientUtils cosClientUtils;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long initLayout(XhyMeetingSeatLayout layout) {
        AssertUtils.error(layout.getRowNum() == null || layout.getRowNum() <= 0, "行数必须大于0");
        AssertUtils.error(layout.getColNum() == null || layout.getColNum() <= 0, "列数必须大于0");
        // 计算总座位数
        int totalSeats = layout.getRowNum() * layout.getColNum();
        layout.setTotalSeats(totalSeats);
        // 查询是否已存在布局
        XhyMeetingSeatLayout existLayout = getSeatLayout(layout.getShId(), layout.getActivityId());
        Date now = new Date();
        if (existLayout != null) {
            Integer newColOrderType = layout.getColOrderType() != null ? MeetingSeatNoUtil.normalizeColOrderType(layout.getColOrderType()) : existLayout.getColOrderType();
            // 更新布局
            existLayout.setRowNum(layout.getRowNum());
            existLayout.setColNum(layout.getColNum());
            existLayout.setColOrderType(newColOrderType);
            existLayout.setTotalSeats(totalSeats);
            existLayout.setGuideArticleId(layout.getGuideArticleId());
            existLayout.setUpdateTime(now);
            layoutMapper.updateByPrimaryKeySelective(existLayout);
            if (isAnchorSet(existLayout) && isAnchorOutOfLayout(existLayout.getAnchorRowNum(), existLayout.getAnchorColNum(), layout.getRowNum(), layout.getColNum())) {
                layoutMapper.clearCheckInAnchorById(existLayout.getId());
            }
            // 扩容或缩容座位，而不是整体重新初始化
            expandOrShrinkSeats(layout.getShId(), layout.getActivityId(), layout.getRowNum(), layout.getColNum());
            return existLayout.getId();
        } else {
            // 新建布局
            Integer colOrderType = layout.getColOrderType() != null ? layout.getColOrderType() : MeetingSeatNoUtil.COL_ORDER_LEFT_TO_RIGHT;
            layout.setColOrderType(MeetingSeatNoUtil.normalizeColOrderType(colOrderType));
            layout.setId(SequenceUtils.getLongSequence());
            layout.setCreateTime(now);
            layout.setUpdateTime(now);
            layout.setDeleted(false);
            layoutMapper.insertSelective(layout);
            // 初始化座位
            initSeats(layout.getShId(), layout.getActivityId(), layout.getRowNum(), layout.getColNum());
            return layout.getId();
        }
    }

    private XhyMeetingSeatLayout getSeatLayout(Integer shId, Integer activityId) {
        return layoutMapper.selectByActivity(shId, activityId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long initLayout(XhyMeetingSeatLayout layout, Integer shId) {
        // 管理端只信任登录租户，请求体中的 shId 不参与定位
        layout.setShId(shId);
        requireActivity(layout.getActivityId(), shId);
        return initLayout(layout);
    }

    /**
     * 校验活动是否存在且未删除，避免仅凭活动 id 操作其他租户数据
     */
    private XhyActivity requireActivity(Integer activityId, Integer shId) {
        XhyActivity activity = activityMapper.selectByPrimaryKeyWithTenant(activityId, shId);
        AssertUtils.error(activity == null || Objects.equals(activity.getDeleted(), 1), "活动不存在！");
        return activity;
    }

    /**
     * 按座位 id + 登录租户校验座位，返回座位实体供调用方继续判断
     */
    private XhyMeetingSeat requireSeat(Long id, Integer shId) {
        XhyMeetingSeat seat = seatMapper.selectByPrimaryKeyWithTenant(id, shId);
        AssertUtils.error(seat == null || Boolean.TRUE.equals(seat.getDeleted()), "座位不存在");
        return seat;
    }

    /**
     * 初始化座位数据
     */
    private void initSeats(Integer shId, Integer activityId, Integer rowNum, Integer colNum) {
        List<XhyMeetingSeat> seats = new ArrayList<>();
        Date now = new Date();
        for (int row = 1; row <= rowNum; row++) {
            for (int col = 1; col <= colNum; col++) {
                XhyMeetingSeat seat = genMeetingSeat(shId, activityId, row, col, now);
                seats.add(seat);
            }
        }
        if (CollUtil.isNotEmpty(seats)) {
            seatMapper.batchInsertSelectiveWithoutGeneratedKeys(seats);
        }
    }

    /**
     * 扩容或缩容座位
     * 
     * @param shId 商会ID
     * @param activityId 活动ID
     * @param newRowNum 新行数
     * @param newColNum 新列数
     */
    private void expandOrShrinkSeats(Integer shId, Integer activityId, Integer newRowNum, Integer newColNum) {
        //清空超出范围的座位
        seatMapper.cleanOutRangeSeat(shId, activityId, newRowNum, newColNum);
        // 获取现有所有座位（直接查询数据库，不限制范围），建立映射避免重复插入
        List<XhyMeetingSeat> existingSeats = getExistingSeats(shId, activityId);
        Set<String> seatSet = new HashSet<>();
        for (XhyMeetingSeat seat : existingSeats) {
            String key = seat.getRowNum() + "_" + seat.getColNum();
            seatSet.add(key);
        }
        Date now = new Date();
        List<XhyMeetingSeat> addSeats = new ArrayList<>();
        // 遍历新布局范围内的所有座位（1到newRowNum行，1到newColNum列）
        // 只添加不存在的座位
        for (int row = 1; row <= newRowNum; row++) {
            for (int col = 1; col <= newColNum; col++) {
                String key = row + "_" + col;
                if (!seatSet.contains(key)) {
                    // 这个座位不存在，需要创建
                    XhyMeetingSeat addSeat = genMeetingSeat(shId, activityId, row, col, now);
                    addSeats.add(addSeat);
                }
            }
        }
        if (CollUtil.isNotEmpty(addSeats)) {
            seatMapper.batchInsertSelectiveWithoutGeneratedKeys(addSeats);
        }
    }

    private List<XhyMeetingSeat> getExistingSeats(Integer shId, Integer activityId) {
        ZPExample example = new ZPExample(XhyMeetingSeat.class);
        example.and().andEqualTo("activityId", activityId).andEqualTo("shId", shId).andEqualTo("deleted", false);
        return seatMapper.selectByExample(example);
    }

    private XhyMeetingSeat genMeetingSeat(Integer shId, Integer activityId, int row, int col, Date now) {
        XhyMeetingSeat seat = new XhyMeetingSeat();
        seat.setId(SequenceUtils.getLongSequence());
        seat.setShId(shId);
        seat.setActivityId(activityId);
        seat.setRowNum(row);
        seat.setColNum(col);
        seat.setDisabled(false);
        seat.setCreateTime(now);
        seat.setUpdateTime(now);
        seat.setDeleted(false);
        return seat;
    }

    @Override
    public XhyMeetingSeatLayout getLayout(Integer activityId, Integer shId) {
        return layoutMapper.selectByActivity(shId, activityId);
    }

    @Override
    public String formatMeetingSeatLabel(Integer shId, Integer activityId, XhyMeetingSeat seat) {
        if (seat == null || seat.getRowNum() == null || seat.getColNum() == null) {
            return null;
        }
        XhyMeetingSeatLayout layout = getLayout(activityId, shId);
        int totalCol = layout != null && layout.getColNum() != null ? layout.getColNum() : seat.getColNum();
        Integer colOrderType = layout != null && layout.getColOrderType() != null ? layout.getColOrderType() : MeetingSeatNoUtil.COL_ORDER_LEFT_TO_RIGHT;
        return MeetingSeatNoUtil.formatSeatLabel(seat.getRowNum(), seat.getColNum(), totalCol, colOrderType);
    }

    @Override
    public List<XhyMeetingSeat> getSeatList(Integer activityId, Integer shId) {
        XhyMeetingSeatLayout seatLayout = getSeatLayout(shId, activityId);
        if (seatLayout == null) {
            throw new BizException("请先配置会议排座行列");
        }
        List<XhyMeetingSeat> seatList = seatMapper.getSeatList(shId, activityId, seatLayout.getRowNum(), seatLayout.getColNum());
        activityTagService.setTagInfo(seatList);
        return seatList;
    }

    @Override
    public XhyMeetingSeat getSeat(Integer activityId, Integer shId, Integer rowNum, Integer colNum) {
        ZPExample example = new ZPExample(XhyMeetingSeat.class);
        example.and().andEqualTo("activityId", activityId).andEqualTo("shId", shId).andEqualTo("rowNum", rowNum).andEqualTo("colNum", colNum).andEqualTo("deleted", false);
        return seatMapper.selectByExampleLimitOne(example);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void assignSeat(Long seatId, Long actUserId) {
        XhyMeetingSeat targetSeat = getSeatById(seatId);
        AssertUtils.error(targetSeat == null, "座位不存在");
        AssertUtils.error(Boolean.TRUE.equals(targetSeat.getDisabled()), "该座位已禁止排座");
        bindUserToSeat(targetSeat, actUserId);
        maybeAdvanceAnchorAfterAssignAtAnchorPosition(targetSeat);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void assignSeat(Long seatId, Long actUserId, Integer shId) {
        XhyMeetingSeat seat = requireSeat(seatId, shId);
        // 报名人员也必须属于当前租户、当前活动，避免把其他协会的报名 id 排进本场座位
        XhySignUpUser activityUser = signUpUserMapper.selectByPrimaryKeyWithTenant(actUserId, shId);
        AssertUtils.error(activityUser == null || Objects.equals(activityUser.getDeleted(), 1) || !Objects.equals(activityUser.getActivityId(), seat.getActivityId()) || (!Objects.equals(activityUser.getRegistrationStatus(), 1) && !Objects.equals(activityUser.getRegistrationStatus(), 6)), "报名人员不存在");
        assignSeat(seatId, actUserId);
    }

    private void bindUserToSeat(XhyMeetingSeat targetSeat, Long actUserId) {
        ZPExample example = new ZPExample(XhyMeetingSeat.class);
        example.and().andEqualTo("activityId", targetSeat.getActivityId()).andEqualTo("shId", targetSeat.getShId()).andEqualTo("actUserId", actUserId).andNotEqualTo("id", targetSeat.getId()).andEqualTo("deleted", false);
        XhyMeetingSeat existingSeat = seatMapper.selectByExampleLimitOne(example);
        if (existingSeat != null) {
            clearSeat(existingSeat.getId());
        }
        targetSeat.setActUserId(actUserId);
        targetSeat.setUpdateTime(new Date());
        seatMapper.updateByPrimaryKeySelective(targetSeat);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void moveSeat(Long fromSeatId, Long toSeatId) {
        XhyMeetingSeat fromSeat = getSeatById(fromSeatId);
        AssertUtils.error(fromSeat == null, "源座位不存在");
        AssertUtils.error(fromSeat.getActUserId() == null, "源座位为空，无法移动");
        XhyMeetingSeat toSeat = getSeatById(toSeatId);
        AssertUtils.error(toSeat == null, "目标座位不存在");
        AssertUtils.error(toSeat.getActUserId() != null, "目标座位已被占用");
        AssertUtils.error(Boolean.TRUE.equals(toSeat.getDisabled()), "目标座位已禁止排座");
        // 移动座位
        toSeat.setActUserId(fromSeat.getActUserId());
        toSeat.setUpdateTime(new Date());
        seatMapper.updateByPrimaryKeySelective(toSeat);
        // 清空源座位
        clearSeat(fromSeat.getId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void moveSeat(Long fromSeatId, Long toSeatId, Integer shId) {
        XhyMeetingSeat fromSeat = requireSeat(fromSeatId, shId);
        XhyMeetingSeat toSeat = requireSeat(toSeatId, shId);
        AssertUtils.error(!Objects.equals(fromSeat.getActivityId(), toSeat.getActivityId()), "座位不属于同一活动");
        moveSeat(fromSeatId, toSeatId);
    }

    private XhyMeetingSeat getSeatById(Long fromSeatId) {
        return seatMapper.selectByPrimaryKey(fromSeatId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void swapSeat(Long fromSeatId, Long toSeatId) {
        XhyMeetingSeat seat1 = getSeatById(fromSeatId);
        AssertUtils.error(seat1 == null, "第一个座位不存在");
        AssertUtils.error(seat1.getActUserId() == null, "第一个座位为空，无法交换");
        XhyMeetingSeat seat2 = getSeatById(toSeatId);
        AssertUtils.error(seat2 == null, "第二个座位不存在");
        AssertUtils.error(seat2.getActUserId() == null, "第二个座位为空，无法交换");
        // 交换座位（使用临时变量）
        Long tempActUserId = seat1.getActUserId();
        seat1.setActUserId(seat2.getActUserId());
        seat1.setUpdateTime(new Date());
        seatMapper.updateByPrimaryKeySelective(seat1);
        seat2.setActUserId(tempActUserId);
        seat2.setUpdateTime(new Date());
        seatMapper.updateByPrimaryKeySelective(seat2);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void swapSeat(Long fromSeatId, Long toSeatId, Integer shId) {
        XhyMeetingSeat seat1 = requireSeat(fromSeatId, shId);
        XhyMeetingSeat seat2 = requireSeat(toSeatId, shId);
        AssertUtils.error(!Objects.equals(seat1.getActivityId(), seat2.getActivityId()), "座位不属于同一活动");
        swapSeat(fromSeatId, toSeatId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void clearSeat(Long id) {
        XhyMeetingSeat seat = seatMapper.selectByPrimaryKey(id);
        if (seat != null) {
            seat.setActUserId(null);
            seat.setUpdateTime(new Date());
            seatMapper.updateByPrimaryKey(seat);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void clearSeat(Long id, Integer shId) {
        requireSeat(id, shId);
        clearSeat(id);
    }

    @Override
    public Map<String, Object> getSeatStatistics(Integer activityId, Integer shId) {
        XhyMeetingSeatLayout layout = getLayout(activityId, shId);
        if (layout == null) {
            Map<String, Object> result = new HashMap<>();
            result.put("totalSeats", 0);
            result.put("arrangedSeats", 0);
            result.put("emptySeats", 0);
            return result;
        }
        ZPExample example = new ZPExample(XhyMeetingSeat.class);
        example.and().andEqualTo("activityId", activityId).andEqualTo("shId", shId).andIsNotNull("actUserId").andEqualTo("deleted", false);
        int arrangedSeats = seatMapper.selectCountByExample(example);
        Map<String, Object> result = new HashMap<>();
        result.put("totalSeats", layout.getTotalSeats());
        result.put("arrangedSeats", arrangedSeats);
        result.put("emptySeats", layout.getTotalSeats() - arrangedSeats);
        return result;
    }

    @Override
    public Object getCustomerList(Integer activityId, Integer shId, Integer page, Integer size, String username, Integer sortType, Integer sortFiled, Integer jobId) {
        if (StringUtils.isNotBlank(username)) {
            username = "%" + username + "%";
        }
        XhySignUpInfo signUpInfo = signUpInfoService.getSignUpInfoBySubjectIdAndShId(shId, activityId.longValue());
        PageHelper.startPage(page, size);
        List<ActivityBanquetCustomer> customers = seatMapper.getUserListForSeat(signUpInfo.getId(), shId, username, sortType, sortFiled, activityId, jobId);
        activityTagService.setTagInfo(customers);
        int count = ((int) PageInfo.of(customers).getTotal());
        HashMap<Object, Object> vo = Maps.newHashMap();
        vo.put("list", customers);
        vo.put("count", count);
        return vo;
    }

    @Override
    public List<ReceiptSendUserVO> getUsersToNotice(Integer activityId, Integer shId) {
        return seatMapper.getUsersToNotice(shId, activityId);
    }

    @Override
    public List<Long> getUserIdsToNotice(Integer activityId, Integer shId) {
        return seatMapper.getUserIdsToNotice(shId, activityId);
    }

    @Override
    public XhyMeetingSeat getSeatByActUserId(Long actUserId) {
        ZPExample example = new ZPExample(XhyMeetingSeat.class);
        example.and().andEqualTo("actUserId", actUserId).andEqualTo("deleted", 0);
        return seatMapper.selectByExampleLimitOne(example);
    }

    @Override
    public void clearSeatByActUserIds(List<Long> actUserIds) {
        if (CollUtil.isEmpty(actUserIds)) {
            return;
        }
        seatMapper.clearSeatByActUserIds(actUserIds);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void setSeatDisabled(Long id, Boolean disabled) {
        XhyMeetingSeat seat = getSeatById(id);
        AssertUtils.error(seat == null, "座位不存在");
        if (Boolean.TRUE.equals(disabled)) {
            AssertUtils.error(seat.getActUserId() != null, "该座位已有人员，无法禁止排座");
        } else {
            AssertUtils.error(!Boolean.TRUE.equals(seat.getDisabled()), "该座位未禁止排座");
        }
        seat.setDisabled(disabled);
        seat.setUpdateTime(new Date());
        seatMapper.updateByPrimaryKeySelective(seat);
        if (Boolean.TRUE.equals(disabled)) {
            XhyMeetingSeatLayout layout = layoutMapper.selectByActivityForUpdate(seat.getShId(), seat.getActivityId());
            if (isAnchorAt(layout, seat.getRowNum(), seat.getColNum())) {
                advanceAnchorAfterAssigned(layout, seat.getRowNum(), seat.getColNum());
            }
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void setSeatDisabled(Long id, Boolean disabled, Integer shId) {
        requireSeat(id, shId);
        setSeatDisabled(id, disabled);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void setCheckInAnchor(Integer shId, Integer activityId, Integer rowNum, Integer colNum) {
        XhyMeetingSeatLayout layout = getSeatLayout(shId, activityId);
        AssertUtils.error(layout == null, "请先配置会议排座行列");
        AssertUtils.error(rowNum == null || colNum == null, "锚点行列不能为空");
        AssertUtils.error(rowNum < 1 || rowNum > layout.getRowNum() || colNum < 1 || colNum > layout.getColNum(), "锚点超出布局范围");
        XhyMeetingSeat seat = getSeat(activityId, shId, rowNum, colNum);
        AssertUtils.error(seat == null, "座位不存在");
        AssertUtils.error(Boolean.TRUE.equals(seat.getDisabled()), "该座位已禁止排座，请选择其他空位");
        AssertUtils.error(seat.getActUserId() != null, "锚点必须为空位");
        layoutMapper.updateCheckInAnchorById(layout.getId(), rowNum, colNum);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void clearCheckInAnchor(Integer shId, Integer activityId) {
        XhyMeetingSeatLayout layout = getSeatLayout(shId, activityId);
        if (layout == null) {
            return;
        }
        layoutMapper.clearCheckInAnchorById(layout.getId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void autoAssignOnCheckIn(Integer shId, Integer activityId, Long actUserId) {
        XhyMeetingSeatLayout layout = layoutMapper.selectByActivityForUpdate(shId, activityId);
        if (!isAnchorSet(layout)) {
            return;
        }
        if (getSeatByActUserId(actUserId) != null) {
            return;
        }
        XhyMeetingSeat targetSeat = findFirstAvailableSeatFromAnchor(layout);
        if (targetSeat == null) {
            return;
        }
        bindUserToSeat(targetSeat, actUserId);
        advanceAnchorAfterAssigned(layout, targetSeat.getRowNum(), targetSeat.getColNum());
    }

    private boolean isAnchorSet(XhyMeetingSeatLayout layout) {
        return layout != null && layout.getAnchorRowNum() != null && layout.getAnchorColNum() != null;
    }

    private boolean isAnchorOutOfLayout(Integer anchorRow, Integer anchorCol, Integer rowNum, Integer colNum) {
        return anchorRow == null || anchorCol == null || rowNum == null || colNum == null || anchorRow < 1 || anchorCol < 1 || anchorRow > rowNum || anchorCol > colNum;
    }

    private boolean isAnchorAt(XhyMeetingSeatLayout layout, Integer rowNum, Integer colNum) {
        return isAnchorSet(layout) && Objects.equals(layout.getAnchorRowNum(), rowNum) && Objects.equals(layout.getAnchorColNum(), colNum);
    }

    private XhyMeetingSeat findFirstAvailableSeatFromAnchor(XhyMeetingSeatLayout layout) {
        return findFirstAvailableFromPosition(layout, layout.getAnchorRowNum(), layout.getAnchorColNum());
    }

    private XhyMeetingSeat findFirstAvailableFromPosition(XhyMeetingSeatLayout layout, int startRow, int startCol) {
        List<int[]> sequence = MeetingSeatNoUtil.buildSeatPositionSequence(startRow, startCol, layout.getRowNum(), layout.getColNum(), layout.getColOrderType());
        for (int[] pos : sequence) {
            XhyMeetingSeat seat = getSeat(layout.getActivityId(), layout.getShId(), pos[0], pos[1]);
            if (seat != null && seat.getActUserId() == null && !Boolean.TRUE.equals(seat.getDisabled())) {
                return seat;
            }
        }
        return null;
    }

    private void maybeAdvanceAnchorAfterAssignAtAnchorPosition(XhyMeetingSeat assignedSeat) {
        XhyMeetingSeatLayout layout = layoutMapper.selectByActivityForUpdate(assignedSeat.getShId(), assignedSeat.getActivityId());
        if (isAnchorAt(layout, assignedSeat.getRowNum(), assignedSeat.getColNum())) {
            advanceAnchorAfterAssigned(layout, assignedSeat.getRowNum(), assignedSeat.getColNum());
        }
    }

    private void advanceAnchorAfterAssigned(XhyMeetingSeatLayout layout, int assignedRow, int assignedCol) {
        int[] next = MeetingSeatNoUtil.nextSeatPositionInSequence(assignedRow, assignedCol, layout.getRowNum(), layout.getColNum(), layout.getColOrderType());
        if (next == null) {
            layoutMapper.clearCheckInAnchorById(layout.getId());
            return;
        }
        XhyMeetingSeat nextAvailable = findFirstAvailableFromPosition(layout, next[0], next[1]);
        if (nextAvailable == null) {
            layoutMapper.clearCheckInAnchorById(layout.getId());
        } else {
            layoutMapper.updateCheckInAnchorById(layout.getId(), nextAvailable.getRowNum(), nextAvailable.getColNum());
        }
    }

    @Override
    public String export(Integer activityId, Integer shId) {
        XhyMeetingSeatLayout layout = getLayout(activityId, shId);
        if (layout == null) {
            throw new BizException("请先配置会议排座行列");
        }
        XhyActivity activity = requireActivity(activityId, shId);
        List<XhyMeetingSeat> seatList = seatMapper.getSeatExportList(shId, activityId, layout.getRowNum(), layout.getColNum());
        activityTagService.setTagInfo(seatList);
        boolean hasAssignedSeat = seatList.stream().anyMatch(item -> item.getActUserId() != null);
        if (!hasAssignedSeat) {
            throw new BizException("当前会议尚未开始排座！");
        }
        Map<Integer, List<MeetingSeatExportData>> exportMap = new LinkedHashMap<>();
        for (XhyMeetingSeat seat : seatList) {
            if (seat.getActUserId() == null) {
                continue;
            }
            List<MeetingSeatExportData> rowData = exportMap.computeIfAbsent(seat.getRowNum(), key -> new ArrayList<>());
            MeetingSeatExportData data = new MeetingSeatExportData();
            data.setSeatNo(MeetingSeatNoUtil.formatSeatNoLabel(seat.getColNum(), layout.getColNum(), layout.getColOrderType()));
            data.setUsername(seat.getUsername());
            data.setActivityTag(seat.getActivityTag());
            data.setMobile(seat.getMobile());
            data.setCompanyName(seat.getCompanyName());
            data.setCompanyJob(seat.getCompanyJob());
            rowData.add(data);
        }
        ExcelWriter excelWriter = null;
        ByteArrayOutputStream bos = null;
        String url = null;
        try {
            bos = new ByteArrayOutputStream();
            excelWriter = EasyExcel.write(bos, MeetingSeatExportData.class).build();
            WriteSheet writeSheet = EasyExcel.writerSheet("会议排座").needHead(false).build();
            int tableNo = 0;
            for (Map.Entry<Integer, List<MeetingSeatExportData>> entry : exportMap.entrySet()) {
                Integer rowNum = entry.getKey();
                List<MeetingSeatExportData> exportData = entry.getValue();
                String desc = rowNum + "排 已排座：" + exportData.size() + "/" + layout.getColNum();
                WriteTable table = EasyExcel.writerTable(tableNo).needHead(true).head(buildExportHead(desc)).registerWriteHandler(new SimpleColumnWidthStyleStrategy(28)).relativeHeadRowIndex(tableNo == 0 ? 0 : 3).build();
                excelWriter.write(exportData, writeSheet, table);
                tableNo++;
            }
        } finally {
            if (excelWriter != null) {
                excelWriter.finish();
            }
            if (bos != null) {
                url = cosClientUtils.uploadFile(bos.toByteArray(), activity.getShId(), activity.getTitle(), CosFilePathEnum.EXCEL, FileSuffixEnum.XLSX);
                try {
                    bos.close();
                } catch (IOException e) {
                    log.error("close meeting seat export stream error", e);
                }
            }
        }
        return url;
    }

    private List<List<String>> buildExportHead(String desc) {
        String header = "座位,姓名,活动标签,手机号,单位名称,单位职务";
        List<List<String>> heads = new ArrayList<>();
        for (String item : header.split(",")) {
            heads.add(Arrays.asList(desc, item));
        }
        return heads;
    }
}
