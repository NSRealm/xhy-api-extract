package com.shy.db.service;


import com.shy.db.vo.DataSpaceVo;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2021/9/26
 */
public interface DataSpaceService {

    DataSpaceVo getData(Integer shId, Integer dateType);
}
