package com.shy.db.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.exceptions.ValidateException;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.shy.db.dao.XhyCompanyPartyMapper;
import com.shy.db.entity.XhyCompany;
import com.shy.db.entity.XhyCompanyParty;
import com.shy.db.entity.XhyMember;
import com.shy.db.entity.XhyUser;
import com.shy.db.enums.PoliticGroupEnum;
import com.shy.db.service.*;
import com.shy.db.vo.CompanyPartyVo;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2020/8/10
 */
@Service
public class CompanyPartyServiceImpl implements CompanyPartyService {

    @Resource
    private XhyCompanyPartyMapper companyPartyMapper;
    @Resource
    private UserService userService;
    @Resource
    private CompanyService companyService;
    @Resource
    private MemberService memberService;
    @Resource
    private MemberUserService memberUserService;

    @Override
    public Map<String, Object> getList(Integer shId, String companyName, Integer page, Integer size) {

        PageHelper.startPage(page, size);
        List<CompanyPartyVo> list = companyPartyMapper.getList(shId, companyName);

        Map<String, Object> map = new HashMap<>();
        map.put("list", list);
        map.put("count", ((int) PageInfo.of(list).getTotal()));

        return map;
    }

    @Override
    public Long add(XhyCompanyParty companyParty) {
        companyPartyMapper.insertSelective(companyParty);
        return companyParty.getId();
    }

    @Override
    public void update(XhyCompanyParty companyParty) {
        // 党支部编辑按 id + sh_id 校验归属，避免只凭主键覆盖其他协会的数据
        XhyCompanyParty exist = companyPartyMapper.selectByPrimaryKeyWithTenant(companyParty.getId(), companyParty.getShId());
        if (exist == null || Boolean.TRUE.equals(exist.getDeleted())) {
            throw new ValidateException("党支部不存在！");
        }
        companyPartyMapper.updateByPrimaryKeySelective(companyParty);
    }

    @Override
    public int delete(Long id, Integer shId) {
        // 删除前先按 id + sh_id 校验，避免只凭主键删除其他协会的党支部
        XhyCompanyParty exist = companyPartyMapper.selectByPrimaryKeyWithTenant(id, shId);
        if (exist == null || Boolean.TRUE.equals(exist.getDeleted())) {
            throw new ValidateException("党支部不存在！");
        }
        return companyPartyMapper.logicDeleteById(id);
    }

    /**
     * 查看某单位的党员
     */
    @Override
    public List<XhyUser> findPartyUsers(Integer shId, Long companyId){
        XhyCompany company = companyService.findById(companyId, false);
        // 单位必须先属于当前登录协会，避免按单位 id 读取其他协会的党员信息
        if (company == null || !Objects.equals(company.getShId(), shId)) {
            throw new ValidateException("单位不存在！");
        }
        List<XhyUser> list = userService.getByCompanyNameAndPoliticGroup(shId, company.getCompanyName(), PoliticGroupEnum.ZGDY.getPoliticGroup());
        Set<Long> userIds = list.stream().map(XhyUser::getId).collect(Collectors.toSet());
        XhyMember member = memberService.getByCompanyId(companyId);
        if(member != null){
            //获取联系人和代表人，判断联系人和代表人是否是党员
            List<XhyUser> memberUsers = memberUserService.getByMemberIdAndUserType(member.getId(), null);
            if(CollUtil.isNotEmpty(memberUsers)){
                memberUsers.forEach(e -> {
                    if(PoliticGroupEnum.ZGDY.getPoliticGroup().equals(e.getPoliticGroup()) && !userIds.contains(e.getId())){
                        list.add(e);
                    }
                });
            }
        }
        return list;
    }

}
