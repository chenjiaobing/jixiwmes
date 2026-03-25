package com.base.modules.jeeoms.util;

import com.ebay.sdk.ApiContext;
import lombok.Data;

/**
 * @Description: TODO
 * @author: lee
 * @date: 2022年07月14日 17:02
 */
@Data
public class ApiContextDto  extends ApiContext {
    private String sessionId;
    private String prefixUrl;
    private String middleUrl;
    private String appid;
    private String devid;
    private String certid;
    private String runame;
    private String serverUrl;
}
