package com.base.modules.wms.busi.pdaapi.entity;

import com.base.modules.wms.busi.entity.BusiDayPlan;
import lombok.Data;

import java.util.List;

@Data
public class ApiEntity {
    private   String id;
    private   String query01;
    private   String query02;
    private   String query03;
    private   String query04;
    private   String query05;
    private   String query06;
    private   String query07;
    private   String query08;
    private   String query09;
    private   String query10;
    private   String query11;
    private   String query12;
    private   String query13;
    private   String query14;
    private   String query15;
    private   String query16;
    private   String query17;
    private   String query18;
    private   String query19;
    private   String query20;

    private   String query21;
    private   String query22;

    private   String query23;//长
    private   String query24;//宽
    private   String query25;//高
    private   String query26;//体积
    private   String query27;
    private   String query28;
    private   String query29;
    //Add jiangsong
    private  String query31;

    private   String userNO;
    private   String listType;
    private List<BusiDayPlan> busiDayPlan;
}
