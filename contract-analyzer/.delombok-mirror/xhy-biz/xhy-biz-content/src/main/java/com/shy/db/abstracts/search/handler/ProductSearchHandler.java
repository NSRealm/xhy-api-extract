package com.shy.db.abstracts.search.handler;

import com.shy.common.enums.SubjectSearchEnum;
import com.shy.common.vo.AbstractSubject;
import com.shy.db.dao.XhyProductMapper;
import com.shy.db.entity.XhyProduct;
import com.shy.db.service.ProductService;
import com.shy.db.spi.handler.SubjectSearchHandler;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Component
public class ProductSearchHandler implements SubjectSearchHandler {

    private final ProductService productService;

    private final XhyProductMapper productMapper;

    public ProductSearchHandler(ProductService productService, XhyProductMapper productMapper) {
        this.productService = productService;
        this.productMapper = productMapper;
    }

    @Override
    public Map<Long, AbstractSubject> getSubjectMap(Integer shId, List<Long> subjectIds) {
        List<XhyProduct> productList = productService.getByIds(shId, subjectIds);
        if (productList == null || productList.isEmpty()) {
            return new HashMap<>(0);
        }

        return productList.stream().map(e -> {
            AbstractSubject subject = new AbstractSubject();
            subject.setSubjectId(e.getId());
            subject.setSubjectName(e.getProductName());
            return subject;
        }).collect(Collectors.toMap(AbstractSubject::getSubjectId, e -> e));
    }

    @Override
    public List<AbstractSubject> getSubjectList(Integer shId, String keyword) {
        List<XhyProduct> productList = productMapper.getList(shId, null, keyword, null, null, null);
        if (productList == null || productList.isEmpty()) {
            return new ArrayList<>();
        }

        return productList.stream().map(e -> {
            AbstractSubject subject = new AbstractSubject();
            subject.setSubjectId(e.getId());
            subject.setSubjectName(e.getProductName());
            return subject;
        }).collect(Collectors.toList());
    }

    @Override
    public String getDataById(Integer shId, Long dataSourceId) {
        XhyProduct product = productMapper.selectByPrimaryKey(dataSourceId);
        return product == null ? "" : product.getProductName();
    }

    @Override
    public SubjectSearchEnum searchSubject() {
        return SubjectSearchEnum.PRODUCT_SEARCH;
    }
}
