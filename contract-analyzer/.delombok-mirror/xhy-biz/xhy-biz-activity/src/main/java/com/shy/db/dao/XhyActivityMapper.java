package com.shy.db.dao;

import com.shy.db.bo.ActivityRegisterCountBo;
import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.dto.ActivityStatisticsDto;
import com.shy.db.entity.XhyActivity;
import com.shy.db.vo.ActivityFeeCountVo;
import com.shy.db.vo.ZpMyActivityList;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.Date;
import java.util.List;

@Mapper
public interface XhyActivityMapper extends CustomerMapper<XhyActivity> {

    List<ZpMyActivityList> getMyActivityList(@Param("shId") Integer shId, @Param("userId") Long userId);

    List<ActivityRegisterCountBo> getActivityRegisterCount(@Param("shId") int shId, @Param("suIds") List<Long> suIds);

    void cleanTime(@Param("id") Integer id, @Param("activityStartTime") Date activityStartTime, @Param("activityEndTime") Date activityEndTime);

    List<XhyActivity> getByClassificationId(@Param("shId") Integer shId, @Param("classificationId") Integer classificationId);

    int getNotOverActivityCount(@Param("shId") Integer shId);

    List<XhyActivity> getNotOverActivity(@Param("shId") Integer shId, @Param("categorySns") List<String> categorySns,
                                         @Param("title") String title, @Param("branchId") Integer branchId);

    List<XhyActivity> selectWxListByCategorySn(@Param("shId") Integer shId, @Param("categorySns") List<String> categorySns,
                                               @Param("branchId") Integer branchId, @Param("title") String title);

    List<XhyActivity> selectHomeSlideByCategorySn(@Param("shId") Integer shId, @Param("categorySn") Integer categorySn);

    void cleanAlbumId(@Param("shId") int shId, @Param("albumId") int albumId);

    /**
     * 显式空串清空配图，不受 selective 的空字符串过滤配置影响。
     */
    void cleanThumbImg(@Param("id") Integer id, @Param("shId") Integer shId);

    /**
     * 清空活动关联的服务窗口id
     * @param id 活动id
     * @apiNote updateByPrimaryKeySelective 不会更新 null 字段，故当前端清空下拉时需显式清空
     */
    void cleanMemberServiceId(@Param("id") Integer id);

    /**
     * 清空活动服务窗口按钮自定义文字
     * @param id 活动id
     * @apiNote updateByPrimaryKeySelective 不会更新 null 字段，故当前端清空输入时需显式清空
     */
    void cleanMemberServiceBtnText(@Param("id") Integer id);

    /**
     * 清空活动介绍
     * @param id 活动id
     * @apiNote updateByPrimaryKeySelective 不会更新 null 字段，故当前端清空富文本时需显式清空
     */
    void cleanArticle(@Param("id") Integer id);

    /**
     * 清空报名须知
     * @param id 活动id
     * @apiNote updateByPrimaryKeySelective 不会更新空字符串，故当前端清空报名须知时需显式清空
     */
    void cleanNote(@Param("id") Integer id);

    /**
     * 清空参与对象
     * @param id 活动id
     * @apiNote updateByPrimaryKeySelective 不会更新空字符串/null，故当前端清空参与对象时需显式清空
     */
    void cleanParticipants(@Param("id") Integer id);

    /**
     * 清空活动主持人
     * @param id 活动id
     * @apiNote updateByPrimaryKeySelective 不会更新 null 字段，故当前端清空主持人时需显式清空
     */
    void cleanHostUserId(@Param("id") Integer id);

    /**
     * 清空关联问卷/考试
     * @param id 活动id
     * @apiNote updateByPrimaryKeySelective 不会更新 null 字段，故当前端清空关联时需显式清空
     */
    void cleanRelateId(@Param("id") Integer id);

    /**
     * 清空活动管理人列表
     * @param id 活动id
     * @apiNote updateByPrimaryKeySelective 不会更新 null/空集合，故当前端清空管理人时需显式清空
     */
    void cleanAdminUserList(@Param("id") Integer id);

    /**
     * 查询活动列表
     *
     * @param shId          商会id
     * @param branchId      分会id
     * @param allowDonate   是否允许
     * @param title         活动标题
     * @param activityType  活动类型
     * @param publishStatus 发布状态
     * @param classificationId    栏目
     * @param isAdmin 管理员级别
     * @param userId       管理员id
     * @param startTime 活动开始时间范围
     * @param endTime 活动开始时间范围
     * @param isStartTimeNull 开始时间是否为空
     */
    List<XhyActivity> getList(@Param("shId") Integer shId,
                              @Param("branchId") Integer branchId,
                              @Param("allowDonate") Boolean allowDonate,
                              @Param("title") String title,
                              @Param("activityType") Integer activityType,
                              @Param("publishStatus") Integer publishStatus,
                              @Param("classificationId") Integer classificationId,
                              @Param("isAdmin") Integer isAdmin,
                              @Param("userId") Long userId,
                              @Param("startTime") Date startTime,
                              @Param("endTime") Date endTime,
                              @Param("isStartTimeNull") Boolean isStartTimeNull,
                              @Param("status") Integer status,
                              @Param("myActivity") Boolean myActivity);

    void cleanPhotoTime(@Param("activityId") Integer activityId, @Param("photoStartTime") Date photoStartTime, @Param("photoEndTime") Date photoEndTime);

    void updateSignUpCardConfig(@Param("activityId") Integer activityId, @Param("signUpCardConfig") String signUpCardConfig);

    /**
     * 获取活动和报名信息
     */
    List<ActivityStatisticsDto> selectActivityAndSignUp(@Param("shId") Integer shId, @Param("tagRegexp") String tagRegexp);

    /**
     * 根据shId获取标签
     */
    List<String> getTagsByShId(@Param("shId") Integer shId);

    /**
     * 活动报名缴费统计（按分会/职务分组，原 TkPayNotifyMapper#statActivityFeeCount 上提至 activity 域）
     */
    List<ActivityFeeCountVo> statActivityFeeCount(@Param("shId") Integer shId, @Param("activityId") Long activityId);
}
