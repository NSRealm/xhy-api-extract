package com.shy.db.service.support;

/**
 * 会员信息表导出的体积预算（单会员 + 单任务两级）。
 *
 * <p>为什么需要：图片是 base64 内联进 PDF 的（体积再放大 1/3），附件是原文件打包；
 * 一个人一份文档看起来不大，批量任务就可能堆到几个 G。这里在“取数阶段”就卡住，
 * 超预算的那张图/那个附件降级跳过并写进「导出说明.txt」，不让整份失败。</p>
 *
 * <p>实例由 {@code MemberProfileExportService} 按任务创建；批量时整批共用一个，
 * 每个会员开始前调 {@link #startMember()} 重置会员级计数。任务级上限随人数线性放大
 * （见构造参数），否则 2000 人的批次会从中间开始整段丢图。</p>
 */
public class MemberProfileExportBudget {

    /** 单会员图片合计 6MB：图片已降采样，正常用不到 */
    private static final long MAX_MEMBER_IMAGE_BYTES = 6L * 1024 * 1024;
    /** 单会员附件合计 30MB */
    private static final long MAX_MEMBER_ATTACHMENT_BYTES = 30L * 1024 * 1024;
    /** 单任务图片基数 300MB，再按每人 1MB 放大（2000 人 ≈ 2.3GB），封顶 4GB */
    private static final long BASE_TASK_IMAGE_BYTES = 300L * 1024 * 1024;
    private static final long IMAGE_BYTES_PER_MEMBER = 1L * 1024 * 1024;
    /** 单任务附件基数 500MB，再按每人 2MB 放大，封顶 6GB */
    private static final long BASE_TASK_ATTACHMENT_BYTES = 500L * 1024 * 1024;
    private static final long ATTACHMENT_BYTES_PER_MEMBER = 2L * 1024 * 1024;
    private static final long MAX_TASK_IMAGE_BYTES_CAP = 4L * 1024 * 1024 * 1024;
    private static final long MAX_TASK_ATTACHMENT_BYTES_CAP = 6L * 1024 * 1024 * 1024;

    /** 本任务涉及的会员数：任务级预算按它放大 */
    private final int expectedMembers;
    /** 因预算不足被跳过的图片数：任务结束后写进「导出说明.txt」，避免静默丢图 */
    private int skippedImageCount;

    private long memberImageBytes;
    private long memberAttachmentBytes;
    private long taskImageBytes;
    private long taskAttachmentBytes;

    /**
     * @param expectedMembers 本任务预计导出的会员数（单份传 1），用于放大任务级预算
     */
    public MemberProfileExportBudget(int expectedMembers) {
        this.expectedMembers = Math.max(1, expectedMembers);
    }

    /** 开始处理一个会员：会员级计数清零，任务级累计保留 */
    public void startMember() {
        memberImageBytes = 0L;
        memberAttachmentBytes = 0L;
    }

    /**
     * 申请一张图片的预算。
     *
     * @param bytes 图片字节数（已降采样后）
     * @return true 可以内联；false 说明会员级或任务级预算不足，调用方降级跳过
     */
    public boolean reserveImage(long bytes) {
        if (bytes <= 0) {
            return false;
        }
        if (memberImageBytes + bytes > MAX_MEMBER_IMAGE_BYTES || taskImageBytes + bytes > taskImageLimit()) {
            skippedImageCount++;
            return false;
        }
        memberImageBytes += bytes;
        taskImageBytes += bytes;
        return true;
    }

    /**
     * 申请一个附件的预算。
     *
     * @param bytes 附件字节数
     * @return true 可以导出；false 说明会员级或任务级预算不足，调用方记入导出说明
     */
    public boolean reserveAttachment(long bytes) {
        if (bytes <= 0) {
            return false;
        }
        if (memberAttachmentBytes + bytes > MAX_MEMBER_ATTACHMENT_BYTES
                || taskAttachmentBytes + bytes > taskAttachmentLimit()) {
            return false;
        }
        memberAttachmentBytes += bytes;
        taskAttachmentBytes += bytes;
        return true;
    }

    /**
     * 退还已申请的附件预算（用于「预算已扣但内容没写进 zip」的失败场景，避免后续附件被误判超限）。
     */
    public void releaseAttachment(long bytes) {
        if (bytes <= 0) {
            return;
        }
        memberAttachmentBytes = Math.max(0L, memberAttachmentBytes - bytes);
        taskAttachmentBytes = Math.max(0L, taskAttachmentBytes - bytes);
    }

    /** 单任务图片上限：基数 + 每人增量，封顶 */
    private long taskImageLimit() {
        return Math.min(MAX_TASK_IMAGE_BYTES_CAP, BASE_TASK_IMAGE_BYTES + IMAGE_BYTES_PER_MEMBER * expectedMembers);
    }

    /** 单任务附件上限：基数 + 每人增量，封顶 */
    private long taskAttachmentLimit() {
        return Math.min(MAX_TASK_ATTACHMENT_BYTES_CAP,
                BASE_TASK_ATTACHMENT_BYTES + ATTACHMENT_BYTES_PER_MEMBER * expectedMembers);
    }

    /**
     * 记录一张因体积/像素被跳过的图片（PDF 里显示「图片未导出」时，导出说明里要有对应数字）。
     */
    public void markImageSkipped() {
        skippedImageCount++;
    }

    /** 因预算不足被跳过的图片数 */
    public int getSkippedImageCount() {
        return skippedImageCount;
    }

    /** 单会员附件上限（MB），用于拼提示文案 */
    public static long memberAttachmentLimitMb() {
        return MAX_MEMBER_ATTACHMENT_BYTES / 1024 / 1024;
    }
}
