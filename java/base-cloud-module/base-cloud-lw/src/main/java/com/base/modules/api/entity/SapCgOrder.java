package com.base.modules.api.entity;

import lombok.Data;

import java.util.List;

@Data
public class SapCgOrder {
    private String EBELN;

    private String EBELP;
    /**
     * 【BSART=ZD08时  供应商编码（LIFNR）供应商名称（NAME1）不需传输】改为传输供货工厂（WERK）取EKPO(factory)
     */
    private String BSART;

    private String BUKRS;

    private String EKORG;

    private String EKGRP;

    private String LOEKZ;

    private String LIFNR;

    private String NAME1;

    private String BEDAT;

    private List<SapCgOrderItem> list;
}
