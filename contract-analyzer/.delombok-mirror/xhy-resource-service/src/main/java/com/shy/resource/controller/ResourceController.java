package com.shy.resource.controller;

import cn.hutool.core.exceptions.ValidateException;
import com.shy.common.enums.CosFilePathEnum;
import com.shy.common.enums.FileSuffixEnum;
import com.shy.common.util.COSClientUtils;
import com.shy.common.util.PdfUtils;
import com.shy.common.util.ResponseUtil;
import com.shy.resource.util.AsyncUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import javax.annotation.Resource;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * @author lxl
 * @Description
 * @createTime 2024年04月08日 11:18:00
 */
@RestController
@RequestMapping("/resource/")
public class ResourceController {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(ResourceController.class);
    @Resource
    private AsyncUtil asyncUtil;

    @GetMapping("pdf2Images")
    public Object pdf2Images(@RequestParam Integer shId, @RequestParam String url, @RequestParam String title, @RequestParam Long id) {
        asyncUtil.pdf2Images(shId, url, title, id);
        return ResponseUtil.ok();
    }
}
