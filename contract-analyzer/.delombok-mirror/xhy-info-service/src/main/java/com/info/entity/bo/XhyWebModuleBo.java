package com.info.entity.bo;

import com.info.entity.po.XhyWebModule;
import org.springframework.stereotype.Component;

/**
 * @author 
 * @since 2025-05-07
 */
@Component
public class XhyWebModuleBo extends XhyWebModule {
	public XhyWebModuleBo() {
	}

	@Override
	public boolean equals(final Object o) {
		if (o == this) return true;
		if (!(o instanceof XhyWebModuleBo)) return false;
		final XhyWebModuleBo other = (XhyWebModuleBo) o;
		if (!other.canEqual((Object) this)) return false;
		return true;
	}

	protected boolean canEqual(final Object other) {
		return other instanceof XhyWebModuleBo;
	}

	@Override
	public int hashCode() {
		final int result = 1;
		return result;
	}

	@Override
	public String toString() {
		return "XhyWebModuleBo()";
	}
}
