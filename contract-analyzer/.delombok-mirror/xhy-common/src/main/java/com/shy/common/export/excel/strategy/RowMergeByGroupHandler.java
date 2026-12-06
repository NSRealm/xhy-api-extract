package com.shy.common.export.excel.strategy;

import com.alibaba.excel.write.handler.CellWriteHandler;
import com.alibaba.excel.write.handler.context.CellWriteHandlerContext;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.util.CellRangeAddress;

import java.util.List;
import java.util.Objects;

/**
 * 按分组键合并行的单元格合并策略
 *
 * <p>用于场景：一条主记录对应多条明细记录，需要在导出时将主记录相关列纵向合并。</p>
 */
public class RowMergeByGroupHandler implements CellWriteHandler {

    /**
     * 与数据行一一对应的分组键列表（如申报记录ID）
     */
    private final List<?> groupKeys;

    /**
     * 数据起始行索引（0-based），即第一行数据在 Excel 中的行号
     */
    private final int dataStartRowIndex;

    /**
     * 需要进行纵向合并的列索引（0-based）
     */
    private final int[] mergeColumnIndexes;

    /**
     * 是否已执行合并，避免重复执行
     */
    private boolean merged = false;

    public RowMergeByGroupHandler(List<?> groupKeys, int dataStartRowIndex, int... mergeColumnIndexes) {
        this.groupKeys = groupKeys;
        this.dataStartRowIndex = dataStartRowIndex;
        this.mergeColumnIndexes = mergeColumnIndexes;
    }

    @Override
    public void afterCellDispose(CellWriteHandlerContext context) {
        if (merged || groupKeys == null || groupKeys.isEmpty()
                || mergeColumnIndexes == null || mergeColumnIndexes.length == 0) {
            return;
        }
        merged = true;

        Sheet sheet = context.getWriteSheetHolder().getSheet();

        int start = 0;
        while (start < groupKeys.size()) {
            Object key = groupKeys.get(start);
            int end = start;
            // 查找同一 groupKey 的连续区间 [start, end]
            while (end + 1 < groupKeys.size() && Objects.equals(key, groupKeys.get(end + 1))) {
                end++;
            }

            if (end > start) {
                int firstRow = dataStartRowIndex + start;
                int lastRow = dataStartRowIndex + end;
                for (int colIndex : mergeColumnIndexes) {
                    sheet.addMergedRegion(new CellRangeAddress(firstRow, lastRow, colIndex, colIndex));
                }
            }

            start = end + 1;
        }
    }
}
