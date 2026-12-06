package com.shy.db.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.shy.common.util.SequenceUtils;
import com.shy.db.dao.XhyCheckRecordMapper;
import com.shy.db.dao.XhySignUpUserMapper;
import com.shy.db.entity.XhyCheckRecord;
import com.shy.db.entity.XhySignUpUser;
import com.shy.db.enums.CheckRecordTypeEnum;
import com.shy.db.service.SignUpCheckService;
import com.shy.db.util.ZPExample;
import com.shy.db.vo.ActivityUserVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 报名签到子服务实现（自 SignUpUserServiceImpl 拆出）。
 */
@Service
public class SignUpCheckServiceImpl implements SignUpCheckService {

    @Autowired
    private XhyCheckRecordMapper checkRecordMapper;
    @Autowired
    private XhySignUpUserMapper signUpUserMapper;

    @Override
    public List<XhyCheckRecord> checkRecord(Long signUserId, Integer shId, Integer checkType) {
        ZPExample example = new ZPExample(XhyCheckRecord.class);
        // checkType：0 或 null 表示全部（签到+签退+打卡）；1 签到+打卡（后台历史记录）；2 签退；3 仅打卡
        if (checkType == null || checkType == 0) {
            example.and().andEqualTo("shId", shId).andEqualTo("signUserId", signUserId)
                    .andIn("type", Arrays.asList(CheckRecordTypeEnum.SIGN.getType(),
                            CheckRecordTypeEnum.SIGN_OUT.getType(), CheckRecordTypeEnum.CHECK_IN.getType()))
                    .andEqualTo("deleted", 0);
        } else if (checkType == 1) {
            // 签到与打卡都并入「历史签到记录」，签退单独查看
            example.and().andEqualTo("shId", shId).andEqualTo("signUserId", signUserId)
                    .andIn("type", Arrays.asList(CheckRecordTypeEnum.SIGN.getType(),
                            CheckRecordTypeEnum.CHECK_IN.getType()))
                    .andEqualTo("deleted", 0);
        } else {
            example.and().andEqualTo("shId", shId).andEqualTo("signUserId", signUserId)
                    .andEqualTo("type", checkType)
                    .andEqualTo("deleted", 0);
        }
        example.setOrderByClause("create_time desc");
        return checkRecordMapper.selectByExample(example);
    }

    @Override
    public int getCheckCount(Integer shId, Long suId, Boolean isMember) {
        return signUpUserMapper.findCheckedUserNum(isMember, suId, shId);
    }

    /**
     * 查询主体 签退人数
     */
    @Override
    public int getCheckOutCount(Integer shId, Long suId, Boolean isMember) {
        return signUpUserMapper.findCheckOutUserNum(isMember, suId, shId);
    }

    @Override
    public List<ActivityUserVo> getCheckUserList(Integer shId, Long suId, Date checkTime) {
        return signUpUserMapper.getCheckUserList(shId, suId, checkTime);
    }

    @Override
    public List<Long> selectCheckUserIdList(Integer shId, Long suId, boolean isMember) {
        return signUpUserMapper.selectCheckUserIdList(shId, suId, isMember);
    }

    @Override
    public int getCheckCompanyCount(Integer shId, Long suId) {
        return signUpUserMapper.getCheckCompanyCount(shId, suId);
    }

    @Override
    public void updateLastCheckTime(Long id, Date checkTime) {
        XhyCheckRecord lastCheckRecord = getLastCheckRecord(id);
        if (lastCheckRecord != null) {
            lastCheckRecord.setCreateTime(checkTime);
            lastCheckRecord.setUpdateTime(new Date());
            checkRecordMapper.updateByPrimaryKeySelective(lastCheckRecord);
        }
    }

    @Override
    public Map<Long, List<XhyCheckRecord>> getCheckRecordBySignUserIds(List<Long> signUserIds) {
        ZPExample example = new ZPExample(XhyCheckRecord.class);
        example.and().andIn("signUserId", signUserIds);
        return checkRecordMapper.selectByExample(example).stream().collect(Collectors.groupingBy(XhyCheckRecord::getSignUserId));
    }

    @Override
    public Set<Long> getHasCheckRecordSignUserIds(List<Long> signUserIds) {
        if (CollUtil.isEmpty(signUserIds)) {
            return new HashSet<>(0);
        }
        // 只取 id + signUserId，一次 IN 查询判存在，避免列表逐行回查
        ZPExample example = new ZPExample(XhyCheckRecord.class);
        example.and().andIn("signUserId", signUserIds);
        example.selectProperties("id", "signUserId");
        return checkRecordMapper.selectByExample(example).stream()
                .map(XhyCheckRecord::getSignUserId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
    }

    @Override
    public void addCheckRecord(XhySignUpUser signUpUser, int checkType) {
        XhyCheckRecord checkRecord = new XhyCheckRecord();
        checkRecord.setCreateTime(new Date());
        checkRecord.setUpdateTime(new Date());
        checkRecord.setType(checkType);
        checkRecord.setId(SequenceUtils.getLongSequence());
        checkRecord.setShId(signUpUser.getShId());
        checkRecord.setSignUserId(signUpUser.getId());
        checkRecordMapper.insertSelective(checkRecord);
    }

    @Override
    public Date addCheckInRecord(XhySignUpUser signUpUser) {
        // 打卡允许重复：不做去重/幂等，每次调用新增一条 type=3 记录作为一次到场凭据
        Date checkInTime = new Date();
        XhyCheckRecord checkRecord = new XhyCheckRecord();
        checkRecord.setCreateTime(checkInTime);
        checkRecord.setUpdateTime(checkInTime);
        checkRecord.setType(CheckRecordTypeEnum.CHECK_IN.getType());
        checkRecord.setId(SequenceUtils.getLongSequence());
        checkRecord.setShId(signUpUser.getShId());
        checkRecord.setSignUserId(signUpUser.getId());
        checkRecordMapper.insertSelective(checkRecord);
        return checkInTime;
    }

    @Override
    public void batchInsertCheckRecord(List<XhySignUpUser> signUpUsers) {
        List<XhyCheckRecord> checkRecordList = signUpUsers.stream().map(e -> {
            XhyCheckRecord checkRecord = new XhyCheckRecord();
            checkRecord.setCreateTime(new Date());
            checkRecord.setUpdateTime(new Date());
            checkRecord.setId(SequenceUtils.getLongSequence());
            checkRecord.setShId(e.getShId());
            checkRecord.setSignUserId(e.getId());
            return checkRecord;
        }).collect(Collectors.toList());
        checkRecordMapper.batchInsertSelectiveWithoutGeneratedKeys(checkRecordList);
    }

    private XhyCheckRecord getLastCheckRecord(Long id) {
        ZPExample example = new ZPExample(XhyCheckRecord.class);
        example.and().andEqualTo("signUserId", id).andEqualTo("deleted", 0)
                .andEqualTo("type", CheckRecordTypeEnum.SIGN.getType());
        example.setOrderByClause("create_time desc");
        return checkRecordMapper.selectByExampleLimitOne(example);
    }
}
