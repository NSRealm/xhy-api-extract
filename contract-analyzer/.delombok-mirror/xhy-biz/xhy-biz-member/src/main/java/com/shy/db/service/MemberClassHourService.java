package com.shy.db.service;

import com.shy.db.entity.XhyMemberClassHour;
import com.shy.db.spi.cert.CertClassHourApplyBo;
import com.shy.db.vo.ClassHourDeleteVo;
import com.shy.db.vo.WxClassHourVo;
import com.shy.db.spi.cert.CertClassHourRecordBo;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public interface MemberClassHourService {

    Map<String, Object> getClassHourListByShId(Integer shId, Integer page, Integer limit,
                                               String keyword, Integer classHourYear, Integer branchId);

    /**
     * 学时明细：year 语义为学时年度（课程归属年度），空=全部。
     */
    Map<String, Object> getClassHourDetail(Integer shId, Long memberId, Long userId, Integer page, Integer limit,
                                           Integer classHourYear, String keyword);

    /**
     * 按可信协会新增学时，并校验目标用户或会员的租户归属。
     */
    void addClassHour(Integer shId, XhyMemberClassHour record);

    /**
     * 仅删除指定协会下未删除的学时记录。
     */
    void deleteClassHour(Integer shId, List<ClassHourDeleteVo> list);

    /**
     * 仅修改指定协会下未删除记录的事项内容（保持原语义，不扩张为改类型/年度）。
     */
    void updateContent(Integer shId, Long id, String content);

    /**
     * 编辑学时事项/学时类型/学时年度；已被证书占用的学时不允许改类型与年度（条件更新兜底并发）。
     */
    void updateClassHour(Integer shId, Long id, String content, Integer classHourType, Integer classHourYear);

    Map<String, Object> excelImport(Integer shId, MultipartFile file) throws IOException;

    String excelExport(Integer shId, Integer classHourYear, String keyword);

    void batchInsertClassHour(List<XhyMemberClassHour> records);

    Map<String, Long> matchMemberIdByCompanyNames(Integer shId, List<String> companyNames);

    /**
     * 在线视频学习完成授予学时（按 shId+userId+sourceType+sourceId+courseId 去重）。
     * 学时类型/年度由调用方按「学员报名课程」快照传入，此处只落流水，不回查课程。
     *
     * @param memberId 可空；空时按 userId 尝试解析当前会员
     */
    void grantFromVideo(Integer shId, Long userId, Long memberId, Long videoId, String content, BigDecimal classHours,
                        Integer classHourType, Integer classHourYear, Long courseId);

    /**
     * 把历史在线课堂学时（course_id 为空）归位到课时所属课程：只在「报名课程 == 课时所属课程」时调用，
     * 引用课程下这些空白行属于内容源课程，不能归位。归位后判重与换人才认这条流水。
     */
    void attachLegacyOnlineClassHours(Integer shId, Long userId, Long courseId, List<Long> sourceIds);

    /**
     * 培训换人时转移本课程在线课堂学时；已用于证书时禁止换人，重复流水保留新用户记录。
     * courseId 为报名课程 id，模型 2 下同一课时可在多门课下各有一条流水，必须限定课程。
     */
    void updateTrainingClassHoursOwner(Integer shId, Long oldUserId, Long newUserId, Long courseId,
                                       List<Long> classroomIds);

    /**
     * 小程序：我的学时列表，支持按学时类型/学时年度筛选，并返回联动的年度选项。
     */
    Map<String, Object> getWxClassHourList(Integer shId, Long userId, Integer page, Integer limit,
                                           Long resubmitMemberCertId, Integer classHourType, Integer classHourYear);

    /**
     * 用户可用学时合计（member_cert_id 为空）。
     */
    BigDecimal getSumByUserIdAll(Integer shId, Long userId);

    void bindClassHoursForCert(Integer shId, Long userId, Long mcId, List<Long> classHourIds,
                               Integer classHourType, Integer classHourYear);

    /**
     * 证书删除时批量释放占用的学时。
     * 必须带 shId：写条件少了它会退化成全表扫描并锁住整表，阻塞学时写入。
     */
    void releaseClassHoursForCert(Integer shId, List<Long> mcIds);

    void confirmClassHoursForCert(Long mcId);

    /**
     * 按证书实例查询关联学时明细，必须带 shId 才能命中 (sh_id, member_cert_id) 索引。
     */
    List<CertClassHourRecordBo> getClassHourRecordsByMcId(Integer shId, Long mcId);

    /**
     * 证书申请前一次性解析所选学时：校验归属、继续教育、同一年度且非空，并汇总学时。
     * 占用前的校验与后续写证书字段复用同一结果，避免重复查库、避免各写一套校验。
     */
    CertClassHourApplyBo resolveApplyClassHours(Integer shId, Long userId, List<Long> classHourIds,
                                                Long allowOccupiedMcId);
    void stashWxApplyClassHourIds(Integer shId, Long userId, List<String> classHourIds);

    /**
     * 小程序：读取并清除暂存的学时 id。
     */
    List<String> consumeWxApplyClassHourIds(Integer shId, Long userId);

    /**
     * 学时累计证书申请配置。
     */
    Map<String, Object> getWxApplyConfig(Integer shId);
}
