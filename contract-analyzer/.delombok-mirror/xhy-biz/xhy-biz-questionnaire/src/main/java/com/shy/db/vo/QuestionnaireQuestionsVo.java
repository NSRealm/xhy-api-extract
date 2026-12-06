package com.shy.db.vo;

import com.shy.db.entity.TkQuestionnaireQuestions;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

@Schema(description = "修改投票次数请求体")
public class QuestionnaireQuestionsVo {

	@Schema(description = "商会ID", requiredMode = Schema.RequiredMode.REQUIRED)
	private Integer shId;

	@Schema(description = "问卷ID", requiredMode = Schema.RequiredMode.REQUIRED)
	private Integer questionnaireId;

	@Schema(description = "投票次数限制")
	private Integer voteCount;

	@Schema(description = "题目列表（可选）")
	private List<TkQuestionnaireQuestions> questions;

	public Integer getShId() {
		return shId;
	}

	public void setShId(Integer shId) {
		this.shId = shId;
	}

	public Integer getQuestionnaireId() {
		return questionnaireId;
	}

	public void setQuestionnaireId(Integer questionnaireId) {
		this.questionnaireId = questionnaireId;
	}

	public Integer getVoteCount() {
		return voteCount;
	}

	public void setVoteCount(Integer voteCount) {
		this.voteCount = voteCount;
	}

	public List<TkQuestionnaireQuestions> getQuestions() {
		return questions;
	}

	public void setQuestions(List<TkQuestionnaireQuestions> questions) {
		this.questions = questions;
	}
}
