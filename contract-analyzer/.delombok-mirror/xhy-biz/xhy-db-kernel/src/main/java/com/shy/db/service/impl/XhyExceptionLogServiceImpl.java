package com.shy.db.service.impl;

import com.shy.common.util.SequenceUtils;
import com.shy.db.dao.XhyExceptionLogMapper;
import com.shy.db.entity.XhyExceptionLog;
import com.shy.db.service.XhyExceptionLogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * 异常日志服务实现类
 */
@Service
public class XhyExceptionLogServiceImpl implements XhyExceptionLogService {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(XhyExceptionLogServiceImpl.class);
    @Autowired
    private XhyExceptionLogMapper exceptionLogMapper;
    /**
     * 最大缓存的异常数量
     */
    private static final int MAX_CACHE_SIZE = 300;
    /**
     * 缓存最近N个异常的关键信息，用于去重
     */
    private final List<ExceptionCache> exceptionCacheList = new ArrayList<>(MAX_CACHE_SIZE);
    /**
     * 专门用于异常缓存操作的锁对象，避免锁定整个实例，减少死锁风险
     */
    private final Object exceptionCacheLock = new Object();


    /**
     * 异常缓存信息
     */
    private static class ExceptionCache {
        private final String exceptionType;
        private final int messageHash;
        private final String requestUri;
        private final Long traceId;

        public ExceptionCache(String exceptionType, int messageHash, String requestUri, Long traceId) {
            this.exceptionType = exceptionType;
            this.messageHash = messageHash;
            this.requestUri = requestUri == null ? "" : requestUri;
            this.traceId = traceId;
        }

        public boolean equals(ExceptionCache other) {
            if (other == null) {
                return false;
            }
            return Objects.equals(messageHash, other.messageHash) && Objects.equals(exceptionType, other.exceptionType) && Objects.equals(requestUri, other.requestUri);
        }

        public Long getTraceId() {
            return this.traceId;
        }
    }

    @Override
    public Long saveExceptionLog(XhyExceptionLog exceptionLog) {
        if (exceptionLog.getId() == null) {
            exceptionLog.setId(SequenceUtils.getLongSequence());
        }
        Long newTraceId = exceptionLog.getId();
        // 检查是否与最近N个异常相同，如果相同则使用旧的traceId，否则使用新的并更新缓存
        Long traceId = checkAndUpdateExceptionCache(exceptionLog, newTraceId);
        if (traceId.equals(newTraceId)) {
            // 异常不在缓存中，保存到数据库
            try {
                exceptionLogMapper.insertSelective(exceptionLog);
            } catch (Exception e) {
                log.error("保存异常日志失败", e);
            }
        } else {
            // 找到相同异常，使用旧的traceId，跳过数据库保存
            log.info("异常与最近{}个异常中的某个相同，使用旧的traceId：{}，跳过数据库记录。异常类型：{}", MAX_CACHE_SIZE, traceId, exceptionLog.getExceptionType());
        }
        return traceId;
    }

    @Override
    public XhyExceptionLog getById(Long id) {
        return exceptionLogMapper.selectByPrimaryKey(id);
    }

    /**
     * 检查当前异常是否与最近N个异常中的某个相同，如果不同则更新缓存（原子操作，保证线程安全）
     * 使用专门的锁对象，避免锁定整个实例，减少死锁风险和性能影响
     * @param exceptionLog 当前异常
     * @param newTraceId 新生成的traceId
     * @return 如果找到相同异常返回旧的traceId，否则返回新的traceId
     */
    private Long checkAndUpdateExceptionCache(XhyExceptionLog exceptionLog, Long newTraceId) {
        // 在同步块外构建缓存对象，减少锁持有时间，提升性能
        ExceptionCache currentCache = buildExceptionCache(exceptionLog, newTraceId);
        // 使用专门的锁对象，只锁定必要的代码块
        synchronized (exceptionCacheLock) {
            // 检查当前异常是否在最近N个异常中
            for (ExceptionCache cachedException : exceptionCacheList) {
                if (cachedException.equals(currentCache)) {
                    // 异常相同，返回旧的traceId（跳过保存）
                    return cachedException.getTraceId();
                }
            }
            // 异常不在最近N个中，需要保存
            // 添加到列表末尾
            exceptionCacheList.add(currentCache);
            // 如果超过最大缓存数量，移除最旧的（列表头部）
            if (exceptionCacheList.size() > MAX_CACHE_SIZE) {
                exceptionCacheList.remove(0);
            }
            // 返回新的traceId
            return newTraceId;
        }
    }

    /**
     * 构建异常缓存对象
     * @param exceptionLog 异常对象
     * @param traceId traceId
     * @return 异常缓存对象
     */
    private ExceptionCache buildExceptionCache(XhyExceptionLog exceptionLog, Long traceId) {
        String exceptionType = exceptionLog.getExceptionType();
        String message = exceptionLog.getMessage();
        // 只取前5行内容生成hash，避免因为堆栈细节差异导致无法命中缓存
        int messageHash = 0;
        if (message != null) {
            String[] lines = message.split("\\r?\\n");
            StringBuilder sb = new StringBuilder();
            int limit = Math.min(5, lines.length);
            for (int i = 0; i < limit; i++) {
                if (i > 0) {
                    sb.append('\n');
                }
                sb.append(lines[i]);
            }
            messageHash = sb.toString().hashCode();
        }
        return new ExceptionCache(exceptionType, messageHash, exceptionLog.getRequestUrl(), traceId);
    }
}
