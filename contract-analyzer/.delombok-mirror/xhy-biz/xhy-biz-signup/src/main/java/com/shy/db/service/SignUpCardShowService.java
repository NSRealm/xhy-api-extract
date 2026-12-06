package com.shy.db.service;

import java.util.List;

/**
 * @author lxl
 * @Description 通行证展示报名表单服务类
 * @createTime 2023年03月06日 17:28:00
 */
public interface SignUpCardShowService {


    void addToPassCardShow(Long suId, Long questionId, Boolean show, Boolean star);

    List<Long> getPassCardShowIds(Long suId);

    List<Long> getPassCardShowIdsStar(Long suId);

    void updatePassCardStar(Long suId, Long questionId);

}
