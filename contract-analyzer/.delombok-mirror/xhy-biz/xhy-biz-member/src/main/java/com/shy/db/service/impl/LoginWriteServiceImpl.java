package com.shy.db.service.impl;

import com.shy.common.auth.entity.RedisTokenStore;
import com.shy.common.mybatis.annotation.DataSource;
import com.shy.common.mybatis.enums.DataSourceType;
import com.shy.common.util.SequenceUtils;
import com.shy.db.dao.ZpLoginMapper;
import com.shy.db.entity.XhyUser;
import com.shy.db.entity.ZpLogin;
import com.shy.db.service.LoginQueryService;
import com.shy.db.service.LoginWriteService;
import com.shy.db.service.MemberUserQueryService;
import com.shy.db.util.ZPExample;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;

@Service
public class LoginWriteServiceImpl implements LoginWriteService {

    @Autowired
    private ZpLoginMapper loginMapper;
    @Autowired
    private LoginQueryService loginQueryService;
    // 主体令牌缓存同步走 mapper-only 写支撑（#4049 断环：不再注入 MemberWriteService）
    @Autowired
    private MemberRowWriteSupport memberRowWriteSupport;
    // 取用户当前有效 memberId 走只读服务（只依赖 mapper），原先注入 MemberUserService 会与其互注成环（#4049 环1）
    @Autowired
    private MemberUserQueryService memberUserQueryService;
    // 作废登录凭证要动 Redis 会话（access:/mina_token:），key 规则封装在 RedisTokenStore 内
    @Autowired
    private RedisTokenStore redisTokenStore;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void bindingMember(Integer shId, String openId, Long memberId, Long userId) {
        ZpLogin login = loginQueryService.getByOpenId(shId, openId);
        Date now = new Date();
        if (login == null) {
            login = new ZpLogin();
            login.setId(SequenceUtils.getLongSequence());
            login.setWxOpenId(openId);
            login.setShId(shId);
            login.setMemberId(memberId);
            login.setUserId(userId);
            login.setCreateTime(now);
            login.setUpdateTime(now);
            login.setLoginTime(now);
            loginMapper.insertSelective(login);
        } else {
            login.setMemberId(memberId);
            login.setUserId(userId);
            login.setUpdateTime(now);
            loginMapper.updateByPrimaryKeySelective(login);
        }
        memberRowWriteSupport.updatePrincipal(shId, userId, memberId);
    }

    @Override
    public void bindingMemberByUserId(Long userId, Long memberId) {
        ZPExample example = new ZPExample(ZpLogin.class);
        example.or().andEqualTo("userId", userId).andEqualTo("memberId", 0);
        ZpLogin login = new ZpLogin();
        login.setMemberId(memberId);
        login.setUpdateTime(new Date());
        loginMapper.updateByExampleSelective(login, example);
    }

    @Override
    public void cleanMemberId(Long userId) {
        loginMapper.cleanMemberId(userId);
    }

    @Override
    public void cleanMemberIdByUserId(Long userId, Long memberId) {
        XhyUser user = memberUserQueryService.getByIdWithMemberInfo(userId);
        ZPExample example = new ZPExample(ZpLogin.class);
        example.or().andEqualTo("userId", userId).andEqualTo("memberId", memberId);
        ZpLogin login = new ZpLogin();
        login.setMemberId(user.getMemberId());
        login.setUpdateTime(new Date());
        loginMapper.updateByExampleSelective(login, example);
    }

    @Override
    public void updateMemberIdByUserId(Long userId, Long oldMemberId, Long newMemberId) {
        // CAS 条件：仅当登录记录的身份仍是那条悬空值时才更新，避免覆盖并发下的用户主动切换结果
        ZPExample example = new ZPExample(ZpLogin.class);
        example.or().andEqualTo("userId", userId).andEqualTo("memberId", oldMemberId);
        ZpLogin login = new ZpLogin();
        // 0 是有意义的目标值（无会籍），必须显式赋值：updateByExampleSelective 会跳过 null 字段，
        // 用 null 表达「清空」会导致悬空身份被原样留下
        login.setMemberId(newMemberId == null ? 0L : newMemberId);
        login.setUpdateTime(new Date());
        loginMapper.updateByExampleSelective(login, example);
    }

    @Override
    public void cleanMemberIdByUserIds(List<Long> userIds, Long memberId) {
        userIds.forEach(userId -> cleanMemberIdByUserId(userId, memberId));
    }

    @Override
    @DataSource(DataSourceType.WRITE)
    public void logout(Long userId) {
        // userId<=0 时按 user_id 清理会误删全部游客记录（游客的 user_id 都是 0），必须挡住
        if (userId == null || userId <= 0) {
            return;
        }
        // 不按 sh_id 过滤的依据：xhy_user.id 是雪花全局唯一，一个 userId 只属于一个协会，
        // 按 user_id 删不可能命中其它租户；调用方（删除用户/自助注销）已在上游校验过租户归属
        // 用单条 DELETE 而不是"先查主键再按主键 IN 删"：DML 是当前读，能删掉本事务开始后才提交的登录行；
        // 快照读会漏删，残留的 zp_login 会让已删用户下次 wxLogin 时被重新带回（详见删除用户链路）。
        // 代价是持 user_id 普通索引的间隙锁，但删人是低频管理操作、本事务已不含 Redis 调用，锁持有时间短
        ZPExample example = new ZPExample(ZpLogin.class);
        example.or().andEqualTo("userId", userId).andEqualTo("deleted", 0);
        loginMapper.deleteByExample(example);
    }

    @Override
    @DataSource(DataSourceType.WRITE)
    public void revokeMinaToken(Long userId) {
        // 只删登录记录不会让 Redis 会话失效：鉴权只判断 access token 是否存在，
        // 不作废的话旧凭证在过期前仍能通过校验
        redisTokenStore.revokeByUserId(userId);
    }
}
