package com.shy.qr.util;

import cn.hutool.core.exceptions.ValidateException;
import com.shy.common.util.CommonUtil;
import com.shy.common.util.RedisUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * @author jwb
 * @date 2021/10/11 2:05 下午
 */
public final class AntiUtil {

    private static final Logger logger = LoggerFactory.getLogger(AntiUtil.class);

    private static final String LAST_ANTI_TIME_KEY_PREFIX = "lastAntiTime:";
    private static final String SPLIT_CHAR = ",";
    /**
     * 正常的anti值不应该少于50位长度
     */
    private static final int ANTI_MIN_LENGTH = 80;

    private static final long TEN_MINUTE_SECONDS = 300L;

    /**
     * anti格式:
     * url,clientId,timestamp,qrRect,mousePos
     * url:当前页面地址+参数t=当前时间戳
     * clientId:客户端标识
     * timestamp:客户端当前时间戳
     * qrRect:二维码四维,格式t_l_w_h (top,left,width,height)
     * mousePos:当前鼠标位置,格式x_y
     *
     * @param anti      anti
     * @param redisUtil redisUtil
     * @return boolean
     */
    public static AntiResult checkAnti(String anti, RedisUtil redisUtil) {
        if (CommonUtil.isBlank(anti) || anti.length() < ANTI_MIN_LENGTH) {
            throw new ValidateException("非法请求-1！");
        }
        String antiPlain = DesUtils4Mnp.decrypt(anti);
//		logger.info("解密anti明文：{}", antiPlain);

        //解密失败
        if (antiPlain == null) {
            throw new ValidateException("非法请求-2！");
        }
        String[] antiInfos = antiPlain.split(SPLIT_CHAR);
        if (antiInfos.length >= 5) {
            //检查最后一个参数
            String clientId = antiInfos[1];
            if (CommonUtil.isBlank(clientId) || clientId.length() != 32) {
                throw new ValidateException("非法请求-3！");
            }
            String timestampStr = antiInfos[2];
            //时间戳必须是13位长度的数字
            if (!CommonUtil.isNumeric(timestampStr) || timestampStr.length() != 13) {
                throw new ValidateException("非法请求-4！");
            }

            String[] qrRect = antiInfos[3].split("_");
            //二维码四维4围tlwh(top,left,width,height)
            if (qrRect.length != 4) {
                throw new ValidateException("非法请求-6！");
            }
            //当前鼠标的坐标
            String[] mousePos = antiInfos[4].split("_");
            if (mousePos.length != 2) {
                throw new ValidateException("非法请求-7！");
            }

            String redisKey = LAST_ANTI_TIME_KEY_PREFIX + ":" + clientId;
            String lastTimeStr = (String) redisUtil.get(redisKey);
            if (lastTimeStr == null) {
                //保存用户最后使用的时间戳,后续只能增加不能减少
                redisUtil.set(redisKey, timestampStr, TEN_MINUTE_SECONDS);
            } else{
                //说明已使用过的时间戳
                if (Long.parseLong(timestampStr) <= Long.parseLong(lastTimeStr)) {
                    throw new ValidateException("非法请求-5！");
                }
            }

            return new AntiResult(false, 0);
        } else {
            throw new ValidateException("非法请求！-8");
        }
    }

    public static class AntiResult {
        private boolean result;
        private int errorCode;
        private Object content;

        public AntiResult(boolean result, int errorCode) {
            this.result = result;
            this.errorCode = errorCode;
        }

        public boolean getResult() {
            return result;
        }

        public void setResult(boolean result) {
            this.result = result;
        }

        public int getErrorCode() {
            return errorCode;
        }

        public void setErrorCode(int errorCode) {
            this.errorCode = errorCode;
        }

        public Object getContent() {
            return content;
        }

        public void setContent(Object content) {
            this.content = content;
        }
    }
}
