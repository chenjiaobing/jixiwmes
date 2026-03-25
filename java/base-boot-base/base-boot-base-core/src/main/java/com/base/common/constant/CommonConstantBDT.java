package com.base.common.constant;

public interface CommonConstantBDT {
    String  BDT_API_IP = "bdtapiIp";
    String  IP = "IP";
    String  URL2 = "URL2";
    String  URLCALLBACK = "URLCALLBACK";
    String  TOKEN = "TOKEN";
    String  PERMISSION_URL  = "/api/bdtwms/base/acceptMenuInfo";
    String  COMMONRES  = "已启动推送，请查看日志";
    //智深达后端库存推送地址
    String  ACCEPTGOODSQUANTITYINFO_URL  = "/api/bdtwms/base/acceptGoodsQuantityInfo";
    //智深达后端理货状态推送
    String  ACCEPTORDERLHRESULT_URL  = "/api/bdtwms/order/acceptOrderLHResult";

    //智深达后端订单状态推送
    String  ACCEPTORDERSTATUS_URL  = "/api/bdtwms/order/acceptOrderStatus";
    //库存组
    String  ACCEPTSTOCKGROUPINFO_URL  = "/api/bdtwms/base/acceptStockGroupInfo";
    //库存类型
    String  ACCEPTSTOCKTYPEINFO_URL  = "/api/bdtwms/base/acceptStockTypeInfo";

    //派送单给WMS
    String  SYNCORDERDISP_URL  = "/api/bdtwms/order/acceptOrderDispBagInfo";
    //异常上报地址
    String  ACCEPTORDEREXCETION_URL = "/api/bdtwms/order/acceptOrderExcetion";

    //费用详情推送
    String  ACCEPTBALANCEDETAIL_URL = "/api/bdtwms/acc/acceptBalanceDetail";

    //增值服务推送
    String  ACCEPTCOMMANDRESULT_URL = "/api/bdtwms/added/acceptCommandResult";

    //WMS出库板号信息接收
    String ACCEPTORDERBOARDINFO_URL = "/api/bdtwms/order/acceptOrderBoardInfo";

    //接收WMS货品修改的信息
    String ACCEPTCOMMODITYMODIFICATION = "/api/bdtwms/base/acceptGoodsAttr";

    //通用全量查询
    String FINDALLBYCALLID = "/api/bdtwms/dataQuery/findAllByCallId";
}


