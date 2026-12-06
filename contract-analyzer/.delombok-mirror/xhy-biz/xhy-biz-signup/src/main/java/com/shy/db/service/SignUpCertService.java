package com.shy.db.service;

import com.shy.db.bo.BatchCreateCertBo;
import com.shy.db.dto.CertWithFields;
import com.shy.db.entity.XhySignUpInfo;
import com.shy.db.entity.XhySignUpUser;
import com.shy.db.entity.ZpMemberCert;
import com.shy.db.spi.order.ShipAddressCmd;

import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 报名证书子服务：报名数据支撑证书生成/申领/颁发。
 * 从 SignUpUserService 拆出。
 */
public interface SignUpCertService {

    void applyCert(ShipAddressCmd shipAddress, Long userId);

    Map<String, Object> batchCreateCert(Integer shId, Long subjectId, List<Long> signUserIds, Integer signType, Long examinationId);

    void addToCertAward(XhySignUpInfo signUpInfo, XhySignUpUser signUpUser);

    /**
     * 将报名人放入自动发证候选；存在事务时在提交后写入 Redis。
     */
    void enqueueCertAward(Long signUpUserId);

    /**
     * 按报名配置和报名人的当前状态筛选仍可发证的人员。
     */
    List<XhySignUpUser> filterAwardEligibleUsers(XhySignUpInfo signUpInfo, List<XhySignUpUser> signUpUsers);

    /**
     * 走写库加载自动发证候选报名人，避免从库复制延迟导致定时任务误删待发证记录。
     */
    List<XhySignUpUser> loadSignUpUsersForCertAward(List<Long> signUserIds);

    /**
     * 走写库加载自动发证候选关联的报名配置，避免读取到刚保存前的旧发证条件。
     */
    Map<Long, XhySignUpInfo> loadSignUpInfosForCertAward(List<Long> suIds);

    /**
     * 在同一写事务内生成证书并回写报名人 mc_id，避免建证成功但绑定失败导致下轮重复建证。
     */
    List<ZpMemberCert> createCertAndBindSignUsers(Integer shId, Integer certId, List<BatchCreateCertBo> certBoList);

    /**
     * 走写库读取表单/用户/单位并组装待发证列表；单条异常或缺失记录写入 failedSignUserIds 交由调用方重试，不阻断同组其他人。
     */
    List<BatchCreateCertBo> buildAutoAwardCertBos(XhySignUpInfo signUpInfo,
                                                  List<XhySignUpUser> signUpUsers,
                                                  Set<Long> failedSignUserIds);

    void fillPackageFieldAnswersForCert(Integer certId, List<BatchCreateCertBo> certBoList);

    /**
     * 独立考试、培训课程考试发证前回填考试完成时间、考试分数。模板上没有这两个字段时不写。
     */
    void fillExamResultFieldsForCert(Integer shId, Integer certId, List<BatchCreateCertBo> certBoList);

    void fillSignUpSnapshotFieldsForCert(List<BatchCreateCertBo> certBoList);

    CertWithFields permitListWithSignInfo(Integer certId, Long signUserId, Integer shId);
}
