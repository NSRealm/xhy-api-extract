package com.shy.resource.baidu.ueditor;

import cn.hutool.core.exceptions.ValidateException;
import com.shy.resource.baidu.ueditor.define.ActionMap;
import org.apache.commons.io.IOUtils;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

/**
 * 配置管理器
 *
 * @author hancong03@baidu.com
 */
public final class ConfigManager {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(ConfigManager.class);
    private final String configFile;
    private JSONObject jsonConfig = null;
    // 涂鸦上传filename定义
    private static final String SCRAWL_FILE_NAME = "scrawl";
    // 远程图片抓取filename定义
    private static final String REMOTE_FILE_NAME = "remote";

    /**
     * 通过一个给定的路径构建一个配置管理器， 该管理器要求地址路径所在目录下必须存在config.properties文件
     *
     * @param configFile
     * @throws IOException
     */
    private ConfigManager(String configFile) throws IOException {
        this.configFile = configFile;
        this.initEnv();
    }

    /**
     * 配置管理器构造工厂
     *
     * @return 配置管理器实例或者null
     */
    public static ConfigManager getInstance(String configFile) {
        try {
            return new ConfigManager(configFile);
        } catch (Exception e) {
            log.error(e.getMessage(), e);
            return null;
        }
    }

    // 验证配置文件加载是否正确
    public boolean valid() {
        return this.jsonConfig != null;
    }

    public JSONObject getAllConfig() {
        return this.jsonConfig;
    }

    public Map<String, Object> getConfig(int type) {
        Map<String, Object> conf = new HashMap<>();
        String savePath = null;
        switch (type) {
        case ActionMap.UPLOAD_FILE: 
            conf.put("isBase64", "false");
            conf.put("maxSize", this.jsonConfig.getLong("fileMaxSize"));
            conf.put("allowFiles", this.getArray("fileAllowFiles"));
            conf.put("fieldName", this.jsonConfig.getString("fileFieldName"));
            savePath = this.jsonConfig.getString("filePathFormat");
            break;
        case ActionMap.UPLOAD_IMAGE: 
            conf.put("isBase64", "false");
            conf.put("maxSize", this.jsonConfig.getLong("imageMaxSize"));
            conf.put("allowFiles", this.getArray("imageAllowFiles"));
            conf.put("fieldName", this.jsonConfig.getString("imageFieldName"));
            savePath = this.jsonConfig.getString("imagePathFormat");
            break;
        case ActionMap.UPLOAD_VIDEO: 
            conf.put("maxSize", this.jsonConfig.getLong("videoMaxSize"));
            conf.put("allowFiles", this.getArray("videoAllowFiles"));
            conf.put("fieldName", this.jsonConfig.getString("videoFieldName"));
            savePath = this.jsonConfig.getString("videoPathFormat");
            break;
        case ActionMap.UPLOAD_SCRAWL: 
            conf.put("filename", ConfigManager.SCRAWL_FILE_NAME);
            conf.put("maxSize", this.jsonConfig.getLong("scrawlMaxSize"));
            conf.put("fieldName", this.jsonConfig.getString("scrawlFieldName"));
            conf.put("isBase64", "true");
            savePath = this.jsonConfig.getString("scrawlPathFormat");
            break;
        case ActionMap.CATCH_IMAGE: 
            conf.put("filename", ConfigManager.REMOTE_FILE_NAME);
            conf.put("filter", this.getArray("catcherLocalDomain"));
            conf.put("maxSize", this.jsonConfig.getLong("catcherMaxSize"));
            conf.put("allowFiles", this.getArray("catcherAllowFiles"));
            conf.put("fieldName", this.jsonConfig.getString("catcherFieldName") + "[]");
            savePath = this.jsonConfig.getString("catcherPathFormat");
            break;
        case ActionMap.LIST_IMAGE: 
            conf.put("allowFiles", this.getArray("imageManagerAllowFiles"));
            conf.put("dir", this.jsonConfig.getString("imageManagerListPath"));
            conf.put("count", this.jsonConfig.getInt("imageManagerListSize"));
            break;
        case ActionMap.LIST_FILE: 
            conf.put("allowFiles", this.getArray("fileManagerAllowFiles"));
            conf.put("dir", this.jsonConfig.getString("fileManagerListPath"));
            conf.put("count", this.jsonConfig.getInt("fileManagerListSize"));
            break;
        default: 
            break;
        }
        conf.put("basePath", this.jsonConfig.getString("basePath"));
        conf.put("savePath", savePath);
        return conf;
    }

    private void initEnv() throws IOException {
        InputStream inputStream = this.getClass().getClassLoader().getResourceAsStream(configFile);
        if (inputStream == null) {
            throw new ValidateException("读取编辑器配置文件:[" + configFile + "]失败！");
        }
        String configContent = this.filter(IOUtils.toString(inputStream));
        this.jsonConfig = new JSONObject(configContent);
    }

    private String[] getArray(String key) {
        JSONArray jsonArray = this.jsonConfig.getJSONArray(key);
        String[] result = new String[jsonArray.length()];
        for (int i = 0, len = jsonArray.length(); i < len; i++) {
            result[i] = jsonArray.getString(i);
        }
        return result;
    }

    // 过滤输入字符串, 剔除多行注释以及替换掉反斜杠
    private String filter(String input) {
        return input.replaceAll("/\\*[\\s\\S]*?\\*/", "");
    }
}
