package com.shy.db.service;

import com.shy.common.vo.SearchResultVO;
import com.shy.db.dto.AddSupplyDemandDTO;
import com.shy.db.entity.ZpSupplyDemand;

import java.util.List;
import java.util.Map;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2020/8/6
 */
public interface SupplyDemandService {

    Integer selectCountForHome(Integer shId, List<Integer> types);

    List<ZpSupplyDemand> findByShId(Integer shId, String keyWord, Integer audit, Integer online, Integer type,
                                    Boolean expireStatus, Integer tagId, Integer page, Integer size);

    ZpSupplyDemand getById(Long id);

    ZpSupplyDemand findById(Long id);

    /**
     * 管理端按登录租户查询供求详情。
     */
    ZpSupplyDemand findById(Long id, Integer shId);

    void update(ZpSupplyDemand demand);

    /**
     * 管理端更新供求：先按 id + sh_id 校验归属，再按主键更新。
     */
    void update(ZpSupplyDemand demand, Integer shId);

    /**
     * 管理端修改浏览显示数。
     */
    void updateViewDisplay(Long id, Integer viewDisplay, Integer shId);

    void online(Long id, Boolean online);

    void online(Long id, Boolean online, Integer shId);

    void audit(Long id, Boolean audit);

    void audit(Long id, Boolean audit, Integer shId);

    void delete(Long id);

    void delete(Long id, Integer shId);

    int countByShIdAndType(Integer shId, Integer type);

    void insert(ZpSupplyDemand dto);

    List<SearchResultVO> searchTitle(Integer shId, String keyword, Integer roleCode);

    /**
     * 发布供求
     */

    void releaseSupplyOrDemand(AddSupplyDemandDTO demandDto);

    /**
     * 修改供求
     */
    void updateSupplyOrDemand(AddSupplyDemandDTO demandDto);

    /**
     * 获取当前用户发布的供求信息。
     */
    Map<String, Object> getMySupplyDemandList(Integer shId, Long userId, String keyword, Integer type,
                                               Integer page, Integer size);

    ZpSupplyDemand getMySupplyDemandDetail(Integer shId, Long userId, Long id);

    void releaseMySupplyDemand(AddSupplyDemandDTO demandDto, Long userId);

    void updateMySupplyDemand(AddSupplyDemandDTO demandDto, Long userId);

    void deleteMySupplyDemand(Integer shId, Long userId, Long id);

    /**
     * 获取分会发布的供需列表
     */
    Map<String, Object> getSupplyOrDemandListByBranchId(Integer branchId, String keyword, Integer type, Integer page, Integer size);

    /**
     * 获取所有的供需列表
     */
    Map<String, Object> getAllSupplyOrDemandList(Integer shId, String keyword, String tagName, Integer type, Boolean merge, Integer page, Integer size);

    Map<String,Object> getListForPc(Integer shId,Integer tagId, Integer page, Integer size);

    List<ZpSupplyDemand> getByIds(Integer shId, List<Long> supplyDemandIds);

    List<ZpSupplyDemand> getSupplyOrDemandList(Integer shId, String keyword);

    void onTop(Long id, Boolean onTop);

    void onTop(Long id, Boolean onTop, Integer shId);

    ZpSupplyDemand read(Integer shId, Long id, Long userId);

    /**
     * 官网详情读取（二维码缺失时尝试补码，失败不影响详情返回）
     */
    ZpSupplyDemand readForPc(Integer shId, Long id, Long userId);

    /**
     * 生成供求分享小程序码（已有则跳过）
     */
    void generateQrCode(ZpSupplyDemand supplyDemand);
}
