package com.shy.db.vo;

import javax.validation.constraints.NotNull;
import java.util.List;

public class ExpertApplyAnswerVo {
    @NotNull(message = "shId 不能为空！")
    private Integer shId;
    @NotNull(message = "userId 不能为空！")
    private Long userId;
    @NotNull
    private List<ApplyAnswerItem> answers;


    public static class ApplyAnswerItem {
        private String extendId;
        private String userField;
        private String answer;

        public ApplyAnswerItem() {
        }

        public String getExtendId() {
            return this.extendId;
        }

        public String getUserField() {
            return this.userField;
        }

        public String getAnswer() {
            return this.answer;
        }

        public void setExtendId(final String extendId) {
            this.extendId = extendId;
        }

        public void setUserField(final String userField) {
            this.userField = userField;
        }

        public void setAnswer(final String answer) {
            this.answer = answer;
        }

        @Override
        public boolean equals(final Object o) {
            if (o == this) return true;
            if (!(o instanceof ExpertApplyAnswerVo.ApplyAnswerItem)) return false;
            final ExpertApplyAnswerVo.ApplyAnswerItem other = (ExpertApplyAnswerVo.ApplyAnswerItem) o;
            if (!other.canEqual((Object) this)) return false;
            final Object this$extendId = this.getExtendId();
            final Object other$extendId = other.getExtendId();
            if (this$extendId == null ? other$extendId != null : !this$extendId.equals(other$extendId)) return false;
            final Object this$userField = this.getUserField();
            final Object other$userField = other.getUserField();
            if (this$userField == null ? other$userField != null : !this$userField.equals(other$userField)) return false;
            final Object this$answer = this.getAnswer();
            final Object other$answer = other.getAnswer();
            if (this$answer == null ? other$answer != null : !this$answer.equals(other$answer)) return false;
            return true;
        }

        protected boolean canEqual(final Object other) {
            return other instanceof ExpertApplyAnswerVo.ApplyAnswerItem;
        }

        @Override
        public int hashCode() {
            final int PRIME = 59;
            int result = 1;
            final Object $extendId = this.getExtendId();
            result = result * PRIME + ($extendId == null ? 43 : $extendId.hashCode());
            final Object $userField = this.getUserField();
            result = result * PRIME + ($userField == null ? 43 : $userField.hashCode());
            final Object $answer = this.getAnswer();
            result = result * PRIME + ($answer == null ? 43 : $answer.hashCode());
            return result;
        }

        @Override
        public String toString() {
            return "ExpertApplyAnswerVo.ApplyAnswerItem(extendId=" + this.getExtendId() + ", userField=" + this.getUserField() + ", answer=" + this.getAnswer() + ")";
        }
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setUserId(final Long userId) {
        this.userId = userId;
    }

    public void setAnswers(final List<ApplyAnswerItem> answers) {
        this.answers = answers;
    }

    public Integer getShId() {
        return this.shId;
    }

    public Long getUserId() {
        return this.userId;
    }

    public List<ApplyAnswerItem> getAnswers() {
        return this.answers;
    }
}
