package com.shy.db.enums;

import cn.hutool.core.exceptions.ValidateException;
import cn.hutool.core.util.StrUtil;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2020/9/28
 */
public enum GoodsEnum {
    /**
     * 以下为 软件维护服务
     */
    PRODUCT_CHARGE_NORMAL(610, BigDecimal.valueOf(8299), BigDecimal.valueOf(8299), 6, "产品缴费-普通版", "产品缴费-普通版", 1, "年", "3040201030000000000", "协会易系统服务费"), PRODUCT_CHARGE_PREMIUM(620, BigDecimal.valueOf(14999), BigDecimal.valueOf(14999), 6, "产品缴费-高级版", "产品缴费-高级版", 1, "年", "3040201030000000000", "协会易系统服务费"), PRODUCT_CHARGE_ULTIMATE(630, BigDecimal.valueOf(39999), BigDecimal.valueOf(39999), 6, "产品缴费-旗舰版", "产品缴费-旗舰版", 1, "年", "3040201030000000000", "协会易系统服务费"), FUNCTION_PLUGIN(710, BigDecimal.valueOf(0), BigDecimal.valueOf(0), 7, "功能插件", "功能插件", 1, "年", "3040201030000000000", "协会易系统服务费"), /**
     * 以下为 信息系统增值服务
     */
    PHOTO_SERVICE_1500(310, BigDecimal.valueOf(1800), BigDecimal.valueOf(1800), 3, "照片直播/云摄影4小时", "摄影师+数码修图师+品控师+云相册", 5000, "次", "3040205000000000000", "增值服务费"), PHOTO_SERVICE_1500_1(311, BigDecimal.valueOf(1800), BigDecimal.valueOf(1800), 3, "固定摄像4小时", "摄像师+索尼280摄像机(全程记录)", 5000, "次", "3040205000000000000", "增值服务费"), PHOTO_SERVICE_600(312, BigDecimal.valueOf(800), BigDecimal.valueOf(800), 3, "30秒小视频", "活动精彩回顾(不含文字+音乐版权)", 5000, "次", "3040205000000000000", "增值服务费"), PHOTO_SERVICE_1800_1(320, BigDecimal.valueOf(2600), BigDecimal.valueOf(2600), 3, "照片直播/云摄影8小时", "摄影师+数码修图师+品控师+云相册", 5000, "次", "3040205000000000000", "增值服务费"), PHOTO_SERVICE_1800_2(321, BigDecimal.valueOf(2000), BigDecimal.valueOf(2000), 3, "固定摄像8小时", "摄像师+索尼280摄像机(全程记录)", 5000, "次", "3040205000000000000", "增值服务费"), PHOTO_SERVICE_800(323, BigDecimal.valueOf(1200), BigDecimal.valueOf(1200), 3, "60秒小视频", "活动精彩回顾(不含文字+音乐版权)", 5000, "次", "3040205000000000000", "增值服务费"), PHOTO_SERVICE_1800(330, BigDecimal.valueOf(2200), BigDecimal.valueOf(2200), 3, "花絮摄像8小时内", "摄像师+素尼A7M3+稳定器(精彩片段抓拍)", 5000, "次", "3040205000000000000", "增值服务费"), SMS_100(410, BigDecimal.valueOf(500), BigDecimal.valueOf(500), 4, "充值短信5000条", "", 5000, "次", "3040205000000000000", "增值服务费"), SMS_500(420, BigDecimal.valueOf(1000), BigDecimal.valueOf(500), 4, "充值短信12000条", "", 12000, "次", "3040205000000000000", "增值服务费"), SMS_1000(430, BigDecimal.valueOf(5000), BigDecimal.valueOf(500), 4, "充值短信70000条", "", 70000, "次", "3040205000000000000", "增值服务费"), SMS_CUSTOMIZE(440, null, null, 4, "充值短信", "", null, "条", "3040205000000000000", "增值服务费"), SSL_DV(510, BigDecimal.valueOf(300), BigDecimal.valueOf(300), 5, "300元/年", "DV证书：域名验证型证书（Domain Validated SSL），验证过程简单，DV SSL 证书可在几分钟内签发。DV证书无法为特殊域名签发证书（例如：edu、.gov、.org、.jp等后缀的域名）", 1, "次", "3040205000000000000", "增值服务费"), SSL_DV_3_YEAR(511, BigDecimal.valueOf(900), BigDecimal.valueOf(900), 5, "900元/3年", "DV证书：域名验证型证书（Domain Validated SSL），验证过程简单，DV SSL 证书可在几分钟内签发。DV证书无法为特殊域名签发证书（例如：edu、.gov、.org、.jp等后缀的域名）", 1, "次", "3040205000000000000", "增值服务费"), SSL_DV_WILDCARD(512, BigDecimal.valueOf(2000), BigDecimal.valueOf(2000), 5, "2000元/年", "DV通配符证书：功能同DV证书，可用于主域名以及所有的二级域名", 1, "次", "3040205000000000000", "增值服务费"), SSL_DV_WILDCARD_3_YEAR(513, BigDecimal.valueOf(6000), BigDecimal.valueOf(6000), 5, "6000元/3年", "DV通配符证书：功能同DV证书，可用于主域名以及所有的二级域名", 1, "次", "3040205000000000000", "增值服务费"), SSL_OV(520, BigDecimal.valueOf(2000), BigDecimal.valueOf(2000), 5, "2000元/年", "OV证书：企业验证型证书（Organization Validated SSL），审核过程非常严格，OV证书一般在1~3个工作日内签发。需要通过验证域名所有权和申请企业的真实身份信息才能签发。支持edu、.gov、.org、.jp等后缀的域名申请", 1, "次", "3040205000000000000", "增值服务费"), SSL_OV_3_YEAR(521, BigDecimal.valueOf(6000), BigDecimal.valueOf(6000), 5, "6000元/3年", "OV证书：企业验证型证书（Organization Validated SSL），审核过程非常严格，OV证书一般在1~3个工作日内签发。需要通过验证域名所有权和申请企业的真实身份信息才能签发。支持edu、.gov、.org、.jp等后缀的域名申请", 1, "次", "3040205000000000000", "增值服务费"), SSL_OV_WILDCARD(522, BigDecimal.valueOf(5000), BigDecimal.valueOf(5000), 5, "5000元/年", "OV通配符证书：功能同OV证书，可用于主域名以及所有的二级域名", 1, "次", "3040205000000000000", "增值服务费"), SSL_OV_WILDCARD_3_YEAR(523, BigDecimal.valueOf(15000), BigDecimal.valueOf(15000), 5, "15000元/3年", "OV通配符证书：功能同OV证书，可用于主域名以及所有的二级域名", 1, "次", "3040205000000000000", "增值服务费"), /**
     * 域名续费：.com/.net 120元/年，.cn 50元/年；档位 1/3/5 年（推荐 5 年）
     * rechargeNum 表示续费年数
     */
    DOMAIN_COM_1_YEAR(1210, BigDecimal.valueOf(120), BigDecimal.valueOf(120), 12, ".com域名 120元/1年", ".com 域名续费，120元/年", 1, "年", "3040205000000000000", "增值服务费"), DOMAIN_COM_3_YEAR(1211, BigDecimal.valueOf(360), BigDecimal.valueOf(360), 12, ".com域名 360元/3年", ".com 域名续费，120元/年 × 3年", 3, "年", "3040205000000000000", "增值服务费"), DOMAIN_COM_5_YEAR(1212, BigDecimal.valueOf(600), BigDecimal.valueOf(600), 12, ".com域名 600元/5年", ".com 域名续费，120元/年 × 5年（推荐，减少每年续费）", 5, "年", "3040205000000000000", "增值服务费"), DOMAIN_CN_1_YEAR(1220, BigDecimal.valueOf(50), BigDecimal.valueOf(50), 12, ".cn域名 50元/1年", ".cn 域名续费，50元/年", 1, "年", "3040205000000000000", "增值服务费"), DOMAIN_CN_3_YEAR(1221, BigDecimal.valueOf(150), BigDecimal.valueOf(150), 12, ".cn域名 150元/3年", ".cn 域名续费，50元/年 × 3年", 3, "年", "3040205000000000000", "增值服务费"), DOMAIN_CN_5_YEAR(1222, BigDecimal.valueOf(250), BigDecimal.valueOf(250), 12, ".cn域名 250元/5年", ".cn 域名续费，50元/年 × 5年（推荐，减少每年续费）", 5, "年", "3040205000000000000", "增值服务费"), DOMAIN_NET_1_YEAR(1230, BigDecimal.valueOf(120), BigDecimal.valueOf(120), 12, ".net域名 120元/1年", ".net 域名续费，120元/年", 1, "年", "3040205000000000000", "增值服务费"), DOMAIN_NET_3_YEAR(1231, BigDecimal.valueOf(360), BigDecimal.valueOf(360), 12, ".net域名 360元/3年", ".net 域名续费，120元/年 × 3年", 3, "年", "3040205000000000000", "增值服务费"), DOMAIN_NET_5_YEAR(1232, BigDecimal.valueOf(600), BigDecimal.valueOf(600), 12, ".net域名 600元/5年", ".net 域名续费，120元/年 × 5年（推荐，减少每年续费）", 5, "年", "3040205000000000000", "增值服务费"), SYSTEM_CONSTRUCTION_FEE(810, BigDecimal.valueOf(0), BigDecimal.valueOf(0), 8, "系统搭建费", "系统搭建费", 1, "次", "3040205000000000000", "增值服务费"), WEBSITE_DATABASE_MIGRATION(910, BigDecimal.valueOf(0), BigDecimal.valueOf(0), 9, "网站数据库迁移", "网站数据库迁移", 1, "次", "3040205000000000000", "增值服务费"), HANDLING_FEE(1010, BigDecimal.valueOf(0), BigDecimal.valueOf(0), 10, "代操作费", "代操作费", 1, "次", "3040205000000000000", "增值服务费"), ELSE(1110, BigDecimal.valueOf(0), BigDecimal.valueOf(0), 11, "其它", "其它", 1, "次", "3040205000000000000", "增值服务费");
    private final Integer goodsId;
    private final BigDecimal goodsPrice;
    private final BigDecimal originalPrice;
    private final Integer type;
    private final String goodsName;
    private final String desc;
    private final Integer rechargeNum;
    /**
     * 发票项目单位
     */
    private final String goodsUnit;
    /**
     * 税收分类编码
     */
    private final String taxCode;
    /**
     * 税收商品名称（发票项目名称）
     */
    private final String taxGoodName;

    public static List<GoodsInfo> getByType(Integer type) {
        List<GoodsInfo> list = new ArrayList<>();
        for (GoodsEnum value : GoodsEnum.values()) {
            if (value.type.equals(type)) {
                GoodsInfo goods = new GoodsInfo();
                goods.setGoodsName(value.goodsName);
                goods.setDesc(value.desc);
                goods.setGoodsId(value.goodsId);
                goods.setGoodsPrice(value.goodsPrice);
                goods.setOriginalPrice(value.originalPrice);
                goods.setRechargeNum(value.rechargeNum);
                goods.setType(value.type);
                list.add(goods);
            }
        }
        return list;
    }

    private static Map<String, GoodsEnum> getGoodsMap() {
        return Arrays.stream(values()).collect(Collectors.toMap(e -> e.getGoodsId().toString(), e -> e));
    }

    public static GoodsInfo getByGoodsId(String goodsId) {
        GoodsInfo goods = new GoodsInfo();
        if (StrUtil.isBlank(goodsId)) {
            throw new ValidateException("商品信息错误");
        }
        Map<String, GoodsEnum> goodsMap = getGoodsMap();
        List<String> goodsIds = Arrays.stream(goodsId.split(",")).collect(Collectors.toList());
        goodsIds.stream().filter(e -> !goodsMap.containsKey(e)).findFirst().ifPresent(e -> {
            throw new ValidateException("商品信息错误!");
        });
        BigDecimal totalFee = goodsIds.stream().map(e -> goodsMap.get(e).getGoodsPrice()).reduce(BigDecimal::add).orElse(BigDecimal.ZERO);
        goods.setGoodsPrice(totalFee);
        String goodsName = goodsIds.stream().map(e -> goodsMap.get(e).getGoodsName()).reduce((a, b) -> a + "," + b).orElse("");
        goods.setGoodsName(goodsName);
        String desc = goodsIds.stream().map(e -> goodsMap.get(e).getDesc()).reduce((a, b) -> a + "," + b).orElse("");
        goods.setDesc(desc);
        Integer rechargeNum = goodsIds.stream().map(e -> goodsMap.get(e).getRechargeNum()).reduce(Integer::sum).orElse(0);
        goods.setRechargeNum(rechargeNum);
        GoodsEnum goodsInfo = getGoodsInfo(Integer.parseInt(goodsIds.get(0)));
        goods.setType(goodsInfo.getType());
        return goods;
    }

    public static GoodsEnum getGoodsInfo(Integer goodsId) {
        for (GoodsEnum value : GoodsEnum.values()) {
            if (value.goodsId.equals(goodsId)) {
                return value;
            }
        }
        throw new ValidateException("商品不存在");
    }

    public static GoodsEnum getGoodsInfoWithNoException(Integer goodsId) {
        for (GoodsEnum value : GoodsEnum.values()) {
            if (value.goodsId.equals(goodsId)) {
                return value;
            }
        }
        return null;
    }

    public static boolean isSmsGoods(Integer goodsId) {
        GoodsEnum goods = getGoodsInfoWithNoException(goodsId);
        if (goods == null) {
            return false;
        }
        return Arrays.asList(GoodsEnum.SMS_100, GoodsEnum.SMS_500, GoodsEnum.SMS_1000, GoodsEnum.SMS_CUSTOMIZE).contains(goods);
    }

    /**
     * 是否为 SSL 证书商品。订单是否购买证书以明细 goodsId 为准，不看订单头 orderType。
     */
    public static boolean isSslGoods(Integer goodsId) {
        GoodsEnum goods = getGoodsInfoWithNoException(goodsId);
        if (goods == null) {
            return false;
        }
        return SSL_DV.getType().equals(goods.getType());
    }

    public boolean isSslOv() {
        return this == SSL_OV || this == SSL_OV_3_YEAR || this == SSL_OV_WILDCARD || this == SSL_OV_WILDCARD_3_YEAR;
    }

    public boolean isSslWildcard() {
        return this == SSL_DV_WILDCARD || this == SSL_DV_WILDCARD_3_YEAR || this == SSL_OV_WILDCARD || this == SSL_OV_WILDCARD_3_YEAR;
    }

    public int getSslProductYear() {
        if (this == SSL_DV_3_YEAR || this == SSL_DV_WILDCARD_3_YEAR || this == SSL_OV_3_YEAR || this == SSL_OV_WILDCARD_3_YEAR) {
            return 3;
        }
        return 1;
    }


    public static class GoodsInfo {
        private Integer goodsId;
        private BigDecimal goodsPrice;
        private BigDecimal originalPrice;
        private Integer type;
        private String goodsName;
        private String desc;
        private Integer rechargeNum;

        public GoodsInfo() {
        }

        public Integer getGoodsId() {
            return this.goodsId;
        }

        public BigDecimal getGoodsPrice() {
            return this.goodsPrice;
        }

        public BigDecimal getOriginalPrice() {
            return this.originalPrice;
        }

        public Integer getType() {
            return this.type;
        }

        public String getGoodsName() {
            return this.goodsName;
        }

        public String getDesc() {
            return this.desc;
        }

        public Integer getRechargeNum() {
            return this.rechargeNum;
        }

        public void setGoodsId(final Integer goodsId) {
            this.goodsId = goodsId;
        }

        public void setGoodsPrice(final BigDecimal goodsPrice) {
            this.goodsPrice = goodsPrice;
        }

        public void setOriginalPrice(final BigDecimal originalPrice) {
            this.originalPrice = originalPrice;
        }

        public void setType(final Integer type) {
            this.type = type;
        }

        public void setGoodsName(final String goodsName) {
            this.goodsName = goodsName;
        }

        public void setDesc(final String desc) {
            this.desc = desc;
        }

        public void setRechargeNum(final Integer rechargeNum) {
            this.rechargeNum = rechargeNum;
        }

        @Override
        public boolean equals(final Object o) {
            if (o == this) return true;
            if (!(o instanceof GoodsEnum.GoodsInfo)) return false;
            final GoodsEnum.GoodsInfo other = (GoodsEnum.GoodsInfo) o;
            if (!other.canEqual((Object) this)) return false;
            final Object this$goodsId = this.getGoodsId();
            final Object other$goodsId = other.getGoodsId();
            if (this$goodsId == null ? other$goodsId != null : !this$goodsId.equals(other$goodsId)) return false;
            final Object this$type = this.getType();
            final Object other$type = other.getType();
            if (this$type == null ? other$type != null : !this$type.equals(other$type)) return false;
            final Object this$rechargeNum = this.getRechargeNum();
            final Object other$rechargeNum = other.getRechargeNum();
            if (this$rechargeNum == null ? other$rechargeNum != null : !this$rechargeNum.equals(other$rechargeNum)) return false;
            final Object this$goodsPrice = this.getGoodsPrice();
            final Object other$goodsPrice = other.getGoodsPrice();
            if (this$goodsPrice == null ? other$goodsPrice != null : !this$goodsPrice.equals(other$goodsPrice)) return false;
            final Object this$originalPrice = this.getOriginalPrice();
            final Object other$originalPrice = other.getOriginalPrice();
            if (this$originalPrice == null ? other$originalPrice != null : !this$originalPrice.equals(other$originalPrice)) return false;
            final Object this$goodsName = this.getGoodsName();
            final Object other$goodsName = other.getGoodsName();
            if (this$goodsName == null ? other$goodsName != null : !this$goodsName.equals(other$goodsName)) return false;
            final Object this$desc = this.getDesc();
            final Object other$desc = other.getDesc();
            if (this$desc == null ? other$desc != null : !this$desc.equals(other$desc)) return false;
            return true;
        }

        protected boolean canEqual(final Object other) {
            return other instanceof GoodsEnum.GoodsInfo;
        }

        @Override
        public int hashCode() {
            final int PRIME = 59;
            int result = 1;
            final Object $goodsId = this.getGoodsId();
            result = result * PRIME + ($goodsId == null ? 43 : $goodsId.hashCode());
            final Object $type = this.getType();
            result = result * PRIME + ($type == null ? 43 : $type.hashCode());
            final Object $rechargeNum = this.getRechargeNum();
            result = result * PRIME + ($rechargeNum == null ? 43 : $rechargeNum.hashCode());
            final Object $goodsPrice = this.getGoodsPrice();
            result = result * PRIME + ($goodsPrice == null ? 43 : $goodsPrice.hashCode());
            final Object $originalPrice = this.getOriginalPrice();
            result = result * PRIME + ($originalPrice == null ? 43 : $originalPrice.hashCode());
            final Object $goodsName = this.getGoodsName();
            result = result * PRIME + ($goodsName == null ? 43 : $goodsName.hashCode());
            final Object $desc = this.getDesc();
            result = result * PRIME + ($desc == null ? 43 : $desc.hashCode());
            return result;
        }

        @Override
        public String toString() {
            return "GoodsEnum.GoodsInfo(goodsId=" + this.getGoodsId() + ", goodsPrice=" + this.getGoodsPrice() + ", originalPrice=" + this.getOriginalPrice() + ", type=" + this.getType() + ", goodsName=" + this.getGoodsName() + ", desc=" + this.getDesc() + ", rechargeNum=" + this.getRechargeNum() + ")";
        }
    }

    private GoodsEnum(final Integer goodsId, final BigDecimal goodsPrice, final BigDecimal originalPrice, final Integer type, final String goodsName, final String desc, final Integer rechargeNum, final String goodsUnit, final String taxCode, final String taxGoodName) {
        this.goodsId = goodsId;
        this.goodsPrice = goodsPrice;
        this.originalPrice = originalPrice;
        this.type = type;
        this.goodsName = goodsName;
        this.desc = desc;
        this.rechargeNum = rechargeNum;
        this.goodsUnit = goodsUnit;
        this.taxCode = taxCode;
        this.taxGoodName = taxGoodName;
    }

    public Integer getGoodsId() {
        return this.goodsId;
    }

    public BigDecimal getGoodsPrice() {
        return this.goodsPrice;
    }

    public BigDecimal getOriginalPrice() {
        return this.originalPrice;
    }

    public Integer getType() {
        return this.type;
    }

    public String getGoodsName() {
        return this.goodsName;
    }

    public String getDesc() {
        return this.desc;
    }

    public Integer getRechargeNum() {
        return this.rechargeNum;
    }

    /**
     * 发票项目单位
     */
    public String getGoodsUnit() {
        return this.goodsUnit;
    }

    /**
     * 税收分类编码
     */
    public String getTaxCode() {
        return this.taxCode;
    }

    /**
     * 税收商品名称（发票项目名称）
     */
    public String getTaxGoodName() {
        return this.taxGoodName;
    }
}
