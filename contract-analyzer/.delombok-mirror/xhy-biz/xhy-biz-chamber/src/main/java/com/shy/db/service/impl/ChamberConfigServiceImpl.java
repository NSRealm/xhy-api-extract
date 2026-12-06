package com.shy.db.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.bean.copier.CopyOptions;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.exceptions.ValidateException;
import cn.hutool.core.lang.TypeReference;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.shy.common.bo.CategoryBo;
import com.shy.common.bo.ChamberBo;
import com.shy.common.enums.Constants;
import com.shy.common.event.ChamberInitEvent;
import com.shy.common.util.RedisUtil;
import com.shy.common.bo.BranchColumnConfig;
import com.shy.common.client.InfoClient;
import com.shy.common.dto.MyMenuConfigJson;
import com.shy.common.util.JsonUtils;
import com.shy.db.bo.MinaBottomConfigBo;
import com.shy.db.dao.*;
import com.shy.db.dto.ChamberSetting;
import com.shy.db.entity.*;
import com.shy.db.enums.BranchColumnTypeEnum;
import com.shy.db.service.ChamberConfigService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;
import javax.annotation.Resource;
import java.util.*;

/**
 * @author lxl
 * @Description
 * @createTime 2024年03月21日 17:31:00
 */
@Service
public class ChamberConfigServiceImpl implements ChamberConfigService {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(ChamberConfigServiceImpl.class);
    private static final int MEMBER_FEE_ARREARS_DAYS_MAX = 3650;
    @Autowired
    private XhyGlobalConfigMapper globalConfigMapper;
    @Autowired
    private XhyPhoneListConfigMapper phoneListConfigMapper;
    @Autowired
    private XhyMinaStyleConfigMapper minaStyleConfigMapper;
    @Autowired
    private RedisUtil redisUtil;
    @Resource
    private InfoClient infoClient;

    @Override
    public XhyGlobalConfig getGlobalConfig(Integer shId) {
        return globalConfigMapper.selectByPrimaryKey(shId);
    }

    @Override
    public XhyMinaStyleConfig getMinaStyleConfig(Integer shId) {
        return minaStyleConfigMapper.selectByPrimaryKey(shId);
    }

    @Override
    public void updateMinaStyleConfig(XhyMinaStyleConfig minaStyleConfig) {
        XhyMinaStyleConfig exist = minaStyleConfigMapper.selectByPrimaryKey(minaStyleConfig.getId());
        if (exist != null) {
            // 只合并非 null 属性，避免前端未传的字段被覆盖为 null
            BeanUtil.copyProperties(minaStyleConfig, exist, CopyOptions.create().setIgnoreNullValue(true));
            // layerBgColor、minaBgColor 需要支持更新为 null，单独覆盖
            exist.setLayerBgColor(minaStyleConfig.getLayerBgColor());
            exist.setMinaBgColor(minaStyleConfig.getMinaBgColor());
            exist.setUpdateTime(new Date());
            minaStyleConfigMapper.updateByPrimaryKey(exist);
        } else {
            minaStyleConfig.setUpdateTime(new Date());
            minaStyleConfigMapper.updateByPrimaryKeySelective(minaStyleConfig);
        }
        //官网导航缓存实际 key 带 siteId，按前缀批量删除，避免误删其他协会(前缀为别的 shId)的缓存
        redisUtil.batchDel(Constants.PC_WEB_NAVIGATION + minaStyleConfig.getId() + ":");
    }

    @Override
    public void updatePhoneListConfig(XhyPhoneListConfig phoneListConfig) {
        phoneListConfig.setUpdateTime(new Date());
        phoneListConfigMapper.updateByPrimaryKeySelective(phoneListConfig);
    }

    @Override
    public boolean oweFeeDisplay(Integer shId) {
        XhyGlobalConfig chamberSetting = getGlobalConfig(shId);
        //如果设置会员到期不显示，则将到期会员的证书剔除
        return chamberSetting.getCertConfig() != null && chamberSetting.getCertConfig().isOweFeeDisplay();
    }

    @Override
    public boolean isHideOweFee(Integer shId) {
        XhyPhoneListConfig phoneListConfig = getPhotoListConfig(shId);
        // 默认 false：会员名录展示欠费会员
        return phoneListConfig != null && Boolean.TRUE.equals(phoneListConfig.getHideOweFee());
    }

    @Override
    public int getMemberNoGenType(Integer shId, Integer memberType) {
        // 先查询会员编号生成的配置
        XhyGlobalConfig chamberSetting = getGlobalConfig(shId);
        // 先查询会员编号生成的配置
        if (chamberSetting == null) {
            throw new ValidateException("协会信息有误！");
        }
        Boolean sharedMemberNoRule = chamberSetting.getSharedMemberNoRule();
        // 公用编号规则类型
        if (sharedMemberNoRule == null || sharedMemberNoRule) {
            return 2;
        }
        if (memberType == null) {
            throw new ValidateException("未设置会员类型！不能生成编号！");
        }
        // 不是公用的会员编号规则 就根据会员类型设置对应的编号规则类型
        return memberType == 1 ? 3 : 4;
    }

    @Override
    public XhyPhoneListConfig getPhotoListConfig(Integer shId) {
        return phoneListConfigMapper.selectByPrimaryKey(shId);
    }

    @EventListener(ChamberInitEvent.class)
    public void initConfig(ChamberInitEvent event) {
        ChamberBo chamberBo = event.getChamberBo();
        XhyGlobalConfig gc = new XhyGlobalConfig();
        BeanUtils.copyProperties(chamberBo, gc);
        gc.setCreateTime(new Date());
        // 新协会默认关闭自动短信，需在控制台确认后再开启
        gc.setAutoSmsEnabled(false);
        globalConfigMapper.insertSelective(gc);
        XhyMinaStyleConfig styleConfig = defaultMinaStyleConfig(chamberBo.getId());
        minaStyleConfigMapper.insertSelective(styleConfig);
        XhyPhoneListConfig phoneListConfig = new XhyPhoneListConfig();
        phoneListConfig.setId(chamberBo.getId());
        phoneListConfig.setCreateTime(new Date());
        phoneListConfigMapper.insertSelective(phoneListConfig);
    }

    private XhyMinaStyleConfig defaultMinaStyleConfig(Integer shId) {
        String myMenuConfig = "[{\"name\":\"工具栏\",\"no\":2},{\"name\":\"会员地图\",\"no\":3},{\"name\":\"我的会员\",\"no\":21}," + "{\"name\":\"我的单位\",\"no\":22},{\"name\":\"我的活动\",\"no\":5},{\"name\":\"我的供求\",\"no\":6},{\"name\":\"我的订单\",\"no\":12}," + "{\"name\":\"我的证书\",\"no\":9},{\"name\":\"联系我们\",\"no\":10},{\"name\":\"使用帮助\",\"no\":11},{\"name\":\"我的待办\",\"no\":20}," + "{\"name\":\"移动管理\",\"no\":16},{\"name\":\"我的参与\",\"no\":23},{\"name\":\"我的发布\",\"no\":24},{\"name\":\"我的专家\",\"no\":25}," + "{\"name\":\"我的学时\",\"no\":31}]";
        XhyMinaStyleConfig styleConfig = new XhyMinaStyleConfig();
        styleConfig.setId(shId);
        styleConfig.setMyMenuConfig(myMenuConfig);
        styleConfig.setCreateTime(new Date());
        // 新协会默认不展示「我的代金券」和「我的学时」，需在“我的页面显示”中手动开启：原列默认值 116957171 去掉第26、31位
        styleConfig.setMinePageSetting(116957171 & ~(1 << 25) & ~(1 << 30));
        // 同步初始化我的菜单JSON配置：控制台和小程序在协会没有JSON配置时按旧配置兜底开启「我的学时」，新协会需落库JSON配置才能按上面的开关展示
        MyMenuConfigJson myMenuConfigJson = new MyMenuConfigJson();
        myMenuConfigJson.setType("function");
        myMenuConfigJson.setConfigs(JsonUtils.jsonToList(myMenuConfig, MyMenuConfigJson.MyMenuConfigItem.class));
        styleConfig.setMyMenuConfigJson(myMenuConfigJson);
        //初始化底部导航栏配置
        styleConfig.setCustomBottomConfig(MinaBottomConfigBo.initList());
        return styleConfig;
    }

    @Override
    public Map<String, Object> getMmsLoginConfig(Integer shId) {
        Map<String, Object> result = new HashMap<>(4);
        XhyGlobalConfig chamberSetting = getGlobalConfig(shId);
        if (chamberSetting == null) {
            return result;
        }
        result.put("mmsLoginConfig", chamberSetting.getMmsLoginConfig());
        result.put("mmsLoginBgImg", chamberSetting.getMmsLoginBgImg());
        return result;
    }

    @Override
    public void updateGlobalConfig(XhyGlobalConfig globalConfig) {
        boolean updateArrearsDays = Boolean.TRUE.equals(globalConfig.getMemberFeeArrearsDaysSet());
        if (updateArrearsDays) {
            validateMemberFeeArrearsDays(globalConfig.getMemberFeeArrearsDays());
        }
        globalConfig.setUpdateTime(new Date());
        if (updateArrearsDays) {
            // selective 会跳过 null。缴费设置保存时强制写入允许欠费时长，留空也能清空。
            globalConfigMapper.updateByPrimaryKeySelectiveForce(globalConfig, Collections.singletonList("memberFeeArrearsDays"));
        } else {
            globalConfigMapper.updateByPrimaryKeySelective(globalConfig);
        }
        // 修改了入会申请配置的 申请类型 和默认值需要清空缓存
        if (StrUtil.isNotBlank(globalConfig.getBranchColumnConfig()) || globalConfig.getApplyTypeConfig() != null) {
            redisUtil.batchDel(Constants.PC_WEB_NAVIGATION + globalConfig.getId() + ":");
        }
        if (globalConfig.getArticleNewFlag() != null) {
            redisUtil.del(Constants.ARTICLE_NEW_FLAG + globalConfig.getId());
        }
    }

    private void validateMemberFeeArrearsDays(Integer days) {
        if (days == null) {
            return;
        }
        if (days < 0 || days > MEMBER_FEE_ARREARS_DAYS_MAX) {
            throw new ValidateException("允许欠费时长须为 0 到 3650 的整数，留空表示不启用");
        }
    }

    @Override
    public void updateGlobalConfigWithNull(XhyGlobalConfig globalConfig) {
        globalConfig.setUpdateTime(new Date());
        globalConfigMapper.updateByPrimaryKey(globalConfig);
    }

    @Override
    public void updateGlobalConfigSelective(XhyGlobalConfig globalConfig) {
        globalConfig.setUpdateTime(new Date());
        globalConfigMapper.updateByPrimaryKeySelective(globalConfig);
    }

    @Override
    public void updateOfferApplyPayedTo(Integer shId, String payedTo) {
        if (shId == null) {
            throw new ValidateException("shId不能为空");
        }
        // 空串表示清除限制；非空必须是 yyyy-MM-dd，避免把非法日期静默落成空值
        Date payedToDate = null;
        if (StrUtil.isNotBlank(payedTo)) {
            try {
                payedToDate = DateUtil.parse(payedTo.trim(), "yyyy-MM-dd");
            } catch (Exception e) {
                throw new ValidateException("日期格式不正确，应为 yyyy-MM-dd");
            }
        }
        globalConfigMapper.updateOfferApplyPayedTo(shId, payedToDate);
    }

    @Override
    public ChamberSetting getChamberSettingAssemble(Integer shId) {
        ChamberSetting chamberSetting = new ChamberSetting();
        XhyGlobalConfig globalConfig = getGlobalConfig(shId);
        BeanUtils.copyProperties(globalConfig, chamberSetting);
        XhyMinaStyleConfig minaStyleConfig = getMinaStyleConfig(shId);
        BeanUtils.copyProperties(minaStyleConfig, chamberSetting);
        XhyPhoneListConfig photoListConfig = getPhotoListConfig(shId);
        BeanUtils.copyProperties(photoListConfig, chamberSetting);
        return chamberSetting;
    }

    /**
     * 处理分支机构栏目 存在动态则添加分支机构所有栏目
     * @param globalConfig
     */
    @Override
    public void dealBranchColumnsConfig(XhyGlobalConfig globalConfig, Integer shId, Integer branchId) {
        String branchColumnConfig = globalConfig.getBranchColumnConfig();
        if (StrUtil.isBlank(branchColumnConfig) || !JSONUtil.isTypeJSONArray(branchColumnConfig)) {
            log.error("协会{}分支机构栏目配置branchColumnConfig参数异常!", shId);
            return;
        }
        //转成对象处理
        List<BranchColumnConfig> branchColumnConfigs = JSONUtil.toBean(branchColumnConfig, new TypeReference<List<BranchColumnConfig>>() {
        }, false);
        for (BranchColumnConfig config : branchColumnConfigs) {
            config.setType(BranchColumnTypeEnum.getTypeByLabel(config.getLabel()));
        }
        //筛选动态栏目
        BranchColumnConfig articleConfig = branchColumnConfigs.stream().filter(config -> BranchColumnTypeEnum.ARTICLE.getLabel().equals(config.getLabel()) && config.getIsShow()).findFirst().orElse(null);
        if (articleConfig != null) {
            //去掉动态
            int index = branchColumnConfigs.indexOf(articleConfig);
            branchColumnConfigs.remove(articleConfig);
            //添加具体的栏目
            List<CategoryBo> categoryBos = infoClient.branchCategory(shId, branchId, true);
            for (CategoryBo categoryBo : categoryBos) {
                BranchColumnConfig config = new BranchColumnConfig();
                config.setType(BranchColumnTypeEnum.ARTICLE.getType());
                config.setText(categoryBo.getCategoryName());
                config.setLabel(categoryBo.getCategoryName());
                config.setCategorySn(categoryBo.getCategorySn());
                config.setIsShow(true);
                branchColumnConfigs.add(index++, config);
            }
            //结果转为json
            globalConfig.setBranchColumnConfig(JSONUtil.toJsonStr(branchColumnConfigs));
        }
        globalConfig.setBranchColumnConfig(JSONUtil.toJsonStr(branchColumnConfigs));
    }

    /**
     * 判断branchId是否需要置空
     * 如果关闭了独立运营的分会，查总会的时候不要带branchId，即为null
     * @param shId
     * @param branchId
     * @return
     */
    @Override
    public Integer getBranchIdNeed2Null(Integer shId, Integer branchId) {
//        if (branchId == null) {
//            return null;
//        }
//        if (branchId > 0) {
//            return branchId;
//        }
//        XhyGlobalConfig globalConfig = getGlobalConfig(shId);
//        return globalConfig.getIndependentBranch() ? branchId : null;
        return branchId;
    }

    @Override
    public boolean checkListCoverMobile(Integer shId, Boolean needCoverMobile) {
        if (needCoverMobile == null) {
            return true;
        }
        XhyGlobalConfig chamberSetting = getGlobalConfig(shId);
        return needCoverMobile && chamberSetting != null && chamberSetting.getListCoverMobile();
    }
}
