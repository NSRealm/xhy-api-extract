package com.shy.common.util;

/**
 * 雪花算法生成id
 *
 * @author lxl
 */
public class SequenceUtils {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(SequenceUtils.class);
    /**
     * 应用标识
     */
    private static long appId = -1;

    static {
        String id = System.getProperty("appId");
        log.info("------雪花算法启动appId：{}", id);
        try {
            if (CommonUtil.isNotBlank(id)) {
                setAppId(Long.parseLong(id));
            } else {
                setAppId(1L);
            }
        } catch (Exception e) {
            log.error(e.getMessage(), e);
        }
    }

    private SequenceUtils() {
    }

    /**
     * 起始的时间戳(2020-01-01 00:00:00)
     */
    private static final long START_STAMP = 1577808000000L;
    /**
     * 序列号占用的位数
     */
    private static final long SEQUENCE_BIT = 12;
    /**
     * 应用标识占用的位数
     */
    private static final long APP_BIT = 4;
    /**
     * 每一部分的最大值
     */
    private static final long MAX_APP_NUM = ~(-1L << APP_BIT);
    private static final long MAX_SEQUENCE = ~(-1L << SEQUENCE_BIT);
    /**
     * 每一部分向左的位移
     */
    private static final long APP_LEFT = SEQUENCE_BIT;
    private static final long TIMESTAMP_LEFT = APP_LEFT + APP_BIT;
    /**
     * 序列号
     */
    private static long sequence = 0L;
    /**
     * 上一次时间戳
     */
    private static long lastStamp = -1L;

    /**
     * <pre>
     * 设置应用标识(1-31)
     * 分布式部署的应用标识，务必设置，并且保证其唯一性
     * </pre>
     *
     * @param appId machineId 1-31
     */
    public static void setAppId(long appId) {
        // 不允许重复设置
        if (SequenceUtils.appId >= 0) {
            return;
        }
        if (appId > MAX_APP_NUM || appId < 0) {
            throw new IllegalArgumentException("应用标识不能大于" + MAX_APP_NUM + "或小于0");
        }
        SequenceUtils.appId = appId;
    }

    public static void main(String[] args) {
        System.out.println(getLongSequence());
    }

    /**
     * 产生下一个ID
     *
     * @return long
     */
    public static synchronized long getLongSequence() {
        long nowTime = getNowTime();
        if (nowTime < lastStamp) {
            throw new RuntimeException("Clock moved backwards.  Refusing to generate id");
        }
        if (nowTime == lastStamp) {
            // 相同毫秒内，序列号自增
            sequence = (sequence + 1) & MAX_SEQUENCE;
            // 同一毫秒的序列数已经达到最大
            if (sequence == 0L) {
                nowTime = getNextMill();
            }
        } else {
            // 不同毫秒内，序列号置为0
            sequence = 0L;
        }
        lastStamp = nowTime;
        // 时间戳部分
        return 
        // 应用标识部分
        // 序列号部分
        (nowTime - START_STAMP) << TIMESTAMP_LEFT | appId << APP_LEFT | sequence;
    }

    /**
     * 仅用于单元测试
     *
     * @param time time
     * @return long
     */
    @Deprecated
    public static synchronized long getLongSequence(long time) {
        long nowTime = getNowTime();
        if (nowTime < lastStamp) {
            throw new RuntimeException("Clock moved backwards.  Refusing to generate id");
        }
        if (nowTime == lastStamp) {
            // 相同毫秒内，序列号自增
            sequence = (sequence + 1) & MAX_SEQUENCE;
            // 同一毫秒的序列数已经达到最大
            if (sequence == 0L) {
                nowTime = time;
            }
        } else {
            // 不同毫秒内，序列号置为0
            sequence = 0L;
        }
        lastStamp = nowTime;
        // 时间戳部分
        return 
        // 应用标识部分
        // 序列号部分
        (time - START_STAMP) << TIMESTAMP_LEFT | appId << APP_LEFT | sequence;
    }

    private static long getNextMill() {
        long mill = getNowTime();
        while (mill <= lastStamp) {
            mill = getNowTime();
        }
        return mill;
    }

    private static long getNowTime() {
        return System.currentTimeMillis();
    }
}
