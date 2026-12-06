package com.shy.db.spi.order;

/**
 * 收货地址写入命令，供跨域 SPI 使用，避免 spi 依赖 order 实体模块。
 */
public class ShipAddressCmd {

    private Integer id;
    private Long mcId;
    private String username;
    private String mobile;
    private String address;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Long getMcId() {
        return mcId;
    }

    public void setMcId(Long mcId) {
        this.mcId = mcId;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getMobile() {
        return mobile;
    }

    public void setMobile(String mobile) {
        this.mobile = mobile;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }
}
