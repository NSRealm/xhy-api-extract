package com.shy.db.member.spi;

import com.shy.common.bo.UserBo;
import com.shy.common.dto.bizForm.UserFormDto;
import com.shy.db.entity.XhyUser;
import com.shy.db.service.UserService;
import com.shy.db.spi.user.UserPoolSpi;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserPoolSpiImpl implements UserPoolSpi {

    @Autowired
    private UserService userService;

    @Override
    public UserBo getById(Long userId) {
        return toBo(userService.getById(userId));
    }

    @Override
    public UserBo updatePersonInfo(UserFormDto userFormDto, String op, boolean checkName, boolean authStatus) {
        return toBo(userService.updatePersonInfo(userFormDto, op, checkName, authStatus));
    }

    @Override
    public List<Long> getIdsByUsernameOrCompanyName(Integer shId, String keyword) {
        // 委托 actor 域用户搜索（原装配层 userService.getIdsByUsernameOrCompanyName 直调改经 SPI）
        return userService.getIdsByUsernameOrCompanyName(shId, keyword);
    }

    @Override
    public List<UserBo> batchUpdatePersonInfo(Integer shId, List<UserFormDto> userFormList, String op,
                                              boolean checkName, boolean authStatus) {
        // 委托 actor 域批量更新用户表单信息，实体转 Bo 返回（按入参顺序）
        List<XhyUser> users = userService.batchUpdatePersonInfo(shId, userFormList, op, checkName, authStatus);
        if (users == null) {
            return null;
        }
        return users.stream().map(this::toBo).collect(java.util.stream.Collectors.toList());
    }

    private UserBo toBo(XhyUser user) {
        if (user == null) {
            return null;
        }
        UserBo bo = new UserBo();
        BeanUtils.copyProperties(user, bo);
        return bo;
    }
}
