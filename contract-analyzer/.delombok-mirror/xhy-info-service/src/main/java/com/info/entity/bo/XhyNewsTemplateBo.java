package com.info.entity.bo;

import com.info.entity.po.XhyNewsTemplate;
import org.springframework.stereotype.Component;

/**
 * @author 
 * @since 2025-05-09
 */
@Component
public class XhyNewsTemplateBo extends XhyNewsTemplate {
	public XhyNewsTemplateBo() {
	}

	@Override
	public boolean equals(final Object o) {
		if (o == this) return true;
		if (!(o instanceof XhyNewsTemplateBo)) return false;
		final XhyNewsTemplateBo other = (XhyNewsTemplateBo) o;
		if (!other.canEqual((Object) this)) return false;
		return true;
	}

	protected boolean canEqual(final Object other) {
		return other instanceof XhyNewsTemplateBo;
	}

	@Override
	public int hashCode() {
		final int result = 1;
		return result;
	}

	@Override
	public String toString() {
		return "XhyNewsTemplateBo()";
	}
}
