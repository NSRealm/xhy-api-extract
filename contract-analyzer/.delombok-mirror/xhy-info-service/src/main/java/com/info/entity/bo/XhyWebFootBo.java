package com.info.entity.bo;

import com.info.entity.po.XhyWebFoot;
import org.springframework.stereotype.Component;

/**
 * @author 
 * @since 2025-05-07
 */
@Component
public class XhyWebFootBo extends XhyWebFoot {
	public XhyWebFootBo() {
	}

	@Override
	public boolean equals(final Object o) {
		if (o == this) return true;
		if (!(o instanceof XhyWebFootBo)) return false;
		final XhyWebFootBo other = (XhyWebFootBo) o;
		if (!other.canEqual((Object) this)) return false;
		return true;
	}

	protected boolean canEqual(final Object other) {
		return other instanceof XhyWebFootBo;
	}

	@Override
	public int hashCode() {
		final int result = 1;
		return result;
	}

	@Override
	public String toString() {
		return "XhyWebFootBo()";
	}
}
