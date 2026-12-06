package com.shy.db.service.impl;

import cn.hutool.core.exceptions.ValidateException;
import com.alibaba.fastjson.JSONObject;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.google.common.collect.Maps;
import com.shy.common.auth.entity.AccessToken;
import com.shy.common.auth.entity.PrincipalType;
import com.shy.common.enums.Constants;
import com.shy.common.enums.UserPointEnum;
import com.shy.common.event.UserPointAutoGrantEvent;
import com.shy.common.exception.NeedLoginException;
import com.shy.common.exception.NoAuthorityException;
import com.shy.common.util.DateUtils;
import com.shy.common.util.RedisUtil;
import com.shy.common.util.SequenceUtils;
import com.shy.db.dao.ZpLoginMapper;
import com.shy.db.entity.XhyAdmin;
import com.shy.db.entity.XhyMember;
import com.shy.db.entity.XhyUser;
import com.shy.db.entity.ZpLogin;
import com.shy.db.enums.UserTypeEnum;
import com.shy.db.service.*;
import com.shy.db.service.support.LoginQuerySupport;
import com.shy.db.util.TokenGenerator;
import com.shy.db.util.ZPExample;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tk.mybatis.mapper.entity.Example;
import com.shy.db.service.MemberUserService;

import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2020/12/8
 */
@Service
public class LoginServiceImpl implements LoginService {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @Autowired
    private ZpLoginMapper loginMapper;
    @Autowired
    private MemberUserService memberUserService;
    @Autowired
    private StatisticsReportTemporaryService statisticsReportTemporaryService;
    @Autowired
    private AdminService adminService;
    @Autowired
    private MemberQueryService memberQueryService;
    @Autowired
    private MemberWriteService memberWriteService;
    // 绑定前校验用户是否存在/是否已删除：只读用户服务只依赖 mapper，不引入新的依赖环
    @Autowired
    private UserQueryService userQueryService;
    // 登录记录只读查询下沉到支撑类：跨域只读入口 LoginReadSpiImpl 直调支撑，不再注入本聚合门面（#4049 断环）
    @Autowired
    private LoginQuerySupport loginQuerySupport;
    // 登录加积分改发事件：不再注入 UserPointAutoGrantService，断掉 member→point 的 eager 边（#4049 断环）
    @Autowired
    private ApplicationEventPublisher applicationEventPublisher;
    @Autowired
    private TokenGenerator tokenGenerator;
    @Autowired
    private RedisUtil redisUtil;
    @Autowired
    private LoginWriteService loginWriteService;
    @Value("${minaAdminAppId:wx746fd35abda4f813}")
    private String minaAdminAppId;
    @Value("${minaAdminPagePath:pages/login/login}")
    private String minaAdminPagePath;

    @Override
    public ZpLogin getByOpenId(Integer shId, String openid) {
        ZPExample example = new ZPExample(ZpLogin.class);
        Example.Criteria criteria = example.or().andEqualTo("wxOpenId", openid).andEqualTo("deleted", 0);
        if (shId != null) {
            criteria.andEqualTo("shId", shId);
        }
        return loginMapper.selectByExampleLimitOne(example);
    }

    private void insert(ZpLogin login) {
        login.setId(SequenceUtils.getLongSequence());
        Date now = new Date();
        login.setCreateTime(now);
        login.setUpdateTime(now);
        login.setLoginTime(now);
        loginMapper.insertSelective(login);
        //统计新增用户信息
        statisticsReportTemporaryService.addStatisticsReportTemporaryByShId(login.getShId(), 2);
    }


    @Override
    public ZpLogin getById(Long id) {
        return loginMapper.selectByPrimaryKey(id);
    }


    @Override
    public void updateById(ZpLogin login) {
        loginMapper.updateByPrimaryKeySelective(login);
    }

    @Override
    public void cleanMemberId(Long userId) {
        loginWriteService.cleanMemberId(userId);
    }

    @Override
    public Map<String, Object> getLoginLogs(Integer shId, Integer page, Integer size, Integer type, Boolean authMobile) {
        PageHelper.startPage(page, size);
        List<ZpLogin> loginList = getByShId(shId, type, authMobile);

        List<Long> userIds = loginList.stream().map(ZpLogin::getUserId).filter(e -> e > 0).collect(Collectors.toList());
        List<Long> memberIds = loginList.stream().map(ZpLogin::getMemberId).filter(e -> e > 0).collect(Collectors.toList());

        Map<Long, XhyUser> userMap = memberUserService.getByIds(userIds);
        List<XhyMember> memberList = memberQueryService.getByIds(memberIds);
        Map<Long, XhyMember> memberMap = memberList.stream().collect(Collectors.toMap(XhyMember::getId, e -> e));
        loginList.forEach(e -> {
            XhyUser user = userMap.getOrDefault(e.getUserId(), new XhyUser());
            XhyMember member = memberMap.getOrDefault(e.getMemberId(), new XhyMember());
            e.setJobName(member.getJobName());
            e.setUsername(user.getUsername());
            e.setCompanyName(user.getCompanyName());
            if (StringUtils.isBlank(e.getJobName())) {
                e.setJobName(user.getCompanyId() == null || user.getCompanyId() == 0 ? UserTypeEnum.GUEST_OTHER.getDesc() : UserTypeEnum.STAFF.getDesc());
            }
            if (StringUtils.isBlank(e.getMobile()) && e.getUserId() == 0) {
                e.setJobName(UserTypeEnum.VISITOR.getDesc());
            }
        });
        HashMap<String, Object> map = Maps.newHashMap();
        map.put("total", ((int) PageInfo.of(loginList).getTotal()));
        map.put("list", loginList);

        return map;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void bindingMember(Integer shId, String openId, Long memberId, Long userId, Long offerId, Long loginUserId) {
        // userId 来自请求参数，必须与登录主体一致：否则任何已登录用户都能把别人的 userId 绑进自己的会话，
        // 之后所有 @RequestUser 接口都会以他人身份执行（同租户内身份冒用）
        if (loginUserId == null || loginUserId <= 0 || !Objects.equals(userId, loginUserId)) {
            throw new NoAuthorityException();
        }
        // 已删除用户不能再被绑定：残留 token 走本方法会把已删用户重新写回 zp_login、并重建 mina_token 索引，
        // 使"删除用户即失效"的清理被写回；抛 NeedLoginException 让客户端重新登录（新客户端 449 引导授权，老客户端 401）
        // 租户条件下推 SQL（shId 来自客户端 xh_id，不能据此把别协会的 userId 绑进本协会登录行）；
        // 跨协会查不到时与"用户不存在"返回同一文案，不暴露其它协会是否存在该用户
        XhyUser user = userQueryService.getByIdAndShId(userId, shId);
        if (user == null) {
            throw new ValidateException("未找到用户信息！");
        }
        // 校验与下面的 insert/update 同处一个写事务：缩小"校验通过后用户被并发删除"的窗口，
        // 同时让 Controller 回到薄层（AGENTS 硬规则 6）
        if (Boolean.TRUE.equals(user.getDeleted())) {
            throw new NeedLoginException();
        }
        //绑定用户到当前微信账号
        ZpLogin login = getByOpenId(shId, openId);
        if (login == null) {
            login = new ZpLogin();
            login.setWxOpenId(openId);
            login.setShId(shId);
            login.setMemberId(memberId);
            login.setUserId(userId);
            insert(login);
        } else {
            login.setMemberId(memberId);
            login.setUserId(userId);
            login.setUpdateTime(new Date());
            updateById(login);
        }
        memberWriteService.updatePrincipal(shId, userId, memberId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public JSONObject login(Integer shId, String openid, String unionId, Boolean needTicket) {
        //统计登录信息
        statisticsReportTemporaryService.addStatisticsReportTemporaryByShId(shId, 1);

        ZpLogin login = getByOpenId(shId, openid);
        if (login == null) {
            //首次登录
            login = new ZpLogin();
            login.setWxOpenId(openid);
            login.setUnionId(unionId);
            login.setShId(shId);
            insert(login);
        } else {
            //更新unionId
            login.setUnionId(unionId);
            login.setLoginTime(new Date());
            //userId为0不更新，避免间隙锁竞争
            if (login.getUserId() == 0) {
                login.setUserId(null);
            }
            loginMapper.updateByPrimaryKeySelective(login);
        }
        JSONObject result = new JSONObject();
        //userId为0不更新，避免间隙锁竞争d
        if (login.getUserId() == null) {
            login.setUserId(0L);
        }
        result.put("userId", login.getUserId().toString());

        AccessToken token = tokenGenerator.getToken(login.getId(), PrincipalType.LOGIN);

        result.put("token", token.getTokenValue());

        // 返回凭证过期时间戳（毫秒）：小程序本地据此在临期时主动重登（启动复用 + 请求前预判），
        // 避免请求先命中 401 再被动刷新
        result.put("expireAt", System.currentTimeMillis() + tokenGenerator.getTokenExpireTime() * 1000);

        // 添加会员的活跃度积分值 登录每天只加一次积分，所以用时间来做subjectId
        // 改发事件（#4049 断环）：由 point 域的 UserPointAutoGrantListener 在本登录事务提交后异步加分，
        // 登录事务回滚时不再产生积分；原来直调积分服务，事务未提交加分动作就已发出
        applicationEventPublisher.publishEvent(new UserPointAutoGrantEvent(shId, login.getMemberId(),
                login.getUserId(), Long.parseLong(DateUtils.formatDate(new Date(), "yyyyMMdd")), UserPointEnum.LOGIN));

        // 5.8 之后可摘除：管理端 ticket 已改由 adminTicket 接口按需获取（前端 refreshAdminTicket），
        // 登录响应无需再携带三件套；保留仅为兼容旧版客户端「登录顺带 ticket」的调用
        if (needTicket && login.getUserId() > 0) {
            result.putAll(getAdminTicket(shId, login.getUserId()));
        }
        return result;
    }

    /**
     * 生成管理小程序跳转 ticket（仅管理员且开通管理端时返回三件套，否则返回空 Map）：
     * 独立接口（adminTicket）复用本方法——token 一律只由 wxLogin(code 链路) 签发，
     * ticket 获取不换发 token，仅按有效登录态生成
     */
    @Override
    public Map<String, Object> getAdminTicket(Integer shId, Long userId) {
        Map<String, Object> result = new HashMap<>();
        if (userId == null || userId <= 0) {
            return result;
        }
        try {
            XhyAdmin admin = adminService.getByUserId(userId);
            if (admin != null && admin.getCanMinaConsole()) {
                String ticket = Long.toString(SequenceUtils.getLongSequence(), 36);
                //ticket有效期24小时
                long ticketExpireTime = System.currentTimeMillis() + 24 * 3600 * 1000;
                redisUtil.set(Constants.WX_ADMIN_TICKET + ticket, admin.getId(), 24 * 3600);
                result.put("ticketExpireTime", ticketExpireTime);
                result.put("minaAdminAppId", minaAdminAppId);
                result.put("minaAdminPagePath", minaAdminPagePath + "?ticket=" + ticket);
            }
        } catch (Exception e) {
            logger.error("获取管理小程序 ticket 异常：{}", e.getMessage());
        }
        return result;
    }

    @Override
    public void bindingMemberByUserId(Long userId, Long memberId) {
        loginWriteService.bindingMemberByUserId(userId, memberId);
    }

    @Override
    public void batchUpdate(List<ZpLogin> loginList) {
        if (loginList.isEmpty()) {
            return;
        }
        loginMapper.batchUpdateSelective(loginList);
    }

    @Override
    public void cleanMemberIdByUserIds(List<Long> userIds, Long memberId) {
        loginWriteService.cleanMemberIdByUserIds(userIds, memberId);
    }

    @Override
    public void cleanMemberIdByUserId(Long userId, Long memberId) {
        loginWriteService.cleanMemberIdByUserId(userId, memberId);
    }

    @Override
    public Integer statLoginData(Integer shId, String startDate, String endDate) {
        return loginMapper.statLoginData(shId, startDate, endDate);
    }

    @Override
    public List<Map<String, Object>> statLoginDataList(Integer shId, Date startDate, Date endDate) {
        return loginMapper.statLoginDataList(shId, startDate, endDate);
    }

    @Override
    public void logout(Long userId) {
        // 与小程序自助注销共用同一份实现（member 域写侧），避免两处各写一份"删登录记录"的逻辑
        loginWriteService.logout(userId);
    }

    @Override
    public void clearUserIdByUserId(Long userId) {
        if (userId == null || userId == 0L) {
            return;
        }
        // 一个 userId 的登录记录最多不超过 5 条（设备数有限），循环按主键单条置 0：
        // 主键等值更新只锁记录行、不锁间隙，彻底规避 user_id 普通索引等值更新的间隙锁交叉死锁
        ZPExample query = new ZPExample(ZpLogin.class);
        query.or().andEqualTo("userId", userId).andEqualTo("deleted", 0);
        List<ZpLogin> logins = loginMapper.selectByExample(query);
        for (ZpLogin login : logins) {
            ZpLogin update = new ZpLogin();
            update.setId(login.getId());
            update.setUserId(0L);
            loginMapper.updateByPrimaryKeySelective(update);
        }
    }

    @Override
    public void updateMobileByOpenId(String phoneNumber, String openId) {
        ZPExample example = new ZPExample(ZpLogin.class);
        example.or().andEqualTo("wxOpenId", openId).andEqualTo("deleted", 0);
        ZpLogin record = new ZpLogin();
        record.setMobile(phoneNumber);
        loginMapper.updateByExampleSelective(record, example);
    }

    @Override
    public ZpLogin getByUserId(Long userId) {
        return loginQuerySupport.getByUserId(userId);
    }

    @Override
    public Map<Long, ZpLogin> getByUserIds(Integer shId, List<Long> userIds) {
        return loginQuerySupport.getByUserIds(shId, userIds);
    }

    @Override
    public List<Long> getUserIdsByShId(Integer shId) {
        ZPExample example = new ZPExample(ZpLogin.class);
        example.or().andEqualTo("shId", shId).andGreaterThan("userId", 0).andGreaterThan("memberId", 0);
        return loginMapper.selectByExample(example).stream().map(ZpLogin::getUserId).collect(Collectors.toList());
    }

    private List<ZpLogin> getByShId(Integer shId, Integer type, Boolean authMobile) {
        ZPExample example = new ZPExample(ZpLogin.class);
        Example.Criteria criteria = example.or().andEqualTo("shId", shId).andEqualTo("deleted", 0);
        if (type != null) {
            if (type == 0) {
                criteria.andEqualTo("memberId", 0);
            }
            if (type == 1) {
                criteria.andGreaterThan("memberId", 0);
            }
        }
        if (authMobile != null) {
            if (authMobile) {
                criteria.andIsNotNull("mobile");
            } else {
                criteria.andIsNull("mobile");
            }
        }
        example.setOrderByClause("login_time desc");
        return loginMapper.selectByExample(example);
    }
}
