package com.declare.entity.vo;

import com.declare.entity.bo.XhyExpertReviewSubmissionBo;
import com.shy.common.process.ProcessNodeBo;
import java.util.List;

public class ProcessNodeBoWithSubmission extends ProcessNodeBo {
    private List<XhyExpertReviewSubmissionBo> submissions;

    public ProcessNodeBoWithSubmission() {
    }

    public List<XhyExpertReviewSubmissionBo> getSubmissions() {
        return this.submissions;
    }

    public void setSubmissions(final List<XhyExpertReviewSubmissionBo> submissions) {
        this.submissions = submissions;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ProcessNodeBoWithSubmission)) return false;
        final ProcessNodeBoWithSubmission other = (ProcessNodeBoWithSubmission) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$submissions = this.getSubmissions();
        final Object other$submissions = other.getSubmissions();
        if (this$submissions == null ? other$submissions != null : !this$submissions.equals(other$submissions)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ProcessNodeBoWithSubmission;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $submissions = this.getSubmissions();
        result = result * PRIME + ($submissions == null ? 43 : $submissions.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ProcessNodeBoWithSubmission(submissions=" + this.getSubmissions() + ")";
    }
}
