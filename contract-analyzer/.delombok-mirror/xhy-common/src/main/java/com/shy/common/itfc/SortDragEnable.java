package com.shy.common.itfc;

import cn.hutool.core.exceptions.ValidateException;
import org.springframework.context.annotation.Bean;

import java.util.Comparator;
import java.util.List;

/**
 * 可拖拽排序共用接口
 *
 * @author lxl
 * @Description
 * @createTime 2024年05月24日 11:30:00
 */
public interface SortDragEnable {

    /**
     * 调整列表中元素的排序号，以实现拖拽后的重新排序。
     *
     * @param list      所有可被拖拽排序的元素列表。
     * @param sortOrder 拖拽后元素的目标排序位置。
     * @param id        被拖拽元素的唯一标识符。
     * @throws ValidateException 如果排序号不合法或尝试处理不存在的元素时抛出。
     */
    default <N extends Number, T extends HasSort<N>> void arrangeSort(List<T> list, Integer sortOrder, N id) {
        // 检查排序号是否超出列表范围
        if (sortOrder > list.size() || sortOrder <= 0) {
            sortOrder = 1;
        }
        if (list.size() > 500) {
            throw new ValidateException("数据量过大，暂不支持！");
        }
        // 在列表中找到被拖拽的元素
        T self = null;
        for (T t : list) {
            if (t.getId().equals(id)) {
                self = t;
                break;
            }
        }

        // 从列表中移除被拖拽的元素，准备重新设置其排序号
        list.removeIf(e -> e.getId().equals(id));
        if (self == null) {
            throw new ValidateException("未找到被拖拽的元素！");
        }

        // 重新为列表中剩余的元素设置排序号，跳过目标排序位置
        int sort = 1;
        for (T t : list) {
            if (sortOrder == sort) {
                sort++;
            }
            t.setSortOrder(sort++);
        }

        // 更新被拖拽元素的排序号，并将其重新加入到列表中
        self.setId(id);
        self.setSortOrder(sortOrder);
        list.add(self);
    }

}
