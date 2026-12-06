package com.info.entity.vo;

public class ArticleProofreadBatchVo {
    private int successCount;
    private int skipCount;
    private String message;

    public int getSuccessCount() {
        return this.successCount;
    }

    public int getSkipCount() {
        return this.skipCount;
    }

    public String getMessage() {
        return this.message;
    }

    public void setSuccessCount(final int successCount) {
        this.successCount = successCount;
    }

    public void setSkipCount(final int skipCount) {
        this.skipCount = skipCount;
    }

    public void setMessage(final String message) {
        this.message = message;
    }
}
