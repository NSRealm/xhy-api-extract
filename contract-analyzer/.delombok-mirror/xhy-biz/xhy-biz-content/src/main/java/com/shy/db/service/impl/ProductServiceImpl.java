package com.shy.db.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.exceptions.ValidateException;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.shy.common.annotation.RoleLimit;
import com.shy.common.bo.ArticleInteractiveData;
import com.shy.common.enums.ProductAuditStatusEnum;
import com.shy.common.enums.ResourceEnum;
import com.shy.common.enums.ResourceOperationEnum;
import com.shy.common.util.CommonUtil;
import com.shy.common.util.SequenceUtils;
import com.shy.common.vo.SearchResultVO;
import com.shy.db.dao.XhyProductMapper;
import com.shy.db.entity.XhyCompany;
import com.shy.db.entity.XhyProduct;
import com.shy.db.entity.XhyUser;
import com.shy.db.entity.ZpSupplyDemandTag;
import com.shy.db.service.CompanyService;
import com.shy.db.service.ProductService;
import com.shy.db.service.SupplyDemandTagService;
import com.shy.db.service.UserQueryService;
import com.shy.db.spi.member.MemberUserSpi;
import com.shy.db.util.ZPExample;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author : zhaoli
 * @version : 1.0
 * @apiNote :
 * @since : 2023/7/6
 */
@Service
public class ProductServiceImpl implements ProductService {

    @Resource
    private XhyProductMapper productMapper;
    @Resource
    private CompanyService companyService;
    @Resource
    private UserQueryService userQueryService;
    @Autowired
    private SupplyDemandTagService sdTagService;
    @Autowired
    private ArticleInteractiveServiceImpl articleInteractiveService;
    @Resource
    private MemberUserSpi memberUserSpi;

    @Override
    public Map<String, Object> getPage(Integer shId, String companyName, String productName, Integer tagId, Integer audit, Boolean online, Integer page, Integer size) {

        List<Long> productIds = new ArrayList<>();
        if (tagId != null) {
            List<ZpSupplyDemandTag> supplyDemandTagList = sdTagService.getSdTagsByTagId(shId, tagId);
            productIds = supplyDemandTagList.stream().map(ZpSupplyDemandTag::getSupplyDemandId).collect(Collectors.toList());
            if (productIds.isEmpty()) {
                return new HashMap<>(0);
            }
        }
        PageHelper.startPage(page, size);
        List<XhyProduct> list = productMapper.getList(shId, companyName, productName, productIds, audit, online);

        //获取浏览量数据
        setViewDisplay(shId, list);

        Map<String, Object> map = new HashMap<>();
        map.put("count", ((int) PageInfo.of(list).getTotal()));
        map.put("list", list);
        return map;
    }

    /**
     * 获取浏览量数据
     */
    private void setViewDisplay(Integer shId, List<XhyProduct> list) {
        if (shId == null || list == null || list.isEmpty()) {
            return;
        }
        List<Long> ids = list.stream().map(XhyProduct::getId).collect(Collectors.toList());
        Map<Long, ArticleInteractiveData> dataMap = articleInteractiveService.getDataByTypeAndArticleIds(shId, 10, ids);
        list.forEach(e -> {
            ArticleInteractiveData data = dataMap.get(e.getId());
            if (data != null) {
                e.setViewCount(data.getViews());
                e.setViewDisplay(data.getViewsDisplay());
            }
        });
    }

    @Override
    public List<XhyProduct> getByCompanyId(Integer shId, Long companyId) {
        ZPExample example = new ZPExample(XhyProduct.class);
        example.and().andEqualTo("shId", shId).andEqualTo("companyId", companyId)
                .andEqualTo("audit", 1).andEqualTo("online", true).andEqualTo("deleted", 0);
        return productMapper.selectByExample(example);
    }

    @Override
    @Transactional
    public void insert(XhyProduct product) {
        product.setId(SequenceUtils.getLongSequence());
        productMapper.insertSelective(product);

        sdTagService.addSdTags(product.getSupplyTagIds(), product.getId(), product.getShId());
    }

    @Override
    public void create(Long userId, Long memberId, XhyProduct product) {
        //获取当前登录用户所在公司，没有公司不能添加产品
        if (product.getCompanyId() == null || product.getCompanyId() == 0) {
            List<Long> companyIds = memberUserSpi.findCompanyIdByUser(product.getShId(), userId, memberId);
            if (companyIds.isEmpty()) {
                throw new ValidateException("提交失败，仅支持单位会员添加产品！");
            }
            product.setCompanyId(companyIds.get(0));
        }
        product.setId(SequenceUtils.getLongSequence());
        productMapper.insertSelective(product);

        sdTagService.addSdTags(product.getSupplyTagIds(), product.getId(), product.getShId());
    }

    @Override
    @Transactional
    public void adminUpdate(XhyProduct product) {
        updateProduct(product);
    }

    @Override
    @Transactional
    public void adminUpdate(XhyProduct product, Integer shId) {
        if (shId == null) {
            adminUpdate(product);
            return;
        }
        // 编辑前先按登录租户校验归属，避免仅凭 id 修改其他协会产品
        requireProduct(product.getId(), shId);
        product.setShId(shId);
        updateProduct(product);
    }

    @Override
    @Transactional
    public void memberUpdate(XhyProduct product) {
        XhyProduct exist = productMapper.selectByPrimaryKey(product.getId());
        if (exist == null || Boolean.TRUE.equals(exist.getDeleted())) {
            throw new ValidateException("产品不存在！");
        }
        if (needResetToAuditing(exist)) {
            product.setAudit(ProductAuditStatusEnum.AUDITING.getKey());
            product.setOnline(false);
            product.setPublishTime(null);
        }
        updateProduct(product);
    }

    private void updateProduct(XhyProduct product) {
        if (product.getPublishTime() == null && product.getOnline() != null && product.getOnline()) {
            product.setPublishTime(new Date());
        }
        productMapper.updateByPrimaryKeySelective(product);

        sdTagService.processTagItems(product.getId(), product.getShId(), product.getSupplyTagIds());
    }

    @Override
    public XhyProduct getDetail(Long id) {
        XhyProduct product = productMapper.selectByPrimaryKey(id);
        if (product != null) {
            XhyCompany company = companyService.findById(product.getCompanyId(), false);
            product.setCompanyName(company.getCompanyName());
            List<ZpSupplyDemandTag> supplyDemandTagList = sdTagService.getBySupplyDemandId(product.getShId(), id);
            if(supplyDemandTagList != null && !supplyDemandTagList.isEmpty()){
                List<Integer> tagIds = supplyDemandTagList.stream().map(ZpSupplyDemandTag::getSupplyTagId).collect(Collectors.toList());
                product.setSupplyTagIds(StringUtils.join(tagIds));
            }
        }
        return product;
    }

    @Override
    public XhyProduct getDetail(Long id, Integer shId) {
        if (shId == null) {
            return getDetail(id);
        }
        // 管理端详情先按 id + sh_id 校验，防止跨协会读取
        requireProduct(id, shId);
        return getDetail(id);
    }

    @Override
    public XhyProduct getPublicDetail(Long id) {
        XhyProduct product = getDetail(id);
        if (!isPublicVisible(product)) {
            throw new ValidateException("产品已下线！");
        }
        fillProductConsultContact(product);
        return product;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        productMapper.logicDeleteById(id);
        sdTagService.deleteAllTagById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id, Integer shId) {
        if (shId == null) {
            delete(id);
            return;
        }
        requireProduct(id, shId);
        delete(id);
    }

    @Override
    public void audit(Long id, Integer auditStatus) {
        XhyProduct product = new XhyProduct();
        product.setId(id);
        product.setAudit(auditStatus);
        product.setUpdateTime(new Date());
        productMapper.updateByPrimaryKeySelective(product);

    }

    @Override
    public void audit(Long id, Integer auditStatus, Integer shId) {
        if (shId == null) {
            audit(id, auditStatus);
            return;
        }
        requireProduct(id, shId);
        audit(id, auditStatus);
    }

    @Override
    public void online(Integer shId, Long id, Boolean publishStatus) {
        // 管理端按登录租户校验归属；shId 为空时保留会员端旧行为
        XhyProduct exist = shId == null ? productMapper.selectByPrimaryKey(id) : requireProduct(id, shId);

        //必须审核通过的产品才能上线
        if (publishStatus) {
            if (exist == null) {
                throw new ValidateException("产品不存在");
            }
            if (exist.getAudit() != 1) {
                throw new ValidateException("产品还未审核通过，不能上线！");
            }
        }

        XhyProduct product = new XhyProduct();
        product.setId(id);
        product.setOnline(publishStatus);
        if (publishStatus) {
            product.setPublishTime(new Date());
        }
        product.setUpdateTime(new Date());
        productMapper.updateByPrimaryKeySelective(product);
    }

    @Override
    public List<XhyProduct> findByProductIds(Integer shId, List<Long> productIds) {
        ZPExample example = new ZPExample(XhyProduct.class);
        example.and().andEqualTo("shId", shId).andIn("id", productIds).andEqualTo("online", true)
                .andEqualTo("deleted", 0).andEqualTo("audit", 1);
        return productMapper.selectByExample(example);
    }

    @Override
    public Map<String, Object> getMyList(Integer shId, Long userId, Long memberId, String productName, Integer page, Integer size) {

        Map<String, Object> map = new HashMap<>();
        //获取当前登录用户所在公司
        List<Long> companyIds = memberUserSpi.findCompanyIdByUser(shId, userId, memberId);
        if (companyIds.isEmpty()) {
            return map;
        }

        PageHelper.startPage(page, size);
        List<XhyProduct> products = getByCompanyName(shId, companyIds.get(0), productName);

        map.put("count", ((int) PageInfo.of(products).getTotal()));
        map.put("list", products);

        return map;
    }

    @Override
    public List<XhyProduct> getByCompanyName(Integer shId, Long companyId, String productName) {
        ZPExample example = new ZPExample(XhyProduct.class);
        example.and().andEqualTo("shId", shId).andEqualTo("companyId", companyId)
                .andLike("productName", StringUtils.join("%", productName, "%")).andEqualTo("deleted", 0);
        return productMapper.selectByExample(example);
    }

    @Override
    public List<XhyProduct> showList(Integer shId, String keyword, Integer tagId) {

        List<Long> productIds = new ArrayList<>();
        if(tagId != null){
            List<ZpSupplyDemandTag> supplyDemandTagList = sdTagService.getSdTagsByTagId(shId, tagId);
            productIds = supplyDemandTagList.stream().map(ZpSupplyDemandTag::getSupplyDemandId).collect(Collectors.toList());
            if (productIds.isEmpty()) {
                return new ArrayList<>(0);
            }
        }

        return productMapper.showList(shId, keyword, productIds.isEmpty() ? null : productIds);
    }

    @Override
    public List<SearchResultVO> getSearchResults(Integer shId, String keyword) {
        if (StringUtils.isBlank(keyword)) {
            return Collections.emptyList();
        }
        return showList(shId, keyword, null).stream().map(product -> {
            SearchResultVO result = new SearchResultVO();
            result.setId(product.getId());
            result.setTitle(product.getProductName());
            result.setThumbImg(product.getProductImage());
            result.setPublishTime(product.getPublishTime());
            result.setCompanyName(product.getCompanyName());
            result.setResultType(10);
            return result;
        }).collect(Collectors.toList());
    }

    @Override
    public XhyProduct getWxDetail(Long id, Long userId, Long memberId) {
        XhyProduct product = getDetail(id);
        if (product == null) {
            return null;
        }
        if (userId != null && userId > 0) {
            //判断当前登录人是否具有编辑权限
            List<Long> companyIds = memberUserSpi.findCompanyIdByUser(product.getShId(), userId, memberId);
            if (companyIds.contains(product.getCompanyId())) {
                product.setCanEditor(true);
            }
        }
        if (!Boolean.TRUE.equals(product.getCanEditor()) && !isPublicVisible(product)) {
            throw new ValidateException("产品已下线！");
        }
        fillProductConsultContact(product);
        return product;
    }

    /**
     * 填充产品咨询接待人（单位联络人），供小程序「我要咨询」跳转使用。
     */
    private void fillProductConsultContact(XhyProduct product) {
        if (product.getCompanyId() == null || product.getCompanyId() <= 0) {
            return;
        }
        try {
            List<Long> contactUserIds = memberUserSpi.getCompanyContactUser(product.getShId(), product.getCompanyId());
            if (CollUtil.isEmpty(contactUserIds)) {
                return;
            }
            Long contactUserId = contactUserIds.get(0);
            product.setUserId(contactUserId);
            XhyUser contactUser = userQueryService.getById(contactUserId);
            if (contactUser != null && CommonUtil.isNotBlank(contactUser.getUsername())) {
                product.setContactName(contactUser.getUsername());
            }
        } catch (ValidateException ignored) {
            // 单位无联络人时不影响详情展示，咨询提交时仍由服务窗口校验
        }
    }

    @Override
    public List<XhyProduct> getByIds(Integer shId, List<Long> subjectIds) {
        ZPExample example = new ZPExample(XhyProduct.class);
        example.and().andEqualTo("shId", shId)
                .andEqualTo("deleted", 0)
                .andIn("id", subjectIds);
        return productMapper.selectByExample(example);
    }

    @Override
    public void updateSortOrder(Integer shId, Long id, Integer sortOrder) {
        XhyProduct product = new XhyProduct();
        product.setId(id);
        productMapper.updateByPrimaryKeySelective(product);
    }

    /**
     * 获取待审核数量 根据协会id
     * @param shId 协会id
     */
    @Override
    public int countAuditByShId(Integer shId){
        ZPExample example = new ZPExample(XhyProduct.class);
        example.or().andEqualTo("shId", shId)
                .andEqualTo("deleted", 0)
                .andEqualTo("audit", ProductAuditStatusEnum.AUDITING.getKey());
        return productMapper.selectCountByExample(example);
    }

    @RoleLimit(resourceType = ResourceEnum.PRODUCT, operation = ResourceOperationEnum.WRITE)
    @Override
    public void checkProductWriteAuthority() {
    }

    @Override
    public void onTop(Integer shId, Long id) {
        XhyProduct product = shId == null ? productMapper.selectByPrimaryKey(id) : requireProduct(id, shId);
        if (product == null || Boolean.TRUE.equals(product.getDeleted())) {
            throw new ValidateException("产品不存在！");
        }
        product.setOnTop(!Boolean.TRUE.equals(product.getOnTop()));
        productMapper.updateByPrimaryKeySelective(product);
    }

    /**
     * 管理端产品操作统一按 id + sh_id 校验归属。
     */
    private XhyProduct requireProduct(Long id, Integer shId) {
        XhyProduct product = productMapper.selectByPrimaryKeyWithTenant(id, shId);
        if (product == null || Boolean.TRUE.equals(product.getDeleted())) {
            throw new ValidateException("产品不存在！");
        }
        return product;
    }

    private boolean needResetToAuditing(XhyProduct product) {
        return product != null
                && Objects.equals(product.getAudit(), ProductAuditStatusEnum.APPROVE.getKey())
                && Boolean.TRUE.equals(product.getOnline());
    }

    private boolean isPublicVisible(XhyProduct product) {
        return product != null
                && Objects.equals(product.getAudit(), ProductAuditStatusEnum.APPROVE.getKey())
                && Boolean.TRUE.equals(product.getOnline())
                && !Boolean.TRUE.equals(product.getDeleted());
    }

}
