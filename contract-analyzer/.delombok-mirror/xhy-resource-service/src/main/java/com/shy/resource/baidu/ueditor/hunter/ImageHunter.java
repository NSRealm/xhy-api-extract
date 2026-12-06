package com.shy.resource.baidu.ueditor.hunter;

import com.shy.common.enums.Constants;
import com.shy.common.util.COSClientUtils;
import com.shy.common.util.UUIDGen;
import com.shy.resource.baidu.ueditor.PathFormat;
import com.shy.resource.baidu.ueditor.define.AppInfo;
import com.shy.resource.baidu.ueditor.define.BaseState;
import com.shy.resource.baidu.ueditor.define.MultiState;
import com.shy.resource.baidu.ueditor.define.State;

import java.net.HttpURLConnection;
import java.net.InetAddress;
import java.net.URL;
import java.net.UnknownHostException;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

/**
 * 图片抓取器
 *
 * @author hancong03@baidu.com
 */
public class ImageHunter {

    private String filename = null;
    private String savePath = null;
    private String rootPath = null;
    private List<String> allowTypes = null;
    private long maxSize = -1;

    private List<String> filters = null;

    public ImageHunter(Map<String, Object> conf) {

        this.filename = (String) conf.get("filename");
        this.savePath = (String) conf.get("savePath");
        this.rootPath = (String) conf.get("rootPath");
        this.maxSize = (Long) conf.get("maxSize");
        this.allowTypes = Arrays.asList((String[]) conf.get("allowFiles"));
        this.filters = Arrays.asList((String[]) conf.get("filter"));

    }

    public State capture(String[] list, COSClientUtils cosClientUtils, String shId) {

        MultiState state = new MultiState(true);
        if (list == null) {
            return state;
        }
        for (String source : list) {
            state.addState(captureRemoteData(source, cosClientUtils, shId));
        }

        return state;

    }

    public State captureRemoteData(String urlStr, COSClientUtils cosClientUtils, String shId) {
        State state;

        try {
            String file;
            if (urlStr.contains("/shy/" + shId + "/")) {
                file = urlStr;
            } else {
                file = cosClientUtils.uploadUnknownFile(urlStr,
                        "shy/" + shId + "/ueditor/image/" + UUIDGen.getUUID());
                file += Constants.IMG_VIEW_PARAM;
            }

            state = new BaseState(true);

            state.putInfo("title", "");
            state.putInfo("url", file);
            state.putInfo("source", urlStr);

            return state;

        } catch (Exception e) {
            return new BaseState(false, AppInfo.REMOTE_FAIL);
        }

    }

    private String getPath(String savePath, String filename, String suffix) {

        return PathFormat.parse(savePath + suffix, filename);

    }

    private boolean validHost(String hostname) {
        try {
            InetAddress ip = InetAddress.getByName(hostname);

            if (ip.isSiteLocalAddress()) {
                return false;
            }
        } catch (UnknownHostException e) {
            return false;
        }

        return !filters.contains(hostname);

    }

    private boolean validContentState(int code) {

        return HttpURLConnection.HTTP_OK == code;

    }

    private boolean validFileType(String type) {

        return this.allowTypes.contains(type);

    }

    private boolean validFileSize(int size) {
        return size < this.maxSize;
    }

}
