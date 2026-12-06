package com.shy.db.service.impl;

import cn.hutool.core.exceptions.ValidateException;
import com.alibaba.fastjson.JSONObject;
import com.shy.common.auth.entity.XhyPrincipal;
import com.shy.common.bo.ChamberBo;
import com.shy.common.bo.JobItemSetting;
import com.shy.common.client.InfoClient;
import com.shy.common.enums.Constants;
import com.shy.common.event.ChamberInitEvent;
import com.shy.common.event.ChamberUpdateEvent;
import com.shy.common.mybatis.annotation.DataSource;
import com.shy.common.mybatis.enums.DataSourceType;
import com.shy.common.util.*;
import com.shy.common.vo.ChamberBaseConfig;
import com.shy.common.vo.ChamberDetail;
import com.shy.common.vo.ChamberMiniDetail;
import com.shy.db.dao.TkChamberMapper;
import com.shy.db.dao.ZpChamberContactMapper;
import com.shy.db.dao.ZpChamberDiscountMapper;
import com.shy.db.dao.ZpChamberVersionMapper;
import com.shy.db.entity.*;
import com.shy.db.service.ChamberConfigService;
import com.shy.db.service.ChamberService;
import com.shy.db.util.ZPExample;
import com.shy.db.vo.ChamberInfo;
import com.shy.db.vo.SimpleChamberInfo;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tk.mybatis.mapper.entity.Example.Criteria;
import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2020/8/6
 */
@Service
public class ChamberServiceImpl implements ChamberService {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(ChamberServiceImpl.class);
    /**
     * 优惠类型（zp_chamber_discount.type）：1 会员等级折扣 2 任职折扣，同一协会各一行
     */
    private static final int DISCOUNT_TYPE_MEMBER = 1;
    private static final int DISCOUNT_TYPE_OFFER = 2;
    @Autowired
    private TkChamberMapper chamberMapper;
    @Autowired
    private WxQrCodeUtil wxQrCodeUtil;
    @Autowired
    private ChamberConfigService chamberConfigService;
    @Autowired
    private ZpChamberContactMapper contactMapper;
    @Autowired
    private RedisUtil redisUtil;
    @Autowired
    private ZpChamberVersionMapper chamberVersionMapper;
    @Resource
    private ZpChamberDiscountMapper chamberDiscountMapper;
    @Autowired
    private ApplicationContext applicationContext;
    @Autowired
    private InfoClient infoClient;

    @Override
    public Integer selectShIdByName(String username) {
        ZPExample example = new ZPExample(TkChamber.class);
        example.or().andEqualTo("name", username).andEqualTo("deleted", 0);
        example.selectProperties("id", "name");
        TkChamber chamber = chamberMapper.selectByExampleLimitOne(example);
        return chamber == null ? null : chamber.getId();
    }

    /**
     * 查询协会详情
     * @param shId 协会id
     * @return
     */
    @Override
    public ChamberInfo getDetail(Integer shId) {
        TkChamber chamber = chamberMapper.selectByPrimaryKey(shId);
        if (null == chamber || chamber.getDeleted() == 1) {
            log.info("=========未找到商会信息,shId:{}", shId);
            throw new ValidateException("未找到社团信息！");
        }
        XhyMinaStyleConfig styleConfig = chamberConfigService.getMinaStyleConfig(shId);
        XhyGlobalConfig globalConfig = chamberConfigService.getGlobalConfig(shId);
        ChamberInfo chamberInfo = new ChamberInfo();
        BeanUtils.copyProperties(chamber, chamberInfo);
        BeanUtils.copyProperties(styleConfig, chamberInfo);
        BeanUtils.copyProperties(globalConfig, chamberInfo);
        chamberInfo.setLogo(chamber.getLogo());
        chamberInfo.setPurpose(chamber.getPurpose());
        return chamberInfo;
    }

    @Override
    public TkChamber findById(Integer shId) {
        return chamberMapper.selectByPrimaryKey(shId);
    }

    @Override
    @DataSource(DataSourceType.WRITE)
    public String getWxacode(Integer id) {
        TkChamber chamber = chamberMapper.selectByPrimaryKey(id);
        if (chamber == null) {
            return "";
        }
        if (StringUtils.isNotEmpty(chamber.getWxacode())) {
            return chamber.getWxacode();
        }
        return createNewWxacode(id);
    }

    @Override
    public void reduceChamberSmsNumber(Integer shId, int num) {
        chamberMapper.reduceChamberSmsNumber(shId, num);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int update(ChamberInfo chamber) {
        TkChamber old = chamberMapper.selectByPrimaryKey(chamber.getId());
        BeanUtils.copyProperties(chamber, old);
        chamberMapper.updateByPrimaryKeySelective(old);
        XhyMinaStyleConfig minaStyleConfig = chamberConfigService.getMinaStyleConfig(chamber.getId());
        minaStyleConfig.setMinaCopyright(chamber.getMinaCopyright());
        chamberConfigService.updateMinaStyleConfig(minaStyleConfig);
        XhyGlobalConfig globalConfig = new XhyGlobalConfig();
        BeanUtils.copyProperties(chamber, globalConfig);
        chamberConfigService.updateGlobalConfig(globalConfig);
        //发布变动事件
        applicationContext.publishEvent(new ChamberUpdateEvent(old.getId()));
        //官网导航缓存实际 key 带 siteId(PC_WEB_NAVIGATION:{shId}:{siteId})，必须按前缀批量删除
        redisUtil.batchDel(Constants.PC_WEB_NAVIGATION + chamber.getId() + ":");
        return 1;
    }

    @Override
    public List<Integer> selectShIdList(Integer chamberType) {
        ZPExample example = new ZPExample(TkChamber.class);
        Criteria criteria = example.or().andEqualTo("deleted", 0);
        example.selectProperties("id");
        if (chamberType != null) {
            criteria.andEqualTo("chamberType", chamberType);
        }
        List<TkChamber> list = chamberMapper.selectByExample(example);
        return list.stream().map(TkChamber::getId).collect(Collectors.toList());
    }

    @Override
    public String createNewWxacode(Integer id) {
        TkChamber chamber = chamberMapper.selectByPrimaryKey(id);
        if (chamber == null) {
            return null;
        }
        String path = "pages/start/start";
        String result = wxQrCodeUtil.getWxaCodeUnLimit(chamber.getAppid(), chamber.getSecret(), path, id, "", false);
        String applyPath = "package-member/pages/preface/preface";
        String applyCode = wxQrCodeUtil.getWxaCodeUnLimit(chamber.getAppid(), chamber.getSecret(), applyPath, id, "", false);
        chamber.setWxacode(result);
        chamber.setApplyCode(applyCode);
        chamberMapper.updateByPrimaryKeySelective(chamber);
        redisUtil.batchDel(Constants.PC_WEB_NAVIGATION + id + ":");
        return result;
    }

    @Override
    public String getSmsClose(Integer shId) {
        return chamberMapper.selectCloseSmsByShId(shId);
    }

    /**
     * 添加协会
     *
     * @param chamberInfo 协会信息
     * @param principal   操作用户id
     * @return
     * @throws Exception
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Integer addChamber(ChamberBo chamberInfo, XhyPrincipal principal) {
        Integer shId = selectShIdByName(chamberInfo.getName());
        if (shId != null) {
            throw new ValidateException("已有同名商会存在，id:" + shId);
        }
        chamberInfo.setSmsNumber(100);
        TkChamber chamber = new TkChamber();
        BeanUtils.copyProperties(chamberInfo, chamber);
        chamberMapper.insertSelective(chamber);
        shId = chamber.getId();
        // 初始化栏目
        infoClient.initCategory(shId, 0, chamber.getChamberType());
        chamberInfo.setId(shId);
        applicationContext.publishEvent(new ChamberInitEvent(chamberInfo, principal));
        return shId;
    }

    @Override
    public void updateChamberCloseSmsById(Integer shId, Integer type, String id) {
        String smsClose = chamberMapper.selectCloseSmsByShId(shId);
        String resultSmsClose;
        if (type == 1) {
            resultSmsClose = addCloseSms(smsClose, id);
        } else {
            resultSmsClose = removeCloseSms(smsClose, id);
        }
        chamberMapper.updateChamberCloseSms(shId, resultSmsClose);
    }

    public String addCloseSms(String smsClose, String id) {
        if (StringUtils.isEmpty(smsClose)) {
            return id;
        } else {
            return smsClose + "," + id;
        }
    }

    public String removeCloseSms(String smsClose, String id) {
        if (StringUtils.isEmpty(smsClose)) {
            return "";
        } else {
            List<String> list = new ArrayList<>(Arrays.asList(smsClose.split(",")));
            list.remove(id);
            return String.join(",", list);
        }
    }

    @Override
    public List<TkChamber> getChamberNameListForProviderApply(String chamberName) {
        ZPExample example = new ZPExample(TkChamber.class);
        Criteria criteria = example.or();
        criteria.andEqualTo("deleted", 0);
        example.selectProperties("id", "name");
        if (StringUtils.isNotBlank(chamberName)) {
            criteria.andLike("name", "%" + chamberName + "%");
        }
        return chamberMapper.selectByExample(example);
    }

    @Override
    public String getNativeRegionCode(int shId) {
        XhyPhoneListConfig config = chamberConfigService.getPhotoListConfig(shId);
        if (config == null || StringUtils.isBlank(config.getNativeCode()) || config.getNativeLevel() == null || config.getNativeLevel() == 3) {
            return "%%";
        }
        return config.getNativeCode().substring(0, config.getNativeLevel() == 1 ? 2 : 4) + "%";
    }

    @Override
    public void updateById(TkChamber chamber) {
        chamberMapper.updateByPrimaryKeySelective(chamber);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void bindingChamber(List<Integer> shIds, Long saleId) {
        //更新商会的销售Id
        ZPExample example = new ZPExample(TkChamber.class);
        example.or().andIn("id", shIds);
        TkChamber chamber = new TkChamber();
        chamber.setSaleId(saleId);
        chamberMapper.updateByExampleSelective(chamber, example);
    }

    @Override
    public List<SimpleChamberInfo> getSimpleChamberInfos(Integer shId, String chamberName) {
        ZPExample example = new ZPExample(TkChamber.class);
        example.or().andNotEqualTo("id", shId).andEqualTo("deleted", 0).andLike("name", "%" + chamberName + "%");
        example.selectProperties("id", "name");
        return chamberMapper.selectByExample(example).stream().map(e -> {
            SimpleChamberInfo chamberInfo = new SimpleChamberInfo();
            chamberInfo.setShId(e.getId());
            chamberInfo.setChamberName(e.getName());
            return chamberInfo;
        }).collect(Collectors.toList());
    }

    @Override
    @DataSource(DataSourceType.WRITE)
    public ZpChamberContact getContactDetail(Integer shId) {
        ZpChamberContact chamberContact = contactMapper.selectByPrimaryKey(shId);
        if (chamberContact == null) {
            chamberContact = new ZpChamberContact();
            chamberContact.setId(shId);
            chamberContact.setCreateTime(new Date());
            chamberContact.setUpdateTime(new Date());
            contactMapper.insertSelective(chamberContact);
        }
        return chamberContact;
    }

    @Override
    public void updateContact(ZpChamberContact contact) {
        contact.setUpdateTime(new Date());
        contactMapper.updateByPrimaryKeySelective(contact);
    }

    @Override
    public TkChamber getByName(String chamberName) {
        ZPExample example = new ZPExample(TkChamber.class);
        example.or().andEqualTo("name", chamberName).andEqualTo("deleted", 0);
        return chamberMapper.selectByExampleLimitOne(example);
    }

    @Override
    public Map<Integer, TkChamber> getNameByIds(List<Integer> shIds) {
        ZPExample example = new ZPExample(TkChamber.class);
        example.or().andIn("id", shIds);
        return chamberMapper.selectByExample(example).stream().collect((Collectors.toMap(TkChamber::getId, e -> e)));
    }

    @Override
    public ZpChamberVersion getVersion(Integer shId) {
        ZPExample example = new ZPExample(ZpChamberVersion.class);
        example.and().andEqualTo("shId", shId).andEqualTo("deleted", false);
        return chamberVersionMapper.selectByExampleLimitOne(example);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveChamberDiscount(ZpChamberDiscount chamberDiscount) {
        JSONObject couponConfig = chamberDiscount.getCouponConfig();
        if (couponConfig != null) {
            // 会员折扣/任职折扣两个开关同存 coupon_config：按键合并写回，避免两个配置页各带自己那个键时互相覆盖
            if (couponConfig.containsKey("discount") || couponConfig.containsKey("offerDiscount")) {
                XhyGlobalConfig dbGlobalConfig = chamberConfigService.getGlobalConfig(chamberDiscount.getShId());
                JSONObject mergedConfig = new JSONObject();
                if (dbGlobalConfig != null && CommonUtil.isNotBlank(dbGlobalConfig.getCouponConfig())) {
                    mergedConfig = JSONObject.parseObject(dbGlobalConfig.getCouponConfig());
                }
                mergedConfig.putAll(couponConfig);
                //保存折扣开关
                XhyGlobalConfig globalConfig = new XhyGlobalConfig();
                globalConfig.setId(chamberDiscount.getShId());
                globalConfig.setCouponConfig(mergedConfig.toJSONString());
                chamberConfigService.updateGlobalConfig(globalConfig);
                // 优惠类型：1 会员等级折扣（默认，兼容老前端不传 type） 2 任职折扣
                int type = chamberDiscount.getType() == null ? DISCOUNT_TYPE_MEMBER : chamberDiscount.getType();
                // 各自开关只决定自己那份配置是否落库
                boolean openSwitch = type == DISCOUNT_TYPE_OFFER ? Boolean.TRUE.equals(couponConfig.getBoolean("offerDiscount")) : Boolean.TRUE.equals(couponConfig.getBoolean("discount"));
                ZpChamberDiscount dbChamberDiscount = getChamberDiscountByType(chamberDiscount.getShId(), type);
                if (openSwitch) {
                    // 前端把折扣值清空时传的是空值，统一按 10 折（不打折）保存，避免落库 null 让算价取不到折扣
                    fillDefaultDiscount(chamberDiscount.getConfig());
                    //打开折扣 保存或者更新折扣信息
                    if (dbChamberDiscount != null) {
                        chamberDiscount.setId(dbChamberDiscount.getId());
                        chamberDiscount.setType((short) type);
                        chamberDiscount.setUpdateTime(new Date());
                        chamberDiscountMapper.updateByPrimaryKeySelective(chamberDiscount);
                    } else {
                        chamberDiscount.setType((short) type);
                        chamberDiscount.setDeleted(false);
                        chamberDiscount.setUpdateTime(new Date());
                        chamberDiscount.setCreateTime(new Date());
                        chamberDiscountMapper.insertSelective(chamberDiscount);
                    }
                }
            }
        }
    }

    @Override
    public ZpChamberDiscount getChamberDiscount(Integer shId) {
        return getChamberDiscountByType(shId, DISCOUNT_TYPE_MEMBER);
    }

    @Override
    public ZpChamberDiscount getOfferChamberDiscount(Integer shId) {
        return getChamberDiscountByType(shId, DISCOUNT_TYPE_OFFER);
    }

    /**
     * 按优惠类型（1 会员等级折扣 / 2 任职折扣）取该协会唯一一行配置
     */
    private ZpChamberDiscount getChamberDiscountByType(Integer shId, int type) {
        ZPExample example = new ZPExample(ZpChamberDiscount.class);
        example.and().andEqualTo("shId", shId).andEqualTo("type", type).andEqualTo("deleted", false);
        return chamberDiscountMapper.selectByExampleLimitOne(example);
    }

    /**
     * 折扣配置空值兜底：折扣未填或被前端清空时按 10 折（原价）保存
     */
    private void fillDefaultDiscount(List<JobItemSetting> config) {
        if (config == null || config.isEmpty()) {
            return;
        }
        for (JobItemSetting item : config) {
            if (item != null && item.getDiscount() == null) {
                item.setDiscount(BigDecimal.TEN);
            }
        }
    }

    @Override
    public List<Integer> getIdsByProductId(int productId) {
        ZPExample example = new ZPExample(TkChamber.class);
        example.or().andEqualTo("deleted", 0).andGreaterThanOrEqualTo("productId", productId);
        example.selectProperties("id");
        return chamberMapper.selectByExample(example).stream().map(TkChamber::getId).collect(Collectors.toList());
    }

    @Override
    public List<TkChamber> findAll() {
        ZPExample example = new ZPExample(TkChamber.class);
        example.or().andEqualTo("deleted", 0);
        return chamberMapper.selectByExample(example);
    }

    /**
     * 获取预警信息
     */
    @Override
    public List<String> getWarnMessages() {
        List<String> proMessages = new ArrayList<>();
        // 暂时不提醒短信
        List<TkChamber> chambers = findAll();
        for (TkChamber eachChamber : chambers) {
            // 过滤不合作的协会
            if (eachChamber.getCooperateStatus() == null || !eachChamber.getCooperateStatus()) {
                continue;
            }
            String chamberName = eachChamber.getName();
            if (chamberName == null) {
                continue;
            }
            // 协会名称特殊处理
            chamberName = "<font color=red>【" + chamberName + "】</font>";
            Date expireTime = eachChamber.getExpireTime();
            // xx协会的产品将于xx日期到期，距到期还有 num 天. 三十天内到期提醒
            String proExpireMessage = getExpireMessage(chamberName, expireTime, 1);
            if (CommonUtil.isNotBlank(proExpireMessage)) {
                proMessages.add(proExpireMessage);
            }
        }
        List<String> result = new ArrayList<>();
        // 合并结果 根据 mergeCount 合并消息
        // 修改合并逻辑
        addResults(result, proMessages);
        return result;
    }

    @Override
    public ChamberDetail chamberDetail(Integer id) {
        TkChamber chamber = chamberMapper.selectByPrimaryKey(id);
        AssertUtils.error(chamber == null, "未找到协会信息！");
        ChamberDetail detail = new ChamberDetail();
        detail.setChamberType(chamber.getChamberType());
        detail.setLogo(chamber.getLogo());
        detail.setPurpose(chamber.getPurpose());
        detail.setWxacode(chamber.getWxacode());
        detail.setAddress(chamber.getAddress());
        detail.setName(chamber.getName());
        detail.setShortName(chamber.getShortName());
        detail.setHaveBranch(chamber.getHaveBranch());
        XhyGlobalConfig globalConfig = chamberConfigService.getGlobalConfig(id);
        detail.setCommentType(globalConfig.getCommentType());
        detail.setDefaultArea(globalConfig.getDefaultArea());
        detail.setMemberApplyTips(globalConfig.getMemberApplyTips());
        detail.setSupportOverseasUser(globalConfig.getSupportOverseasUser());
        XhyMinaStyleConfig minaStyleConfig = chamberConfigService.getMinaStyleConfig(id);
        detail.setIconShape(minaStyleConfig.getIconShape());
        detail.setMinaCopyright(minaStyleConfig.getMinaCopyright());
        detail.setWxSkin(minaStyleConfig.getWxSkin());
        return detail;
    }

    @Override
    public void updateBaseConfig(ChamberBaseConfig baseConfig) {
        TkChamber chamber = new TkChamber();
        BeanUtils.copyProperties(baseConfig, chamber);
        chamber.setId(baseConfig.getShId());
        chamber.setUpdateTime(new Date());
        chamberMapper.updateByPrimaryKeySelective(chamber);
    }

    @Override
    public ChamberBaseConfig getBaseInfo(Integer shId) {
        TkChamber chamber = chamberMapper.selectByPrimaryKey(shId);
        ChamberBaseConfig baseConfig = new ChamberBaseConfig();
        BeanUtils.copyProperties(chamber, baseConfig);
        return baseConfig;
    }

    @Override
    public List<Integer> getShIdByChamberName(String chamberName) {
        ZPExample example = new ZPExample(TkChamber.class);
        example.and().andLike("name", "%" + chamberName + "%").andEqualTo("deleted", 0);
        List<TkChamber> list = chamberMapper.selectByExample(example);
        return list.stream().map(TkChamber::getId).collect(Collectors.toList());
    }

    /**
     * 将预警信息数组 合并
     *
     * @param result   结果
     * @param messages 预警信息数组
     */
    private void addResults(List<String> result, List<String> messages) {
        if (messages == null || messages.isEmpty()) {
            return;
        }
        // 排序 这里要根据 "距离到期还有{day}天到期" 排序 day数量小的要放前面 当天到期的没有距离到期这段话
        messages.sort(Comparator.comparing(this::extractDays));
        result.add(DateUtils.getDate() + "告警:\n" + StringUtils.join(messages, "\n"));
    }

    /**
     * 提取消息String中的剩余天数
     *
     * @param message 一条消息String
     */
    private int extractDays(String message) {
        int leftDayNum = 0;
        try {
            // 找到截取下表
            int index = message.indexOf("距到期还有");
            if (index == -1) {
                // 当天提醒 就没有距到期还有 这段话
                leftDayNum = -1;
            } else {
                // 取出距到期还有 后面的天数
                String daysString = message.substring(index + 5).replace("天。", "");
                leftDayNum = Integer.parseInt(daysString);
            }
        } catch (Exception e) {
            log.error(e.getMessage(), e);
        }
        return leftDayNum;
    }

    /**
     * 根据 过期时间生成提醒信息
     *
     * @param chamberName 协会名称
     * @param expireTime  过期时间
     * @param type        类型 1 为产品 2为 网站ssl证书
     * @return 提醒信息
     */
    private String getExpireMessage(String chamberName, Date expireTime, Integer type) {
        // 修改过期时间的检测机制，现在是一个月内的，都会提醒
        int expiredDay = checkExpiredTime(expireTime);
        if (expiredDay < 0) {
            return "";
        }
        StringBuilder message = new StringBuilder();
        message.append(chamberName).append("的").append(type == 1 ? "产品" : "网站SSL证书");
        if (expiredDay > 0) {
            // 三十天内会过期
            message.append("将于").append(DateUtils.formatDate(expireTime)).append("到期，距到期还有").append(expiredDay).append("天。");
        } else {
            // 当天 提醒
            message.append("将于今日(").append(DateUtils.formatDate(expireTime)).append(")到期。");
        }
        return message.toString();
    }

    /**
     * 校验过期时间
     *
     * @param expireTime 过期时间
     * @return 还有多久过期 -1 表示 不提醒时间 [0, 30] 返回还有多少天过期
     */
    private Integer checkExpiredTime(Date expireTime) {
        if (expireTime == null) {
            return -1;
        }
        // 获取过期时间与今天的天数差
        int expireDays = DateUtils.daysOfTwo(new Date(), expireTime);
        if (0 <= expireDays && expireDays <= 30) {
            return expireDays;
        }
        return -1;
    }

    @Override
    public String getApplyCode(Integer id) {
        // 获取新的二维码
        TkChamber chamber = chamberMapper.selectByPrimaryKey(id);
        return chamber.getApplyCode();
    }

    public ZpChamberVersion getChamberVersion(Integer shId) {
        ZPExample example = new ZPExample(ZpChamberVersion.class);
        example.or().andEqualTo("shId", shId);
        return chamberVersionMapper.selectByExampleLimitOne(example);
    }

    @Override
    public void addOrUpdateChamberVersion(Integer shId, String wxVersion) {
        ZpChamberVersion chamberVersion = getChamberVersion(shId);
        Date now = new Date();
        TkChamber chamber = chamberMapper.selectByPrimaryKey(shId);
        if (chamber == null) {
            throw new ValidateException("未找到协会信息！");
        }
        if (chamberVersion == null) {
            chamberVersion = new ZpChamberVersion();
            chamberVersion.setShId(shId);
            chamberVersion.setAppId(chamber.getAppid());
            chamberVersion.setShName(chamber.getName());
            chamberVersion.setSubmitVersion(wxVersion);
            chamberVersion.setUpdateTime(now);
            chamberVersion.setCreateTime(now);
            chamberVersion.setAuditStatus(0);
            chamberVersionMapper.insertSelective(chamberVersion);
        } else {
            chamberVersion.setAppId(chamber.getAppid());
            chamberVersion.setShName(chamber.getName());
            chamberVersion.setAuditStatus(0);
            chamberVersion.setSubmitVersion(wxVersion);
            chamberVersion.setUpdateTime(now);
            chamberVersionMapper.updateByPrimaryKeySelective(chamberVersion);
        }
    }

    public List<ZpChamberVersion> getChamberVersionByAppId(String appId) {
        ZPExample example = new ZPExample(ZpChamberVersion.class);
        example.or().andEqualTo("appId", appId);
        return chamberVersionMapper.selectByExample(example);
    }

    @Override
    public void updateByMinaStatus(Integer id, Integer status) {
        TkChamber chamber = new TkChamber();
        chamber.setId(id);
        chamber.setMinaStatus(status == 1);
        chamberMapper.updateByPrimaryKeySelective(chamber);
    }

    public void updateChamberVersion(ZpChamberVersion version) {
        ZPExample example = new ZPExample(ZpChamberVersion.class);
        example.or().andEqualTo("shId", version.getShId());
        chamberVersionMapper.updateByExampleSelective(version, example);
    }

    @Override
    public List<Integer> getRelationShIds(String chamberName, Long saleId, Long supportId) {
        return chamberMapper.getChamberList(chamberName, null, saleId, null, null, supportId, null, null, null, "create_time").stream().map(TkChamber::getId).collect(Collectors.toList());
    }

    @Override
    public ChamberMiniDetail getMiniDetail(Integer shId) {
        TkChamber chamber = chamberMapper.selectByPrimaryKey(shId);
        if (chamber == null || chamber.getDeleted() == 1) {
            throw new ValidateException("未找到社团信息！");
        }
        ChamberMiniDetail miniDetail = new ChamberMiniDetail();
        // 设置基础商会信息
        miniDetail.setName(chamber.getName());
        miniDetail.setLogo(chamber.getLogo());
        miniDetail.setWxacode(chamber.getWxacode());
        miniDetail.setChamberType(chamber.getChamberType());
        miniDetail.setShortName(chamber.getShortName());
        miniDetail.setPurpose(chamber.getPurpose());
        return miniDetail;
    }
}
