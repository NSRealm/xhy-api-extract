package com.shy.common.enums;

/**
 * @author lxl
 * @Description 文件后缀枚举
 * @createTime 2024年05月20日 12:05:00
 */
public enum FileSuffixEnum {

    PNG ("png"),
    JPG ("jpg"),
    JPEG  ("jpeg"),
    GIF ("gif"),
    BMP ("bmp"),
    FLV ("flv"),

    SWF  ("swf"),
    MKV  ("mkv"),
    AVI  ("avi"),
    RM   ("rm"),
    RMVB ("rmvb"),
    MPEG("mpeg"),
    MPG("mpg"),
    OGG ("ogg"),
    OGV  ("ogv"),
    MOV ("mov"),
    WMV ("wmv"),
    MP4 ("mp4"),
    WEBM  ("webm"),
    MP3 ("mp3"),
    WAV ("wav"),
    MID ("mid"),

    RAR  ("rar"),
    ZIP ("zip"),
    TAR ("tar"),
    GZ  ("gz"),
    _7Z  ("7z"),
    BZ2 ("bz2"),
    CAB ("cab"),
    ISO  ("iso"),

    DOC ("doc"),
    DOCX   ("docx"),
    XLS      ("xls"),
    XLSX  ("xlsx"),
    PPT  ("ppt"),
    PPTX    ("pptx"),
    PDF  ("pdf"),
    TXT  ("txt"),
    MD   ("md"),
    XML ("xml");

    private String suffix;

    FileSuffixEnum(String suffix) {
        this.suffix = suffix;
    }

    public String getSuffix() {
        return suffix;
    }
}
