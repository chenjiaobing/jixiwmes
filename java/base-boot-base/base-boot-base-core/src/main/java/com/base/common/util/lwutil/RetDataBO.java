package com.base.common.util.lwutil;

import com.alibaba.fastjson.JSONArray;
import lombok.Data;
import org.jeecg.modules.base.entity.DiItLog;

@Data
public class RetDataBO {
    private String msgty;
    private String msgtx;
    private String sapnum;
    private String msgid;
    private String msgno;
    private String uuid;
    private String field1;
    private String field2;
    private String field3;
    private JSONArray resp;

    private DiItLog log;

}
