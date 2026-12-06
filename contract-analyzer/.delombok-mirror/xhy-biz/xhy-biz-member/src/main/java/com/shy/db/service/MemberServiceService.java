package com.shy.db.service;

import com.shy.db.dto.MemberConsultDto;
import com.shy.db.entity.ZpMemberConsult;
import com.shy.db.entity.ZpMemberService;
import com.shy.db.entity.ZpMemberServiceType;
import com.shy.db.vo.UserManageVo;
import com.shy.db.spi.order.OrderTitleService;

import java.util.List;
import java.util.Map;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2021/3/23
 */
public interface MemberServiceService extends OrderTitleService {

    List<ZpMemberServiceType> getTypeList(Integer shId, Integer type, Boolean publishStatus);

    List<ZpMemberService> getServiceList(Integer shId, Boolean publishStatus, Integer typeId);

    /**
     * 获取服务窗口小程序码；缺失时生成并保存，已有地址直接复用。
     * @param shId 已校验权限的协会id
     * @param serviceId 服务窗口id
     * @return 小程序码图片地址
     */
    String getWxCode(Integer shId, Integer serviceId);

    void createService(ZpMemberService service);

    void update(ZpMemberService service);

    /**
     * 服务上下线；管理端按当前登录租户校验服务归属。
     */
    void onlineService(Integer id, Integer shId, Boolean publishStatus);

    /**
     * 删除服务；管理端按当前登录租户校验服务归属。
     */
    void delete(Integer id, Integer shId);

    /**
     * 移动服务排序；管理端按当前登录租户校验服务归属。
     */
    void move(Integer id, Integer sortOrder, Integer shId);

    /**
     * 删除服务类型；管理端按当前登录租户校验类型归属。
     */
    void deleteType(Integer id, Integer shId);

    /**
     * 服务类型详情；管理端按当前登录租户校验类型归属。
     */
    ZpMemberServiceType getTypeDetail(Integer id, Integer shId);

    Map<String, Object> getConsultList(Integer shId, Integer status, Integer page, Integer size, Integer serviceId,
                                       Integer type, String keyword, String startTime, String endTime);

    List<UserManageVo> getReceptionCompanyList(Integer shId, Long consultId);

    ZpMemberConsult changeReceptionCompany(Integer shId, Long consultId, Long targetCompanyId);

    /**
     * 回复咨询
     * @param id 咨询记录id
     * @param reply 回复内容
     */
    void reply(Long id, String reply, Long replyUserId, List<String> answerPics);

    /**
     * 回复咨询；管理端按当前登录租户校验咨询记录归属。
     */
    void reply(Long id, String reply, Long replyUserId, List<String> answerPics, Integer shId);

    /**
     * 手动标记咨询为待处理或已处理，最多100条，目标状态相同的记录幂等跳过。
     * @return 本次变更的记录数
     */
    int changeConsultStatus(Integer shId, List<Long> ids, Integer status);

    void continueConsult(Long id, String question, List<String> pics);

    void updateConsult(ZpMemberConsult consult);

    void updateConsultStatus(Long consultId, Integer status);

    void deleteConsult(Integer shId, Long id, Long requestUser);

    List<ZpMemberConsult> getConsultByUserId(Long userId, Integer page, Integer size, String minaVersion);

    void scoreConsult(Long id, Integer score);

    void createType(ZpMemberServiceType type);

    void updateType(ZpMemberServiceType type);

    Boolean hasUnViewedConsult(Long userId);

    int getUnProcessedCount(Integer shId);

    /**
     * 获取咨询信息详情
     * @param id 咨询id
     * @return
     */
    ZpMemberService getServiceDetail(Integer id);

    /**
     * 服务窗口详情；管理端按当前登录租户校验服务归属。
     */
    ZpMemberService getServiceDetail(Integer id, Integer shId);

    ZpMemberConsult createConsultNew(ZpMemberConsult consult);

    ZpMemberConsult getConsultDetail(Long id, Long requestUserId);

    /**
     * 按租户查咨询详情，管理端必须走此重载，避免按咨询 id 跨租户读取。
     */
    ZpMemberConsult getConsultDetail(Long id, Long requestUserId, Integer shId);

    /**
     * 设置精选问答；管理端按当前登录租户校验咨询记录归属。
     */
    void setQuality(Long consultId, Boolean isQuality, Integer shId);

    /**
     * 获取精选问答
     * @param serviceId 咨询服务id
     */
    List<MemberConsultDto> getQuality(Integer serviceId);

    /**
     * 导出服务窗口咨询表单答案
     * @param startTime 提交开始日期（yyyy-MM-dd，可选）
     * @param endTime 提交结束日期（yyyy-MM-dd，可选）
     */
    String exportFormAnswer(Integer shId, Integer serviceId, String startTime, String endTime);

    ZpMemberConsult consultCommit(ZpMemberConsult consult);

    List<ZpMemberService> getWxServiceList(Integer shId, Integer typeId);

}
