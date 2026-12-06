package com.declare.entity.bo;

import org.springframework.stereotype.Component;
import com.declare.entity.po.XhyProjectDeclareRecordCompany;

/**
 * @author
 * @since 2024-02-22
 */
public class XhyProjectDeclareRecordCompanyBo extends XhyProjectDeclareRecordCompany {
	public XhyProjectDeclareRecordCompanyBo() {
	}

	@Override
	public boolean equals(final Object o) {
		if (o == this) return true;
		if (!(o instanceof XhyProjectDeclareRecordCompanyBo)) return false;
		final XhyProjectDeclareRecordCompanyBo other = (XhyProjectDeclareRecordCompanyBo) o;
		if (!other.canEqual((Object) this)) return false;
		return true;
	}

	protected boolean canEqual(final Object other) {
		return other instanceof XhyProjectDeclareRecordCompanyBo;
	}

	@Override
	public int hashCode() {
		final int result = 1;
		return result;
	}

	@Override
	public String toString() {
		return "XhyProjectDeclareRecordCompanyBo()";
	}
}
