package com.shy.superAdmin.service;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.exceptions.ValidateException;
import cn.hutool.core.util.ReflectUtil;
import cn.hutool.core.util.StrUtil;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.shy.common.auth.entity.XhyPrincipal;
import com.shy.common.bo.UserBo;
import com.shy.common.bo.WebDomainSiteBo;
import com.shy.common.client.InfoClient;
import com.shy.common.enums.AdminTypeEnum;
import com.shy.common.util.AssertUtils;
import com.shy.common.util.CommonUtil;
import com.shy.common.util.WxQrCodeUtil;
import com.shy.db.dao.TkChamberMapper;
import com.shy.db.entity.*;
import com.shy.db.enums.MemberTypeEnum;
import com.shy.db.service.*;
import com.shy.db.util.ZPExample;
import com.shy.db.vo.ChamberInfo;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.open.api.WxOpenMaService;
import me.chanjar.weixin.open.bean.result.WxOpenResult;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import tk.mybatis.mapper.entity.Example;
import javax.annotation.Resource;
import javax.persistence.Column;
import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author jwb
 */
@Service
public class SuperChamberService {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(SuperChamberService.class);
    @Autowired
    private TkChamberMapper chamberMapper;
    @Autowired
    private ChamberService chamberService;
    @Resource
    private UserService userService;
    @Autowired
    private MemberService memberService;
    @Autowired
    private ChamberBranchService chamberBranchService;
    @Autowired
    private CosInfoService cosInfoService;
    @Autowired
    private InfoClient infoClient;
    @Resource
    private WxOpenService wxOpenService;
    @Autowired
    private WxQrCodeUtil wxQrCodeUtil;

    public void delete(int id) {
        chamberMapper.logicDeleteById(id);
    }

    /**
     * 查询协会列表
     *
     * @param chamberName              协会名称
     * @param saleId                   销售人员id
     * @param cooperateStatus          合作状态
     * @param page                     页码
     * @param limit                    页面大小
     * @param beforeContractExpireTime 最晚合同到期时间
     * @param principal              当前登录的用户id
     * @param supportId                需要筛选的技术支持id
     * @param siteTransport
     * @param filings
     * @param buildStatus
     * @return
     */
    public Map<String, Object> getChamberList(String chamberName, Long saleId, Boolean cooperateStatus, Integer page, Integer limit, Date beforeContractExpireTime, XhyPrincipal principal, Long supportId, Boolean siteTransport, Boolean filings, Boolean buildStatus, String sortBy) {
        Long supportUserId = 0L;
        Long saleUserId = 0L;
        //判断当前用户是否为超管 超管拥有所有查询权限
        if (AdminTypeEnum.SUPER_ADMIN.getKey() == principal.getIsAdmin()) {
            supportUserId = 9999L;
            saleUserId = 9999L;
        } else if (AdminTypeEnum.TECH_SUPPORT.getKey() == principal.getIsAdmin()) {
            //判断当前用户是否为技术支持 技术支持仅允许查看自己的客户
            saleUserId = 9999L;
            supportUserId = principal.getUserId();
        } else if (AdminTypeEnum.SENIOR_ADMIN.getKey() == principal.getIsAdmin()) {
            //判断当前用户是否为销售 销售仅允许查看自己的客户
            saleUserId = principal.getUserId();
            supportUserId = 9999L;
        }
        //构建筛选条件
        if (AdminTypeEnum.SUPER_ADMIN.getKey() == principal.getIsAdmin() || AdminTypeEnum.TECH_SUPPORT.getKey() == principal.getIsAdmin() || AdminTypeEnum.SENIOR_ADMIN.getKey() == principal.getIsAdmin()) {
            if (AdminTypeEnum.TECH_SUPPORT.getKey() != principal.getIsAdmin() && supportId != null && supportId != 9999) {
                //当前用户不为技术支持 则可以根据前端传参进行筛选
                supportUserId = supportId;
            }
            if (AdminTypeEnum.SENIOR_ADMIN.getKey() != principal.getIsAdmin() && saleId != null && saleId != 9999) {
                //当前用户不为销售 则可以根据前端传参进行筛选
                saleUserId = saleId;
            }
        }
        Integer chamberId = null;
        //为数字则同时支持id和名称搜索（OR条件）
        if (StringUtils.isNotBlank(chamberName) && StrUtil.isNumeric(chamberName)) {
            chamberId = Integer.parseInt(chamberName);
        }
        if (CommonUtil.isBlank(sortBy)) {
            sortBy = "id";
        } else {
            checkSort(sortBy);
        }
        //开启分页
        PageHelper.startPage(page, limit);
        //获取查询结果
        List<TkChamber> chamberList = chamberMapper.getChamberList(chamberName, chamberId, saleUserId, cooperateStatus, beforeContractExpireTime, supportUserId, siteTransport, filings, buildStatus, sortBy);
        Map<String, Object> map = new HashMap<>(2);
        map.put("total", ((int) PageInfo.of(chamberList).getTotal()));
        map.put("list", chamberList);
        return map;
    }

    private void checkSort(String sortBy) {
        Field[] fields = ReflectUtil.getFields(TkChamber.class);
        List<String> cols = Arrays.stream(fields).filter(e -> e.isAnnotationPresent(Column.class)).map(e -> e.getAnnotation(Column.class).name()).collect(Collectors.toList());
        if (!cols.contains(sortBy) && !cols.contains("`" + sortBy + "`")) {
            throw new ValidateException("排序条件不合法");
        }
    }

    /**
     * 受限的协会列表 只返回基础信息
     * @param page
     * @param limit
     * @param chamberName
     * @param principal
     * @return
     */
    public List<TkChamber> ListWithLimit(Integer page, Integer limit, String chamberName, XhyPrincipal principal) {
        //校验用户是否为管理员
        //不是管理员禁止访问
        if (principal.getShId() != 0 || principal.getIsAdmin() == 0) {
            throw new ValidateException("非管理员用户禁止访问！");
        }
        //开启分页
        PageHelper.startPage(page, limit);
        //获取查询结果
        List<TkChamber> chamberList = chamberMapper.getChamberListWithLimit(chamberName, true);
        //补充官网信息
        fillWebSiteInfo(chamberList);
        return chamberList;
    }

    /**
     * 补充官网信息
     * @param chamberList
     */
    private void fillWebSiteInfo(List<TkChamber> chamberList) {
        List<Integer> shIds = chamberList.stream().map(TkChamber::getId).collect(Collectors.toList());
        if (CollUtil.isNotEmpty(shIds)) {
            try {
                //获取协会所有的官网信息
                Map<Integer, List<WebDomainSiteBo>> webSiteMap = infoClient.getSiteByShIds(shIds);
                for (TkChamber chamber : chamberList) {
                    List<WebDomainSiteBo> domainSiteBos = webSiteMap.get(chamber.getId());
                    //处理只获取域名
                    if (CollUtil.isNotEmpty(domainSiteBos)) {
                        chamber.setWebSites(domainSiteBos.stream().map(WebDomainSiteBo::getDomain).collect(Collectors.toList()));
                    }
                }
            } catch (Exception e) {
                log.error("【superAdmin】协会列表补充官网信息失败！shIds:{}", shIds, e);
            }
        }
    }

    public void updateCooperateStatus(Integer id, Boolean cooperateStatus) {
        TkChamber chamber = new TkChamber();
        chamber.setId(id);
        chamber.setCooperateStatus(cooperateStatus);
        chamber.setUpdateTime(new Date());
        //更新合作时同时更新小程序服务状态
        try {
            changeVisitStatus(id, cooperateStatus ? 1 : 0);
        } catch (Exception e) {
            log.error("更新合作状态时，同步更新小程序服务状态失败！shId:{}, cooperateStatus:{}", id, cooperateStatus, e);
        }
        chamberMapper.updateByPrimaryKeySelective(chamber);
    }

    public Map<String, Object> getAll(String chamberName) {
        ZPExample example = new ZPExample(TkChamber.class);
        Example.Criteria criteria = example.and().andEqualTo("deleted", 0).andEqualTo("cooperateStatus", 1);
        if (StringUtils.isNotBlank(chamberName)) {
            criteria.andLike("name", "%" + chamberName + "%");
        }
        example.setOrderByClause(" id desc limit 20");
        List<TkChamber> chamberList = chamberMapper.selectByExample(example);
        Map<String, Object> map = new HashMap<>();
        map.put("list", chamberList);
        return map;
    }

    public void updateSiteTransport(Integer id, Boolean siteTransport) {
        chamberMapper.updateById(id, "site_transport", siteTransport);
    }

    public void updateFilings(Integer id, Boolean filings) {
        chamberMapper.updateById(id, "filings", filings);
    }

    public void updateBuildStatus(Integer id, Boolean buildStatus) {
        chamberMapper.updateById(id, "build_status", buildStatus);
    }

    public ChamberInfo getOtherInfo(Integer id) {
        TkChamber chamber = chamberMapper.selectByPrimaryKey(id);
        ChamberInfo chamberInfo = new ChamberInfo();
        BeanUtils.copyProperties(chamber, chamberInfo);
        //如存在销售人员，则填充销售人员姓名
        if (chamber.getSaleId() != null && chamber.getSaleId() > 0) {
            UserBo userBo = toUserBo(userService.getById(chamber.getSaleId()));
            if (userBo != null) {
                chamberInfo.setSaleName(userBo.getUsername());
            }
        }
        //补充统计信息
        //批量查询会员数量
        Map<Integer, Map<Integer, Integer>> memberCountMap = memberService.countMemberByType(Collections.singletonList(id));
        //批量查询分支机构数量
        Map<Integer, Integer> branchCountMap = chamberBranchService.batchSelectCount(Collections.singletonList(id));
        //批量查询已用存储空间大小
        Float cosFileSize = cosInfoService.getCosFileSizeByShId(id);
        //已使用的插件数量
        chamberInfo.setPackageNum(StrUtil.isBlank(chamber.getPackageIds()) ? 0 : chamber.getPackageIds().split(",").length);
        //单位会员数量
        chamberInfo.setCompanyMemberNum(memberCountMap.getOrDefault(id, new HashMap<>()).getOrDefault(MemberTypeEnum.COMPANY.getMemberType(), 0));
        //个人会员数量
        chamberInfo.setPersonalMemberNum(memberCountMap.getOrDefault(id, new HashMap<>()).getOrDefault(MemberTypeEnum.PERSONAL.getMemberType(), 0));
        //分支机构数量
        chamberInfo.setBranchNum(branchCountMap.getOrDefault(id, 0));
        //已用存储空间大小
        chamberInfo.setCosFileSize(cosFileSize);
        return chamberInfo;
    }

    /**
     * 超管按类型生成圆形小程序码或方形 QR 码，并上传 COS。
     */
    public String createWxCode(Integer shId, String path, String codeType) {
        AssertUtils.notNull(shId, "协会shId");
        AssertUtils.notBlank(path, "页面路径");
        // 未传类型时保持原行为，默认圆形小程序码
        String type = StringUtils.defaultIfBlank(codeType, WxQrCodeUtil.CODE_TYPE_WXACODE);
        AssertUtils.error(!WxQrCodeUtil.CODE_TYPE_WXACODE.equals(type) && !WxQrCodeUtil.CODE_TYPE_QRCODE.equals(type), "二维码类型不正确");
        TkChamber chamber = chamberService.findById(shId);
        AssertUtils.error(chamber == null, "协会不存在");
        AssertUtils.notBlank(chamber.getAppid(), "协会appId");
        // QR 码走微信 createwxaqrcode，path 最长 128 字节
        if (WxQrCodeUtil.CODE_TYPE_QRCODE.equals(type)) {
            int pathBytes = path.getBytes(StandardCharsets.UTF_8).length;
            AssertUtils.error(pathBytes > WxQrCodeUtil.WXA_QR_PATH_MAX_BYTES, "QR码页面路径最长128字节");
            return wxQrCodeUtil.getWxaQrCode(chamber.getAppid(), chamber.getSecret(), path, shId);
        }
        return wxQrCodeUtil.getWxaCodeChecked(chamber.getAppid(), chamber.getSecret(), path, shId, false);
    }

    /**
     * 设置小程序服务状态
     */
    public void changeVisitStatus(Integer shId, Integer status) throws WxErrorException {
        TkChamber chamber = chamberService.findById(shId);
        AssertUtils.error(chamber == null, "协会不存在，请确认提交信息！");
        AssertUtils.error(StrUtil.isBlank(chamber.getAppid()), "该协会appId缺失，请补充必要信息！");
        WxOpenMaService wxMaService = wxOpenService.getWxOpenComponentService().getWxMaServiceByAppid(chamber.getAppid());
        String action = status == 1 ? "open" : "close";
        WxOpenResult result = wxMaService.changeVisitStatus(action);
        if (result.isSuccess()) {
            TkChamber updateItem = new TkChamber();
            updateItem.setId(chamber.getId());
            updateItem.setMinaStatus(status == 1);
            chamberService.updateById(updateItem);
        }
    }

    private UserBo toUserBo(XhyUser user) {
        if (user == null) {
            return null;
        }
        UserBo bo = new UserBo();
        BeanUtils.copyProperties(user, bo);
        return bo;
    }
}
