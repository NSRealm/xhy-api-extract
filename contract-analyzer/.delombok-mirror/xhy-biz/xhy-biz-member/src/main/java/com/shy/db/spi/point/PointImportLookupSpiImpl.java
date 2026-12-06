package com.shy.db.spi.point;

import com.shy.db.service.MemberCompanyService;

import com.shy.db.entity.XhyCompany;
import com.shy.db.entity.XhyUser;
import com.shy.db.service.CompanyService;
import com.shy.db.service.UserService;
import com.shy.db.service.MemberUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class PointImportLookupSpiImpl implements PointImportLookupSpi {
    @Autowired
    private MemberUserService MemberUserService;
    @Autowired
    private MemberCompanyService MemberCompanyService;
    @Resource
    private UserService userService;

    @Override
    public Map<String, PointImportUserMatchBo> matchUsersByMobile(Integer shId, Integer branchId, List<String> mobiles) {
        Map<String, XhyUser> userMap = MemberUserService.getExistMobileMapWithMember(shId, branchId, mobiles);
        Map<String, PointImportUserMatchBo> result = new HashMap<>(userMap.size());
        userMap.forEach((mobile, user) -> {
            PointImportUserMatchBo match = new PointImportUserMatchBo();
            match.setUserId(user.getId());
            match.setMemberId(user.getMemberId());
            result.put(mobile, match);
        });
        return result;
    }

    @Override
    public Map<String, Long> matchMemberIdByCompanyName(Integer shId, List<String> companyNames) {
        if (companyNames == null || companyNames.isEmpty()) {
            return Collections.emptyMap();
        }
        // 仅关联 xhy_company + xhy_member，不依赖 xhy_member_user（联络人表）
        return MemberCompanyService.getExistCompanyMemberByCompanyNames(shId, companyNames).stream()
                .filter(c -> c.getMemberId() != null)
                .collect(Collectors.toMap(XhyCompany::getCompanyName, XhyCompany::getMemberId, (a, b) -> a));
    }

    @Override
    public Map<String, Long> getUserIdByMobile(Integer shId, List<String> mobiles) {
        return userService.getListByMobiles(shId, mobiles).stream()
                .collect(Collectors.toMap(XhyUser::getMobile, XhyUser::getId, (a, b) -> a));
    }
}
