package com.shy.db.service;

import com.shy.db.entity.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2021/2/23
 */
public interface ChamberSessionService {

    void insert(ZpChamberSessionSetting session);

    Map<String, Object> getList(Integer shId, Integer page, Integer size);

    List<ZpMemberSession> getByShIdAndSessionNum(Integer shId, Integer sessiomNum);

    void update(ZpChamberSessionSetting session);

    /**
     * 管理端修改届设置时按登录租户校验归属，避免按 id 跨租户修改
     */
    void update(ZpChamberSessionSetting session, Integer shId);

    Map<String, Object> getMembers(Integer shId, Integer sessionNum, String username, Integer page, Integer size);

    ZpChamberSessionSetting getSessionByTime(Integer shId, Date date);

    void changeSession(Integer shId, Integer sessionNum);

    ZpChamberSessionSetting getConflictSession(ZpChamberSessionSetting session);

    /**
     * 逻辑删除
     * @param memberId
     * @param shId
     * @param sessionNum
     */
    void deleteMemberByLogical(Long memberId, Integer shId, Integer sessionNum);

    void addMembers(XhyUser primary, XhyMember member, TKJob oldJob, String note, Integer sessionNum);

    /**
     * 退会成员批量导入历届信息
     * @param departUserList 退会会员list
     * @param memberMap 会员Map<会员id, 会员对象>
     * @param userMap 负责人用户Map<会员id, 用户对象>
     * @param jobMap 职责Map<职责id, 职责对象>
     * @param sessionNum
     */
    void batchAddSession(List<TkUserDepart> departUserList,
                         Map<Long, XhyMember> memberMap,
                         Map<Long, XhyUser> userMap,
                         Map<Integer, TKJob> jobMap,
                         Map<Long, String> noteMap,
                         Integer sessionNum);

    /**
     * 添加历届会员的固定字段信息
     * @param memberSession 固定字段
     * @return memberId
     */
    Long addChamberSession(ZpMemberSession memberSession);

    /**
     * 管理端添加历届会员时以登录租户为准，防止请求体伪造 shId
     */
    Long addChamberSession(ZpMemberSession memberSession, Integer shId);

    void deleteChamberSession(Long memberSessionId, Integer shId, Long memberId, Integer sessionNum);

    void updateChamberSession(ZpMemberSession memberSession);

    /**
     * 管理端修改历届会员时按登录租户校验归属，避免按 id 跨租户修改
     */
    void updateChamberSession(ZpMemberSession memberSession, Integer shId);

    Map<String, Object> getDetail(Integer shId, Long memberSessionId);

    Map<String, Object> importSessionFilePreview(Integer shId, Integer sessionNum, MultipartFile multipartFile) throws IOException;

    String importSessionFile(String filePath, Integer shId, Integer sessionNum);

    String exportMemberSession(Integer shId, Integer sessionNum);

    void updateSessionNote(Long id, String note);

    /**
     * 管理端修改历届备注时按登录租户校验归属
     */
    void updateSessionNote(Long id, String note, Integer shId);
}
