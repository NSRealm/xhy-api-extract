package com.shy.resource.baidu.ueditor.upload;

import com.shy.common.util.COSClientUtils;
import com.shy.resource.baidu.ueditor.define.AppInfo;
import com.shy.resource.baidu.ueditor.define.BaseState;
import com.shy.resource.baidu.ueditor.define.FileType;
import com.shy.resource.baidu.ueditor.define.State;
import org.apache.commons.fileupload.servlet.ServletFileUpload;
import org.apache.commons.lang3.StringUtils;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.multipart.MultipartHttpServletRequest;

import javax.servlet.http.HttpServletRequest;
import java.io.IOException;
import java.io.InputStream;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

public class BinaryUploader {

    public static final State save(HttpServletRequest request, Map<String, Object> conf, COSClientUtils cosClientUtils) {
        if (!ServletFileUpload.isMultipartContent(request)) {
            return new BaseState(false, AppInfo.NOT_MULTIPART_CONTENT);
        }
        try {
            MultipartHttpServletRequest multipartRequest = (MultipartHttpServletRequest) request;
            MultipartFile multipartFile = multipartRequest.getFile(conf.get("fieldName").toString());
            if (multipartFile == null) {
                multipartFile = multipartRequest.getFile("background");
                if (multipartFile == null) {
                    return new BaseState(false, AppInfo.NOTFOUND_UPLOAD_DATA);
                }
            }
            String shId = request.getParameter("shId");
            if (StringUtils.isBlank(shId)) {
                return new BaseState(false, AppInfo.ILLEGAL);
            }
//			String savePath = (String) conf.get("savePath");
            String originFileName = multipartFile.getOriginalFilename();
            String suffix = FileType.getSuffixByFilename(originFileName);

//			originFileName = originFileName.substring(0,
//					originFileName.length() - suffix.length());
//			savePath = savePath + suffix;

            long maxSize = (Long) conf.get("maxSize");
            long size = multipartFile.getSize();
            if (size > maxSize) {
                return new BaseState(false, AppInfo.MAX_SIZE);
            }

            if (!validType(suffix, (String[]) conf.get("allowFiles"))) {
                return new BaseState(false, AppInfo.NOT_ALLOW_FILE_TYPE);
            }

//			savePath = PathFormat.parse(savePath, originFileName);

            /*String physicalPath = (String) conf.get("rootPath") + savePath;*/

//			String basePath = (String)conf.get("basePath");
//			String physicalPath = basePath + savePath;

            //InputStream is = fileStream.openStream();
            InputStream is = multipartFile.getInputStream();
            State storageState = StorageManager.saveFileByInputStream(is, cosClientUtils, shId,
                    originFileName);
            is.close();

            if (storageState.isSuccess()) {
                storageState.putInfo("type", suffix);
                storageState.putInfo("size", multipartFile.getSize());
                storageState.putInfo("original", originFileName + suffix);
            }

            return storageState;
            // } catch (FileUploadException e) {
            //  return new BaseState(false, AppInfo.PARSE_REQUEST_ERROR);
        } catch (IOException e) {
        }
        return new BaseState(false, AppInfo.IO_ERROR);
    }

    private static boolean validType(String type, String[] allowTypes) {
        List<String> list = Arrays.asList(allowTypes);

        return list.contains(type);
    }
}
