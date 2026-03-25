package com.base.modules.api.entity;

import lombok.Data;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlRootElement;
import java.math.BigDecimal;

@Data
@XmlRootElement(name = "SapGoods2", namespace = "http://service.wms.com")
@XmlAccessorType(XmlAccessType.FIELD)
public class SapGoodsItem {

    /**
     * 唯一id
     */
    @XmlElement(name = "MSGID", namespace = "http://service.wms.com")
    private  String MSGID;

    /**
     * 行项目
     */
    @XmlElement(name = "ITEM", namespace = "http://service.wms.com")
    private  String ITEM;

    /**
     * 接口编号
     */
    @XmlElement(name = "INTFID", namespace = "http://service.wms.com")
    private  String  INTFID;


    /**
     * 机种号
     */
    @XmlElement(name = "MATNR", namespace = "http://service.wms.com")
    private  String  MATNR;

    /**
     * 物料描述
     */
    @XmlElement(name = "MAKTX", namespace = "http://service.wms.com")
    private String  MAKTX;

    /**
     * 单位
     */
    @XmlElement(name = "MEINS", namespace = "http://service.wms.com")
    private String  MEINS;

    /**
     * 毛重
     */
    @XmlElement(name = "BRGEW", namespace = "http://service.wms.com")
    private String BRGEW;

    /**
     * 净重
     */
    @XmlElement(name = "NTGEW", namespace = "http://service.wms.com")
    private  String NTGEW;

    /**
     * 重量单位
     */
    @XmlElement(name = "GEWEI", namespace = "http://service.wms.com")
    private  String GEWEI;

    /**
     * 体积
     */
    @XmlElement(name = "VOLUMe", namespace = "http://service.wms.com")
    private  String VOLUMe;

    /**
     *
     */
    @XmlElement(name = "VOLEH", namespace = "http://service.wms.com")
    private  String VOLEH;

    /**
     * GROES
     */
    @XmlElement(name = "GROES", namespace = "http://service.wms.com")
    private  String GROES;

    /**
     * 部门
     */
    @XmlElement(name = "ZDEPT", namespace = "http://service.wms.com")
    private  String ZDEPT;

    /**
     * 入库库位
     */
    @XmlElement(name = "ELPRO", namespace = "http://service.wms.com")
    private  String ELPRO;

    /**
     * 外箱包材标记
     */
    @XmlElement(name = "ZWX_FLAG", namespace = "http://service.wms.com")
    private  String ZWX_FLAG;

    /**
     * 交货单包材标记
     */
    @XmlElement(name = "ZBC_FLAG", namespace = "http://service.wms.com")
    private  String ZBC_FLAG;

    /**
     * 每箱数量
     */
    @XmlElement(name = "BOX_QTY", namespace = "http://service.wms.com")
    private  BigDecimal BOX_QTY;

    /**
     * 每板数量
     */
    @XmlElement(name = "PALLET_QTY", namespace = "http://service.wms.com")
    private  String PALLET_QTY;

    /**
     * 包材数量
     */
    @XmlElement(name = "MENGE", namespace = "http://service.wms.com")
    private  BigDecimal MENGE;

    /**
     * 外箱包材
     */
    @XmlElement(name = "ZMATNR1", namespace = "http://service.wms.com")
    private  String ZMATNR1;

    /**
     * 包材
     */
    @XmlElement(name = "ZMATNR", namespace = "http://service.wms.com")
    private  String ZMATNR;


    /**
     * 交货单单号
     */
    @XmlElement(name = "VBELN", namespace = "http://service.wms.com")
    private  String VBELN;



    /**
     * 交货单行项目
     */
    @XmlElement(name = "POSNR", namespace = "http://service.wms.com")
    private  String POSNR;

    /**
     * 交货单数量
     */
    @XmlElement(name = "LFIMG", namespace = "http://service.wms.com")
    private  BigDecimal LFIMG;


    /**
     * 库位
     */
    @XmlElement(name = "LGORT", namespace = "http://service.wms.com")
    private  String LGORT;




    /**
     * 柜号
     */
    @XmlElement(name = "INHALT", namespace = "http://service.wms.com")
    private  String INHALT;





    /**
     * 交货类型
     */
    @XmlElement(name = "LFART", namespace = "http://service.wms.com")
    private  String LFART;

    /**
     * 包材1
     */
    @XmlElement(name = "MATNR1", namespace = "http://service.wms.com")
    private  String MATNR1;

    /**
     * 包材2
     */
    @XmlElement(name = "MATNR2", namespace = "http://service.wms.com")
    private  String MATNR2;


    /**
     * CASE NO
     */
    @XmlElement(name = "EXDIV2", namespace = "http://service.wms.com")
    private  String EXDIV2;


    /**
     * 转出库位
     */
    @XmlElement(name = "STGE_LOC", namespace = "http://service.wms.com")
    private  String STGE_LOC;


    /**
     * 转入库位
     */
    @XmlElement(name = "MOVE_STLOG", namespace = "http://service.wms.com")
    private  String MOVE_STLOG;

    /**
     * 盘点凭证号
     */
    @XmlElement(name = "IBLNR", namespace = "http://service.wms.com")
    private  String IBLNR;

    /**
     * 会计年度
     */
    @XmlElement(name = "GJAHR", namespace = "http://service.wms.com")
    private  String GJAHR;


    /**
     * 盘点凭证行号
     */
    @XmlElement(name = "ZEILI", namespace = "http://service.wms.com")
    private  String ZEILI;

    /**
     * 凭证日期
     */
    @XmlElement(name = "BLDAT", namespace = "http://service.wms.com")
    private String BLDAT;


    /**
     * 物料凭证号
     */
    @XmlElement(name = "MBLNR", namespace = "http://service.wms.com")
    private  String MBLNR;

    /**
     * 年度
     */
    @XmlElement(name = "MJAHR", namespace = "http://service.wms.com")
    private  String MJAHR;

    /**
     * 物料凭证行
     */
    @XmlElement(name = "ZEILE", namespace = "http://service.wms.com")
    private  String ZEILE;



    /**
     * 产品组
     */
    @XmlElement(name = "SPART", namespace = "http://service.wms.com")
    private  String SPART;



    /**
     * 订单数量
     */
    @XmlElement(name = "KWMENG", namespace = "http://service.wms.com")
    private  BigDecimal KWMENG;


    /**
     * 决裁号
     */
    @XmlElement(name = "XBLNR", namespace = "http://service.wms.com")
    private  String XBLNR;



    /**
     * 领用出库单
     */
    @XmlElement(name = "ZLYLNR", namespace = "http://service.wms.com")
    private  String ZLYLNR;




    /**
     * 抬头文本
     */
    @XmlElement(name = "HEADERTXT", namespace = "http://service.wms.com")
    private  String HEADERTXT;



    /**
     * 创建人
     */
    @XmlElement(name = "ERNAM", namespace = "http://service.wms.com")
    private  String ERNAM;


    /**
     * 创建时间
     */
    @XmlElement(name = "ERZET", namespace = "http://service.wms.com")
    private  String ERZET;



    /**
     * 创建日期
     */
    @XmlElement(name = "ERDAT", namespace = "http://service.wms.com")
    private  String ERDAT;


    /**
     * CaseMark
     */
    @XmlElement(name = "CASEMARK", namespace = "http://service.wms.com")
    private  String CASEMARK;



    /**
     * 实际发货日期
     */
    @XmlElement(name = "WADAT_IST", namespace = "http://service.wms.com")
    private  String WADAT_IST;



    /**
     * 捆包要求
     */
    @XmlElement(name = "HUREMARK", namespace = "http://service.wms.com")
    private  String HUREMARK;



    /**
     * 每板限重
     */
    @XmlElement(name = "TRAID", namespace = "http://service.wms.com")
    private  String TRAID;

    /**
     * 售达方
     */
    @XmlElement(name = "KUNNR", namespace = "http://service.wms.com")
    private  String KUNNR;


    /**
     * 交货单删除标记
     */
    @XmlElement(name = "DELFLAG", namespace = "http://service.wms.com")
    private  String DELFLAG;


    /**
     * 采购订单编号
     */
    @XmlElement(name = "BSTKD", namespace = "http://service.wms.com")
    private  String BSTKD;

    /**
     * 参考凭证
     */
    @XmlElement(name = "VGBEL", namespace = "http://service.wms.com")
    private  String VGBEL;

    /**
     * 参考项目
     */
    @XmlElement(name = "VGPOS", namespace = "http://service.wms.com")
    private  String VGPOS;



    /**
     * 序列号
     */
    @XmlElement(name = "PRODUCT_SNO", namespace = "http://service.wms.com")
    private  String PRODUCT_SNO;


    /**
     * 配膳单号
     */
    @XmlElement(name = "DISPATCH_NO", namespace = "http://service.wms.com")
    private  String DISPATCH_NO;
}
