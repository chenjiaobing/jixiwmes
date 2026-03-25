package com.base.common.util.lwutil;

import com.alibaba.fastjson.JSONObject;
import lombok.Data;

@Data
public class ReqParamsBO {

    private String url;

    private String znumb;

    private String password;

    private String username;

    private JSONObject reqparams;

}
