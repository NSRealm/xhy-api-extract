package com.shy.resource.baidu.ueditor;

import com.shy.common.util.COSClientUtils;
import com.shy.resource.baidu.ueditor.define.ActionMap;
import com.shy.resource.baidu.ueditor.define.AppInfo;
import com.shy.resource.baidu.ueditor.define.BaseState;
import com.shy.resource.baidu.ueditor.define.State;
import com.shy.resource.baidu.ueditor.hunter.FileManager;
import com.shy.resource.baidu.ueditor.hunter.ImageHunter;
import com.shy.resource.baidu.ueditor.upload.Uploader;
import javax.servlet.http.HttpServletRequest;
import java.util.Map;

public class ActionEnter {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(ActionEnter.class);
    private HttpServletRequest request;
    private String actionType;
    private ConfigManager configManager;
    private final COSClientUtils cosClientUtils;

    public ActionEnter(HttpServletRequest request, String configFile, COSClientUtils cosClientUtils) {
        this.request = request;
        this.actionType = request.getParameter("action");
        this.configManager = ConfigManager.getInstance(configFile);
        this.cosClientUtils = cosClientUtils;
    }

    public String exec() {
        String callbackName = this.request.getParameter("callback");
        if (callbackName != null) {
            if (!validCallbackName(callbackName)) {
                return new BaseState(false, AppInfo.ILLEGAL).toJSONString();
            }
            return callbackName + "(" + this.invoke() + ");";
        } else {
            return this.invoke();
        }
    }

    public String invoke() {
        if (actionType == null || !ActionMap.mapping.containsKey(actionType)) {
            return new BaseState(false, AppInfo.INVALID_ACTION).toJSONString();
        }
        if (this.configManager == null || !this.configManager.valid()) {
            return new BaseState(false, AppInfo.CONFIG_ERROR).toJSONString();
        }
        State state = null;
        int actionCode = ActionMap.getType(this.actionType);
        Map<String, Object> conf = null;
        switch (actionCode) {
        case ActionMap.CONFIG: 
            return this.configManager.getAllConfig().toString();
        case ActionMap.UPLOAD_IMAGE: 
        case ActionMap.UPLOAD_SCRAWL: 
        case ActionMap.UPLOAD_VIDEO: 
        case ActionMap.UPLOAD_FILE: 
            conf = this.configManager.getConfig(actionCode);
            state = new Uploader(request, conf, cosClientUtils).doExec();
            break;
        case ActionMap.CATCH_IMAGE: 
            conf = configManager.getConfig(actionCode);
            String[] list = this.request.getParameterValues((String) conf.get("fieldName"));
            String shId = request.getParameter("shId");
            state = new ImageHunter(conf).capture(list, cosClientUtils, shId);
            break;
        case ActionMap.LIST_IMAGE: 
        case ActionMap.LIST_FILE: 
            conf = configManager.getConfig(actionCode);
            int start = this.getStartIndex();
            state = new FileManager(conf).listFile(start);
            break;
        }
        return state.toJSONString();
    }

    public int getStartIndex() {
        String start = this.request.getParameter("start");
        try {
            return Integer.parseInt(start);
        } catch (Exception e) {
            return 0;
        }
    }

    /**
     * callback参数验证
     */
    public boolean validCallbackName(String name) {
        if (name.matches("^[a-zA-Z_]+[\\w0-9_]*$")) {
            return true;
        }
        return false;
    }
}
