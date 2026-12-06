package com.shy.db.vo;

import com.shy.db.entity.ZpMemberFollowUp;
import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.util.List;

/**
 * 跟进记录响应vo
 * @author ：ZhaoYuhao
 * @date   ：2025/3/14 10:22
 */
@Schema(description = "跟进记录响应vo")
public class MemberFollowRespVo implements Serializable {
    @Schema(description = "跟进记录集合")
    private List<ZpMemberFollowUp> list;
    @Schema(description = "查询总数量")
    private Integer total;
    @Schema(description = "用户名称，使用userId为条件查询时有值")
    private String userName;
    @Schema(description = "单位名称，使用companyId为条件查询时有值")
    private String companyName;

    public MemberFollowRespVo() {
    }

    public List<ZpMemberFollowUp> getList() {
        return this.list;
    }

    public Integer getTotal() {
        return this.total;
    }

    public String getUserName() {
        return this.userName;
    }

    public String getCompanyName() {
        return this.companyName;
    }

    public void setList(final List<ZpMemberFollowUp> list) {
        this.list = list;
    }

    public void setTotal(final Integer total) {
        this.total = total;
    }

    public void setUserName(final String userName) {
        this.userName = userName;
    }

    public void setCompanyName(final String companyName) {
        this.companyName = companyName;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof MemberFollowRespVo)) return false;
        final MemberFollowRespVo other = (MemberFollowRespVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$total = this.getTotal();
        final Object other$total = other.getTotal();
        if (this$total == null ? other$total != null : !this$total.equals(other$total)) return false;
        final Object this$list = this.getList();
        final Object other$list = other.getList();
        if (this$list == null ? other$list != null : !this$list.equals(other$list)) return false;
        final Object this$userName = this.getUserName();
        final Object other$userName = other.getUserName();
        if (this$userName == null ? other$userName != null : !this$userName.equals(other$userName)) return false;
        final Object this$companyName = this.getCompanyName();
        final Object other$companyName = other.getCompanyName();
        if (this$companyName == null ? other$companyName != null : !this$companyName.equals(other$companyName)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof MemberFollowRespVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $total = this.getTotal();
        result = result * PRIME + ($total == null ? 43 : $total.hashCode());
        final Object $list = this.getList();
        result = result * PRIME + ($list == null ? 43 : $list.hashCode());
        final Object $userName = this.getUserName();
        result = result * PRIME + ($userName == null ? 43 : $userName.hashCode());
        final Object $companyName = this.getCompanyName();
        result = result * PRIME + ($companyName == null ? 43 : $companyName.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "MemberFollowRespVo(list=" + this.getList() + ", total=" + this.getTotal() + ", userName=" + this.getUserName() + ", companyName=" + this.getCompanyName() + ")";
    }
}
