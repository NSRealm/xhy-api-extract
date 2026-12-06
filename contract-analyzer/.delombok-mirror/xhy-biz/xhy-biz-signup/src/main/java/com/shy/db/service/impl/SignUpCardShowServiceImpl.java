package com.shy.db.service.impl;

import com.shy.common.util.AssertUtils;
import com.shy.db.dao.XhySignUpCardShowMapper;
import com.shy.db.entity.*;
import com.shy.db.service.SignUpCardShowService;
import com.shy.db.util.ZPExample;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * @author lxl
 * @Description 通行证展示报名表单服务类
 * @createTime 2023年03月06日 17:29:00
 */
@Service
public class SignUpCardShowServiceImpl implements SignUpCardShowService {

    @Autowired
    private XhySignUpCardShowMapper signUpCardShowMapper;

    @Override
    public void addToPassCardShow(Long suId, Long questionId, Boolean show, Boolean star) {
        XhySignUpCardShow exist = signUpCardShowMapper.selectByPrimaryKey(questionId);
        //如果通行证添加的字段 show为true，不添加的字段 show为false
        if (show) {
            //如果通行证添加字段
            if (exist == null) {
                exist = new XhySignUpCardShow();
                exist.setId(questionId);
                exist.setSuId(suId);
                exist.setDeleted(false);
                exist.setStar(star);
                exist.setCreateTime(new Date());
                exist.setUpdateTime(new Date());
                signUpCardShowMapper.insertSelective(exist);
            } else {
                exist.setSuId(suId);
                exist.setDeleted(false);
                exist.setStar(star);
                exist.setUpdateTime(new Date());
                signUpCardShowMapper.updateByPrimaryKeySelective(exist);
            }
        } else {
            //如果通行证不添加字段
            if (exist != null) {
                exist.setSuId(suId);
                exist.setDeleted(true);
                exist.setStar(false);
                exist.setUpdateTime(new Date());
                signUpCardShowMapper.updateByPrimaryKeySelective(exist);
            }
        }
    }

    @Override
    public void updatePassCardStar(Long suId, Long questionId) {
        XhySignUpCardShow exist = signUpCardShowMapper.selectByPrimaryKey(questionId);

        AssertUtils.error(exist == null, "数据不存在");

        Boolean star = exist.isStar();
        exist.setStar(!star); // 更新星星状态
        exist.setUpdateTime(new Date());
        signUpCardShowMapper.updateByPrimaryKeySelective(exist);

    }

    @Override
    public List<Long> getPassCardShowIds(Long suId) {
        ZPExample example = new ZPExample(XhySignUpCardShow.class);
        example.or().andEqualTo("suId", suId).andEqualTo("deleted", 0);
        example.selectProperties("id");

        return signUpCardShowMapper.selectByExample(example).stream()
                //.map(XhySignUpCardShow::getId)
                .map(item -> item.getId()
                )
                .collect(Collectors.toList());
    }

    @Override
    public List<Long> getPassCardShowIdsStar(Long suId) {
        ZPExample example = new ZPExample(XhySignUpCardShow.class);
        example.or().andEqualTo("suId", suId)
                .andEqualTo("deleted", 0)
                .andEqualTo("star", 1);

        example.selectProperties("id");

        return signUpCardShowMapper.selectByExample(example).stream()
                //.map(XhySignUpCardShow::getId)
                .map(item -> item.getId()
                )
                .collect(Collectors.toList());
    }

}
