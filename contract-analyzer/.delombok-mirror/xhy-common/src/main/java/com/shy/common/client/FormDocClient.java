package com.shy.common.client;

import com.shy.common.dto.FormDocExportDto;
import com.shy.common.dto.export.FormExportDto;
import com.shy.common.entity.FormExportResult;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * 表单文档与导出的 Feign 客户端。
 *
 * <p>生成申请文档、导出表单数据都属于重操作（十几秒到分钟级），与 {@link FormClient}
 * 中毫秒级的表单读写分开配置超时，避免为了让重操作跑完而把表单保存等热路径的超时一起放大。</p>
 */
@FeignClient(value = "xhy-api", contextId = "formDocClient", path = "/server/form")
public interface FormDocClient {

    @PostMapping("formExportData")
    FormExportResult formExportData(@RequestBody FormExportDto requestDto);

    @PostMapping("getApplyDocByForm")
    String getApplyDocByForm(@RequestBody FormDocExportDto dto);
}
