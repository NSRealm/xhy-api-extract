package com.shy.db.service;

import com.shy.db.entity.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2020/8/6
 */
public interface OrganizationService {

    Map<String, Object> getOne(Integer shId, Integer orgId);

    TkOrganization getById(Integer orgId);

    List<TkOrganization> getList(Integer shId, Integer branchId, Integer jobType, Boolean needCount);

    void delete(Integer id, Integer shId);

    void add(TkOrganization organization);

    /**
     * 管理端新增组织架构：租户取登录上下文。
     */
    void add(TkOrganization organization, Integer shId);

    void updateNew(TkOrganization organization);

    /**
     * 管理端编辑组织架构：先按 id + shId 校验归属。
     */
    void updateNew(TkOrganization organization, Integer shId);

    void move(Integer id, Integer sortOrder);

    /**
     * 管理端调整排序：先按 id + shId 校验归属。
     */
    void move(Integer id, Integer sortOrder, Integer shId);

    List<XhyMember> getMemberList(Integer shId, Integer orgId);

    List<XhyMemberOffer> getMemberOfferList(Integer shId, Integer orgId);

    List<Integer> getOrgJobs(Integer shId, Integer orgId);

    List<XhyOrgSession> getSessions(Integer shId, Integer branchId);

    /**
     * 分支机构当前届（总会 branchId 为 0），取 current_session_id 指向的届次；未设置则返回 null。
     */
    XhyOrgSession getCurrentOrgSession(Integer shId, Integer branchId);

    /**
     * 当前时间落在起止日内的届；没有则返回 null（不含「届数最大」回退）。
     */
    XhyOrgSession getActiveOrgSession(Integer shId, Integer branchId);

    void addSession(XhyOrgSession session);

    /**
     * 管理端新增届数：租户取登录上下文。
     */
    void addSession(XhyOrgSession session, Integer shId);

    void updateSession(XhyOrgSession session);

    /**
     * 管理端编辑届数：先按 id + shId 校验归属。
     */
    void updateSession(XhyOrgSession session, Integer shId);

    Map<String,Object> sessionMembers(Integer shId, Long sessionId, Integer orgId, Integer page, Integer size);

    /**
     * 查询分支机构当前届成员；orgId 为空时返回当前届全部成员。
     */
    List<XhyOrgSessionMember> getCurrentSessionMembers(Integer shId, Integer branchId, Integer orgId);

    Map<String, Object> branchList(Integer shId, Integer branchType, String keyword, Integer page, Integer size,
                                   Boolean onlyWithCurrentSessionMembers);

    void changeSession(Integer shId, Long sessionId);

    /**
     * 设置当前届：只切换主体（分支/总会）的当前届指针，不搬动在任任职与历届名单。
     *
     * @param shId      协会id
     * @param sessionId 目标届次id
     */
    void setCurrentSession(Integer shId, Long sessionId);

    TkChamberBranch getBranch(Integer shId, Integer branchId);

    Map<String, Object> branchProgress(Integer shId, Integer branchId, Integer page, Integer size);

    void addBranchProgress(XhyBranchProgress branchProgress);

    /**
     * 管理端新增分支机构历程：租户取登录上下文。
     */
    void addBranchProgress(XhyBranchProgress branchProgress, Integer shId);

    void updateBranchProgress(XhyBranchProgress branchProgress);

    /**
     * 管理端编辑分支机构历程：先按 id + shId 校验归属。
     */
    void updateBranchProgress(XhyBranchProgress branchProgress, Integer shId);

    void deleteBranchProgress(Long progressId);

    /**
     * 管理端删除分支机构历程：先按 id + shId 校验归属。
     */
    void deleteBranchProgress(Long progressId, Integer shId);

    /**
     * 导入历届成员
     *
     * @param shId      商会id
     * @param sessionId 届数id
     * @param file      Excel文件
     */
    void importSessionMembers(Integer shId, Long sessionId, MultipartFile file);

    void prepareChangeover(Integer shId, Integer branchId);

    void cancelChangeover(Integer shId, Integer branchId);

    /**
     * 一键换届：归档当前在任+离任到本届历届，候选转正，退出换届中。
     *
     * @param nextSessionId 换届进入的新届次 id
     */
    void completeChangeover(Integer shId, Integer branchId, Long nextSessionId);
}
