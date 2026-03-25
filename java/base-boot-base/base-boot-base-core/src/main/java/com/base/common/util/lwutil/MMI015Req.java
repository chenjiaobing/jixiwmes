package com.base.common.util.lwutil;

import lombok.Data;

import java.util.List;

@Data
public class MMI015Req {

    private String vbeln;
    private String zflag;//D为冲销
    private String budat;
    private String bldat;
    private List<MMI015ItemReq> item;
}

