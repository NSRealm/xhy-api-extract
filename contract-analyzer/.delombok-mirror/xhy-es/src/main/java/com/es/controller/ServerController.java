package com.es.controller;

import com.es.config.shardRule.TenantContext;
import com.es.service.es.EsArticleService;
import com.es.service.es.EsInfoSetService;
import com.es.service.es.EsMemberService;
import com.shy.common.dto.MemberSearchResult;
import com.shy.common.vo.EsInfoSetResultVo;
import com.shy.common.vo.FieldSearchVo;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.*;
import javax.annotation.Resource;
import java.util.List;

/**
 * @author
 * @since 2024-02-01
 */
@RestController
@RequestMapping("/admin/es/server/")
public class ServerController {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(ServerController.class);
    @Resource
    private EsArticleService esArticleService;
    @Resource
    private EsInfoSetService esInfoSetService;
    @Resource
    private EsMemberService esMemberService;

    /**
     * 根据关键词搜索会员
     *
     * @param keyword 关键词
     * @return 搜索结果
     */
    @GetMapping("/searchMember")
    public MemberSearchResult searchByKeyword(@RequestParam Integer shId, @RequestParam String keyword, Pageable pageable) {
        log.info("根据关键词搜索会员: keyword={}", keyword);
        return esMemberService.search(shId, keyword, pageable);
    }

    @GetMapping("searchArticleByEs")
    public List<Integer> searchArticleByEs(@RequestParam Integer shId, @RequestParam String keyword, Integer requestType) {
        List<Integer> result = null;
        try {
            TenantContext.setCurrentShId(shId);
            result = esArticleService.searchArticleByEs(shId, keyword, requestType);
        } catch (Exception e) {
            log.error("es/infoSet/searchByCondition异常：", e);
        } finally {
            TenantContext.clear();
        }
        return result;
    }

    @PostMapping("searchInfoSetByEs")
    public EsInfoSetResultVo searchInfoSetByEs(@RequestParam Integer shId, @RequestBody List<FieldSearchVo> conditions, @RequestParam Integer infoId, @RequestParam(required = false) Integer page, @RequestParam(required = false) Integer size, @RequestParam Long sortFieldId) {
        Pageable pageable = PageRequest.of(page, size);
        EsInfoSetResultVo resultVo = null;
        try {
            TenantContext.setCurrentShId(shId);
            resultVo = esInfoSetService.searchByCondition(shId, conditions, infoId, pageable, sortFieldId);
        } catch (Exception e) {
            log.error("es/infoSet/searchByCondition异常：", e);
        } finally {
            TenantContext.clear();
        }
        return resultVo;
    }
}
