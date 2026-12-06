package com.shy.open.thirdPlatform.dto;

/**
 * @author lxl
 * @Description 报名填写信息
 * @createTime 2023年01月10日 17:21:00
 */
public class FormInfo {
    private String title;
    private String answer;

    public FormInfo() {
    }

    public String getTitle() {
        return this.title;
    }

    public String getAnswer() {
        return this.answer;
    }

    public void setTitle(final String title) {
        this.title = title;
    }

    public void setAnswer(final String answer) {
        this.answer = answer;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof FormInfo)) return false;
        final FormInfo other = (FormInfo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$title = this.getTitle();
        final Object other$title = other.getTitle();
        if (this$title == null ? other$title != null : !this$title.equals(other$title)) return false;
        final Object this$answer = this.getAnswer();
        final Object other$answer = other.getAnswer();
        if (this$answer == null ? other$answer != null : !this$answer.equals(other$answer)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof FormInfo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $title = this.getTitle();
        result = result * PRIME + ($title == null ? 43 : $title.hashCode());
        final Object $answer = this.getAnswer();
        result = result * PRIME + ($answer == null ? 43 : $answer.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "FormInfo(title=" + this.getTitle() + ", answer=" + this.getAnswer() + ")";
    }
}
