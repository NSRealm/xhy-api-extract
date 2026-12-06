package com.declare.entity.bo;

import org.springframework.stereotype.Component;
import com.declare.entity.po.XhyProjectExpertCategoryScoreRecord;

/**
 * @author 
 * @since 2026-06-08
 */
@Component
public class XhyProjectExpertCategoryScoreRecordBo extends XhyProjectExpertCategoryScoreRecord {
	public XhyProjectExpertCategoryScoreRecordBo() {
	}

	@Override
	public boolean equals(final Object o) {
		if (o == this) return true;
		if (!(o instanceof XhyProjectExpertCategoryScoreRecordBo)) return false;
		final XhyProjectExpertCategoryScoreRecordBo other = (XhyProjectExpertCategoryScoreRecordBo) o;
		if (!other.canEqual((Object) this)) return false;
		return true;
	}

	protected boolean canEqual(final Object other) {
		return other instanceof XhyProjectExpertCategoryScoreRecordBo;
	}

	@Override
	public int hashCode() {
		final int result = 1;
		return result;
	}

	@Override
	public String toString() {
		return "XhyProjectExpertCategoryScoreRecordBo()";
	}
}
