package com.shy.db.service;

import cn.hutool.core.date.DateTime;
import com.shy.common.auth.entity.XhyPrincipal;
import com.shy.common.bo.ButtonStatusBo;
import com.shy.common.bo.GuideBo;
import com.shy.common.vo.SearchResultVO;
import com.shy.db.bo.ActivityAgentListBo;
import com.shy.db.dto.ActivityBatchManageDto;
import com.shy.db.dto.ActivityStatisticsDto;
import com.shy.db.entity.*;
import com.shy.db.spi.order.OrderTitleService;
import com.shy.db.vo.ActivityDetailVo;
import com.shy.db.vo.ActivityListItemVo;
import com.shy.db.vo.ActivitySimpleDetailVo;
import com.shy.db.vo.PageRespVo;
import com.shy.db.vo.PcActivityTagVo;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import java.io.IOException;
import java.util.Collection;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2020/8/7
 */
public interface ActivityService extends OrderTitleService {

    Map<String, Object> getList(int shId, Integer branchId, Boolean allowDonate, String title, Integer publishStatus,
                                int page, int rows, Integer classificationId, Integer type, String year, Integer status, XhyPrincipal principal,
                                Boolean myActivity);

    XhyActivity getDetail(Integer id, Integer shId);

    /**
     * 双轨详情（新版接口专用）：activity 不含报名 Transient，signUpInfo 独立返回。
     * 供 Admin、MMS、PcWeb、开放接口及新版 mina（≥5.5.0）使用。
     */
    ActivityDetailVo getDetailVo(Integer id, Integer shId);

    /**
     * 小程序活动详情（双轨 VO + 支付/报名用户态字段写入 activity）。
     * 活动未发布或已删除时抛出 {@code ValidateException(456)}。
     */
    ActivityDetailVo getWxActivityDetailVo(Integer id, Integer shId, Long userId, String minaVersion);

    /**
     * 小程序简易活动详情（仅免责声明等轻量字段，不加载报名/票种等重数据）。
     */
    ActivitySimpleDetailVo getWxActivitySimpleDetailVo(Integer id, Integer shId);

    /**
     * 将活动列表转为双轨 {@link ActivityListItemVo}（activity 不含报名 Transient，signUpInfo 独立）。
     */
    List<ActivityListItemVo> buildActivityListItemVos(List<XhyActivity> activities);

    Map<String, Object> getListByCategorySnV3(Integer shId, Integer categorySn, Integer roleCode, Integer page,
                                                Integer limit, Integer branchId);

    List<ActivityListItemVo> hotListV3(Integer shId);

    Map<String, Object> getTopLatestActivityV3(Integer shId, Integer page, Integer limit);

    List<ActivityListItemVo> partyActivityV3(Integer shId, Integer page, Integer size);

    int delete(Integer id, Integer shId);

    int publish(Integer id, Integer shId);

    int notPublish(Integer id, Integer shId);

    int cancel(Integer id, Integer shId);

    int notCancel(Integer id, Integer shId);

    int addActivityWithAgenda(XhyActivity activity, Integer oldId);

    Map<String, Object> update(XhyActivity activity);

    void batchUpdateManage(ActivityBatchManageDto dto);

    List<XhyClassification> getClassification(Integer shId, Integer branchId);

    XhyActivity findById(Integer activityId);

    void updateLiveImg(Integer activityId, Integer shId, String liveImg);

    List<GuideBo> getByCategorySnForHomeSlide(Integer shId, Integer categorySn);

    Map<String, Object> getListByCategorySn(Integer shId, Integer categorySn, Integer roleCode, Integer page, Integer limit, Integer branchId);

    List<XhyActivity> getTitles(Integer shId);

    void online(Integer activityId, Integer shId, Integer online);

    void updatePhotoTime(Integer activityId, Integer shId, Date photoStartTime, Date photoEndTime, String liveImg);

    List<XhyActivity> partyActivity(Integer shId, Integer page, Integer size);

    int getNotOverActivityCount(Integer shId, Integer roleCode);

    List<Integer> getNoAccessActivity(List<Integer> activityIds);

    List<XhySignUpFee> getFeeList(Integer activityId, Integer shId);

    List<XhyActivity> getByIds(List<Integer> activityIds);

    void onTop(Integer id, Integer shId, Boolean onTop);

    XhyActivity getHomeActivity(Integer shId);

    void onHot(Integer id, Integer shId, Boolean onHot);

    List<XhyActivity> hotList(Integer shId);

    Map<String, Object> getTopLatestActivity(Integer shId, Integer page, Integer limit);

    ZpActivityJump getJumpInfo(XhySignUpUser activityUser);

    ZpActivityJump getExistJumpSetting(Integer shId, Integer activityId);

    ZpActivityLive getLiveByActivityId(Integer id);

    List<XhySignUpGroup> getGroupList(Long suId);

    List<XhySignUpGroup> getGroupList(Long suId, Integer shId);

    void createGroup(XhySignUpGroup group);

    void updateGroup(XhySignUpGroup group);

    void deleteGroup(Long groupId, Integer shId);

    List<Long> getGroupByIdCard(String idCard, Long suId);

    List<SearchResultVO> searchTitle(Integer shId, String keyword);

    Map<String, Object> importRaceResults(Integer activityId, Integer shId, MultipartFile file, Boolean cover) throws IOException;

    int importRaceResultsData(String importKey, Integer shId);

    /**
     * 官网活动列表（PC 端）。
     *
     * @param title 活动名称关键词，选填；为 null/空 时不过滤（官网旧页不传，保持原行为）
     */
    Map<String, Object> getListByCategorySnToPc(Integer mappingShId, String categorySn, String title, Integer branchId, Integer page, Integer size);

    /**
     * 官网活动类型行（活动分类）。
     * <p>返回启用中的活动分类精简 VO，供官网活动列表页的类型行使用。</p>
     */
    List<PcActivityTagVo> getPcActivityTags(Integer shId);

    /**
     * 查询 活动审核记录
     *
     * @param shId        商会id
     * @param auditStatus 审核状态 null: 全部 -1:已驳回 0:待审核 1:已发布
     * @param page        页码
     * @param size        页面大小
     */
    Map<String, Object> getAuditList(Integer shId, Integer auditStatus, Integer page, Integer size);

    /**
     * 审核活动
     *
     * @param activityId   活动id
     * @param auditStatus  审核状态
     * @param rejectReason 拒绝理由
     */
    void auditActivity(int activityId, Integer shId, Integer auditStatus, String rejectReason);

    List<XhyActivity> getByStartTime(Integer shId, DateTime startTime, DateTime endTime);

    void cleanAlbumId(int shId, int albumId);

    XhyActivityPrinterSetting getPrinterSetting(Integer shId, Integer activityId);

    void savePrinterSetting(XhyActivityPrinterSetting printerSetting);

    XhyActivity getById(Integer activityId);

    XhyActivity getByIdAndShId(Integer activityId, Integer shId);

    String getThirdAuthToken(HttpServletRequest request);

    /**
     * 获取简易活动详情
     *
     * @param activityId 活动id
     * @param shId       商会id
     * @return 活动详情
     */
    XhyActivity getSimpleActivityDetail(Integer activityId, Integer shId);

    /**
     * 活动现场收款页所需的活动信息：活动名、起止时间、是否可付及不可付原因
     * <p>活动删除后旧收款码仍可能被扫，因此"是否可付"只在服务端判定。</p>
     *
     * @param shId       协会 id
     * @param activityId 活动 id
     */
    Map<String, Object> getCollectPayInfo(Integer shId, Integer activityId);

    /**
     * MMS 活动列表（双轨 VO：list 为 {@link ActivityListItemVo}）。
     */
    Map<String, Object> getMmsListByCategorySn(Integer shId, Long userId, Integer categorySn, Integer roleCode, Integer page, Integer limit, Integer branchId);

    /**
     * MMS 活动详情（双轨 VO + 报名小程序码）。MMS 无老版本兼容，不返回扁平 activity。
     */
    ActivityDetailVo getMmsActivityDetailVo(Integer shId, Integer id);

    /**
     * 官网活动详情（双轨 VO + 报名小程序码）。PcWeb 无老版本兼容。
     * 活动不存在或未公开时返回 null。
     */
    ActivityDetailVo getPcWebActivityDetailVo(Integer mappingShId, Integer id);

    Boolean canHandSign(Integer shId, Integer activityId, Long userId);

    void updateVoteGroup(Integer shId, Integer activityId, Long groupId);

    List<ZpVote> getVoteInfo(Integer shId, Integer activityId);

    String getVoteCode(Integer shId, Integer activityId);

    void updateSignUpCardConfig(Integer activityId, Integer shId, String signUpCardConfig);

    /**
     * 活动统计
     * @param shId 协会id
     * @param tagName 标签名称
     */
    PageRespVo<ActivityStatisticsDto> activityStatistics(@RequestParam Integer shId,
                                                         @RequestParam(required = false) String tagName,
                                                         @RequestParam(defaultValue = "1") Integer pageNum,
                                                         @RequestParam(defaultValue = "10") Integer pageSize);

    /**
     * 活动统计导出
     * @param shId 协会id
     * @param tagName 标签名称
     * @return cosUrl
     */
    String activityStatExport(@RequestParam Integer shId,
                              @RequestParam(required = false) String tagName);

    ButtonStatusBo buttonStatus(Integer shId, Long suId, Long userId, Boolean checkCode, String minaVersion);

    /**
     * 根据shId获取标签
     * @param shId
     * @return
     */
    List<String> getTagsByShId(Integer shId);

    /**
     * 根据shId和voteGroup获取活动
     * @param shId 商会ID
     * @param voteGroup 表决分组ID（voteClassification）
     * @return 关联到该表决分组的活动对象，若无则返回null
     */
    XhyActivity getByVoteGroup(Integer shId, Long voteGroup);

    /**
     * 按表决分组 id 批量取关联的活动（Live 现场表决的绑定关系 `vote_classification`）。
     * <p>供"哪些分组已被 Live 使用"这类批量判断，避免按分组循环查库。</p>
     */
    List<XhyActivity> getByVoteGroups(Integer shId, Collection<Long> voteGroupIds);

    /**
     * 获取是否必选附加费用配置
     *
     * @param shId
     * @param activityId 活动id
     * @return 是否必选附加费用
     */
    Boolean getAddFeeRequiredConfig(Integer shId, Long activityId);

    /**
     * 会员参与活动次数统计导出
     * @param shId 协会id
     * @param year 年份
     * @return
     */
    String memberActivityStatExport(Integer shId, Integer year);

    List<XhyActivity> getActivityList(Integer shId, Date startTime, Date endTime);

    /**
     * 批量导出数据 不带压缩包 直接将数据导出到目标路径
     */
    void activityExportWithNoZip(Integer shId, Date startTime, Date endTime, Long taskId, String saveKey);

    void copyActivity(Integer activityId, Integer shId);

    /**
     * AI 查询活动列表（open/agent/activity 专用）：候选在 DB 层按 limit 截取，并返回命中总数。
     * <p>
     * 候选数 ≠ 命中数：智能体靠 total 才能如实说明"共 N 个、已列出前 M 个"。
     */
    ActivityAgentListBo getActivityListForAgent(Integer shId, String title, Date startTime, Date endTime);
}

