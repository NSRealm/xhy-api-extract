package com.shy.common.enums;

/**
 * @author lxl
 * @Description cos存储文件路径枚举
 * @createTime 2024年05月20日 12:05:00
 */
public enum CosFilePathEnum {

    EXCEL("/excel/"),

    WORD("/word/"),

    PDF("/pdf/"),

    ZIP("/zip/"),

    NEWS("/news/"),

    FULL_INPUT("/fullInput/"),

    CERT("/cert/"),

    MEMBER("/member/"),

    INVOICE("/invoice/"),

    PERIODICAL("/periodical/"),

    QR_CODE("/qrCode/"),

    TMP("/tmp/"),

    MP_MATERIAL("/mp_material/"),

    EDITOR("/editor/"),

    FOLLOW("/follow/"),

    /** 公文定稿 PDF：独立目录，不复用 PDF("/pdf/") —— 否则按 /pdf/ 前缀做文件清理会误删正式件 */
    DOCUMENT("/document/pdf/"),

    /** 公文盖章件：与定稿件分开目录，便于区分「已签发未盖章」与「已盖章」两态 */
    DOCUMENT_SEAL("/document/seal/");

    private final String path;

    CosFilePathEnum(String path) {
        this.path = path;
    }

    public String getPath() {
        return path;
    }
}
