package com.declare.entity.bo;

import org.springframework.stereotype.Component;
import com.declare.entity.po.XhyProjectNodeVote;

/**
 * @author 
 * @since 2026-07-20
 */
@Component
public class XhyProjectNodeVoteBo extends XhyProjectNodeVote {
	public XhyProjectNodeVoteBo() {
	}

	@Override
	public boolean equals(final Object o) {
		if (o == this) return true;
		if (!(o instanceof XhyProjectNodeVoteBo)) return false;
		final XhyProjectNodeVoteBo other = (XhyProjectNodeVoteBo) o;
		if (!other.canEqual((Object) this)) return false;
		return true;
	}

	protected boolean canEqual(final Object other) {
		return other instanceof XhyProjectNodeVoteBo;
	}

	@Override
	public int hashCode() {
		final int result = 1;
		return result;
	}

	@Override
	public String toString() {
		return "XhyProjectNodeVoteBo()";
	}
}
