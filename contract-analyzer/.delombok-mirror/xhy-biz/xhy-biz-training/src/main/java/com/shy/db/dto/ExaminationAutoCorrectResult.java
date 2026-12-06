package com.shy.db.dto;

import com.shy.db.bo.AnswerItemBo;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * @author lxl
 * @date 2022/4/18
 * @desc
 */
public class ExaminationAutoCorrectResult {
    /**
     * 是否有输入题
     */
    private boolean hasInput;
    /**
     * 总得分
     */
    private double score;

    public ExaminationAutoCorrectResult() {
    }

    /**
     * 是否有输入题
     */
    public boolean isHasInput() {
        return this.hasInput;
    }

    /**
     * 总得分
     */
    public double getScore() {
        return this.score;
    }

    /**
     * 是否有输入题
     */
    public void setHasInput(final boolean hasInput) {
        this.hasInput = hasInput;
    }

    /**
     * 总得分
     */
    public void setScore(final double score) {
        this.score = score;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ExaminationAutoCorrectResult)) return false;
        final ExaminationAutoCorrectResult other = (ExaminationAutoCorrectResult) o;
        if (!other.canEqual((Object) this)) return false;
        if (this.isHasInput() != other.isHasInput()) return false;
        if (Double.compare(this.getScore(), other.getScore()) != 0) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ExaminationAutoCorrectResult;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        result = result * PRIME + (this.isHasInput() ? 79 : 97);
        final long $score = Double.doubleToLongBits(this.getScore());
        result = result * PRIME + (int) ($score >>> 32 ^ $score);
        return result;
    }

    @Override
    public String toString() {
        return "ExaminationAutoCorrectResult(hasInput=" + this.isHasInput() + ", score=" + this.getScore() + ")";
    }
}
