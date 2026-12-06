package com.shy.resource.baidu.ueditor.upload;

import com.shy.common.enums.Constants;
import com.shy.common.enums.CosFilePathEnum;
import com.shy.common.enums.FileSuffixEnum;
import com.shy.common.util.COSClientUtils;
import com.shy.common.util.UUIDGen;
import com.shy.resource.baidu.ueditor.define.AppInfo;
import com.shy.resource.baidu.ueditor.define.BaseState;
import com.shy.resource.baidu.ueditor.define.FileType;
import com.shy.resource.baidu.ueditor.define.State;

import java.util.Base64;
import java.util.Map;

public final class Base64Uploader {

    public static State save(String content, String shId, Map<String, Object> conf, COSClientUtils cosClientUtils) {

        byte[] data = decode(content);

        long maxSize = (Long) conf.get("maxSize");

        if (!validSize(data, maxSize)) {
            return new BaseState(false, AppInfo.MAX_SIZE);
        }

        String suffix = FileType.getSuffix("JPG");
//
//		String savePath = PathFormat.parse((String) conf.get("savePath"),
//				(String) conf.get("filename"));
//
//		savePath = savePath + suffix;
//		String physicalPath = (String) conf.get("rootPath") + savePath;
//
//
//		State storageState = StorageManager.saveBinaryFile(data, physicalPath);
        BaseState state = new BaseState(true);
        String url = cosClientUtils.uploadFile(data, Integer.valueOf(shId), CosFilePathEnum.EDITOR, FileSuffixEnum.JPG);

        state.putInfo("url", url + Constants.IMG_VIEW_PARAM);
        state.putInfo("type", suffix);
        state.putInfo("original", "");
        state.putInfo("size", data.length);
        state.putInfo("title", "");

        return state;
    }

    private static byte[] decode(String content) {
        return Base64.getDecoder().decode(content);
    }

    private static boolean validSize(byte[] data, long length) {
        return data.length <= length;
    }

}