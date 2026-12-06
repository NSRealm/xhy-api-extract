package com.shy.db.service.impl;

import com.shy.db.dao.XhySignUpInfoMapper;
import com.shy.db.dao.XhySignUpUserMapper;
import com.shy.db.entity.XhySignUpInfo;
import com.shy.db.entity.XhySignUpUser;
import com.shy.db.service.ExhibitionService;
import com.shy.db.spi.signup.ExhibitionSignUpReadSpi;
import com.shy.db.util.ZPExample;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

/**
 * ExhibitionSignUpReadSpi 实现——通过 ID 加载报名实体后委托给 ExhibitionService。
 * 保留在 xhy-db 中。
 */
@Component
public class ExhibitionSignUpReadSpiImpl implements ExhibitionSignUpReadSpi {

    @Autowired
    private ExhibitionService exhibitionService;
    @Autowired
    private XhySignUpUserMapper signUpUserMapper;
    @Autowired
    private XhySignUpInfoMapper signUpInfoMapper;

    @Override
    public void validExhibitionRegistration(Integer shId, Long userId, Long memberId,
                                             List<Long> signUpUserIds, Long signUpInfoId) {
        // 通过 ID 列表加载实体
        ZPExample example = new ZPExample(XhySignUpUser.class);
        example.or().andIn("id", signUpUserIds).andEqualTo("deleted", 0);
        List<XhySignUpUser> signUpUsers = signUpUserMapper.selectByExample(example);

        XhySignUpInfo signUpInfo = signUpInfoMapper.selectByPrimaryKey(signUpInfoId);

        exhibitionService.validExhibitionRegistration(shId, signUpUsers, userId, memberId, signUpInfo);
    }
}