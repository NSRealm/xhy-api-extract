package com.shy.wx.controller;

import com.shy.common.entity.ApiResult;
import com.shy.common.util.IpUtil;
import com.shy.common.util.Valid;
import com.shy.db.entity.XhyExceptionLog;
import com.shy.db.service.XhyExceptionLogService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import javax.servlet.http.HttpServletRequest;

/**
 * 异常日志表controller
 * @author ：ZhaoYuhao
 * @date   ：2025/5/14 9:35
 */
@RestController
@RequestMapping("${minaCp.name}/wx/exception/log")
@Tag(name = "异常日志表controller")
public class WxExceptionLogController {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(WxExceptionLogController.class);
    @Autowired
    private XhyExceptionLogService exceptionLogService;

    /**
     * 记录异常日志
     *
     * @param exceptionLog 异常日志信息
     * @return 是否记录成功
     */
    @PostMapping("/save")
    @Operation(summary = "记录异常日志")
    public ApiResult<Long> saveExceptionLog(@RequestBody @Validated(Valid.Create.class) XhyExceptionLog exceptionLog) {
        if (exceptionLog != null && StringUtils.isBlank(exceptionLog.getIpAddress())) {
            exceptionLog.setIpAddress(IpUtil.getClientIp());
        }
        return ApiResult.ok(exceptionLogService.saveExceptionLog(exceptionLog));
    }
}
