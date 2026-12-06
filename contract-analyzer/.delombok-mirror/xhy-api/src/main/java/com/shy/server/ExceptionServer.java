package com.shy.server;

import com.shy.common.dto.ExceptionLogDto;
import com.shy.common.entity.ApiResult;
import com.shy.common.util.IpUtil;
import com.shy.common.util.Valid;
import com.shy.db.entity.XhyExceptionLog;
import com.shy.db.service.XhyExceptionLogService;
import io.swagger.v3.oas.annotations.Operation;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author lxl
 * @Description
 * @createTime 2025年11月20日 18:12:00
 */
@RestController
@RequestMapping("/server/exception")
public class ExceptionServer {

    @Autowired
    private XhyExceptionLogService exceptionLogService;

    /**
     * 记录异常日志
     *
     * @param exceptionLog 异常日志信息
     * @return 是否记录成功
     */
    @PostMapping("/addExceptionLog")
    @Operation(summary = "记录异常日志")
    public Long saveExceptionLog(@RequestBody XhyExceptionLog exceptionLog) {
       return exceptionLogService.saveExceptionLog(exceptionLog);
    }
}
