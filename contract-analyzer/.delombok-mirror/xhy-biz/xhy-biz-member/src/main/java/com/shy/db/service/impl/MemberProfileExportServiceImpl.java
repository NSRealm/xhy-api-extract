package com.shy.db.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.shy.common.auth.entity.XhyPrincipal;
import com.shy.common.bo.ExportTaskBo;
import com.shy.common.enums.CosFilePathEnum;
import com.shy.common.enums.FileSuffixEnum;
import com.shy.common.exception.BizException;
import com.shy.common.export.TaskTypeEnum;
import com.shy.common.util.AssertUtils;
import com.shy.common.util.COSClientUtils;
import com.shy.common.util.CommonUtil;
import com.shy.common.util.JsonUtils;
import com.shy.common.vo.MemberListItem;
import com.shy.db.bo.MemberProfileExportBo;
import com.shy.db.bo.MemberProfileExportSearchBo;
import com.shy.db.bo.MemberSearchBo;
import com.shy.db.entity.XhyMember;
import com.shy.db.service.ExportTaskService;
import com.shy.db.service.MemberProfileExportService;
import com.shy.db.service.MemberQueryService;
import com.shy.db.service.MemberSearchService;
import com.shy.db.service.support.MemberProfileExportBudget;
import com.shy.db.service.support.MemberProfileHtmlBuilder;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.io.BufferedOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

/**
 * 会员信息表导出实现。
 *
 * <p>纯读 + 外部（COS）调用，没有数据库写，因此不加事务：PDF 渲染与上传都在导出任务线程里做。</p>
 *
 * <p>出件形态：</p>
 * <ul>
 *   <li>单份、表单里没有文件字段 → 一份 PDF；</li>
 *   <li>单份、有文件字段 → zip（PDF + 附件）；</li>
 *   <li>批量 → zip，一个会员一个目录（目录内 PDF + 附件）。</li>
 * </ul>
 */
@Service
public class MemberProfileExportServiceImpl implements MemberProfileExportService {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(MemberProfileExportServiceImpl.class);
    /** 单次批量导出的人数上限：一个任务串行渲染，人数过多会长时间占用导出线程与全局任务锁 */
    /**
     * 按筛选条件导出的单次人数上限：2000 人约夜间跑 2 小时、zip 一两个 G，再大就该分批而不是堆成一个任务
     * （单个任务不中途落盘，跑到一半超时没法续跑）。
     */
    private static final int MAX_SEARCH_EXPORT_SIZE = 2000;
    /**
     * 单个附件 20MB：附件要整份读进内存再上传，太大容易把任务拖垮；单人/单任务总量见预算类
     */
    private static final long MAX_ATTACHMENT_BYTES = 20L * 1024 * 1024;
    /**
     * 单个 zip 的体积上限 4GB：预算上限可能到 10GB 级，不能让一个任务把临时盘写满
     */
    private static final long MAX_ZIP_BYTES = 4L * 1024 * 1024 * 1024;
    private static final String SINGLE_TITLE_PREFIX = "会员信息表-";
    private static final String BATCH_TITLE_PREFIX = "会员信息表（";
    private static final String PDF_FILE_NAME = "会员信息表.pdf";
    private static final String ATTACHMENT_DIR = "附件";
    private static final String NOTE_FILE_NAME = "导出说明.txt";
    @Resource
    private MemberProfileHtmlBuilder htmlBuilder;
    @Resource
    private ExportTaskService exportTaskService;
    @Resource
    private MemberQueryService memberQueryService;
    // 按筛选条件导出要与列表页用同一套过滤（分会/数据范围/动态表单条件）
    @Resource
    private MemberSearchService memberSearchService;
    @Resource
    private COSClientUtils cosClientUtils;

    @Override
    public void submitSingle(MemberProfileExportBo params, HttpServletRequest request) {
        AssertUtils.error(params == null || params.getShId() == null, "协会id不能为空");
        AssertUtils.error(params.getMemberId() == null || params.getMemberId() <= 0, "请选择要导出的会员");
        XhyMember member = memberQueryService.getMemberById(params.getMemberId());
        AssertUtils.error(member == null || !Objects.equals(member.getShId(), params.getShId()), "会员不存在");
        // needAttachments 恒为 false：zip 由后端自己拼、出件即终态，不走 COS 打包回调
        params.setMemberIds(null);
        params.setNeedAttachments(false);
        String memberName = StringUtils.defaultIfBlank(htmlBuilder.resolveMemberName(member), "会员" + member.getId());
        // 标题会进 zip 文件名、最终存进 result(varchar 255)：单位名过长时截断，
        // 否则整个 URL 超 255 写不进库，任务会变成「成功但没有下载链接」
        String title = SINGLE_TITLE_PREFIX + StringUtils.substring(memberName, 0, 60);
        params.setExportTitle(title);
        exportTaskService.addTask(params.getShId(), JsonUtils.objectToJson(params), title, TaskTypeEnum.MEMBER_PROFILE_EXPORT, request);
    }

    @Override
    public void submitBySearch(MemberProfileExportSearchBo params, XhyPrincipal principal) {
        AssertUtils.error(params == null || params.getShId() == null, "协会id不能为空");
        MemberSearchBo search = params.getSearch();
        AssertUtils.error(search == null, "请先设置筛选条件");
        // 协会只能来自登录态：条件对象也是前端传的，必须覆盖后再查
        search.setShId(params.getShId());
        // 勾选集合不属于「列表筛选语义」，透传过来会让导出范围偏离列表；
        // 列表查询里它还会覆盖标签/表单池条件，这里直接清掉
        search.setSelectedMemberIds(null);
        // 分页参数在这里没有意义：按「上限+1」取一轮，多出来的那条只用于判断是否超限
        search.setPage(1);
        search.setSize(MAX_SEARCH_EXPORT_SIZE + 1);
        Long userId = principal == null ? null : principal.getUserId();
        AssertUtils.error(userId == null, "登录信息已失效，请重新登录");
        // 复用列表查询的同一套过滤（分会、数据范围、只看我负责的、动态表单条件…），保证「看到什么导出什么」；
        // 这里只要 id，跳过列表展示用的表单答案装配（2000 行的答案组装纯属浪费）
        List<MemberListItem> members = memberSearchService.getMembersByCondition(search, userId, principal.getAdminBranch(), principal.getIsAdmin(), false);
        if (CollUtil.isNotEmpty(members) && members.size() > MAX_SEARCH_EXPORT_SIZE) {
            throw new BizException("当前筛选条件下会员超过 " + MAX_SEARCH_EXPORT_SIZE + " 人，请缩小筛选范围后再导出");
        }
        List<Long> memberIds = new ArrayList<>();
        if (CollUtil.isNotEmpty(members)) {
            for (MemberListItem item : members) {
                if (item != null && item.getId() != null) {
                    memberIds.add(item.getId());
                }
            }
        }
        AssertUtils.error(CollUtil.isEmpty(memberIds), "当前筛选条件下没有可导出的会员");
        enqueueBatch(params.getShId(), memberIds, userId);
    }

    /**
     * 入队夜间批量任务：类型走定时调度（凌晨领取），出件时一人一份 PDF 打包 zip。
     * <p>不再受勾选人数限制，改由 {@link #MAX_SEARCH_EXPORT_SIZE} 兜总人数。</p>
     */
    private void enqueueBatch(Integer shId, List<Long> memberIds, Long userId) {
        MemberProfileExportBo taskParams = new MemberProfileExportBo();
        taskParams.setShId(shId);
        taskParams.setMemberId(null);
        taskParams.setMemberIds(memberIds);
        // zip 由后端自己拼完再上传，出件时文件已在 COS 上，不需要等打包回调
        taskParams.setNeedAttachments(false);
        String title = BATCH_TITLE_PREFIX + memberIds.size() + "人）";
        taskParams.setExportTitle(title);
        exportTaskService.addTask(shId, JsonUtils.objectToJson(taskParams), title, TaskTypeEnum.MEMBER_PROFILE_BATCH_EXPORT.getType(), userId);
    }

    @Override
    public String export(ExportTaskBo task) {
        MemberProfileExportBo params = task == null ? null : JsonUtils.jsonToPojo(task.getReqParams(), MemberProfileExportBo.class);
        AssertUtils.error(params == null || params.getShId() == null, "参数错误");
        if (CollUtil.isEmpty(params.getMemberIds())) {
            return exportSingle(task, params);
        }
        return exportBatch(task, params);
    }

    /**
     * 单份出件：没有文件字段直接给 PDF；有文件字段就打 zip（PDF + 附件）。
     */
    private String exportSingle(ExportTaskBo task, MemberProfileExportBo params) {
        Integer shId = params.getShId();
        MemberProfileExportBudget budget = new MemberProfileExportBudget(1);
        MemberProfileHtmlBuilder.MemberProfileDocument document = htmlBuilder.build(shId, params.getMemberId(), budget);
        byte[] pdfBytes = htmlBuilder.renderPdf(document.getHtml());
        if (CollUtil.isEmpty(document.getAttachments())) {
            // 没附件就「PDF 直出」，任务直接成功
            return uploadPdf(shId, pdfBytes);
        }
        List<String> notes = new ArrayList<>();
        // PDF 与说明文件直接写进 zip，不再先传 COS 再拉回来（省一次上传+下载，也不留孤儿文件）
        return buildAndUploadZip(shId, zipTitle(params), task.getId(), zipOut -> {
            int written = putEntry(zipOut, pdfFileName(document), pdfBytes) ? 1 : 0;
            written += appendAttachmentsToZip(zipOut, document.getAttachments(), "", notes, budget);
            addBudgetNote(notes, budget);
            written += writeNoteEntry(zipOut, notes);
            return written;
        });
    }

    /**
     * 批量出件：一个会员一个文件夹（文件夹内是 PDF + 附件），后端自己拼 zip。
     *
     * <p>逐人循环是业务要求（一人一份 PDF），单份内部都是分页查询，不存在循环里逐条查库。
     * 这里是「边渲染边写 zip」：2000 份 PDF 如果先攒在内存里会有几百 MB 堆压力。</p>
     */
    private String exportBatch(ExportTaskBo task, MemberProfileExportBo params) {
        Integer shId = params.getShId();
        Set<String> usedDirs = new HashSet<>();
        List<String> notes = new ArrayList<>();
        // 整批共用一个预算对象：单个会员受会员级上限约束，整批受任务级上限约束（按人数放大）
        MemberProfileExportBudget budget = new MemberProfileExportBudget(params.getMemberIds().size());
        return buildAndUploadZip(shId, zipTitle(params), task.getId(), zipOut -> {
            int written = 0;
            for (Long memberId : params.getMemberIds()) {
                try {
                    MemberProfileHtmlBuilder.MemberProfileDocument document = htmlBuilder.build(shId, memberId, budget);
                    byte[] pdfBytes = htmlBuilder.renderPdf(document.getHtml());
                    String dir = uniqueDirName(document, usedDirs);
                    // 条目名就是包内相对路径：会员文件夹/会员信息表.pdf
                    if (putEntry(zipOut, dir + "/" + PDF_FILE_NAME, pdfBytes)) {
                        written++;
                    }
                    written += appendAttachmentsToZip(zipOut, document.getAttachments(), dir + "/", notes, budget);
                } catch (Exception e) {
                    // 单个会员失败不影响其他人出件，最后在说明文件里列出
                    log.error("会员信息表批量导出：单个会员出件失败 shId={} memberId={}", shId, memberId, e);
                    notes.add("会员 id=" + memberId + " 生成失败：" + StringUtils.defaultIfBlank(e.getMessage(), "未知原因"));
                }
            }
            // 全员失败时把前几条原因带进异常：任务列表的 error_msg 直接来自 e.getMessage()，
            // 只给一句「均生成失败」的话运维查不到是跨协会、表单取数还是渲染问题
            if (written == 0) {
                throw new BizException("所选会员的会员信息表均生成失败" + topNoteSummary(notes));
            }
            addBudgetNote(notes, budget);
            written += writeNoteEntry(zipOut, notes);
            return written;
        });
    }

    /**
     * 图片因预算被跳过时写进导出说明：不写的话用户只会看到「图片未导出」占位，
     * 不知道是数据问题还是体积限制，也无法跟业务解释。
     */
    private void addBudgetNote(List<String> notes, MemberProfileExportBudget budget) {
        if (budget != null && budget.getSkippedImageCount() > 0) {
            notes.add("因图片体积预算（单会员 6MB / 单任务总量）共跳过 " + budget.getSkippedImageCount() + " 张图片未内联（不影响文字与附件）");
        }
    }

    /**
     * 附件校验后直接写进 zip；超限/读不到的写进说明，不让整份失败。
     *
     * <p>附件是既有 COS 对象，读取带 20MB 上限；PDF 与说明文件由调用方直接 {@code putEntry}。</p>
     *
     * @param dirPrefix 批量是「会员文件夹/」，单份为空串
     * @return 实际写入的条目数
     */
    private int appendAttachmentsToZip(ZipOutputStream zipOut, List<MemberProfileHtmlBuilder.ProfileAttachment> attachments, String dirPrefix, List<String> notes, MemberProfileExportBudget budget) throws java.io.IOException {
        if (CollUtil.isEmpty(attachments)) {
            return 0;
        }
        int written = 0;
        Set<String> usedNames = new HashSet<>();
        for (MemberProfileHtmlBuilder.ProfileAttachment attachment : attachments) {
            String entryName = dirPrefix + ATTACHMENT_DIR + "/" + safeName(attachment.getFieldName()) + "/" + uniqueFileName(safeName(attachment.getFileName()), usedNames);
            try {
                // 只读一次：带 20MB 上限读取（COS 侧先看元数据长度，HTTP 兜底流式限长），读到多少按多少算预算；
                // 原先「HEAD 量体积 + 读一次再读一次」既绕过上限又多下一遍
                byte[] attachmentBytes = readAttachment(attachment.getUrl());
                if (attachmentBytes == null || attachmentBytes.length == 0) {
                    notes.add(entryName + "：文件读取失败或超过 " + (MAX_ATTACHMENT_BYTES / 1024 / 1024) + "MB，未导出");
                    continue;
                }
                // 会员级/任务级预算：单人 30MB、单任务按人数放大，超了就跳过并记进导出说明
                if (!budget.reserveAttachment(attachmentBytes.length)) {
                    notes.add(entryName + "：超出附件体积上限（单人 " + MemberProfileExportBudget.memberAttachmentLimitMb() + "MB 或单任务总量），未导出");
                    continue;
                }
                if (putEntry(zipOut, entryName, attachmentBytes)) {
                    written++;
                } else {
                    // 写不进去要把额度退回去，否则后面的附件会被误判超限
                    budget.releaseAttachment(attachmentBytes.length);
                    notes.add(entryName + "：内容为空，未导出");
                }
            } catch (Exception e) {
                log.warn("会员信息表：附件导出失败 url={}", attachment.getUrl(), e);
                notes.add(entryName + "：导出失败");
            }
        }
        return written;
    }

    /**
     * 失败原因摘要：取前 3 条拼进异常文案。
     * <p>注意 error_msg 实际是 varchar(255)，这里截到 180，给「所选会员的会员信息表均生成失败」前缀留余量，
     * 否则严格模式下整条更新会因超长报错，失败原因反而写不进库。</p>
     */
    private String topNoteSummary(List<String> notes) {
        if (CollUtil.isEmpty(notes)) {
            return "，请稍后重试";
        }
        String summary = "：" + String.join("；", notes.subList(0, Math.min(3, notes.size())));
        return summary.length() > 180 ? summary.substring(0, 180) + "…" : summary;
    }

    /**
     * 有说明（失败会员/超限附件/跳过图片）就作为 txt 条目直接写进 zip。
     * <p>不再上传 COS 再回拉——那样既多一次上传又多一次下载，文件还永久留在桶里。</p>
     *
     * @return 写入返回 1，无内容返回 0
     */
    private int writeNoteEntry(ZipOutputStream zipOut, List<String> notes) throws java.io.IOException {
        if (CollUtil.isEmpty(notes)) {
            return 0;
        }
        String content = "以下内容未能完整导出，请核对后重试：\r\n" + String.join("\r\n", notes);
        return putEntry(zipOut, NOTE_FILE_NAME, content.getBytes(StandardCharsets.UTF_8)) ? 1 : 0;
    }

    private String uploadPdf(Integer shId, byte[] pdfBytes) {
        String pdfUrl = cosClientUtils.uploadFile(pdfBytes, shId, CosFilePathEnum.PDF, FileSuffixEnum.PDF);
        AssertUtils.error(StringUtils.isBlank(pdfUrl), "会员信息表生成失败，请稍后重试");
        return pdfUrl;
    }

    /**
     * 后端自己拼 zip 再上传。
     *
     * <p>为什么不用 COS 的打包接口：它只有「保留对象完整 key」和「全部压平」两种模式。
     * 前者会把 {@code shy/年-月/租户/zipTemp/任务/...} 整条路径打进包，后者会让 200 份同名 PDF 互相覆盖；
     * 需求要的是「打开 zip 就是一人一个文件夹」，只能自己按条目名写 {@link ZipEntry}。</p>
     *
     * <p>内容由 {@code contentWriter} 边生成边写入临时文件（PDF 不落 COS、不攒内存），写完后分块上传。</p>
     */
    private String buildAndUploadZip(Integer shId, String title, Long taskId, ZipContentWriter contentWriter) {
        java.io.File zipFile = null;
        try {
            // 落到临时文件再分块上传：2000 人 zip 可能上 GB，不能整个读进 byte[]
            zipFile = createZipTempFile(taskId);
            int written;
            try (ZipOutputStream zipOut = new LimitedZipOutputStream(new BufferedOutputStream(new java.io.FileOutputStream(zipFile)), MAX_ZIP_BYTES)) {
                written = contentWriter.write(zipOut);
            }
            AssertUtils.error(written == 0, "压缩包内没有可导出的内容");
            String saveKey = "shy/" + shId + "/zip/" + CommonUtil.disposeFileName(title) + "导出-" + System.currentTimeMillis() + ".zip";
            String url = cosClientUtils.uploadLocalFile(zipFile, saveKey);
            AssertUtils.error(StringUtils.isBlank(url), "压缩包上传失败，请稍后重试");
            return url;
        } catch (Exception e) {
            log.error("会员信息表打包失败 taskId={}", taskId, e);
            throw new BizException("压缩包生成失败：" + StringUtils.defaultIfBlank(e.getMessage(), "未知原因"));
        } finally {
            if (zipFile != null && zipFile.exists() && !zipFile.delete()) {
                log.warn("会员信息表打包：临时文件删除失败 path={}", zipFile.getAbsolutePath());
            }
        }
    }

    /**
     * 创建临时 zip 文件：Linux 上把权限收到 0600（包内是会员隐私），非 POSIX 环境退回默认创建。
     */
    private java.io.File createZipTempFile(Long taskId) throws java.io.IOException {
        String prefix = "memberProfile_" + taskId + "_";
        try {
            java.nio.file.Path dir = java.nio.file.Paths.get(System.getProperty("java.io.tmpdir"));
            return java.nio.file.Files.createTempFile(dir, prefix, ".zip", java.nio.file.attribute.PosixFilePermissions.asFileAttribute(java.nio.file.attribute.PosixFilePermissions.fromString("rw-------"))).toFile();
        } catch (UnsupportedOperationException e) {
            // Windows 等非 POSIX 环境
            return java.io.File.createTempFile(prefix, ".zip");
        }
    }

    /**
     * 向 zip 写一个条目；内容为空返回 false（由调用方决定是否计入条目数）。
     */
    private boolean putEntry(ZipOutputStream zipOut, String entryName, byte[] bytes) throws java.io.IOException {
        if (bytes == null || bytes.length == 0) {
            log.warn("会员信息表打包：条目内容为空，已跳过 name={}", entryName);
            return false;
        }
        zipOut.putNextEntry(new ZipEntry(entryName));
        zipOut.write(bytes);
        zipOut.closeEntry();
        return true;
    }

    /**
     * 读取附件字节：带 20MB 上限；读不到返回 null，由 putEntry 跳过
     */
    private byte[] readAttachment(String url) {
        try {
            return cosClientUtils.getFileBytesFromUrl(url, MAX_ATTACHMENT_BYTES);
        } catch (Exception e) {
            log.warn("会员信息表打包：附件读取失败 url={}", url, e);
            return null;
        }
    }


    /**
     * zip 内容写入回调：返回实际写入的条目数（0 视为没有可导出内容）
     */
    @FunctionalInterface
    private interface ZipContentWriter {
        int write(ZipOutputStream zipOut) throws Exception;
    }


    /**
     * 带体积上限的 zip 输出流：超限直接抛异常，避免临时盘被单个任务写满。
     */
    private static class LimitedZipOutputStream extends ZipOutputStream {
        private final long limit;
        private long total;

        LimitedZipOutputStream(java.io.OutputStream out, long limit) {
            super(out);
            this.limit = limit;
        }

        @Override
        public void write(byte[] b, int off, int len) throws java.io.IOException {
            total += len;
            if (total > limit) {
                throw new java.io.IOException("压缩包超过体积上限 " + (limit / 1024 / 1024 / 1024) + "GB");
            }
            super.write(b, off, len);
        }

        @Override
        public void write(int b) throws java.io.IOException {
            total += 1;
            if (total > limit) {
                throw new java.io.IOException("压缩包超过体积上限 " + (limit / 1024 / 1024 / 1024) + "GB");
            }
            super.write(b);
        }
    }

    /**
     * 单份 zip 里的 PDF 文件名
     */
    private String pdfFileName(MemberProfileHtmlBuilder.MemberProfileDocument document) {
        return safeName(fileBaseName(document)) + "_" + PDF_FILE_NAME;
    }

    /**
     * 批量 zip 里的会员目录名，重名追加序号
     */
    private String uniqueDirName(MemberProfileHtmlBuilder.MemberProfileDocument document, Set<String> usedDirs) {
        String baseName = safeName(fileBaseName(document));
        String dir = baseName;
        int index = 2;
        while (!usedDirs.add(dir)) {
            dir = baseName + "(" + index + ")";
            index++;
        }
        return dir;
    }

    private String fileBaseName(MemberProfileHtmlBuilder.MemberProfileDocument document) {
        String baseName = StringUtils.defaultIfBlank(document.getMemberName(), "会员");
        if (StringUtils.isNotBlank(document.getMemberNo())) {
            baseName = baseName + "_" + document.getMemberNo();
        }
        return baseName;
    }

    /**
     * zip 内文件名清洗：CommonUtil.disposeFileName 不去 "/" 和 ".."，zip 里出现会变成多级目录、
     * 甚至路径穿越（解压到包外），这里再兜一层。
     */
    private String safeName(String name) {
        String safe = CommonUtil.disposeFileName(StringUtils.defaultIfBlank(name, "文件"));
        safe = StringUtils.defaultString(safe).replace("/", "_").replace("\\", "_").replace("..", "_").trim();
        return StringUtils.defaultIfBlank(safe, "文件");
    }

    /**
     * 同一字段下的重名附件追加序号
     */
    private String uniqueFileName(String fileName, Set<String> usedNames) {
        if (usedNames.add(fileName)) {
            return fileName;
        }
        String dot = fileName.lastIndexOf('.') > 0 ? fileName.substring(fileName.lastIndexOf('.')) : "";
        String base = dot.isEmpty() ? fileName : fileName.substring(0, fileName.length() - dot.length());
        int index = 2;
        String candidate = base + "(" + index + ")" + dot;
        while (!usedNames.add(candidate)) {
            index++;
            candidate = base + "(" + index + ")" + dot;
        }
        return candidate;
    }

    private String zipTitle(MemberProfileExportBo params) {
        return StringUtils.defaultIfBlank(params.getExportTitle(), "会员信息表");
    }
}
