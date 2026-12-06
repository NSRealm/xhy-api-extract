package com.shy.db.service;

import com.shy.db.dto.MmsRouteDto;
import com.shy.db.entity.XhyRoute;

import java.util.List;

public interface ChamberMmsRouteService {

    /**
     * 获取mms路由列表
     *
     * @param shId 商会id
     * @return mms路由列表
     */
    List<MmsRouteDto> getMmsRouteList(Integer shId);

    /**
     * 根据会员类型获取mms路由
     *
     * @param shId       商会id
     * @param memberType 会员类型
     * @return mms路由列表
     */
    List<MmsRouteDto> getMmsRouteByMemberType(Integer shId, Integer memberType);

    /**
     * 更新mms路由列表
     *
     * @param shId
     * @param mmsRouteList mms路由列表
     */
    void updateMmsRouteList(Integer shId, List<MmsRouteDto> mmsRouteList);

    /**
     * 超管操作更新了mms路由 每个协会的路由也跟着更新
     *
     * @param routing 更新的目标路由
     */
    void updateChamberMmsRoutes(XhyRoute routing);

    void addChamberMmsRoutes(XhyRoute routing);

}
