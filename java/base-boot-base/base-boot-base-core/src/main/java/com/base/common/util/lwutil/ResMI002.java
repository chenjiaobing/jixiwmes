package com.base.common.util.lwutil;

import lombok.Data;

import java.util.ArrayList;

@Data
public class ResMI002 {
    private String matnr;
    private String maktx;
    private String mbrsh;
    private String mtart;
    private String meins;
    private String matkl;
    private String bismt;
    private String brgew;
    private String ntgew;
    private String gewei;
    private String groes;
    private String normt;
    private String mhdhb;//保质期
    private ArrayList<ResMI002Ztab3> ztab3;//MRP视图
}
