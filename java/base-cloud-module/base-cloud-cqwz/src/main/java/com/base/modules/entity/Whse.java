package com.base.modules.entity;
import lombok.Data;
import org.apache.poi.ss.formula.functions.T;
import org.w3c.dom.stylesheets.LinkStyle;

import java.util.List;
/**
 * 仓库信息
 */
@Data
public class Whse {
    private String WHSE_ID;  //  仓库编码

    private String WHSE_NAME;  //  仓库名称

    private String DIST_CT_ID;  //  所属物流中心编码

    private String DIST_CT_NAME;  //  物流中心名称

    private String COM_ID;  //  所属地市编码

    private String COM_NAME;  //  公司名称

    private String WHSE_TYPE;  //  仓库类型 1：中心库，2：备用库

    private String IS_MRB;  //  是否使用 1：是，0：否
}
