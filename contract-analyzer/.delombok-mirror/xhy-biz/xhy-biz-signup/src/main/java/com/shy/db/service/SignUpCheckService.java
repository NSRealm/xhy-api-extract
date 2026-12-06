package com.shy.db.service;

import com.shy.db.entity.XhyCheckRecord;
import com.shy.db.entity.XhySignUpUser;
import com.shy.db.vo.ActivityUserVo;

import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 报名签到子服务：签到/签退记录读写与统计（XhyCheckRecord 相关）。
 * 从 SignUpUserService 拆出，暂留 signup 域。
 */
public interface SignUpCheckService {

    /**
     * 查询报名人的签到记录。
     *
     * @param checkType 0/null 全部（签到+签退+打卡）；1 签到+打卡（后台历史记录弹窗口径）；2 签退；3 仅打卡
     */
    List<XhyCheckRecord> checkRecord(Long signUserId, Integer shId, Integer checkType);

    int getCheckCount(Integer shId, Long suId, Boolean isMember);

    int getCheckOutCount(Integer shId, Long suId, Boolean isMember);

    List<ActivityUserVo> getCheckUserList(Integer shId, Long suId, Date checkTime);

    List<Long> selectCheckUserIdList(Integer shId, Long suId, boolean isMember);

    int getCheckCompanyCount(Integer shId, Long suId);

    void updateLastCheckTime(Long id, Date checkTime);

    Map<Long, List<XhyCheckRecord>> getCheckRecordBySignUserIds(List<Long> signUserIds);

    /**
     * 查询存在签到记录（签到/签退/打卡任一）的报名人 id 集合，供列表批量判断是否展示历史记录入口。
     *
     * @param signUserIds 报名人 id 集合
     */
    Set<Long> getHasCheckRecordSignUserIds(List<Long> signUserIds);

    void addCheckRecord(XhySignUpUser signUpUser, int checkType);

    /**
     * 新增打卡记录（type=3）：扫码即记、允许重复，每次调用新增一条，不改报名记录的签到状态。
     *
     * @param signUpUser 报名人记录（取 shId/signUserId）
     * @return 打卡记录时间
     */
    Date addCheckInRecord(XhySignUpUser signUpUser);

    void batchInsertCheckRecord(List<XhySignUpUser> signUpUsers);
}
