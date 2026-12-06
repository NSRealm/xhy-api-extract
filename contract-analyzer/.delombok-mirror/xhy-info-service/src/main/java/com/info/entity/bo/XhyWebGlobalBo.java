package com.info.entity.bo;

import com.info.entity.po.XhyWebGlobal;
import org.springframework.stereotype.Component;

/**
 * @author 
 * @since 2025-05-07
 */
@Component
public class XhyWebGlobalBo extends XhyWebGlobal {
	public XhyWebGlobalBo() {
	}

	@Override
	public boolean equals(final Object o) {
		if (o == this) return true;
		if (!(o instanceof XhyWebGlobalBo)) return false;
		final XhyWebGlobalBo other = (XhyWebGlobalBo) o;
		if (!other.canEqual((Object) this)) return false;
		return true;
	}

	protected boolean canEqual(final Object other) {
		return other instanceof XhyWebGlobalBo;
	}

	@Override
	public int hashCode() {
		final int result = 1;
		return result;
	}

	@Override
	public String toString() {
		return "XhyWebGlobalBo()";
	}
}
