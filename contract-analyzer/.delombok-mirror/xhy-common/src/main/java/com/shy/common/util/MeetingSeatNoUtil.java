package com.shy.common.util;

import java.util.ArrayList;
import java.util.List;

/**
 * 会议排座座号计算：物理列号与展示座号互转。
 */
public final class MeetingSeatNoUtil {

    /** 从左到右 */
    public static final int COL_ORDER_LEFT_TO_RIGHT = 1;
    /** 左单右双 */
    public static final int COL_ORDER_LEFT_ODD_RIGHT_EVEN = 2;
    /** 左双右单 */
    public static final int COL_ORDER_LEFT_EVEN_RIGHT_ODD = 3;

    private MeetingSeatNoUtil() {
    }

    public static int normalizeColOrderType(Integer colOrderType) {
        if (colOrderType == null || colOrderType < COL_ORDER_LEFT_TO_RIGHT || colOrderType > COL_ORDER_LEFT_EVEN_RIGHT_ODD) {
            return COL_ORDER_LEFT_TO_RIGHT;
        }
        return colOrderType;
    }

    /**
     * 物理列号 → 展示座号
     */
    public static int calcSeatNo(int col, int totalCol, Integer colOrderType) {
        int orderType = normalizeColOrderType(colOrderType);
        if (orderType == COL_ORDER_LEFT_TO_RIGHT) {
            return col;
        }
        boolean leftOdd = orderType == COL_ORDER_LEFT_ODD_RIGHT_EVEN;
        if (totalCol % 2 == 0) {
            int leftHalfEnd = totalCol / 2;
            if (col <= leftHalfEnd) {
                int distance = leftHalfEnd - col + 1;
                return leftOdd ? (2 * distance - 1) : (2 * distance);
            }
            int distance = col - leftHalfEnd;
            return leftOdd ? (2 * distance) : (2 * distance - 1);
        }
        int centerCol = (totalCol + 1) / 2;
        if (col == centerCol) {
            return 1;
        }
        if (col < centerCol) {
            int distance = centerCol - col;
            return leftOdd ? (2 * distance + 1) : (2 * distance);
        }
        int distance = col - centerCol;
        return leftOdd ? (2 * distance) : (2 * distance + 1);
    }

    /**
     * 展示座号 → 物理列号
     */
    public static int calcColFromSeatNo(int seatNo, int totalCol, Integer colOrderType) {
        int orderType = normalizeColOrderType(colOrderType);
        if (orderType == COL_ORDER_LEFT_TO_RIGHT) {
            return seatNo;
        }
        for (int col = 1; col <= totalCol; col++) {
            if (calcSeatNo(col, totalCol, orderType) == seatNo) {
                return col;
            }
        }
        throw new IllegalArgumentException("seatNo out of range: " + seatNo + ", totalCol=" + totalCol);
    }

    public static String formatSeatLabel(int row, int col, int totalCol, Integer colOrderType) {
        return row + "排" + calcSeatNo(col, totalCol, colOrderType) + "号";
    }

    public static String formatSeatNoLabel(int col, int totalCol, Integer colOrderType) {
        return calcSeatNo(col, totalCol, colOrderType) + "号";
    }

    /**
     * 从起始物理行列起，按座号顺序生成后续全部座位坐标（含起始位）。
     * 算法对齐 Console meetingSeat.getSeatSequenceFromSelected。
     */
    public static List<int[]> buildSeatPositionSequence(int startRow, int startCol, int rowNum, int colNum,
                                                        Integer colOrderType) {
        List<int[]> seats = new ArrayList<>();
        if (startRow < 1 || startCol < 1 || rowNum < 1 || colNum < 1) {
            return seats;
        }
        int orderType = normalizeColOrderType(colOrderType);
        if (orderType == COL_ORDER_LEFT_TO_RIGHT) {
            for (int row = startRow; row <= rowNum; row++) {
                int fromCol = row == startRow ? startCol : 1;
                for (int col = fromCol; col <= colNum; col++) {
                    seats.add(new int[]{row, col});
                }
            }
            return seats;
        }
        int startDisplayNo = calcSeatNo(startCol, colNum, orderType);
        for (int row = startRow; row <= rowNum; row++) {
            int minNo = row == startRow ? startDisplayNo : 1;
            for (int displayNo = minNo; displayNo <= colNum; displayNo++) {
                int col = calcColFromSeatNo(displayNo, colNum, orderType);
                seats.add(new int[]{row, col});
            }
        }
        return seats;
    }

    /**
     * 返回序列中指定坐标之后的下一个坐标；无下一格时返回 null。
     */
    public static int[] nextSeatPositionInSequence(int row, int col, int rowNum, int colNum, Integer colOrderType) {
        List<int[]> sequence = buildSeatPositionSequence(1, 1, rowNum, colNum, colOrderType);
        for (int i = 0; i < sequence.size(); i++) {
            int[] pos = sequence.get(i);
            if (pos[0] == row && pos[1] == col) {
                if (i + 1 < sequence.size()) {
                    return sequence.get(i + 1);
                }
                return null;
            }
        }
        return null;
    }
}
