package com.base.common.util.lwutil;

import lombok.Data;

@Data
public class ReqSrmParamBO {
    private String type;
    private String bus_account;
    private String interface_code;
    private String key;
    private String secret;
    private String url;
    private ReqSrmBodyBO body;
}
