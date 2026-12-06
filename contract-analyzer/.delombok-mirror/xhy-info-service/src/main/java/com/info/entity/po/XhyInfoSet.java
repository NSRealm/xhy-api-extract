package com.info.entity.po;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import com.shy.common.mybatis.typeHandler.StringMapTypeHandler;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.Date;
import java.util.Map;

/**
 * <p>
 * 信息查询数据集
 * </p>
 *
 * @author 
 * @since 2025-04-09
 */
@TableName(value = "xhy_info_set", autoResultMap = true)
public class XhyInfoSet implements Serializable {
    private static final long serialVersionUID = 1L;
    private Long id;
    private Integer shId;
    /**
     * 信息查询id
     */
    private Integer infoId;
    /**
     * 信息数据
     */
    @TableField(typeHandler = StringMapTypeHandler.class)
    @NotNull(message = "infoResult can\'t be null!")
    private Map<String, String> infoResult;
    private Date createTime;
    private Date updateTime;
    @TableLogic
    private Boolean deleted;
    /**
     * 是否已经同步到es
     */
    private Boolean syncEs;

    public Long getId() {
        return this.id;
    }

    public Integer getShId() {
        return this.shId;
    }

    /**
     * 信息查询id
     */
    public Integer getInfoId() {
        return this.infoId;
    }

    /**
     * 信息数据
     */
    public Map<String, String> getInfoResult() {
        return this.infoResult;
    }

    public Date getCreateTime() {
        return this.createTime;
    }

    public Date getUpdateTime() {
        return this.updateTime;
    }

    public Boolean getDeleted() {
        return this.deleted;
    }

    /**
     * 是否已经同步到es
     */
    public Boolean getSyncEs() {
        return this.syncEs;
    }

    public void setId(final Long id) {
        this.id = id;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    /**
     * 信息查询id
     */
    public void setInfoId(final Integer infoId) {
        this.infoId = infoId;
    }

    /**
     * 信息数据
     */
    public void setInfoResult(final Map<String, String> infoResult) {
        this.infoResult = infoResult;
    }

    public void setCreateTime(final Date createTime) {
        this.createTime = createTime;
    }

    public void setUpdateTime(final Date updateTime) {
        this.updateTime = updateTime;
    }

    public void setDeleted(final Boolean deleted) {
        this.deleted = deleted;
    }

    /**
     * 是否已经同步到es
     */
    public void setSyncEs(final Boolean syncEs) {
        this.syncEs = syncEs;
    }
}
