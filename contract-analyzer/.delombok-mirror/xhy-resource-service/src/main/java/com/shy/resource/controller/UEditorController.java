package com.shy.resource.controller;

import com.shy.common.util.COSClientUtils;
import com.shy.resource.baidu.ueditor.ActionEnter;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;


@RestController
@RequestMapping("resource")
public class UEditorController {

    @Value("${ueditor.server.config}")
    private String configFile;
    @Autowired
    private COSClientUtils cosClientUtils;

    @RequestMapping(value = "/config")
    public String config(HttpServletRequest request) {
        String info = new ActionEnter(request, configFile, cosClientUtils).exec();
        if ("uploadimage".equals(request.getParameter("action")) && StringUtils.isNotBlank(request.getParameter("returnType"))) {
            return "<script type=\"text/javascript\">window.parent.parent.postMessage('" + info + "',\"*\");</script>";
        }
        return info;
    }

}
