package com.shy.db.service;

import com.shy.common.bo.FormPageBo;
import com.shy.common.dto.MemberFormInfo;
import com.shy.common.dto.MemberFullInfoDto;
import com.shy.common.vo.OfferListItem;
import com.shy.db.bo.OfferSearchBo;
import com.shy.db.dto.MemberOfferApplyDto;
import com.shy.db.dto.OfferBatchDepartSubmitDto;
import com.shy.db.dto.OfferDepartSubmitDto;
import com.shy.db.entity.TKJob;
import com.shy.db.entity.XhyMemberOffer;
import com.shy.db.vo.ZpPhoneList;

import javax.validation.constraints.NotNull;
import java.util.List;
import java.util.Map;

/**
 * @author lxl
 * @Description 会员任职
 * @createTime 2025年06月19日 11:46:00
 */
public interface MemberOfferService {

    List<FormPageBo> getApplyPageFields(Integer shId, Long applyId, boolean showAllPage);

    Map<String, Object> getApplyAnswers(Integer shId, Long applyId);

    void saveApplyDocTemplate(Integer shId, String docTemplate);

    String getApplyDocTemplate(Integer shId);

    String genApplyDoc(Integer shId, List<FormPageBo> formPages, String applySubject);

    Map<String, Object> commitApply(MemberOfferApplyDto dto);

    void updateOfferLink(Integer shId, Long offerId, Long memberId);

    Map<String, Object> searchMemberOffers(OfferSearchBo memberSearchBo, Long adminId);

    List<OfferListItem> getOfferListItems(OfferSearchBo memberSearchBo, Long adminId);

    /**
     * 按姓氏拼音重排指定机构、职务下的任职顺序。
     *
     * @param shId 协会id
     * @param jobId 任职职务id
     * @param branchId 任职机构id，总会为0
     * @param allBranches 是否排序全部机构
     */
    void sortByName(Integer shId, Integer jobId, Integer branchId, boolean allBranches);

    Map<String, Object> searchOfferDirectory(Integer shId, OfferSearchBo searchBo);

    /**
     * 指定上线分支的公开在任人员摘要，独立于通讯录权限；page >= 1，size 为 1—100。
     */
    Map<String, Object> getBranchShowList(Integer shId, Integer branchId, Integer page, Integer size);

    /**
     * 按任职定位公开详情，仅返回定位信息、已配置字段和展示证书；不可用时返回空对象。
     */
    Map<String, Object> offerDirectoryDetail(Integer shId, Long offerId);

    MemberFormInfo offerFormInfo(Integer shId, Long offerId);

    Long addOffer(MemberFullInfoDto memberFullInfoDto);

    Long quickAddOffer(Integer shId, Long memberId, Integer branchId, Integer jobId);

    /**
     * 按用户+职务+机构创建在任任职（候选转正 / 一键换届使用）。
     */
    Long addOfferSimple(Integer shId, Long userId, Integer branchId, Integer jobId, Long memberId);

    List<XhyMemberOffer> getByUserId(Integer shId, Long userId);

    List<XhyMemberOffer> getByMemberId(Integer shId, Long memberId);

    List<XhyMemberOffer> getByUserIds(List<Long> userIds);

    /**
     * 协会在任任职记录（offerStatus=1, deleted=0），按 id 升序，用于批量解析 userId→任职 id 等。
     */
    List<XhyMemberOffer> listActiveOffersByShId(Integer shId);

    void batchInsert(List<XhyMemberOffer> addOffers);

    void batchUpdate(List<XhyMemberOffer> updateOffers);

    XhyMemberOffer getById(Long offerId);

    List<XhyMemberOffer> getByIds(Integer shId, List<Long> offerIds);

    String exportOfferInfo(Integer shId, Long offerId);

    void deleteOffer(Integer shId, Long offerId);

    void cleanMcId(Integer shId);

    List<ZpPhoneList> getPhoneListByOrg(Integer shId, Integer branchId, String username, Integer jobId);

    List<Integer> getJobIdsByShIdAndBranchId(Integer shId, Integer branchId);

    List<Integer> getBranchIdsByShId(Integer shId);

    List<Integer> getOfferDirectoryBranchIds(Integer shId);

    void updateJob(Long offerId, Integer jobId);

    List<TKJob> getApplyJobList(Integer shId, Long memberId, Integer jobId, Integer branchId);

    List<XhyMemberOffer> getByBranchId(Integer shId, Integer branchId);

    void deleteByBranchId(Integer shId, Integer branchId);

    List<XhyMemberOffer> getByJobIds(Integer shId, List<Integer> jobIds);

    void depart(OfferDepartSubmitDto offerDepartSubmitDto);

    void batchDepart(OfferBatchDepartSubmitDto offerBatchDepartSubmitDto);

    /**
     * 批量按 memberId 批量正式离任：仅处理 offerStatus=1/deleted=0 的有效任职。
     * <p>用于入会退费/退会场景：写 departReason、departAttachment、expireTime=departTime，
     * 同时把 offer_status 置为 0。返回受影响的任职记录用于上层收集 mcId。
     *
     * @param shId       商会 id
     * @param memberIds  会员 id 集合
     * @param departTime 离任时间，null 则使用 now
     * @param note       离任原因（写入 departReason）
     * @param attachment 离任附件
     * @return 受影响的有效任职记录（含原始 mcId 等字段）
     */
    List<XhyMemberOffer> batchDepartByMemberIds(Integer shId, List<Long> memberIds,
                                                 java.util.Date departTime, String note, String attachment);

    /**
     * 更换任职人员：保持任职其它信息不变，仅把 user_id 替换为 newUserId。
     * 若原任职关联的会籍为个人会员，会自动解除该关联以维持数据一致性。
     *
     * @param shId      协会id
     * @param offerId   任职id
     * @param newUserId 新的任职人员 userId
     */
    void changeOfferUser(Integer shId, Long offerId, Long newUserId);

    /**
     * 独立任职申请时校验会籍在任数量上限（仅统计在任任职；Console 直添 / 入会拟任职不调用）。
     * <p>方法名以 count 开头，匹配 DataSourceAspect 读库前缀。
     *
     * @param shId     协会 id
     * @param memberId 会籍 id（个人会籍或单位会籍）
     */
    void countOfferLimit(Integer shId, Long memberId);

}
