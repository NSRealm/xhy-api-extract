package com.shy.db.service.impl;

import com.shy.db.dao.ExhibitionSignUpMapper;
import com.shy.db.dao.XhySignUpUserMapper;
import com.shy.db.entity.XhySignUpUser;
import com.shy.db.service.ExhibitionSignUserService;
import com.shy.db.util.ZPExample;
import com.shy.db.vo.ExhibitionUserVo;
import com.shy.db.vo.StatSignUpUser;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

/**
 * 展会报名用户数据组装实现 —— 委托 ExhibitionSignUpMapper（展会 SQL）与 XhySignUpUserMapper（报名用户查询）。
 */
@Service
public class ExhibitionSignUserServiceImpl implements ExhibitionSignUserService {

    @Resource
    private ExhibitionSignUpMapper exhibitionSignUpMapper;
    @Resource
    private XhySignUpUserMapper signUpUserMapper;

    @Override
    public List<ExhibitionUserVo> getExhibitionUsers(Long suId, String keyword, Long exhibitionId) {
        return exhibitionSignUpMapper.getExhibitionUsers(suId, keyword, exhibitionId);
    }

    @Override
    public List<XhySignUpUser> findBySuIdAndCompanyIds(Integer shId, Long suId, List<Long> companyIds) {
        ZPExample example = new ZPExample(XhySignUpUser.class);
        example.or().andEqualTo("shId", shId).andEqualTo("suId", suId)
                .andGreaterThanOrEqualTo("registrationStatus", 1).andIn("companyId", companyIds)
                .andEqualTo("deleted", 0);
        return signUpUserMapper.selectByExample(example);
    }

    @Override
    public List<StatSignUpUser> countBySubjectIdsAndType(Integer shId, List<Long> subjectIds, Integer type) {
        return exhibitionSignUpMapper.countBySubjectIdsAndType(shId, subjectIds, type);
    }
}
