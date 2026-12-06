package com.info.entity.bo;

import com.info.entity.po.XhyWxMpMaterial;
import org.springframework.stereotype.Component;

/**
 * @author 
 * @since 2025-04-25
 */
@Component
public class XhyWxMpMaterialBo extends XhyWxMpMaterial {
	public XhyWxMpMaterialBo() {
	}

	@Override
	public boolean equals(final Object o) {
		if (o == this) return true;
		if (!(o instanceof XhyWxMpMaterialBo)) return false;
		final XhyWxMpMaterialBo other = (XhyWxMpMaterialBo) o;
		if (!other.canEqual((Object) this)) return false;
		return true;
	}

	protected boolean canEqual(final Object other) {
		return other instanceof XhyWxMpMaterialBo;
	}

	@Override
	public int hashCode() {
		final int result = 1;
		return result;
	}

	@Override
	public String toString() {
		return "XhyWxMpMaterialBo()";
	}
}
