package com.shy.db.vo;

/**
 * @author zhaoli
 */
public class ActivityResourceMsgVo {
    private Integer resourceId;
    private Long userId;
    /**
     * 资源组名；会议排座场景为行号
     */
    private String tableName;
    /**
     * 资源座位号；会议排座场景为列号
     */
    private String groupNo;
    /**
     * 会议排座：行号（原始值，用于座号换算）
     */
    private Integer rowNum;
    /**
     * 会议排座：物理列号（原始值，用于座号换算）
     */
    private Integer colNum;

    public ActivityResourceMsgVo() {
    }

    public Integer getResourceId() {
        return this.resourceId;
    }

    public Long getUserId() {
        return this.userId;
    }

    /**
     * 资源组名；会议排座场景为行号
     */
    public String getTableName() {
        return this.tableName;
    }

    /**
     * 资源座位号；会议排座场景为列号
     */
    public String getGroupNo() {
        return this.groupNo;
    }

    /**
     * 会议排座：行号（原始值，用于座号换算）
     */
    public Integer getRowNum() {
        return this.rowNum;
    }

    /**
     * 会议排座：物理列号（原始值，用于座号换算）
     */
    public Integer getColNum() {
        return this.colNum;
    }

    public void setResourceId(final Integer resourceId) {
        this.resourceId = resourceId;
    }

    public void setUserId(final Long userId) {
        this.userId = userId;
    }

    /**
     * 资源组名；会议排座场景为行号
     */
    public void setTableName(final String tableName) {
        this.tableName = tableName;
    }

    /**
     * 资源座位号；会议排座场景为列号
     */
    public void setGroupNo(final String groupNo) {
        this.groupNo = groupNo;
    }

    /**
     * 会议排座：行号（原始值，用于座号换算）
     */
    public void setRowNum(final Integer rowNum) {
        this.rowNum = rowNum;
    }

    /**
     * 会议排座：物理列号（原始值，用于座号换算）
     */
    public void setColNum(final Integer colNum) {
        this.colNum = colNum;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ActivityResourceMsgVo)) return false;
        final ActivityResourceMsgVo other = (ActivityResourceMsgVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$resourceId = this.getResourceId();
        final Object other$resourceId = other.getResourceId();
        if (this$resourceId == null ? other$resourceId != null : !this$resourceId.equals(other$resourceId)) return false;
        final Object this$userId = this.getUserId();
        final Object other$userId = other.getUserId();
        if (this$userId == null ? other$userId != null : !this$userId.equals(other$userId)) return false;
        final Object this$rowNum = this.getRowNum();
        final Object other$rowNum = other.getRowNum();
        if (this$rowNum == null ? other$rowNum != null : !this$rowNum.equals(other$rowNum)) return false;
        final Object this$colNum = this.getColNum();
        final Object other$colNum = other.getColNum();
        if (this$colNum == null ? other$colNum != null : !this$colNum.equals(other$colNum)) return false;
        final Object this$tableName = this.getTableName();
        final Object other$tableName = other.getTableName();
        if (this$tableName == null ? other$tableName != null : !this$tableName.equals(other$tableName)) return false;
        final Object this$groupNo = this.getGroupNo();
        final Object other$groupNo = other.getGroupNo();
        if (this$groupNo == null ? other$groupNo != null : !this$groupNo.equals(other$groupNo)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ActivityResourceMsgVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $resourceId = this.getResourceId();
        result = result * PRIME + ($resourceId == null ? 43 : $resourceId.hashCode());
        final Object $userId = this.getUserId();
        result = result * PRIME + ($userId == null ? 43 : $userId.hashCode());
        final Object $rowNum = this.getRowNum();
        result = result * PRIME + ($rowNum == null ? 43 : $rowNum.hashCode());
        final Object $colNum = this.getColNum();
        result = result * PRIME + ($colNum == null ? 43 : $colNum.hashCode());
        final Object $tableName = this.getTableName();
        result = result * PRIME + ($tableName == null ? 43 : $tableName.hashCode());
        final Object $groupNo = this.getGroupNo();
        result = result * PRIME + ($groupNo == null ? 43 : $groupNo.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ActivityResourceMsgVo(resourceId=" + this.getResourceId() + ", userId=" + this.getUserId() + ", tableName=" + this.getTableName() + ", groupNo=" + this.getGroupNo() + ", rowNum=" + this.getRowNum() + ", colNum=" + this.getColNum() + ")";
    }
}
