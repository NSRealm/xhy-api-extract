package com.shy.db.service;

import com.shy.common.annotation.RoleLimit;
import com.shy.common.enums.ResourceEnum;
import com.shy.common.enums.ResourceOperationEnum;
import com.shy.common.vo.SearchResultVO;
import com.shy.db.entity.XhyProduct;

import java.util.List;
import java.util.Map;

/**
 * @author : zhaoli
 * @version : 1.0
 * @apiNote :
 * @since : 2023/7/6
 */
public interface ProductService {

    Map<String, Object> getPage(Integer shId, String companyName, String productName, Integer tagId, Integer audit, Boolean online, Integer page, Integer size);

    List<XhyProduct> getByCompanyId(Integer shId, Long companyId);

    void insert(XhyProduct product);

    void create(Long userId, Long memberId, XhyProduct product);

    void adminUpdate(XhyProduct product);

    /**
     * 管理端编辑产品时按登录租户校验归属，避免仅凭 id 修改其他协会数据。
     */
    void adminUpdate(XhyProduct product, Integer shId);

    void memberUpdate(XhyProduct product);

    XhyProduct getDetail(Long id);

    /**
     * 管理端产品详情按登录租户校验归属。
     */
    XhyProduct getDetail(Long id, Integer shId);

    XhyProduct getPublicDetail(Long id);

    void delete(Long id);

    /**
     * 管理端删除产品时按登录租户校验归属。
     */
    void delete(Long id, Integer shId);

    void audit(Long id, Integer auditStatus);

    /**
     * 管理端审核产品时按登录租户校验归属。
     */
    void audit(Long id, Integer auditStatus, Integer shId);

    void online(Integer shId, Long id, Boolean publishStatus);

    List<XhyProduct> findByProductIds(Integer shId, List<Long> productIds);

    Map<String, Object> getMyList(Integer shId, Long userId, Long memberId, String productName, Integer page, Integer size);

    List<XhyProduct> getByCompanyName(Integer shId, Long companyId, String productName);

    List<XhyProduct> showList(Integer shId, String productName, Integer tagId);

    List<SearchResultVO> getSearchResults(Integer shId, String keyword);

    XhyProduct getWxDetail(Long id, Long userId, Long memberId);

    List<XhyProduct> getByIds(Integer shId, List<Long> subjectIds);

    void updateSortOrder(Integer shId, Long id, Integer sortOrder);

    /**
     * 获取待审核数量 根据协会id
     * @param shId 协会id
     */
    int countAuditByShId(Integer shId);

    @RoleLimit(resourceType = ResourceEnum.SUPPLY, operation = ResourceOperationEnum.WRITE)
    void checkProductWriteAuthority();

    void onTop(Integer shId, Long id);
}
