package com.shy.common.client;

import com.shy.common.vo.MemberListItem;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * 会员 ES 批量同步的 Feign 客户端。
 *
 * <p>批量查询与批量回写耗时可达几十秒，与 MemberClient 中的毫秒级会员查询分开配置超时。</p>
 */
@FeignClient(value = "xhy-api", contextId = "memberEsSyncClient", path = "/server/member")
public interface MemberEsSyncClient {

    @GetMapping("/findNeedSyncEs")
    List<MemberListItem> findNeedSyncEs(@RequestParam Integer shId, @RequestParam Integer memberType);

    @PostMapping("/updateEsSync")
    int updateEsSync(@RequestParam Integer shId, @RequestParam List<Long> ids);
}
