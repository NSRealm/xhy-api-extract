package com.shy.db.service;

import com.shy.db.entity.*;
import com.shy.db.spi.order.OrderTitleService;
import com.shy.db.vo.ExhibitionActivityVo;
import com.shy.db.vo.ExhibitionUserVo;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

/**
 * @author : zhaoli
 * @version : 1.0
 * @apiNote :
 * @since : 2023/7/6
 */
public interface ExhibitionService extends OrderTitleService {

    List<ZpExhibition> getList(Integer shId, Boolean publishStatus);

    void insert(ZpExhibition exhibition);

    void update(ZpExhibition exhibition);

    ZpExhibition getDetail(Long id, ZpLogin login);

    /**
     * 管理端按 id + 登录租户查询展会详情
     */
    ZpExhibition getDetail(Long id, Integer shId);

    /**
     * 校验展会归属登录租户
     */
    void assertExhibitionTenant(Long id, Integer shId);

    void delete(Long id);

    /**
     * 管理端删除展会时按 id + 登录租户校验
     */
    void delete(Long id, Integer shId);

    void online(Long id, Boolean publishStatus);

    /**
     * 管理端上下线展会时按 id + 登录租户校验
     */
    void online(Long id, Boolean publishStatus, Integer shId);

    List<ExhibitionActivityVo> getActivitys(Integer shId, Long id);

    ZpExhibition getExhibitionById(Long id);

    Map<String, Object> getExhibitionUsers(Long exhibitionId, String keyword, Integer page, Integer size);

    List<ExhibitionUserVo> getExhibitionUsers(Long exhibitionId);

    void batchInsertUser(List<XhySignUpUser> users);

    String exportUsers(Long exhibitionId);

    void importUser(Integer shId, Long exhibitionId, MultipartFile file);

    void addProducts(Integer shId, Long exhibitionId, Long companyId, List<Long> productIds);

    Map<String, Object> checkCanAddProducts(Integer shId, Long userId, Long memberId, Long exhibitionId);

    void removeProduct(Integer shId, Long exhibitionId, Long productId);

    void validExhibitionRegistration(Integer shId, List<XhySignUpUser> signUpUsers, Long userId, Long memberId, XhySignUpInfo signUpInfo);

    void addCompanyShow(Integer shId, Long exhibitionId, List<Integer> companyShowIds);

    void removeCompanyShow(Integer shId, Long exhibitionId, Long companyShowId);

    List<ZpExhibitionCompanyShow> getCompanyShows(Integer shId, Long exhibitionId);

    List<Long> getSelectedProductIds(Integer shId, Long companyId, Long exhibitionId);

    List<XhyProduct> getShowProducts(Integer shId, Long exhibitionId);

    List<XhyProduct> exhibitionProducts(Integer shId, Long exhibitionId, String companyName, String productName);
}
