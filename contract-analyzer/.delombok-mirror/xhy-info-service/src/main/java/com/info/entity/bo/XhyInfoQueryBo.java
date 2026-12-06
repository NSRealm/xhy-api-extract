package com.info.entity.bo;

import com.info.entity.po.XhyInfoQuery;
import org.springframework.stereotype.Component;

/**
 * @author 
 * @since 2025-04-09
 */
@Component
public class XhyInfoQueryBo extends XhyInfoQuery {
	public XhyInfoQueryBo() {
	}

	@Override
	public boolean equals(final Object o) {
		if (o == this) return true;
		if (!(o instanceof XhyInfoQueryBo)) return false;
		final XhyInfoQueryBo other = (XhyInfoQueryBo) o;
		if (!other.canEqual((Object) this)) return false;
		return true;
	}

	protected boolean canEqual(final Object other) {
		return other instanceof XhyInfoQueryBo;
	}

	@Override
	public int hashCode() {
		final int result = 1;
		return result;
	}

	@Override
	public String toString() {
		return "XhyInfoQueryBo()";
	}
}
