package com.shy.wx.controller;

import com.shy.common.util.COSClientUtils;
import com.shy.common.util.ResponseUtil;
import com.shy.common.util.UUIDGen;
import org.apache.commons.io.FilenameUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@RestController
@RequestMapping("${minaCp.name}/wx_image")
public class WxImageUploadController {
    @Autowired
    private COSClientUtils cosClientUtils;

    @PostMapping("/up_image")
    public Object upImage() {
        return ResponseUtil.unSupport();
    }


}
