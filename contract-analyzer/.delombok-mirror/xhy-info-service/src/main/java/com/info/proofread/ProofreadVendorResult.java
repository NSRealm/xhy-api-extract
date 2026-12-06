package com.info.proofread;

import com.info.entity.vo.ArticleProofreadItemVo;
import java.util.ArrayList;
import java.util.List;

public class ProofreadVendorResult {
    private boolean finished;
    private boolean failed;
    private boolean processing;
    private String jobId;
    private Integer charCount;
    private String message;
    private List<ArticleProofreadItemVo> items = new ArrayList<>();

    public boolean isFinished() {
        return this.finished;
    }

    public boolean isFailed() {
        return this.failed;
    }

    public boolean isProcessing() {
        return this.processing;
    }

    public String getJobId() {
        return this.jobId;
    }

    public Integer getCharCount() {
        return this.charCount;
    }

    public String getMessage() {
        return this.message;
    }

    public List<ArticleProofreadItemVo> getItems() {
        return this.items;
    }

    public void setFinished(final boolean finished) {
        this.finished = finished;
    }

    public void setFailed(final boolean failed) {
        this.failed = failed;
    }

    public void setProcessing(final boolean processing) {
        this.processing = processing;
    }

    public void setJobId(final String jobId) {
        this.jobId = jobId;
    }

    public void setCharCount(final Integer charCount) {
        this.charCount = charCount;
    }

    public void setMessage(final String message) {
        this.message = message;
    }

    public void setItems(final List<ArticleProofreadItemVo> items) {
        this.items = items;
    }
}
