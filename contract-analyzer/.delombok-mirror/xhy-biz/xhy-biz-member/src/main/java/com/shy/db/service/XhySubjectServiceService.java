package com.shy.db.service;

import com.shy.db.entity.XhySubjectService;

public interface XhySubjectServiceService {

    /**
     * 根据商会id和主体类型查询绑定的服务窗口id
     *
     * @param shId 商会id
     * @param type 主体类型
     * @return 服务窗口的id
     */
    XhySubjectService getSubjectServiceByType(Integer shId, Integer type);

    /**
     * 添加或更新某个协会的某个主体绑定的服务窗口
     *
     * @param shId      商会id
     * @param type      主体类型
     * @param serviceId 服务窗口id
     */
    void addOrUpdateSubjectService(Integer shId, Integer type, Integer serviceId);
}
