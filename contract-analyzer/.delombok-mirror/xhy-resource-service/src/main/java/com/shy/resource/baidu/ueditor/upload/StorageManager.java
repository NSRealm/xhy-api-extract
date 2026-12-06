package com.shy.resource.baidu.ueditor.upload;

import com.shy.common.enums.Constants;
import com.shy.common.enums.CosFilePathEnum;
import com.shy.common.util.COSClientUtils;
import com.shy.common.util.UUIDGen;
import com.shy.resource.baidu.ueditor.define.AppInfo;
import com.shy.resource.baidu.ueditor.define.BaseState;
import com.shy.resource.baidu.ueditor.define.State;
import org.apache.commons.io.FileUtils;
import org.apache.commons.io.IOUtils;

import java.io.*;

public class StorageManager {
    public static final int BUFFER_SIZE = 8192;

    public StorageManager() {
    }

    public static State saveBinaryFile(byte[] data, String path) {
        File file = new File(path);

        State state = valid(file);

        if (!state.isSuccess()) {
            return state;
        }

        try {
            BufferedOutputStream bos = new BufferedOutputStream(
                    new FileOutputStream(file));
            bos.write(data);
            bos.flush();
            bos.close();
        } catch (IOException ioe) {
            return new BaseState(false, AppInfo.IO_ERROR);
        }

        state = new BaseState(true, file.getAbsolutePath());
        state.putInfo("size", data.length);
        state.putInfo("title", "");
        return state;
    }

    public static State saveFileByInputStream(InputStream is, COSClientUtils cosClientUtils, String shId, String path) {
        State state;

//		File tmpFile = getTmpFile();
//
//		byte[] dataBuf = new byte[ 2048 ];
//		BufferedInputStream bis = new BufferedInputStream(is, StorageManager.BUFFER_SIZE);
//
        try {
//			BufferedOutputStream bos = new BufferedOutputStream(
//					new FileOutputStream(tmpFile), StorageManager.BUFFER_SIZE);
//
//			int count = 0;
//			while ((count = bis.read(dataBuf)) != -1) {
//				bos.write(dataBuf, 0, count);
//			}
//			bos.flush();
//			bos.close();
//
//			if (tmpFile.length() > maxSize) {
//				tmpFile.delete();
//				return new BaseState(false, AppInfo.MAX_SIZE);
//			}
//
//			state = saveTmpFile(tmpFile, path);
//
//			if (!state.isSuccess()) {
//				tmpFile.delete();
//			}
//
//			return state;
            String suffix = path.substring(path.lastIndexOf("."));
            String file = cosClientUtils.uploadFile(IOUtils.toByteArray(is), Integer.valueOf(shId), CosFilePathEnum.EDITOR, suffix);
            state = new BaseState(true);
            state.putInfo("url", file + Constants.IMG_VIEW_PARAM);
            state.putInfo("title", "");
            return state;
        } catch (IOException ignored) {
        }
        return new BaseState(false, AppInfo.IO_ERROR);
    }

    public static State saveFileByInputStream(InputStream is, String path) {
        State state = null;

        File tmpFile = getTmpFile();

        byte[] dataBuf = new byte[2048];
        BufferedInputStream bis = new BufferedInputStream(is, StorageManager.BUFFER_SIZE);

        try {
            BufferedOutputStream bos = new BufferedOutputStream(
                    new FileOutputStream(tmpFile), StorageManager.BUFFER_SIZE);

            int count = 0;
            while ((count = bis.read(dataBuf)) != -1) {
                bos.write(dataBuf, 0, count);
            }
            bos.flush();
            bos.close();

            state = saveTmpFile(tmpFile, path);

            if (!state.isSuccess()) {
                tmpFile.delete();
            }

            return state;
        } catch (IOException e) {
        }
        return new BaseState(false, AppInfo.IO_ERROR);
    }

    private static File getTmpFile() {
        File tmpDir = FileUtils.getTempDirectory();
        String tmpFileName = (Math.random() * 10000 + "").replace(".", "");
        return new File(tmpDir, tmpFileName);
    }

    private static State saveTmpFile(File tmpFile, String path) {
        State state = null;
        File targetFile = new File(path);

        if (targetFile.canWrite()) {
            return new BaseState(false, AppInfo.PERMISSION_DENIED);
        }
        try {
            FileUtils.moveFile(tmpFile, targetFile);
        } catch (IOException e) {
            return new BaseState(false, AppInfo.IO_ERROR);
        }

        state = new BaseState(true);
        state.putInfo("size", targetFile.length());
        state.putInfo("title", "");

        return state;
    }

    private static State valid(File file) {
        File parentPath = file.getParentFile();

        if ((!parentPath.exists()) && (!parentPath.mkdirs())) {
            return new BaseState(false, AppInfo.FAILED_CREATE_FILE);
        }

        if (!parentPath.canWrite()) {
            return new BaseState(false, AppInfo.PERMISSION_DENIED);
        }

        return new BaseState(true);
    }
}
