package com.shy.common.client;

import com.shy.common.dto.CertAutoGenerateImgDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;


/**
 * @author lxl
 * @Description
 * @createTime 2024年08月30日 14:51:00
 */
@FeignClient(name = "xhy-nodeJs", url = "${xhy.memberExpand.node.httpAddress}")
public interface NodeJsClient {

    @PostMapping("/api/certAutoImg/generate")
    void certAutoGenerateImg(CertAutoGenerateImgDto imgDto);

}
