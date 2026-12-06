package com.shy.db.service;

import com.shy.common.auth.entity.XhyPrincipal;
import com.shy.common.bo.ChamberBo;
import com.shy.common.vo.ChamberBaseConfig;
import com.shy.common.vo.ChamberDetail;
import com.shy.common.vo.ChamberMiniDetail;
import com.shy.db.entity.*;
import com.shy.db.vo.ChamberInfo;
import com.shy.db.vo.SimpleChamberInfo;

import java.util.List;
import java.util.Map;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2020/8/6
 */
public interface ChamberService {

    Integer selectShIdByName(String username);

    /**
     * 查询协会详情
     * @param shId 协会id
     * @return
     */
    ChamberInfo getDetail(Integer shId);

    TkChamber findById(Integer shId);

    String getWxacode(Integer id);

    String getApplyCode(Integer id);

    void reduceChamberSmsNumber(Integer shId, int num);

    /**
     * 保存协会信息
     * @param chamber
     * @return
     */
    int update(ChamberInfo chamber);

    List<Integer> selectShIdList(Integer chamberType);

    String createNewWxacode(Integer id);

    void updateChamberCloseSmsById(Integer shId, Integer type, String id);

    String getSmsClose(Integer shId);

    /**
     * 添加协会
     *
     * @param chamber   协会信息
     * @param principal 操作用户id
     * @return
     * @throws Exception
     */
    Integer addChamber(ChamberBo chamber, XhyPrincipal principal) throws Exception;

    List<TkChamber> getChamberNameListForProviderApply(String chamberName);

    String getNativeRegionCode(int shId);

    void updateById(TkChamber chamber);

    void bindingChamber(List<Integer> shIds, Long saleId);

    List<SimpleChamberInfo> getSimpleChamberInfos(Integer shId, String chamberName);

    ZpChamberContact getContactDetail(Integer shId);

    void updateContact(ZpChamberContact contact);

    TkChamber getByName(String chamberName);

    Map<Integer, TkChamber> getNameByIds(List<Integer> shIds);

    ZpChamberVersion getVersion(Integer shId);

    void saveChamberDiscount(ZpChamberDiscount chamberDiscount);

    ZpChamberDiscount getChamberDiscount(Integer shId);

    /**
     * 任职折扣配置（type=2）：与会员等级折扣（type=1）各存一行，互不挤占 config
     */
    ZpChamberDiscount getOfferChamberDiscount(Integer shId);

    List<Integer> getIdsByProductId(int productId);

    List<TkChamber> findAll();

    List<String> getWarnMessages();

    ChamberDetail chamberDetail(Integer id);

    void updateBaseConfig(ChamberBaseConfig baseConfig);

    ChamberBaseConfig getBaseInfo(Integer shId);

    List<Integer> getShIdByChamberName(String chamberName);

    void addOrUpdateChamberVersion(Integer shId, String wxVersion);

    void updateByMinaStatus(Integer id, Integer status);

    List<Integer> getRelationShIds(String chamberName, Long saleId, Long supportId);

    /**
     * 获取商会基础信息Mini版本（不需要登录）
     * @param shId 商会id
     * @return 商会基础信息
     */
    ChamberMiniDetail getMiniDetail(Integer shId);

}
