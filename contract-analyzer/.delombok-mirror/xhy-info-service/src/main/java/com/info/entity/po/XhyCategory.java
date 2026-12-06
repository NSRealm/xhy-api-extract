package com.info.entity.po;

import com.baomidou.mybatisplus.annotation.*;
import com.shy.common.itfc.HasSort;
import java.io.Serializable;
import java.util.Date;

/**
 * <p>
 * 
 * </p>
 *
 * @author 
 * @since 2025-04-23
 */
@TableName("xhy_category")
public class XhyCategory implements Serializable, HasSort<Integer> {
    private static final long serialVersionUID = 1L;
    /**
     * 主键
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;
    /**
     * 商会id
     */
    private Integer shId;
    /**
     * 类别名字
     */
    private String categoryName;
    /**
     * 类别序号
     */
    private Integer categorySn;
    /**
     * 父级类别序号
     */
    private Integer parentSn;
    /**
     * 排序号（上移下移）
     */
    private Integer orderSort;
    /**
     * 是否为扩展的新类别，1-是扩展的，0-默认的
     */
    private Integer isExtend;
    /**
     * 1-上线，0-下线
     */
    @TableField("`online`")
    private Integer online;
    /**
     * 网站横幅图片
     */
    private String bannerImg;
    /**
     * 栏目配图
     */
    private String categoryImg;
    /**
     * 0单篇文章 1内容目录 2目录栏目
     */
    private Integer isList;
    private Integer branchId;
    /**
     * 文章列表展现形式，仅当is_list=1生效  1图文列表 2格子列表
     */
    private Integer showType;
    /**
     * 文章列表样式 / 1默认  / 2栅格列表 / 3纯文字列表  / 4图文列表 默认1
     */
    private Integer listStyle;
    /**
     * 列表标题配置 1-表示标题居左显示，0-表示标题居中显示
     */
    private Integer titleStyle;
    /**
     * 时间显示配置 1-表示显示时间，0-隐藏时间
     */
    private Boolean showTime;
    /**
     * 栏目类型 1小程序官网栏目  2在线课堂栏目
     */
    private Integer type;
    /**
     * 发布终端：1官网、2小程序、3所有，跟article表的visible意义相同
     */
    private Integer publishTerm;
    /**
     * 分支机构可用
     */
    private Boolean branchShow;
    private Date createTime;
    private Date updateTime;
    /**
     * 是否软删除1-表示删除，0-不删除
     */
    @TableLogic
    private Boolean deleted;

    @Override
    public Integer getSortOrder() {
        return orderSort == null ? 0 : orderSort;
    }

    @Override
    public void setSortOrder(Integer sortOrder) {
        this.setOrderSort(sortOrder);
    }

    /**
     * 主键
     */
    public Integer getId() {
        return this.id;
    }

    /**
     * 商会id
     */
    public Integer getShId() {
        return this.shId;
    }

    /**
     * 类别名字
     */
    public String getCategoryName() {
        return this.categoryName;
    }

    /**
     * 类别序号
     */
    public Integer getCategorySn() {
        return this.categorySn;
    }

    /**
     * 父级类别序号
     */
    public Integer getParentSn() {
        return this.parentSn;
    }

    /**
     * 排序号（上移下移）
     */
    public Integer getOrderSort() {
        return this.orderSort;
    }

    /**
     * 是否为扩展的新类别，1-是扩展的，0-默认的
     */
    public Integer getIsExtend() {
        return this.isExtend;
    }

    /**
     * 1-上线，0-下线
     */
    public Integer getOnline() {
        return this.online;
    }

    /**
     * 网站横幅图片
     */
    public String getBannerImg() {
        return this.bannerImg;
    }

    /**
     * 栏目配图
     */
    public String getCategoryImg() {
        return this.categoryImg;
    }

    /**
     * 0单篇文章 1内容目录 2目录栏目
     */
    public Integer getIsList() {
        return this.isList;
    }

    public Integer getBranchId() {
        return this.branchId;
    }

    /**
     * 文章列表展现形式，仅当is_list=1生效  1图文列表 2格子列表
     */
    public Integer getShowType() {
        return this.showType;
    }

    /**
     * 文章列表样式 / 1默认  / 2栅格列表 / 3纯文字列表  / 4图文列表 默认1
     */
    public Integer getListStyle() {
        return this.listStyle;
    }

    /**
     * 列表标题配置 1-表示标题居左显示，0-表示标题居中显示
     */
    public Integer getTitleStyle() {
        return this.titleStyle;
    }

    /**
     * 时间显示配置 1-表示显示时间，0-隐藏时间
     */
    public Boolean getShowTime() {
        return this.showTime;
    }

    /**
     * 栏目类型 1小程序官网栏目  2在线课堂栏目
     */
    public Integer getType() {
        return this.type;
    }

    /**
     * 发布终端：1官网、2小程序、3所有，跟article表的visible意义相同
     */
    public Integer getPublishTerm() {
        return this.publishTerm;
    }

    /**
     * 分支机构可用
     */
    public Boolean getBranchShow() {
        return this.branchShow;
    }

    public Date getCreateTime() {
        return this.createTime;
    }

    public Date getUpdateTime() {
        return this.updateTime;
    }

    /**
     * 是否软删除1-表示删除，0-不删除
     */
    public Boolean getDeleted() {
        return this.deleted;
    }

    /**
     * 主键
     */
    public void setId(final Integer id) {
        this.id = id;
    }

    /**
     * 商会id
     */
    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    /**
     * 类别名字
     */
    public void setCategoryName(final String categoryName) {
        this.categoryName = categoryName;
    }

    /**
     * 类别序号
     */
    public void setCategorySn(final Integer categorySn) {
        this.categorySn = categorySn;
    }

    /**
     * 父级类别序号
     */
    public void setParentSn(final Integer parentSn) {
        this.parentSn = parentSn;
    }

    /**
     * 排序号（上移下移）
     */
    public void setOrderSort(final Integer orderSort) {
        this.orderSort = orderSort;
    }

    /**
     * 是否为扩展的新类别，1-是扩展的，0-默认的
     */
    public void setIsExtend(final Integer isExtend) {
        this.isExtend = isExtend;
    }

    /**
     * 1-上线，0-下线
     */
    public void setOnline(final Integer online) {
        this.online = online;
    }

    /**
     * 网站横幅图片
     */
    public void setBannerImg(final String bannerImg) {
        this.bannerImg = bannerImg;
    }

    /**
     * 栏目配图
     */
    public void setCategoryImg(final String categoryImg) {
        this.categoryImg = categoryImg;
    }

    /**
     * 0单篇文章 1内容目录 2目录栏目
     */
    public void setIsList(final Integer isList) {
        this.isList = isList;
    }

    public void setBranchId(final Integer branchId) {
        this.branchId = branchId;
    }

    /**
     * 文章列表展现形式，仅当is_list=1生效  1图文列表 2格子列表
     */
    public void setShowType(final Integer showType) {
        this.showType = showType;
    }

    /**
     * 文章列表样式 / 1默认  / 2栅格列表 / 3纯文字列表  / 4图文列表 默认1
     */
    public void setListStyle(final Integer listStyle) {
        this.listStyle = listStyle;
    }

    /**
     * 列表标题配置 1-表示标题居左显示，0-表示标题居中显示
     */
    public void setTitleStyle(final Integer titleStyle) {
        this.titleStyle = titleStyle;
    }

    /**
     * 时间显示配置 1-表示显示时间，0-隐藏时间
     */
    public void setShowTime(final Boolean showTime) {
        this.showTime = showTime;
    }

    /**
     * 栏目类型 1小程序官网栏目  2在线课堂栏目
     */
    public void setType(final Integer type) {
        this.type = type;
    }

    /**
     * 发布终端：1官网、2小程序、3所有，跟article表的visible意义相同
     */
    public void setPublishTerm(final Integer publishTerm) {
        this.publishTerm = publishTerm;
    }

    /**
     * 分支机构可用
     */
    public void setBranchShow(final Boolean branchShow) {
        this.branchShow = branchShow;
    }

    public void setCreateTime(final Date createTime) {
        this.createTime = createTime;
    }

    public void setUpdateTime(final Date updateTime) {
        this.updateTime = updateTime;
    }

    /**
     * 是否软删除1-表示删除，0-不删除
     */
    public void setDeleted(final Boolean deleted) {
        this.deleted = deleted;
    }
}
