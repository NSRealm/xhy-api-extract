package com.shy.db.service;

import com.shy.common.bo.FieldSearchConditionBo;
import com.shy.db.dto.ProductLibSaveDto;
import com.shy.db.dto.ProductLibSearchDto;
import com.shy.db.entity.XhyProductLib;

import java.util.List;
import java.util.Map;

/**
 * 产品库：产品主表 + 表单字段（配图/简介/介绍/联络人/联系方式/申请附件/三个维度/自定义字段）。
 */
public interface ProductLibService {

    /**
     * 产品库列表（后台）：返回总数、动态列定义与当前页数据
     */
    Map<String, Object> getPage(Integer shId, ProductLibSearchDto searchDto);

    /**
     * 产品详情（带字段答案）
     */
    XhyProductLib getDetail(Integer shId, Long id);

    /**
     * 秘书处新增产品：免审直接通过，需填产品编号
     */
    Long create(Integer shId, Long operatorId, ProductLibSaveDto saveDto);

    /**
     * 秘书处编辑产品：不改变审核状态
     */
    void update(Integer shId, Long operatorId, ProductLibSaveDto saveDto);

    /**
     * 审核：通过时写产品编号/入库时间，驳回时写驳回原因（必填）
     */
    void audit(Integer shId, Long operatorId, Long id, Integer auditStatus, String productNo, String reason);

    /**
     * 上下线：只有审核通过的产品可以上线
     */
    void online(Integer shId, Long id, Boolean online);

    /**
     * 置顶
     */
    void onTop(Integer shId, Long id, Boolean onTop);

    /**
     * 软删
     */
    void delete(Integer shId, Long id);

    /**
     * 官网详情：校验审核通过 + 已上线，并累加浏览次数
     */
    XhyProductLib getPublicDetail(Integer shId, Long id);

    /**
     * 官网名录：只返回审核通过 + 已上线，并剔除不对外展示的字段答案
     */
    Map<String, Object> getPublicPage(Integer shId, ProductLibSearchDto searchDto);

    /**
     * 官网筛选区：按后台配置的查询条件返回字段与选项（已排序）
     */
    List<FieldSearchConditionBo> getPublicFilters(Integer shId);

    /**
     * 单位端列表：本单位提交的产品（含审核状态与驳回原因）
     */
    Map<String, Object> getCompanyPage(Integer shId, Long companyId, Integer page, Integer size);

    /**
     * 单位端详情：只能看本单位的
     */
    XhyProductLib getCompanyDetail(Integer shId, Long companyId, Long id);

    /**
     * 单位端提交/修改：落待审核；修改已通过的产品会回待审核并自动下线
     */
    Long saveCompanyProduct(Integer shId, Long companyId, ProductLibSaveDto saveDto);

    /**
     * 单位端删除：只能删本单位的
     */
    void deleteCompanyProduct(Integer shId, Long companyId, Long id);
}
