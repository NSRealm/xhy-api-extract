package com.shy.mms.service;

import cn.hutool.core.collection.CollUtil;
import com.shy.common.bo.FormFieldBo;
import com.shy.common.util.AssertUtils;
import com.shy.db.dto.ProductLibSaveDto;
import com.shy.db.entity.XhyFormAnswer;
import com.shy.db.entity.XhyMember;
import com.shy.db.entity.XhyProductLib;
import com.shy.db.service.FormService;
import com.shy.db.service.MemberQueryService;
import com.shy.db.service.ProductLibService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * MMS 单位端产品库：在业务 Service 之上补「单位 + 会员有效期」校验。
 * 会员校验依赖会员域（xhy-biz-member），而产品库落在内容域，故在聚合层 xhy-api 收口，避免内容域反向依赖会员域。
 */
@Service
public class ProductLibMmsService {

    @Autowired
    private ProductLibService productLibService;
    @Autowired
    private MemberQueryService memberQueryService;
    @Autowired
    private FormService formService;

    /**
     * 单位端提交页需要的表单 id（产品库表单）
     */
    public Long getFormId(Integer shId) {
        return formService.getProductFormId(shId);
    }

    /**
     * 单位端列表
     */
    public Map<String, Object> getPage(Integer shId, Long companyId, Integer page, Integer size) {
        checkCompanyMember(shId, companyId);
        return productLibService.getCompanyPage(shId, companyId, page, size);
    }


    /**
     * 单位端编辑页回填：返回产品表单答案（FormFieldBo 数组，与 MMS formList 的 answersList 同构）
     */
    public List<FormFieldBo> getAnswers(Integer shId, Long companyId, Long id) {
        checkCompanyMember(shId, companyId);
        Long formId = formService.getProductFormId(shId);
        if (formId == null) {
            return Collections.emptyList();
        }
        // 先校验归属，避免越权拿到其它单位产品的答案
        XhyProductLib product = productLibService.getCompanyDetail(shId, companyId, id);
        List<XhyFormAnswer> answers = formService.getAnsByRecordIds(shId, formId,
                Collections.singletonList(product.getId()));
        return answers.isEmpty() ? Collections.emptyList() : answers.get(0).getAnswers();
    }

    /**
     * 单位端提交/修改
     */
    public Long save(Integer shId, Long companyId, ProductLibSaveDto saveDto) {
        checkCompanyMember(shId, companyId);
        return productLibService.saveCompanyProduct(shId, companyId, saveDto);
    }

    /**
     * 单位端删除
     */
    public void delete(Integer shId, Long companyId, Long id) {
        checkCompanyMember(shId, companyId);
        productLibService.deleteCompanyProduct(shId, companyId, id);
    }

    /**
     * 提交前校验：已关联单位 + 会员在有效期内。
     * 没有会员记录视为尚未关联单位（引导单位注册），有记录但全部过期则提示续费。
     */
    private void checkCompanyMember(Integer shId, Long companyId) {
        AssertUtils.error(companyId == null, "尚未关联单位，请先完成单位注册");
        List<XhyMember> members = memberQueryService.getByCompanyId(shId, companyId);
        AssertUtils.error(CollUtil.isEmpty(members), "尚未关联单位，请先完成单位注册");
        AssertUtils.error(!memberQueryService.memberNotExpired(members), "会员已过期，请先续费");
    }
}
