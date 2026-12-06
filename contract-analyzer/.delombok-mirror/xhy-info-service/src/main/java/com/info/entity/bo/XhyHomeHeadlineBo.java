package com.info.entity.bo;

import cn.hutool.core.convert.NumberChineseFormatter;
import cn.hutool.core.util.EscapeUtil;
import com.info.entity.po.XhyHomeHeadline;
import com.shy.common.util.DateUtils;
import com.shy.common.util.SequenceUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;
import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * @author 
 * @since 2025-04-23
 */
@Component
public class XhyHomeHeadlineBo extends XhyHomeHeadline {
    public void addHeadline(Integer shId, String linkId, String content, int type, int days) {
        this.setShId(shId);
        this.setLinkId(linkId);
        this.setId(SequenceUtils.getLongSequence());
        this.setExpiredTime(DateUtils.addDay(new Date(), days));
        this.setUpline(1);
        this.setDeleted(0);
        this.setType(type);
        this.setContent(content);
    }

    public void addDonateToHeadline(Integer shId, Integer activityId, String username, String jobName, String money, String note) {
        money = getMoney(money);
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        if (StringUtils.isEmpty(note)) {
            String builder = EscapeUtil.unescape(username) + " " + jobName + sdf.format(new Date()) + "已赞助" + money + "元";
            this.setContent(builder);
        } else {
            String builder = EscapeUtil.unescape(username) + " " + jobName + sdf.format(new Date()) + "已赞助" + note + " 总价值" + money + "元";
            this.setContent(builder);
        }
        this.addHeadline(shId, String.valueOf(activityId), this.getContent(), 3, 7);
    }

    public void addMemberFeeToHeadline(Integer shId, Long memberId, String username, String jobName, String money, Date joinTime) {
        StringBuilder builder = new StringBuilder();
        // 获取金额转为万元
        money = getMoney(money);
        if (money.matches("[1-9]+0{3,}")) {
            money = NumberChineseFormatter.format(Double.parseDouble(money), false);
        }
        Date nowTime = new Date();
        if (null == joinTime || (DateUtils.addYears(joinTime, 1)).before(nowTime)) {
            builder.append(username).append(" ").append(jobName).append("已续缴").append("会费").append(money).append("元");
        } else {
            builder.append(username).append(" ").append(jobName).append("已缴纳").append("会费").append(money).append("元");
        }
        this.addHeadline(shId, String.valueOf(memberId), builder.toString(), 1, 7);
    }

    private String getMoney(String money) {
        BigDecimal fee = new BigDecimal(money);
        if (money.contains(".")) {
            String[] split = money.split("\\.");
            BigDecimal intFee = new BigDecimal(split[0]);
            if (intFee.compareTo(fee) == 0) {
                money = money.substring(0, money.lastIndexOf("."));
            }
        }
        return money;
    }

    public XhyHomeHeadlineBo() {
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof XhyHomeHeadlineBo)) return false;
        final XhyHomeHeadlineBo other = (XhyHomeHeadlineBo) o;
        if (!other.canEqual((Object) this)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof XhyHomeHeadlineBo;
    }

    @Override
    public int hashCode() {
        final int result = 1;
        return result;
    }

    @Override
    public String toString() {
        return "XhyHomeHeadlineBo()";
    }
}
