package com.shy.db.service.impl;

import cn.hutool.core.exceptions.ValidateException;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.google.common.collect.Lists;
import com.shy.common.dto.TmpMsgUserInfo;
import com.shy.common.enums.WxMpTemplateShortIdEnum;
import com.shy.db.dao.ZpWxMpAuthorizeMapper;
import com.shy.db.dao.ZpWxOpenFansMapper;
import com.shy.common.dto.XhyUserMpOpenId;
import com.shy.db.entity.ZpWxMpAuthorize;
import com.shy.db.entity.ZpWxOpenFans;
import com.shy.db.service.JobService;
import com.shy.db.service.WxOpenFansService;
import com.shy.db.util.ZPExample;
import com.shy.db.vo.TmpMsgUser;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.mp.api.WxMpService;
import me.chanjar.weixin.mp.api.WxMpUserService;
import me.chanjar.weixin.mp.bean.result.WxMpUser;
import me.chanjar.weixin.mp.bean.result.WxMpUserList;
import me.chanjar.weixin.mp.bean.template.WxMpTemplate;
import me.chanjar.weixin.mp.bean.template.WxMpTemplateIndustry;
import me.chanjar.weixin.mp.bean.template.WxMpTemplateIndustryEnum;
import me.chanjar.weixin.open.bean.auth.WxOpenAuthorizerInfo;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2021/1/9
 */
@Service
public class WxOpenFansServiceImpl implements WxOpenFansService {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @Autowired
    private ZpWxOpenFansMapper fansMapper;
    @Autowired
    private ZpWxMpAuthorizeMapper mpAuthorizeMapper;
    @Autowired
    private JobService jobService;

    @Override
    public void insertFans(WxMpUser mpUser, Integer shId) {
        insertFans(mpUser, shId, null, true);
    }

    @Override
    public void insertFans(WxMpUser mpUser, Integer shId, String appId, boolean subscribe) {
        ZpWxOpenFans fans = getByOpenId(mpUser.getOpenId());
        if (fans == null) {
            fans = new ZpWxOpenFans();
            fans.setShId(shId);
            fans.setAvatar(mpUser.getHeadImgUrl());
            fans.setAppId(appId);
            fans.setNickname(mpUser.getNickname());
            fans.setOpenId(mpUser.getOpenId());
            fans.setUnionId(mpUser.getUnionId());
            fans.setSubscribe(subscribe);
            if (mpUser.getSubscribeTime() != null) {
                fans.setCreateTime(new Date(mpUser.getSubscribeTime() * 1000));
            }
            fansMapper.insertSelective(fans);
        } else {
            fans.setAvatar(mpUser.getHeadImgUrl());
            fans.setNickname(mpUser.getNickname());
            fans.setOpenId(mpUser.getOpenId());
            fans.setAppId(appId);
            fans.setUnionId(mpUser.getUnionId());
            fans.setSubscribe(subscribe);
            fans.setUpdateTime(new Date());
            fansMapper.updateByPrimaryKeySelective(fans);
        }
    }

    @Override
    public ZpWxOpenFans getByOpenId(String openId) {
        ZPExample example = new ZPExample(ZpWxOpenFans.class);
        example.or().andEqualTo("openId", openId);
        return fansMapper.selectByExampleLimitOne(example);
    }

    @Override
    public List<String> getOpenIdByUnionIds(List<String> unionIds) {
        List<ZpWxOpenFans> fansList = getByUnionIds(unionIds);
        return fansList.stream().map(ZpWxOpenFans::getOpenId).collect(Collectors.toList());
    }

    @Override
    public List<ZpWxOpenFans> getByUnionIds(List<String> unionIds) {
        if (unionIds == null || unionIds.isEmpty()) {
            return Lists.newArrayList();
        }
        ZPExample example = new ZPExample(ZpWxOpenFans.class);
        example.or().andIn("unionId", unionIds);

        return fansMapper.selectByExample(example);
    }

    @Override
    @Async("heavyTaskExecutor")
    public void addAllFans(WxMpService wxMpService, Integer shId, String appId) {
        List<ZpWxOpenFans> fansList = getByShId(shId);
        Set<String> openIds = fansList.stream().map(ZpWxOpenFans::getOpenId).collect(Collectors.toSet());
        try {
            WxMpUserService userService = wxMpService.getUserService();
            WxMpUserList userList = userService.userList(null);
            batchInsertUserList(userList, userService, openIds, shId, appId);

            long total = userList.getTotal();
            int count = userList.getCount();
            String nextOpenId = userList.getNextOpenid();
            while (count < total) {
                WxMpUserList mpUserList = userService.userList(nextOpenId);
                batchInsertUserList(mpUserList, userService, openIds, shId, appId);

                count += mpUserList.getCount();
                nextOpenId = mpUserList.getNextOpenid();
            }
            WxMpTemplateIndustryEnum industry = getIndustry(wxMpService);
            if (industry == null || !industry.getCode().equals(WxMpTemplateIndustryEnum.PUBLIC_WORKS_NONPROFIT.code)) {
                logger.info("shId:{}, 模板消息行业：{}", shId, industry == null ? null : industry.secondClass);
                setIndustry(wxMpService);
            }
            addTemplate(wxMpService);
        } catch (Exception e) {
            logger.error("获取公众号粉丝列表失败！", e);
            if (e instanceof WxErrorException && ((WxErrorException) e).getError().getErrorCode() == 45009) {
                try {
                    wxMpService.clearQuota(appId);
                } catch (WxErrorException wxErrorException) {
                    logger.error(e.getMessage());
                }
            }
        }
    }

    private WxMpTemplateIndustryEnum getIndustry(WxMpService wxMpService) {
        try {
            WxMpTemplateIndustry industry = wxMpService.getTemplateMsgService().getIndustry();
            return industry.getPrimaryIndustry();
        } catch (WxErrorException e) {
            logger.error(e.getMessage(), e);
        }
        return null;
    }

    @Override
    public void setIndustry(WxMpService wxMpService) {
        WxMpTemplateIndustry industry = new WxMpTemplateIndustry();
        industry.setPrimaryIndustry(WxMpTemplateIndustryEnum.PUBLIC_WORKS_NONPROFIT);
        industry.setSecondIndustry(WxMpTemplateIndustryEnum.INTERMEDIARY_SERVICES);
        try {
            wxMpService.getTemplateMsgService().setIndustry(industry);
        } catch (WxErrorException e) {
            logger.error("设置公众号行业失败！", e);
        }
    }

    public List<WxMpTemplate> getPrivateTemplate(WxMpService wxMpService) {
        try {
            return wxMpService.getTemplateMsgService().getAllPrivateTemplate();
        } catch (WxErrorException e) {
            logger.error(e.getMessage(), e);
        }
        return Lists.newArrayList();
    }

    @Override
    public void addTemplate(WxMpService wxMpService) {
        try {
            List<WxMpTemplate> privateTemplate = getPrivateTemplate(wxMpService);
            List<String> existTmp;
            if (privateTemplate == null) {
                existTmp = new ArrayList<>();
            } else {
                existTmp = privateTemplate.stream().map(WxMpTemplate::getTitle).collect(Collectors.toList());
            }
            for (WxMpTemplateShortIdEnum wxMpTemplateShortIdEnum : WxMpTemplateShortIdEnum.values()) {
                if (!existTmp.contains(wxMpTemplateShortIdEnum.getTitle())) {
                    String template = wxMpService.getTemplateMsgService()
                            .addTemplate(wxMpTemplateShortIdEnum.getShortId());
                    logger.info("===========add_template result:{}", template);
                }
            }
        } catch (WxErrorException e) {
            logger.error(e.getMessage(), e);
        }
    }

    @Override
    public String getOpenIdByUnionId(String unionId, String appId) {
        ZPExample example = new ZPExample(ZpWxOpenFans.class);
        example.or().andEqualTo("unionId", unionId).andEqualTo("appId", appId)
                .andEqualTo("subscribe", 1);
        ZpWxOpenFans fans = fansMapper.selectByExampleLimitOne(example);
        return fans == null ? null : fans.getOpenId();
    }

    @Override
    public void insertMpInfo(WxOpenAuthorizerInfo authorizerInfo, Integer shId, String appId, Integer branchId) {
        ZpWxMpAuthorize mpAuthorize = getMpByShIdAndAppId(shId, appId);
        logger.info("=============公众号授权信息：{}", authorizerInfo);
        if (mpAuthorize == null) {
            mpAuthorize = new ZpWxMpAuthorize();
            mpAuthorize.setAppId(appId);
            mpAuthorize.setShId(shId);
            mpAuthorize.setCreateTime(new Date());
            mpAuthorize.setUpdateTime(new Date());
            mpAuthorize.setAuthorized(true);
            mpAuthorize.setBranchId(branchId);
            mpAuthorize.setHeadImg(authorizerInfo.getHeadImg());
            mpAuthorize.setNickname(authorizerInfo.getNickName());
            mpAuthorize.setType(authorizerInfo.getServiceTypeInfo() == 2 ? 2 : 1);
            mpAuthorizeMapper.insertSelective(mpAuthorize);
        } else {
            mpAuthorize.setAuthorized(true);
            mpAuthorize.setUpdateTime(new Date());
            mpAuthorize.setNickname(authorizerInfo.getNickName());
            mpAuthorize.setHeadImg(authorizerInfo.getHeadImg());
            mpAuthorize.setType(authorizerInfo.getServiceTypeInfo() == 2 ? 2 : 1);
            mpAuthorize.setBranchId(branchId);
            mpAuthorize.setUpdateTime(new Date());
            mpAuthorizeMapper.updateByPrimaryKeySelective(mpAuthorize);
        }
    }

    @Override
    public List<ZpWxMpAuthorize> getMpInfo(Integer shId, Integer branchId) {
        ZPExample example = new ZPExample(ZpWxMpAuthorize.class);
        example.or().andEqualTo("shId", shId).andEqualTo("branchId", branchId).andEqualTo("authorized", true);
        return mpAuthorizeMapper.selectByExample(example);
    }

    /**
     * 含各分支机构的已授权号。签名选号不能改成只查 branchId=0，否则和控制台列表看起来一致，分支机构的号会被漏掉。
     */
    @Override
    public List<ZpWxMpAuthorize> getAuthorizedMpByShId(Integer shId) {
        if (shId == null) {
            return new ArrayList<>();
        }
        ZPExample example = new ZPExample(ZpWxMpAuthorize.class);
        example.or().andEqualTo("shId", shId).andEqualTo("authorized", 1);
        return mpAuthorizeMapper.selectByExample(example);
    }

    @Override
    public List<String> getAuthByShId(Integer shId) {
        ZPExample example = new ZPExample(ZpWxMpAuthorize.class);
        example.or().andEqualTo("shId", shId);
        List<ZpWxMpAuthorize> authorizes = mpAuthorizeMapper.selectByExample(example);
        return authorizes.stream().map(ZpWxMpAuthorize::getAppId).collect(Collectors.toList());
    }

    @Override
    public void updateAuthorizeByAppId(String appId) {
        ZPExample example = new ZPExample(ZpWxMpAuthorize.class);
        example.or().andEqualTo("appId", appId);
        ZpWxMpAuthorize record = new ZpWxMpAuthorize();
        record.setAuthorized(false);
        mpAuthorizeMapper.updateByExampleSelective(record, example);
    }

    @Override
    public List<ZpWxMpAuthorize> getAuthAppIds() {
        ZPExample example = new ZPExample(ZpWxMpAuthorize.class);
        example.or().andEqualTo("authorized", 1);
        return mpAuthorizeMapper.selectByExample(example);
    }

    @Override
    public Map<String, Object> getFansByAppId(String appId, Integer page, Integer size) {
        PageHelper.startPage(page, size);
        List<ZpWxOpenFans> fans = getFansByAppId(appId);
        Map<String, Object> map = new HashMap<>();
        map.put("fans", fans);
        map.put("total", ((int) PageInfo.of(fans).getTotal()));
        return map;
    }

    @Override
    public List<ZpWxOpenFans> getFansByAppId(String appId) {
        ZPExample example = new ZPExample(ZpWxOpenFans.class);
        example.or().andEqualTo("appId", appId).andEqualTo("subscribe", 1);
        example.setOrderByClause("create_time desc");
        return fansMapper.selectByExample(example);
    }

    @Override
    public ZpWxMpAuthorize getAuthByAppId(String appId) {
        ZPExample example = new ZPExample(ZpWxMpAuthorize.class);
        example.or().andEqualTo("appId", appId);
        return mpAuthorizeMapper.selectByExampleLimitOne(example);
    }

    @Override
    public void batchUpdateFans(List<ZpWxOpenFans> fans) {
        fansMapper.batchUpdateSelective(fans);
    }

    @Override
    public ZpWxMpAuthorize getMpAppIdByShId(Integer shId, int type) {
        ZPExample example = new ZPExample(ZpWxMpAuthorize.class);
        example.or().andEqualTo("shId", shId).andEqualTo("authorized", 1).andEqualTo("type", type);
        return mpAuthorizeMapper.selectByExampleLimitOne(example);
    }

    @Override
    public Map<String, Object> getTmpMsgUsers(Integer shId, Integer userType, Integer jobId, Boolean expired,
                                              Integer roleCode, Integer page, Integer size) {
        ZpWxMpAuthorize authorize = getMpAppIdByShId(shId, 2);
        if (authorize == null) {
            throw new ValidateException("您未授权微信服务号， 无法发送模板消息！");
        }
        List<Integer> jobIds = null;
        if (roleCode != null) {
            jobIds = jobService.getJobIdsByLessRoleCode(roleCode, shId, null);
        }
        PageHelper.startPage(page, size);
        List<TmpMsgUser> tmpMsgUsers = fansMapper
                .getTmpMsgUsers(shId, userType, jobId, expired, jobIds, authorize.getAppId());

        Map<String, Object> map = new HashMap<>();
        map.put("total", ((int) PageInfo.of(tmpMsgUsers).getTotal()));
        map.put("list", tmpMsgUsers);
        return map;
    }

    @Override
    public Map<String, TmpMsgUserInfo> getMemberInfoByMpOpenId(String openIds) {
        List<TmpMsgUserInfo> userList = fansMapper.getMemberInfoByMpOpenId(Arrays.asList(openIds.split(",")));
        return userList.stream().collect(Collectors.toMap(TmpMsgUserInfo::getOpenId, e -> e));
    }

    @Override
    public String getAllOpenIds(String appId) {
        ZPExample example = new ZPExample(ZpWxOpenFans.class);
        example.or().andEqualTo("appId", appId).andEqualTo("subscribe", 1);
        example.selectProperties("openId");
        List<ZpWxOpenFans> fansList = fansMapper.selectByExample(example);
        return fansList.stream().map(ZpWxOpenFans::getOpenId).collect(Collectors.joining(","));
    }

    @Override
    public ZpWxMpAuthorize getMpInfoByType(Integer shId, int type) {
        ZPExample example = new ZPExample(ZpWxMpAuthorize.class);
        example.or().andEqualTo("shId", shId).andEqualTo("type", type).andEqualTo("authorized", 1);
        return mpAuthorizeMapper.selectByExampleLimitOne(example);
    }

    @Override
    public Map<Long, String> getMpOpenIdByUserIds(Integer shId, List<Long> userIds, String appId) {
        if (userIds.isEmpty()) {
            return new HashMap<>(0);
        }
        List<XhyUserMpOpenId> list = fansMapper.getMpOpenIdByUserIds(shId, userIds, appId);
        return list.stream().collect(Collectors.toMap(XhyUserMpOpenId::getUserId, XhyUserMpOpenId::getMpOpenId, (a, b) -> a));
    }

    @Override
    public void deleteMpAuth(Integer shId, String appId) {
        ZPExample example = new ZPExample(ZpWxMpAuthorize.class);
        example.or().andEqualTo("shId", shId).andEqualTo("appId", appId);
        mpAuthorizeMapper.deleteByExample(example);
    }

    private ZpWxMpAuthorize getMpByShIdAndAppId(Integer shId, String appId) {
        ZPExample example = new ZPExample(ZpWxMpAuthorize.class);
        example.or().andEqualTo("shId", shId).andEqualTo("appId", appId);
        return mpAuthorizeMapper.selectByExampleLimitOne(example);
    }

    private void batchInsertUserList(WxMpUserList userList, WxMpUserService userService, Set<String> openIds,
                                     Integer shId, String appId) throws WxErrorException {
        List<ZpWxOpenFans> fans = new ArrayList<>();
        List<ZpWxOpenFans> updates = new ArrayList<>();
        for (String openid : userList.getOpenids()) {
            WxMpUser mpUser = userService.userInfo(openid);

            if (mpUser != null) {
                if (!openIds.contains(openid)) {
                    ZpWxOpenFans wxOpenFans = new ZpWxOpenFans();
                    wxOpenFans.setShId(shId);
                    wxOpenFans.setCreateTime(new Date(mpUser.getSubscribeTime() * 1000));
                    wxOpenFans.setUnionId(mpUser.getUnionId());
                    wxOpenFans.setOpenId(mpUser.getOpenId());
                    wxOpenFans.setNickname(mpUser.getNickname());
                    wxOpenFans.setAvatar(mpUser.getHeadImgUrl());
                    wxOpenFans.setAppId(appId);
                    wxOpenFans.setSubscribe(mpUser.getSubscribe());
                    wxOpenFans.setUpdateTime(new Date());
                    fans.add(wxOpenFans);
                    //数量达到100时写入数据库
                    if (fans.size() == 100) {
                        fansMapper.batchInsertSelectiveWithoutGeneratedKeys(fans);
                        fans.clear();
                    }
                } else {
                    if (StringUtils.isNotBlank(mpUser.getUnionId())) {
                        ZpWxOpenFans wxOpenFans = new ZpWxOpenFans();
                        wxOpenFans.setUnionId(mpUser.getUnionId());
                        wxOpenFans.setShId(shId);
                        wxOpenFans.setAppId(appId);
                        wxOpenFans.setOpenId(mpUser.getOpenId());
                        updates.add(wxOpenFans);
                    }
                    //数量达到100时写入数据库
                    if (updates.size() == 100) {
                        fansMapper.batchUpdateSelective(updates);
                        updates.clear();
                    }
                }
            }
        }

        if (!fans.isEmpty()) {
            fansMapper.batchInsertSelectiveWithoutGeneratedKeys(fans);
        }
        if (!updates.isEmpty()) {
            fansMapper.batchUpdateSelective(updates);
        }
    }

    private List<ZpWxOpenFans> getByShId(Integer shId) {
        ZPExample example = new ZPExample(ZpWxOpenFans.class);
        example.or().andEqualTo("shId", shId);
        return fansMapper.selectByExample(example);
    }

}
