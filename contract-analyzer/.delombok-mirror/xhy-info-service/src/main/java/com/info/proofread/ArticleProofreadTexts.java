package com.info.proofread;

public final class ArticleProofreadTexts {

    public static final String NOT_OPEN = "未开通文章审校";
    public static final String NO_AUTH = "无访问权限";
    public static final String SAVE_FIRST = "请先保存文章再审校";
    public static final String EMPTY = "文章内容为空，无法审校";
    public static final String PROCESSING = "该文章正在审校";
    public static final String NOT_CONFIGURED = "未配置审校服务";
    public static final String ARTICLE_MISSING = "文章不存在";
    public static final String NO_DATA = "无数据";
    public static final String BATCH_LIMIT = "单次最多审校 20 篇";
    public static final String BATCH_ALL_EMPTY = "所选文章都没有正文";
    public static final String LONG_DOC = "稿件超过 5000 字，已转后台审校";
    public static final String NONE_FOUND = "未发现问题";
    public static final String TIMEOUT = "审校超时，未获取到结果";
    public static final String CALL_FAILED = "审校服务调用失败";
    public static final String ARTICLE_DELETED = "文章已删除";
    public static final String VENDOR = "founder";
    public static final String PARENT_ROUTE = "/new";
    public static final String ROUTE = "/new/proofread";
    public static final int BATCH_MAX = 20;
    public static final int SYNC_CHAR_LIMIT = 5000;
    public static final int POLL_MAX = 6;

    private ArticleProofreadTexts() {
    }
}
