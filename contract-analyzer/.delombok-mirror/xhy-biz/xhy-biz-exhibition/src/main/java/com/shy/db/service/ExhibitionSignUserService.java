package com.shy.db.service;

import com.shy.db.entity.XhySignUpUser;
import com.shy.db.vo.ExhibitionUserVo;
import com.shy.db.vo.StatSignUpUser;

import java.util.List;

/**
 * 展会报名用户数据组装服务 —— 原散落在 SignUpUserServiceImpl 的展会数据组装方法，
 * 随 G2 上提到 exhibition 域，避免 signup 域反向依赖展览语义。
 */
public interface ExhibitionSignUserService {

    /** 查询展会报名用户列表 */
    List<ExhibitionUserVo> getExhibitionUsers(Long suId, String keyword, Long exhibitionId);

    /** 按单位 ID 查询展会报名用户（展商企业预报名） */
    List<XhySignUpUser> findBySuIdAndCompanyIds(Integer shId, Long suId, List<Long> companyIds);

    /** 按主体统计报名人数 */
    List<StatSignUpUser> countBySubjectIdsAndType(Integer shId, List<Long> subjectIds, Integer type);
}
