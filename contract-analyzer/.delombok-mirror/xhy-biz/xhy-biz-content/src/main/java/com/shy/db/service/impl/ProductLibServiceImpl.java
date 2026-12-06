package com.shy.db.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.exceptions.ValidateException;
import cn.hutool.core.util.StrUtil;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.shy.common.bo.FieldSearchConditionBo;
import com.shy.common.bo.FormFieldBo;
import com.shy.common.enums.SubjectEnum;
import com.shy.common.event.ProductViewEvent;
import com.shy.common.util.AssertUtils;
import com.shy.common.util.SequenceUtils;
import com.shy.common.vo.SearchFieldVo;
import com.shy.db.dao.XhyProductLibMapper;
import com.shy.db.dto.ProductLibSaveDto;
import com.shy.db.dto.ProductLibSearchDto;
import com.shy.db.entity.XhyFormAnswer;
import com.shy.db.entity.XhyFormField;
import com.shy.db.entity.XhyProductLib;
import com.shy.db.service.FieldSearchService;
import com.shy.db.service.FormService;
import com.shy.db.service.ProductLibService;
import com.shy.db.util.ZPExample;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 产品库实现：主表只存流程属性与名称/编号，内容字段全部走表单答案。
 */
@Service
public class ProductLibServiceImpl implements ProductLibService {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(ProductLibServiceImpl.class);
    /**
     * 审核状态：通过
     */
    private static final int AUDIT_APPROVE = 1;
    /**
     * 审核状态：驳回
     */
    private static final int AUDIT_REJECT = -1;
    /**
     * 官网标签依赖的三个维度字段属性
     */
    private static final Set<String> TAG_FIELD_PROPERTIES = new HashSet<>(Arrays.asList("productCategory", "productIndustryIds", "productTechIds"));
    @Autowired
    private XhyProductLibMapper productLibMapper;
    @Autowired
    private FormService formService;
    @Autowired
    private FieldSearchService fieldSearchService;
    @Autowired
    private ApplicationEventPublisher eventPublisher;

    @Override
    public Map<String, Object> getPage(Integer shId, ProductLibSearchDto searchDto) {
        Long formId = formService.getProductFormId(shId);
        List<Long> productIds = buildSearchProductIds(shId, formId, searchDto);
        if (productIds != null && productIds.isEmpty()) {
            return emptyPage();
        }
        // 分页参数必须紧贴查询，避免被中间查询消费
        PageHelper.startPage(searchDto.getPage(), searchDto.getSize());
        List<XhyProductLib> list = productLibMapper.getPageList(shId, searchDto.getAuditStatus(), searchDto.getOnline(), searchDto.getKeyword(), productIds, searchDto.getSort());
        long total = new PageInfo<>(list).getTotal();
        formService.setListColumnFormAnswers(shId, formId, list, false);
        Map<String, Object> result = new HashMap<>(2);
        result.put("total", total);
        result.put("list", list);
        return result;
    }

    @Override
    public XhyProductLib getDetail(Integer shId, Long id) {
        List<XhyProductLib> list = productLibMapper.getByIds(shId, Collections.singletonList(id));
        // 详情只返回主表字段；表单答案由编辑页按 recordId 单独取，避免每次多查一次答案
        return CollUtil.isEmpty(list) ? null : list.get(0);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long create(Integer shId, Long operatorId, ProductLibSaveDto saveDto) {
        Long formId = formService.getProductFormId(shId);
        AssertUtils.error(formId == null, "产品库表单未初始化");
        AssertUtils.error(saveDto.getCompanyId() == null, "请选择发布单位");
        // 名称/编号/配图/简介/介绍/维度都从表单答案按 field_property 回填
        XhyProductLib product = new XhyProductLib();
        product.setFormAnswers(saveDto.getFieldAnswers());
        product.fillPropertyValues();
        AssertUtils.error(StrUtil.isBlank(product.getProductName()), "请填写产品名称");
        String productNo = StrUtil.trimToNull(product.getProductNo());
        AssertUtils.error(productNo == null, "请填写产品编号");
        checkProductNoUnique(shId, productNo, null);
        Date now = new Date();
        // 雪花 id：与平台其它业务表一致，主键不用数据库自增
        product.setId(SequenceUtils.getLongSequence());
        product.setShId(shId);
        product.setCompanyId(saveDto.getCompanyId());
        product.setProductNo(productNo);
        // 秘书处新增免审：直接通过并写入库时间
        product.setAuditStatus(AUDIT_APPROVE);
        product.setAuditUserId(operatorId);
        product.setAuditTime(now);
        product.setInTime(now);
        // 免审即入库：同步上线并写发布时间，否则新增完还要再点一次「上线」才进官网名录
        product.setOnline(true);
        product.setPublishTime(now);
        // 来源=秘书处；on_top/view_count/deleted/时间戳走表默认值
        product.setSource(2);
        productLibMapper.insertSelective(product);
        saveAnswers(shId, formId, product.getId(), saveDto.getFieldAnswers());
        return product.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(Integer shId, Long operatorId, ProductLibSaveDto saveDto) {
        AssertUtils.error(saveDto.getId() == null, "产品id不能为空");
        XhyProductLib exist = requireProduct(shId, saveDto.getId());
        Long formId = formService.getProductFormId(shId);
        AssertUtils.error(formId == null, "产品库表单未初始化");
        // 名称/编号/配图/简介/介绍/维度都从表单答案按 field_property 回填
        XhyProductLib update = new XhyProductLib();
        update.setFormAnswers(saveDto.getFieldAnswers());
        update.fillPropertyValues();
        // 表单里清空配图/简介/介绍后，答案项为空，fillPropertyValues 不会把 null 写回主表；
        // selective update 又跳过 null ⇒ 列表/官网一直显示旧值。这里对“字段存在但已无答案”的锚点字段显式清空。
        clearEmptyProductFields(update);
        AssertUtils.error(StrUtil.isBlank(update.getProductName()), "请填写产品名称");
        update.setId(exist.getId());
        update.setUpdateTime(new Date());
        if (saveDto.getCompanyId() != null) {
            update.setCompanyId(saveDto.getCompanyId());
        }
        // 编号允许秘书处修正，但必须保持同协会唯一
        String productNo = StrUtil.trimToNull(update.getProductNo());
        if (productNo != null) {
            checkProductNoUnique(shId, productNo, exist.getId());
            update.setProductNo(productNo);
        }
        // 秘书处编辑不回退审核状态（审核方自己改，不需要重审）
        productLibMapper.updateByPrimaryKeySelective(update);
        // 编号被清空时必须显式置 NULL：selective 更新会跳过 null，否则列表仍显示旧编号。
        // 用 NULL 而不是空串 —— 唯一索引 uk_sh_product_no(sh_id, product_no) 允许多个 NULL，空串会互撞。
        if (Boolean.FALSE.equals(buildAnsweredMap(update.getFormAnswers()).get("productNo"))) {
            productLibMapper.clearProductNo(shId, exist.getId());
        }
        saveAnswers(shId, formId, exist.getId(), saveDto.getFieldAnswers());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void audit(Integer shId, Long operatorId, Long id, Integer auditStatus, String productNo, String reason) {
        XhyProductLib exist = requireProduct(shId, id);
        // 只接受"待审核(0)"：已通过的不必再审；已驳回的**不允许秘书处直接改判**，
        // 必须由单位在 MMS 端修改后重新提交（重新提交会把状态置回待审核并下线）
        AssertUtils.error(!Objects.equals(0, exist.getAuditStatus()), "该产品不是待审核状态");
        Date now = new Date();
        XhyProductLib update = new XhyProductLib();
        update.setId(exist.getId());
        update.setAuditStatus(auditStatus);
        update.setAuditUserId(operatorId);
        update.setAuditTime(now);
        update.setUpdateTime(now);
        if (Objects.equals(AUDIT_APPROVE, auditStatus)) {
            String no = StrUtil.trimToNull(productNo);
            AssertUtils.error(no == null, "请填写产品编号");
            checkProductNoUnique(shId, no, exist.getId());
            update.setProductNo(no);
            // 首次通过写入库时间；被修改后重审通过时保留原入库时间
            update.setInTime(exist.getInTime() == null ? now : exist.getInTime());
            // 审核通过即上线（否则还要再点一次「上线」才进官网名录），首次上线补发布时间
            update.setOnline(true);
            if (exist.getPublishTime() == null) {
                update.setPublishTime(now);
            }
            // 驳回原因在通过时清空（selective 更新不会写 null，这里用空串）
            update.setRejectReason("");
        } else if (Objects.equals(AUDIT_REJECT, auditStatus)) {
            AssertUtils.error(StrUtil.isBlank(reason), "请填写驳回原因");
            update.setRejectReason(reason);
            // 驳回即下线，避免未通过内容留在线上
            update.setOnline(false);
        } else {
            throw new ValidateException("审核状态不合法");
        }
        productLibMapper.updateByPrimaryKeySelective(update);
    }

    @Override
    public void online(Integer shId, Long id, Boolean online) {
        XhyProductLib exist = requireProduct(shId, id);
        if (Boolean.TRUE.equals(online)) {
            AssertUtils.error(!Objects.equals(AUDIT_APPROVE, exist.getAuditStatus()), "审核通过后才能上线");
        }
        XhyProductLib update = new XhyProductLib();
        update.setId(exist.getId());
        update.setOnline(online);
        update.setUpdateTime(new Date());
        // 首次上线写发布时间，用于名录排序与发布时间筛选
        if (Boolean.TRUE.equals(online) && exist.getPublishTime() == null) {
            update.setPublishTime(new Date());
        }
        productLibMapper.updateByPrimaryKeySelective(update);
    }

    @Override
    public void onTop(Integer shId, Long id, Boolean onTop) {
        XhyProductLib exist = requireProduct(shId, id);
        XhyProductLib update = new XhyProductLib();
        update.setId(exist.getId());
        update.setOnTop(onTop);
        update.setUpdateTime(new Date());
        productLibMapper.updateByPrimaryKeySelective(update);
    }

    @Override
    public void delete(Integer shId, Long id) {
        XhyProductLib exist = requireProduct(shId, id);
        XhyProductLib update = new XhyProductLib();
        update.setId(exist.getId());
        update.setDeleted(true);
        update.setUpdateTime(new Date());
        productLibMapper.updateByPrimaryKeySelective(update);
        // 删除即释放编号：产品编号是同协会唯一的对外标识，删掉的产品不该继续占着它（否则重建同编号会被唯一索引拦住）
        productLibMapper.clearProductNo(shId, exist.getId());
    }

    @Override
    public XhyProductLib getPublicDetail(Integer shId, Long id) {
        // 官网详情不取表单答案：配图/简介/介绍都已固化在主表，联络人/联系方式/申请附件自然不外泄
        List<XhyProductLib> list = productLibMapper.getByIds(shId, Collections.singletonList(id));
        AssertUtils.error(CollUtil.isEmpty(list), "产品不存在或已下线");
        XhyProductLib product = list.get(0);
        AssertUtils.error(!Objects.equals(AUDIT_APPROVE, product.getAuditStatus()) || !Boolean.TRUE.equals(product.getOnline()), "产品不存在或已下线");
        // 浏览量是非核心附属动作，发布事件异步写库；失败不能影响详情返回
        eventPublisher.publishEvent(new ProductViewEvent(shId, id));
        product.setViewCount((product.getViewCount() == null ? 0 : product.getViewCount()) + 1);
        fillTagNames(shId, Collections.singletonList(product));
        return product;
    }

    @Override
    public Map<String, Object> getPublicPage(Integer shId, ProductLibSearchDto searchDto) {
        // 官网只展示审核通过并已上线的产品；展示字段直接读主表列，不再装配表单答案
        searchDto.setAuditStatus(AUDIT_APPROVE);
        searchDto.setOnline(true);
        Long formId = formService.getProductFormId(shId);
        List<Long> productIds = buildSearchProductIds(shId, formId, searchDto);
        Map<String, Object> result = new HashMap<>(2);
        if (productIds != null && productIds.isEmpty()) {
            result.put("total", 0L);
            result.put("list", Collections.emptyList());
            return result;
        }
        PageHelper.startPage(searchDto.getPage(), searchDto.getSize());
        List<XhyProductLib> list = productLibMapper.getPageList(shId, searchDto.getAuditStatus(), searchDto.getOnline(), searchDto.getKeyword(), productIds, searchDto.getSort());
        fillTagNames(shId, list);
        result.put("total", new PageInfo<>(list).getTotal());
        result.put("list", list);
        return result;
    }

    /**
     * 官网卡片标签：把固化的选项 id 翻成名称，分类/行业/技术顺序固定，最多 3 个
     */
    private void fillTagNames(Integer shId, List<XhyProductLib> products) {
        if (CollUtil.isEmpty(products)) {
            return;
        }
        Long formId = formService.getProductFormId(shId);
        if (formId == null) {
            return;
        }
        // 一次取字段元数据，构建三个维度的 选项id->名称 映射
        Map<String, Map<String, String>> labelMaps = new HashMap<>(4);
        for (XhyFormField field : formService.getFields(shId, formId, true)) {
            String property = field.getFieldProperty();
            if (!TAG_FIELD_PROPERTIES.contains(property)) {
                continue;
            }
            Map<String, String> optionLabels = new HashMap<>();
            if (CollUtil.isNotEmpty(field.getOption())) {
                field.getOption().forEach(option -> optionLabels.put(String.valueOf(option.getId()), option.getT()));
            }
            labelMaps.put(property, optionLabels);
        }
        for (XhyProductLib product : products) {
            List<String> tags = new ArrayList<>(3);
            collectLabels(tags, labelMaps.get("productCategory"), product.getProductCategory());
            collectLabels(tags, labelMaps.get("productIndustryIds"), product.getProductIndustryIds());
            collectLabels(tags, labelMaps.get("productTechIds"), product.getProductTechIds());
            product.setTagNames(tags);
        }
    }

    private void collectLabels(List<String> tags, Map<String, String> optionLabels, String ids) {
        if (optionLabels == null || StrUtil.isBlank(ids) || tags.size() >= 3) {
            return;
        }
        for (String id : ids.split(",")) {
            String label = optionLabels.get(id.trim());
            if (StrUtil.isNotBlank(label) && tags.size() < 3) {
                tags.add(label);
            }
        }
    }

    @Override
    public List<FieldSearchConditionBo> getPublicFilters(Integer shId) {
        // 配置里已带字段名/类型/选项/排序，直接下发，不再二次查字段元数据
        return fieldSearchService.getConditions(shId, 0L, SubjectEnum.PRODUCT_LIB.getSubjectType());
    }

    @Override
    public Map<String, Object> getCompanyPage(Integer shId, Long companyId, Integer page, Integer size) {
        PageHelper.startPage(page, size);
        List<XhyProductLib> list = productLibMapper.getCompanyPage(shId, companyId);
        long total = new PageInfo<>(list).getTotal();
        // 单位端是固定列（名称/配图/简介/状态/时间/浏览），全部在主表，无需装配表单答案
        Map<String, Object> result = new HashMap<>(2);
        result.put("total", total);
        result.put("list", list);
        return result;
    }

    @Override
    public XhyProductLib getCompanyDetail(Integer shId, Long companyId, Long id) {
        XhyProductLib product = requireProduct(shId, id);
        // 单位端只能看自己的产品，避免拿 id 越权；答案由编辑页的 /answers 接口单独取
        AssertUtils.error(!Objects.equals(product.getCompanyId(), companyId), "产品不存在");
        return product;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long saveCompanyProduct(Integer shId, Long companyId, ProductLibSaveDto saveDto) {
        Long formId = formService.getProductFormId(shId);
        AssertUtils.error(formId == null, "产品库表单未初始化");
        Date now = new Date();
        if (saveDto.getId() == null) {
            XhyProductLib product = new XhyProductLib();
            // 名称/配图/简介/介绍/维度按 field_property 从答案回填
            product.setFormAnswers(saveDto.getFieldAnswers());
            product.fillPropertyValues();
            AssertUtils.error(StrUtil.isBlank(product.getProductName()), "请填写产品名称");
            product.setId(SequenceUtils.getLongSequence());
            product.setShId(shId);
            product.setCompanyId(companyId);
            // 编号由秘书处审核时填写，单位端即使提交了也不采纳
            product.setProductNo(null);
            // 单位端提交一律待审核；online/on_top/view_count/source/deleted/时间戳走表默认值
            product.setAuditStatus(0);
            productLibMapper.insertSelective(product);
            saveAnswers(shId, formId, product.getId(), saveDto.getFieldAnswers());
            return product.getId();
        }
        XhyProductLib exist = requireProduct(shId, saveDto.getId());
        AssertUtils.error(!Objects.equals(exist.getCompanyId(), companyId), "产品不存在");
        XhyProductLib update = new XhyProductLib();
        update.setFormAnswers(saveDto.getFieldAnswers());
        update.fillPropertyValues();
        // 单位端清空配图/简介/介绍同样要写回空值，否则列表与官网一直显示旧内容
        clearEmptyProductFields(update);
        AssertUtils.error(StrUtil.isBlank(update.getProductName()), "请填写产品名称");
        update.setId(exist.getId());
        // 单位修改已通过的产品要重新审核，并先下线；编号与入库时间保留
        update.setAuditStatus(0);
        update.setOnline(false);
        update.setUpdateTime(now);
        productLibMapper.updateByPrimaryKeySelective(update);
        // 重新提交后清掉上一次的驳回原因，避免单位端还显示旧原因
        productLibMapper.clearRejectReason(exist.getId());
        saveAnswers(shId, formId, exist.getId(), saveDto.getFieldAnswers());
        return exist.getId();
    }

    @Override
    public void deleteCompanyProduct(Integer shId, Long companyId, Long id) {
        XhyProductLib exist = requireProduct(shId, id);
        AssertUtils.error(!Objects.equals(exist.getCompanyId(), companyId), "产品不存在");
        XhyProductLib update = new XhyProductLib();
        update.setId(exist.getId());
        update.setDeleted(true);
        update.setUpdateTime(new Date());
        productLibMapper.updateByPrimaryKeySelective(update);
    }

    /**
     * 维度筛选：先把筛选条件交给表单域查出命中的产品id，再与主表条件求交。
     * 返回 null 表示没有维度筛选（不限制）；空集合表示筛完没有命中。
     */
    private List<Long> buildSearchProductIds(Integer shId, Long formId, ProductLibSearchDto searchDto) {
        if (CollUtil.isEmpty(searchDto.getConditions())) {
            return null;
        }
        AssertUtils.error(formId == null, "产品库表单未初始化");
        List<SearchFieldVo> conditions = 
        // 选项类字段走精准匹配，文本类字段按前端传的模糊/精准标记
        searchDto.getConditions().stream().filter(e -> e.getFieldId() != null && (StrUtil.isNotBlank(e.getOptionId()) || StrUtil.isNotBlank(e.getKeyword()))).map(e -> {
            SearchFieldVo vo = new SearchFieldVo();
            vo.setFieldId(e.getFieldId());
            if (StrUtil.isNotBlank(e.getOptionId())) {
                vo.setOptionId(e.getOptionId());
                vo.setSelect(true);
            } else {
                vo.setKeyword(e.getKeyword().trim());
                vo.setCanVague(!Boolean.FALSE.equals(e.getCanVague()));
            }
            return vo;
        }).collect(Collectors.toList());
        if (conditions.isEmpty()) {
            return null;
        }
        return formService.searchRecord(shId, formId, conditions, false);
    }

    /**
     * 表单里"字段存在但没有答案"的锚点列显式置空。
     * <p>
     * {@code fillPropertyValues} 只处理“有答案项”的字段，空答案不会写 null；而
     * {@code updateByPrimaryKeySelective} 又会跳过 null，导致清空操作看起来没有生效。
     * 注意：产品编号**不在这里处理** —— 它受唯一索引约束，必须写 NULL（见 {@link #update}），
     * 而且单位端（MMS）的表单不含编号，误在这里清空会把秘书处填好的编号弄丢。
     */
    private void clearEmptyProductFields(XhyProductLib product) {
        Map<String, Boolean> answeredMap = buildAnsweredMap(product.getFormAnswers());
        if (Boolean.FALSE.equals(answeredMap.get("productImage"))) {
            product.setProductImage("");
        }
        if (Boolean.FALSE.equals(answeredMap.get("productBrief"))) {
            product.setProductBrief("");
        }
        if (Boolean.FALSE.equals(answeredMap.get("productDesc"))) {
            product.setProductDesc("");
        }
        if (Boolean.FALSE.equals(answeredMap.get("productCategory"))) {
            product.setProductCategory("");
        }
        if (Boolean.FALSE.equals(answeredMap.get("productIndustryIds"))) {
            product.setProductIndustryIds("");
        }
        if (Boolean.FALSE.equals(answeredMap.get("productTechIds"))) {
            product.setProductTechIds("");
        }
    }

    /**
     * 把表单答案整理成「字段属性 → 是否有答案」。
     * 键只在答案里出现过该 field_property 时才存在，因此取值有三种：null（没这个字段）/ true / false（有字段但空）。
     */
    private Map<String, Boolean> buildAnsweredMap(List<FormFieldBo> answers) {
        Map<String, Boolean> answeredMap = new HashMap<>();
        if (CollUtil.isEmpty(answers)) {
            return answeredMap;
        }
        for (FormFieldBo field : answers) {
            if (StrUtil.isBlank(field.getFieldProperty())) {
                continue;
            }
            boolean hasAnswer = field.getAnswerItems() != null && field.getAnswerItems().stream().anyMatch(item -> item != null && (StrUtil.isNotBlank(item.getAnswer()) || StrUtil.isNotBlank(item.getBizValue())));
            answeredMap.merge(field.getFieldProperty(), hasAnswer, (a, b) -> a || b);
        }
        return answeredMap;
    }

    private void saveAnswers(Integer shId, Long formId, Long recordId, List<FormFieldBo> fieldAnswers) {
        if (CollUtil.isEmpty(fieldAnswers)) {
            return;
        }
        fieldAnswers.forEach(FormFieldBo::resetId);
        XhyFormAnswer answer = new XhyFormAnswer();
        answer.setShId(shId);
        answer.setFormId(formId);
        answer.setRecordId(recordId);
        answer.setAnswers(fieldAnswers);
        formService.saveAnswers(answer, false);
    }

    /**
     * 取产品并校验租户归属，避免跨协会读写
     */
    private XhyProductLib requireProduct(Integer shId, Long id) {
        XhyProductLib product = productLibMapper.selectByPrimaryKey(id);
        AssertUtils.error(product == null || Boolean.TRUE.equals(product.getDeleted()) || !Objects.equals(product.getShId(), shId), "产品不存在或不属于当前协会");
        return product;
    }

    /**
     * 产品编号同协会唯一。
     * <p>
     * 查的是全表（含已软删行）：软删行在删除时会同步把编号置 NULL（见 {@link #delete}），
     * 因此这里不用再排除 deleted，反过来保留全表校验也能兜住历史脏数据。
     */
    private void checkProductNoUnique(Integer shId, String productNo, Long excludeId) {
        ZPExample example = new ZPExample(XhyProductLib.class);
        example.or().andEqualTo("shId", shId).andEqualTo("productNo", productNo);
        List<XhyProductLib> exists = productLibMapper.selectByExample(example);
        boolean conflict = exists.stream().anyMatch(e -> excludeId == null || !Objects.equals(e.getId(), excludeId));
        AssertUtils.error(conflict, "产品编号已存在");
    }

    private Map<String, Object> emptyPage() {
        Map<String, Object> result = new HashMap<>(2);
        result.put("total", 0L);
        result.put("list", Collections.emptyList());
        return result;
    }
}
