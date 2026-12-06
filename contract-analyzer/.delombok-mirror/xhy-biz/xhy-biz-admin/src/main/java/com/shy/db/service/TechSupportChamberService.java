package com.shy.db.service;

import com.shy.common.auth.entity.XhyPrincipal;
import com.shy.db.entity.XhyTechSupportChamber;
import com.shy.db.entity.XhyTechSupportFollow;
import com.shy.db.vo.SupportRelationReqVo;

import java.util.List;
import java.util.Map;

/**
 * 技术支持service
 * @author ：ZhaoYuhao
 * @date   ：2025/5/23 17:33
 */
public interface TechSupportChamberService {


    /**
     * 保存技术支持-协会关联关系
     * @param reqVo
     * @return
     */
    boolean batchInsert(SupportRelationReqVo reqVo);

    /**
     * 批量查询技术支持-协会关联关系list
     */
    List<XhyTechSupportChamber> batchSelect(List<Integer> shIds);

    List<Long> getByShId(Integer id);

    XhyTechSupportChamber findPrimaryByShId(Integer shId);

    List<XhyTechSupportChamber> listPrimary();

    XhyTechSupportChamber findByUserIdAndShId(Long userId, Integer shId);

    Map<String, Object> followList(Integer shId, Integer page, Integer size);

    void addChamberFollow(Integer shId, String content, XhyPrincipal principal);

    void addChamberFollow(Integer shId, String content, XhyPrincipal principal, String handlerIds, String handlerNames);

    void addChamberFollow(Integer shId, String content, XhyPrincipal principal, String handlerIds, String handlerNames, String attachments);

    void addChamberTodo(Integer shId, String content, String todoId, XhyPrincipal principal);

    void completeFollow(Long id);

    List<XhyTechSupportFollow> listTodosByUserIds(List<Long> userIds);

    List<XhyTechSupportFollow> listAssignedFollows();
}
