package com.base.modules.util;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

@Data
@ApiModel(value="接口返回对象", description="接口返回对象")
public class CQWZResult<T>  implements Serializable {

    public static final String SC_000 = "000"; // code 执行成功
    public static final String SC_001 = "001"; // code 查无数据
    public static final String SC_002 = "002"; // code 其他错误
    public static final String SC_999 = "999"; // code 程序异常

    /**
     * 返回处理消息
     */
    @ApiModelProperty(value = "返回处理消息")
    private String MSG = "执行成功！";

    /**
     * 返回代码
     */
    @ApiModelProperty(value = "返回代码")
    private String CODE = "000";

    /**
     * 返回数据对象 data
     */
    @ApiModelProperty(value = "返回数据对象")
    private T DATASET;

    /**
     * 时间戳
     */
    @ApiModelProperty(value = "时间戳")
    private long timestamp = System.currentTimeMillis();

    public static<T> CQWZResult<T> OK() {
        CQWZResult<T> r = new CQWZResult<T>();
        return r;
    }

    public static<T> CQWZResult<T> OK(T data) {
        CQWZResult<T> r = new CQWZResult<T>();
        r.setDATASET(data);
        return r;
    }

    public static<T> CQWZResult<T> OK(String msg, T data) {
        CQWZResult<T> r = new CQWZResult<T>();
        r.setMSG(msg);
        r.setDATASET(data);
        return r;
    }

    public static<T> CQWZResult<T> OK(String CODE,String msg, T data) {
        CQWZResult<T> r = new CQWZResult<T>();
        r.setCODE(CODE);
        r.setMSG(msg);
        r.setDATASET(data);
        return r;
    }
    public static<T> CQWZResult<T> error(String msg) {
        CQWZResult<T> r = new CQWZResult<T>();
        r.setCODE(SC_002);
        r.setMSG(msg);
        return r;
    }

    public static<T> CQWZResult<T> error(String CODE, String msg) {
        CQWZResult<T> r = new CQWZResult<T>();
        r.setCODE(CODE);
        r.setMSG(msg);
        return r;
    }

    public static<T> CQWZResult<T> error(String CODE, String msg, T data) {
        CQWZResult<T> r = new CQWZResult<T>();
        r.setCODE(CODE);
        r.setMSG(msg);
        r.setDATASET(data);
        return r;
    }
}
