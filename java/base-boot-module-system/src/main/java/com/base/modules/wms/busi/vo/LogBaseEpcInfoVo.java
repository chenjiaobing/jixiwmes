package com.base.modules.wms.busi.vo;

import lombok.Data;

@Data
public class LogBaseEpcInfoVo {
    private String epc;
    private String bEpc;
    private String pc;
    private String antId;
    private String rssi;
    private String result;
    private String tid;
    private String bTid;
    private String userdata;
    private String bUser;
    private String reserved;
    private String bRes;
    private String childAntId;
    private String strUtc;
    private String frequencyPoint;
    private String phase;
    private String epcData;
    private String bEpcData;
    private String ctesiusLtu27;
    private String ctesiusLtu31;
    private String readerSerialNumber;
    private String replySerialNumber;
    private String kunYue;
    private String rssidBm;
}
