package com.declare.entity.bo;

import org.springframework.stereotype.Component;
import com.declare.entity.po.XhyProjectProcessForm;

/**
 * @author
 * @since 2025-09-22
 */
public class XhyProjectProcessFormBo extends XhyProjectProcessForm {
	public XhyProjectProcessFormBo() {
	}

	@Override
	public boolean equals(final Object o) {
		if (o == this) return true;
		if (!(o instanceof XhyProjectProcessFormBo)) return false;
		final XhyProjectProcessFormBo other = (XhyProjectProcessFormBo) o;
		if (!other.canEqual((Object) this)) return false;
		return true;
	}

	protected boolean canEqual(final Object other) {
		return other instanceof XhyProjectProcessFormBo;
	}

	@Override
	public int hashCode() {
		final int result = 1;
		return result;
	}

	@Override
	public String toString() {
		return "XhyProjectProcessFormBo()";
	}
}
