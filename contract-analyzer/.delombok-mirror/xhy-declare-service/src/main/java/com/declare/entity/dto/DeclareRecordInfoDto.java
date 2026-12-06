package com.declare.entity.dto;

import com.declare.entity.bo.XhyProjectDeclarationBo;
import com.declare.entity.bo.XhyProjectDeclareRecordBo;
import java.io.Serializable;

/**
 * 项目申报记录详情dto
 * @author ：ZhaoYuhao
 * @date   ：2025/10/14 17:25
 */
public class DeclareRecordInfoDto implements Serializable {
    /**
     * 项目申报记录
     */
    XhyProjectDeclareRecordBo record;
    /**
     * 项目申报配置信息
     */
    XhyProjectDeclarationBo declaration;

    public DeclareRecordInfoDto() {
    }

    /**
     * 项目申报记录
     */
    public XhyProjectDeclareRecordBo getRecord() {
        return this.record;
    }

    /**
     * 项目申报配置信息
     */
    public XhyProjectDeclarationBo getDeclaration() {
        return this.declaration;
    }

    /**
     * 项目申报记录
     */
    public void setRecord(final XhyProjectDeclareRecordBo record) {
        this.record = record;
    }

    /**
     * 项目申报配置信息
     */
    public void setDeclaration(final XhyProjectDeclarationBo declaration) {
        this.declaration = declaration;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof DeclareRecordInfoDto)) return false;
        final DeclareRecordInfoDto other = (DeclareRecordInfoDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$record = this.getRecord();
        final Object other$record = other.getRecord();
        if (this$record == null ? other$record != null : !this$record.equals(other$record)) return false;
        final Object this$declaration = this.getDeclaration();
        final Object other$declaration = other.getDeclaration();
        if (this$declaration == null ? other$declaration != null : !this$declaration.equals(other$declaration)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof DeclareRecordInfoDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $record = this.getRecord();
        result = result * PRIME + ($record == null ? 43 : $record.hashCode());
        final Object $declaration = this.getDeclaration();
        result = result * PRIME + ($declaration == null ? 43 : $declaration.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "DeclareRecordInfoDto(record=" + this.getRecord() + ", declaration=" + this.getDeclaration() + ")";
    }
}
