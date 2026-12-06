package com.info.entity.bo;

import com.info.entity.po.XhyInfoFieldOptions;
import org.springframework.stereotype.Component;

/**
 * @author 
 * @since 2025-04-09
 */
@Component
public class XhyInfoFieldOptionsBo extends XhyInfoFieldOptions {
	public XhyInfoFieldOptionsBo() {
	}

	@Override
	public boolean equals(final Object o) {
		if (o == this) return true;
		if (!(o instanceof XhyInfoFieldOptionsBo)) return false;
		final XhyInfoFieldOptionsBo other = (XhyInfoFieldOptionsBo) o;
		if (!other.canEqual((Object) this)) return false;
		return true;
	}

	protected boolean canEqual(final Object other) {
		return other instanceof XhyInfoFieldOptionsBo;
	}

	@Override
	public int hashCode() {
		final int result = 1;
		return result;
	}

	@Override
	public String toString() {
		return "XhyInfoFieldOptionsBo()";
	}
}
