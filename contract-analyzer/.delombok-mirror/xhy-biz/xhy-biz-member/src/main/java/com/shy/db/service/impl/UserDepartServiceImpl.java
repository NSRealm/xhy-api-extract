package com.shy.db.service.impl;

import cn.hutool.core.exceptions.ValidateException;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.shy.db.dao.TkUserDepartMapper;
import com.shy.db.entity.TkUserDepart;
import com.shy.db.service.UserDepartService;
import com.shy.db.util.ZPExample;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import tk.mybatis.mapper.entity.Example;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2020/8/12
 */
@Service
public class UserDepartServiceImpl implements UserDepartService {

    @Autowired
    private TkUserDepartMapper userDepartMapper;

    @Override
    public void insert(TkUserDepart departUser) {
        userDepartMapper.insertSelective(departUser);
    }

    @Override
    public Map<String, Object> getList(int shId, String keyword, int page, int rows, Integer branchId) {
        PageHelper.startPage(page, rows);
        List<TkUserDepart> list = userDepartMapper.getList(shId, keyword, branchId);

        Map<String, Object> map = new HashMap<>();
        map.put("list", list);
        map.put("count", ((int) PageInfo.of(list).getTotal()));

        return map;
    }


    @Override
    public TkUserDepart getDetailById(Integer shId, Integer id) {
        // 有登录租户时按 id + sh_id 查询，避免仅凭主键读取其他协会的退会记录
        if (shId != null) {
            return userDepartMapper.selectByPrimaryKeyWithTenant(id, shId);
        }
        return userDepartMapper.selectByPrimaryKey(id);
    }

    @Override
    public TkUserDepart getDetailByMemberId(Integer shId, Long memberId) {
        ZPExample example = new ZPExample(TkUserDepart.class);
        example.or().andEqualTo("shId", shId).andEqualTo("memberId", memberId).andEqualTo("deleted", 0);
        return userDepartMapper.selectOneByExample(example);
    }

    @Override
    public int delete(Integer shId, Integer id) {
        // 删除前先按租户校验，防止仅凭主键删除其他协会的退会记录
        TkUserDepart exist = userDepartMapper.selectByPrimaryKeyWithTenant(id, shId);
        if (exist == null) {
            throw new ValidateException("退会记录不存在！");
        }
        TkUserDepart depart = new TkUserDepart();
        depart.setId(id);
        depart.setDeleted(1);
        return userDepartMapper.updateByPrimaryKeySelective(depart);
    }

    @Override
    public int update(TkUserDepart departUser) {
        return userDepartMapper.updateByPrimaryKeySelective(departUser);
    }

    @Override
    public int update(TkUserDepart departUser, Integer shId) {
        // 管理端编辑入口以登录租户为准，先校验记录归属再更新
        TkUserDepart exist = userDepartMapper.selectByPrimaryKeyWithTenant(departUser.getId(), shId);
        if (exist == null) {
            throw new ValidateException("退会记录不存在！");
        }
        departUser.setShId(shId);
        return userDepartMapper.updateByPrimaryKeySelective(departUser);
    }

    /**
     * 批量插入
     * @param departUserList
     * @return
     */
    @Override
    public int batchInsert(List<TkUserDepart> departUserList){
        return userDepartMapper.batchInsertSelective(departUserList);
    }
}
