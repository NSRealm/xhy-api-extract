package com.shy.common.bo;

import org.jetbrains.annotations.NotNull;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * @author lxl
 * @Description 数据统计区间
 * @createTime 2024年10月30日 11:00:00
 */
public class StatRange implements Comparable<StatRange> {
    private Integer lowerBound;
    private Integer upperBound;

    public String getRangeName(String unit) {
        if (lowerBound == 0) {
            return upperBound + unit;
        }
        if (upperBound == Integer.MAX_VALUE) {
            return lowerBound + unit + "以上";
        }
        return lowerBound + unit + "~" + upperBound + unit;
    }

    public boolean isInRange(Integer value) {
        return lowerBound <= value && value < upperBound;
    }

    @Override
    public int compareTo(@NotNull StatRange other) {
        return Integer.compare(lowerBound, other.lowerBound);
    }

    public static List<StatRange> memberAgeRanges() {
        return Stream.of(new StatRange(0, 1), new StatRange(1, 3), new StatRange(3, 5), new StatRange(5, 10), new StatRange(10, Integer.MAX_VALUE)).collect(Collectors.toList());
    }

    public static List<StatRange> userAgeRanges() {
        return Stream.of(new StatRange(1, 30), new StatRange(30, 45), new StatRange(45, 60), new StatRange(60, Integer.MAX_VALUE)).collect(Collectors.toList());
    }

    public Integer getLowerBound() {
        return this.lowerBound;
    }

    public Integer getUpperBound() {
        return this.upperBound;
    }

    public void setLowerBound(final Integer lowerBound) {
        this.lowerBound = lowerBound;
    }

    public void setUpperBound(final Integer upperBound) {
        this.upperBound = upperBound;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof StatRange)) return false;
        final StatRange other = (StatRange) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$lowerBound = this.getLowerBound();
        final Object other$lowerBound = other.getLowerBound();
        if (this$lowerBound == null ? other$lowerBound != null : !this$lowerBound.equals(other$lowerBound)) return false;
        final Object this$upperBound = this.getUpperBound();
        final Object other$upperBound = other.getUpperBound();
        if (this$upperBound == null ? other$upperBound != null : !this$upperBound.equals(other$upperBound)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof StatRange;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $lowerBound = this.getLowerBound();
        result = result * PRIME + ($lowerBound == null ? 43 : $lowerBound.hashCode());
        final Object $upperBound = this.getUpperBound();
        result = result * PRIME + ($upperBound == null ? 43 : $upperBound.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "StatRange(lowerBound=" + this.getLowerBound() + ", upperBound=" + this.getUpperBound() + ")";
    }

    public StatRange(final Integer lowerBound, final Integer upperBound) {
        this.lowerBound = lowerBound;
        this.upperBound = upperBound;
    }
}
