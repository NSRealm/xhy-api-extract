package com.info.service;

import com.info.entity.bo.XhyArticleBo;

import javax.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Map;

public interface ArticleGuideService {

    int delete(Integer shId, Integer categoryId);

    int online(Integer articleId, Integer shId, Integer publishStatus);

    XhyArticleBo insertGuide(XhyArticleBo article, HttpServletRequest request);

    Map<String, Object> getList(Integer shId, Integer branchId, Integer parentSn);

    int update(XhyArticleBo guide);

    List<XhyArticleBo> getList(Integer shId, Integer publishStatus, Integer branchId, Integer parentSn);

}
