package com.shy.common.client;

import com.shy.common.dto.MemberSearchResult;
import com.shy.common.vo.EsInfoSetResultVo;
import com.shy.common.vo.FieldSearchVo;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@FeignClient(value = "xhy-es",path = "/admin/es/server")
public interface EsClient {

    @GetMapping("/searchArticleByEs")
    List<Integer> searchArticleByEs(@RequestParam Integer shId, @RequestParam String keyword, @RequestParam(required = false)Integer requestType);

    @PostMapping("/searchInfoSetByEs")
    EsInfoSetResultVo searchInfoSetByEs(@RequestParam Integer shId, @RequestBody List<FieldSearchVo> conditions,
                                        @RequestParam Integer infoId, @RequestParam(required = false)Integer page,
                                        @RequestParam(required = false)Integer size,@RequestParam Long sortFieldId);

    @GetMapping("/searchMember")
    MemberSearchResult searchMember(@RequestParam Integer shId, @RequestParam String keyword);
}