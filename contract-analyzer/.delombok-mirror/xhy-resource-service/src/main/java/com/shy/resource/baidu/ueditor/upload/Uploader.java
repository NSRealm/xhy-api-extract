package com.shy.resource.baidu.ueditor.upload;

import com.shy.common.util.COSClientUtils;
import com.shy.resource.baidu.ueditor.define.State;

import javax.servlet.http.HttpServletRequest;
import java.util.Arrays;
import java.util.Map;

public class Uploader {
    private HttpServletRequest request = null;
    private Map<String, Object> conf = null;
    private COSClientUtils cosClientUtils;

    public Uploader(HttpServletRequest request, Map<String, Object> conf, COSClientUtils cosClientUtils) {
        this.request = request;
        this.conf = conf;
        this.cosClientUtils = cosClientUtils;
    }

    public final State doExec() {
        String filedName = (String) this.conf.get("fieldName");
        State state;

        if ("true".equals(this.conf.get("isBase64"))) {
            String[] filedNames = filedName.split(",");
            String content = Arrays.stream(filedNames).filter(e -> this.request.getParameter(e) != null).findAny()
                    .map(e -> this.request.getParameter(e)).orElse(null);

            state = Base64Uploader.save(content, this.request.getParameter("shId"),
                    this.conf, cosClientUtils);
        } else {
            state = BinaryUploader.save(this.request, this.conf, cosClientUtils);
        }

        return state;
    }
}
