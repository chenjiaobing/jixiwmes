package com.base.common.util.lwutil;

import lombok.Data;

@Data
public class SDI020Req {
    private String beginKunnr;
    private String endKunnr;
    private String beginVkorg;
    private String endVkorg;
    private String beginMatnr;
    private String endMatnr;
    private String beginDate;
    private String beginTime;
    private String endDate;
    private String endTime;
}
