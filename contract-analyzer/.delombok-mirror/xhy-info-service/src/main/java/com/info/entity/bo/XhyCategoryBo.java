package com.info.entity.bo;

import com.info.entity.dto.NavigationItem;
import com.info.entity.po.XhyCategory;
import com.info.enums.CategoryEnum;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Component;
import java.util.ArrayList;
import java.util.List;

/**
 * @author 
 * @since 2025-04-23
 */
@Component
public class XhyCategoryBo extends XhyCategory {
    private static final long serialVersionUID = 1L;
    private List<XhyCategoryBo> list;
    private List<Integer> branchUsable;

    public static void handleCategorySns(List<Integer> categorySns) {
        // 参数合法性检测
        if (categorySns == null || categorySns.isEmpty()) {
            return;
        }
        // 要移除的栏目下标
        List<Integer> toRemove = new ArrayList<>();
        categorySns.forEach(categorySn -> {
            if (categorySn != 0) {
                int categoryLength = String.valueOf(categorySn).length();
                // 栏目位数 不是 2 不是 4 不是 6 则是非法栏目
                if (categoryLength != 2 && categoryLength != 4 && categoryLength != 6) {
                    toRemove.add(categorySn);
                } else if (categoryLength != 2) {
                    int index = categorySns.indexOf(categorySn / 100);
                    if (index != -1) {
                        toRemove.add(categorySns.get(index));
                    }
                }
            }
        });
        categorySns.removeAll(toRemove);
    }

    /**
     * 处理栏目 如果栏目集合中 存在 父级 及其 子级 类似 13 1301 或者 1301 130101 则移除其父级 13 或者 1301
     */
    public NavigationItem genNavigationItem() {
        NavigationItem item = new NavigationItem();
        BeanUtils.copyProperties(this, item);
        return item;
    }

    /**
     * 原始栏目名
     */
    public String getOriginName() {
        return CategoryEnum.getCategoryNameBySn(this.getCategorySn());
    }

    public XhyCategoryBo() {
    }

    public List<XhyCategoryBo> getList() {
        return this.list;
    }

    public List<Integer> getBranchUsable() {
        return this.branchUsable;
    }

    public void setList(final List<XhyCategoryBo> list) {
        this.list = list;
    }

    public void setBranchUsable(final List<Integer> branchUsable) {
        this.branchUsable = branchUsable;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof XhyCategoryBo)) return false;
        final XhyCategoryBo other = (XhyCategoryBo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$list = this.getList();
        final Object other$list = other.getList();
        if (this$list == null ? other$list != null : !this$list.equals(other$list)) return false;
        final Object this$branchUsable = this.getBranchUsable();
        final Object other$branchUsable = other.getBranchUsable();
        if (this$branchUsable == null ? other$branchUsable != null : !this$branchUsable.equals(other$branchUsable)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof XhyCategoryBo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $list = this.getList();
        result = result * PRIME + ($list == null ? 43 : $list.hashCode());
        final Object $branchUsable = this.getBranchUsable();
        result = result * PRIME + ($branchUsable == null ? 43 : $branchUsable.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "XhyCategoryBo(list=" + this.getList() + ", branchUsable=" + this.getBranchUsable() + ")";
    }
}
