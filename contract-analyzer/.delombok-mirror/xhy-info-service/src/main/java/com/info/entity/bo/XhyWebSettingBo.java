package com.info.entity.bo;

import com.info.entity.po.XhyWebSetting;
import org.springframework.stereotype.Component;

/**
 * @author 
 * @since 2025-05-07
 */
@Component
public class XhyWebSettingBo extends XhyWebSetting {
	public XhyWebSettingBo() {
	}

	@Override
	public boolean equals(final Object o) {
		if (o == this) return true;
		if (!(o instanceof XhyWebSettingBo)) return false;
		final XhyWebSettingBo other = (XhyWebSettingBo) o;
		if (!other.canEqual((Object) this)) return false;
		return true;
	}

	protected boolean canEqual(final Object other) {
		return other instanceof XhyWebSettingBo;
	}

	@Override
	public int hashCode() {
		final int result = 1;
		return result;
	}

	@Override
	public String toString() {
		return "XhyWebSettingBo()";
	}
}
