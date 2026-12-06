package com.shy.db.service;

import com.shy.db.dto.MemberFollowByMemberDto;
import com.shy.db.dto.MemberFollowDto;
import com.shy.db.entity.XhyMemberFollowType;
import com.shy.db.entity.ZpMemberFollowUp;
import com.shy.db.vo.MemberFollowReqVo;
import com.shy.db.vo.MemberFollowRespVo;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

/**
 * @author lxl
 * @date 2021/12/30
 * @desc
 */
public interface MemberFollowService {

    /**
     * 会员/单位跟进列表
     * @param memberFollowDto 跟进记录dto
     * @return
     */
    MemberFollowRespVo getList(MemberFollowDto memberFollowDto);

    /**
     * 根据会员获取跟进列表
     * @param memberFollowDto 跟进记录dto
     * @return
     */
    MemberFollowRespVo getListByMember(MemberFollowByMemberDto memberFollowDto);

    /**
     * 创建跟进记录
     * @param followUp
     * @param adminId 提交人userId
     */
    void create(ZpMemberFollowUp followUp, Long adminId);

    /**
     * 批量创建跟进记录
     * @param followUpList
     * @param adminId 提交人userId
     */
    void batchCreate(List<ZpMemberFollowUp> followUpList, Long adminId);

    /**
     * 创建跟进记录
     * @param req
     * @param adminId 提交人userId
     */
    void createByMember(MemberFollowReqVo req, Long adminId);

    /**
     * 修改跟进记录
     * @param followUp
     */
    void update(ZpMemberFollowUp followUp);

    /**
     * 根据会员ids查询最新跟进记录
     * @param shId 协会id
     * @param memberIds 会员ids
     * @return
     */
    Map<Long, ZpMemberFollowUp> getByMemberIds(Integer shId, List<Long> memberIds);

    /**
     * 根据用户id查询最新跟进记录
     * @param shId 协会id
     * @param userIds 用户ids
     * @return
     */
    List<ZpMemberFollowUp> getByUserIds(Integer shId, List<Long> userIds);

    /**
     * 根据单位id查询最新跟进记录
     * @param shId 协会id
     * @param companyIds 单位ids
     * @return
     */
    List<ZpMemberFollowUp> getByCompanyIds(Integer shId, List<Long> companyIds);


    Map<String, Object> getTypeList(Integer shId, Boolean isOpen, Integer page, Integer size);

    List<XhyMemberFollowType> getTypeList(Integer shId, Boolean isOpen);

    void typeCreate(XhyMemberFollowType followType);

    void typeUpdate(XhyMemberFollowType followType);

    void typeDelete(Long typeId, Integer shId);

    void delete(Long id, Integer shId);

    /**
     * 导出会员跟进列表
     * @param memberFollowDto
     * @return
     */
    String export(MemberFollowDto memberFollowDto);

    /**
     * 导入会员跟进记录
     */
    void importMemberFollow(Integer shId, Long optUserId, MultipartFile file);

}
