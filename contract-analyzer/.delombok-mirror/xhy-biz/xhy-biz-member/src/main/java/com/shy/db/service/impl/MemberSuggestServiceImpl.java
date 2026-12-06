package com.shy.db.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.shy.common.util.SequenceUtils;
import com.shy.db.dao.ZpMemberSuggestMapper;
import com.shy.db.entity.XhyUser;
import com.shy.db.entity.ZpMemberSuggest;
import com.shy.db.enums.UserTypeEnum;
import com.shy.db.service.MemberSuggestService;
import com.shy.db.service.UserService;
import com.shy.db.service.MemberUserService;
import com.shy.db.util.ZPExample;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2021/6/29
 */
@Service
public class MemberSuggestServiceImpl implements MemberSuggestService {

    @Autowired
    private ZpMemberSuggestMapper memberSuggestMapper;
    @Autowired
    private MemberUserService MemberUserService;

    @Autowired
    private UserService userService;

    @Override
    public void commit(ZpMemberSuggest suggest) {
        suggest.setCreateTime(new Date());
        suggest.setUpdateTime(new Date());
        suggest.setId(SequenceUtils.getLongSequence());
        memberSuggestMapper.insertSelective(suggest);
    }

    @Override
    public Map<String, Object> getList(Integer shId, Integer page, Integer size) {
        PageHelper.startPage(page, size);
        ZPExample example = new ZPExample(ZpMemberSuggest.class);
        example.or().andEqualTo("shId", shId).andEqualTo("deleted", 0);
        example.setOrderByClause("id desc");
        List<ZpMemberSuggest> memberSuggests = memberSuggestMapper.selectByExample(example);
        if (memberSuggests.isEmpty()) {
            return null;
        }
        List<Long> userIds = memberSuggests.stream().map(ZpMemberSuggest::getUserId).filter(e -> e != null && e > 0).collect(Collectors.toList());
        Map<Long, XhyUser> userMap = MemberUserService.getByIdsWithMemberInfo(userIds);
        memberSuggests.forEach(e -> {
            XhyUser user = userMap.getOrDefault(e.getUserId(), new XhyUser());
            e.setUsername(user.getUsername());
            e.setJobName(user.getJobName());
            e.setCompanyName(user.getCompanyName());
            e.setCompanyJob(user.getCompanyJob());
            e.setMobile(user.getMobile());
            if (StringUtils.isBlank(e.getJobName())) {
                e.setJobName(UserTypeEnum.getDescByUserType(user.getUserType()));
            }
        });
        Map<String, Object> map = new HashMap<>();
        map.put("total", ((int) PageInfo.of(memberSuggests).getTotal()));
        map.put("list", memberSuggests);
        return map;
    }
}
