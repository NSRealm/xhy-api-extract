package com.info.entity.bo;

import com.info.entity.po.XhyWebFetchRecord;
import org.springframework.stereotype.Component;

/**
 * @author 
 * @since 2025-05-07
 */
@Component
public class XhyWebFetchRecordBo extends XhyWebFetchRecord {
	public XhyWebFetchRecordBo() {
	}

	@Override
	public boolean equals(final Object o) {
		if (o == this) return true;
		if (!(o instanceof XhyWebFetchRecordBo)) return false;
		final XhyWebFetchRecordBo other = (XhyWebFetchRecordBo) o;
		if (!other.canEqual((Object) this)) return false;
		return true;
	}

	protected boolean canEqual(final Object other) {
		return other instanceof XhyWebFetchRecordBo;
	}

	@Override
	public int hashCode() {
		final int result = 1;
		return result;
	}

	@Override
	public String toString() {
		return "XhyWebFetchRecordBo()";
	}
}
