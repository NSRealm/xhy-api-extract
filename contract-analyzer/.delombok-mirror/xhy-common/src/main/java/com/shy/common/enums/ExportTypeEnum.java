package com.shy.common.enums;

public enum ExportTypeEnum {
    WORD(0, CosFilePathEnum.WORD, FileSuffixEnum.DOCX), PDF(1, CosFilePathEnum.PDF, FileSuffixEnum.PDF);
    private final Integer key;
    private final CosFilePathEnum cosFilePath;
    private final FileSuffixEnum FileSuffix;

    public static ExportTypeEnum getByKey(Integer key) {
        if (key == null) {
            return null;
        }
        for (ExportTypeEnum enu : values()) {
            if (enu.getKey().equals(key)) {
                return enu;
            }
        }
        return null;
    }

    public Integer getKey() {
        return this.key;
    }

    public CosFilePathEnum getCosFilePath() {
        return this.cosFilePath;
    }

    public FileSuffixEnum getFileSuffix() {
        return this.FileSuffix;
    }

    private ExportTypeEnum(final Integer key, final CosFilePathEnum cosFilePath, final FileSuffixEnum FileSuffix) {
        this.key = key;
        this.cosFilePath = cosFilePath;
        this.FileSuffix = FileSuffix;
    }
}
