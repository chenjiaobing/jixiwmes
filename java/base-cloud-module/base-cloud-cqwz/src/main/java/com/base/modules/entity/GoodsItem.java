package com.base.modules.entity;
import lombok.Data;

/**
 * 物料信息
 */
@Data
public class GoodsItem {
    private String  ITEM_ID;	// 主键	卷烟编码

    private String  ITEM_NAME;	// 卷烟名称

    private String  PACK_BAR;	// 卷烟条码

    private String  J_BAR;	// 卷烟件码

    private String  H_SIZE;	// 盒支比率

    private String  T_SIZE;	// 条支比率

    private String  J_SIZE;	// 件支比率

    private String  W_SIZE;	// 万支支比率

    private String  X_SIZE;	// 箱支比率

    private String  TRAY_PROP;	// 卷烟组盘属性（每托存放件烟数）

    private String  J_LENGTH;	// 件长度 单位：厘米

    private String  J_WIDTH;	//    件宽度 单位：厘米

    private String  J_HEIGHT;	// 件高度 单位：厘米

    private String  J_WEIGHT;	// 件重量 单位：克

    private String  T_LENGTH;	// 条长度 单位：厘米

    private String  T_WIDTH;	//     条宽度 单位：厘米

    private String  T_HEIGHT;	// 条高度 单位：厘米

    private String  T_WEIGHT;	// 条重量 单位：克

    private String  ABC;	// ABC分类 A:A类,B:B类,C:C类

    private String  IS_ABNORMAL;	// 是否异型分拣 1:是,0:否

    private String  ITEM_KIND;	// 物料规格 10:标准,20:标细,30:特殊异型

    private String  PRICE_TRADE;	// 批发价格

    private String  PRICE_RETAIL;	// 建议零售价

    private String  SHORT_NAME;	// 卷烟简称

    private String  BRAND_ID;	// 品牌系列编码

    private String  BRAND_NAME;	// 品牌系列名称

    private String  BRDOWNER_ID;	// 品牌拥有者编码

    private String  BRDOWNER_NAME;	// 品牌拥有者名称

    private String  IS_SHORT;	// 是否短支烟 1:是,0:否

    private String  IS_MIDDLE;	// 是否中支烟 1:是,0:否
}
