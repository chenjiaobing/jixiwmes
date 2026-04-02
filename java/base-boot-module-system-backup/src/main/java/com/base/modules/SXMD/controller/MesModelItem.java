package com.base.modules.SXMD.controller;

import lombok.Data;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlRootElement;

@Data
@XmlRootElement(name = "MesModel", namespace = "http://service.wms.com")
@XmlAccessorType(XmlAccessType.FIELD)
public class MesModelItem {

    /**
     * 叉板号
     */
    @XmlElement(name = "PALLET_ID", namespace = "http://service.wms.com")
    private  String PALLET_ID;

    /**
     * 序列号
     */
    @XmlElement(name = "PRODUCT_SNO", namespace = "http://service.wms.com")
    private  String PRODUCT_SNO;

    /**
     * 机种号
     */
    @XmlElement(name = "F_CODE", namespace = "http://service.wms.com")
    private  String F_CODE;

    /**
     * 产线
     */
    @XmlElement(name = "LINE_ID", namespace = "http://service.wms.com")
    private  String LINE_ID;

    /**
     *
     */
    @XmlElement(name = "LOCATION", namespace = "http://service.wms.com")
    private  String LOCATION;

}
