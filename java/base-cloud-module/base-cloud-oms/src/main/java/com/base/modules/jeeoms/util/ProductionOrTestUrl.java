package com.base.modules.jeeoms.util;


public class ProductionOrTestUrl {
    // ups-start
    public  static final String TEST_UPS_ADDRESS_VALIDATION = "https://wwwcie.ups.com/api/addressvalidation/v1/3"; // 测试收货地址验证
    public  static final String TEST_UPS_TOKEN_URL = "https://wwwcie.ups.com/security/v1/oauth/token"; // 测试获取token
    public  static final String TEST_UPS_FREIGHT_SHIPMENTS = "https://wwwcie.ups.com/api/freight/v1/shipments/"; // 测试下单
    public  static final String TEST_UPS_LANDED_COST = "https://wwwcie.ups.com/api/landedcost/v1/quotes"; // 预估运费

    public  static final String UPS_ADDRESS_VALIDATION = "https://onlinetools.ups.com/api/addressvalidation/v1/3"; // 收货地址验证
    public  static final String UPS_TOKEN_URL = "https://onlinetools.ups.com/security/v1/oauth/token"; // 获取token
    public  static final String UPS_FREIGHT_SHIPMENTS = "https://onlinetools.ups.com/api/freight/v1/shipments/"; //下单
    public  static final String UPS_LANDED_COST = "https://onlinetools.ups.com/api/landedcost/v1/quotes"; // 预估运费

    // ups-end

    // fedex -start
    public  static final String FEDEX_ADDRESS_VALIDATION =  "http://fedex.com/ws/addressvalidation/v4/addressValidation"; // 收货地址验证
    public  static final String FEDEX_FREIGHT_SHIPMENTS =  "http://fedex.com/ws/ship/v28/processShipment"; // 下单

    public  static final String FEDEX_UTIL_ADDRESS_VALIDATION =  "http://localhost:8082/util/sap/FedexUtils/address"; // 本地util 地址验证调用接口
    public  static final String FEDEX_UTIL_AIR_LIFT =  "http://localhost:8082/util/sap/FedexUtilsxd/ProcessShipment"; // 本地util 空运下单调用接口
    public  static final String FEDEX_UTIL_LAND_CARRIAGE =  "http://localhost:8082/util/sap/FedexUtilsGround/ProcessShipment"; // 本地util 陆运下单调用接口
    public  static final String FEDEX_UTIL_RATE_SERVICE =  "http://localhost:8082/util/sap/FedexUtilsxd/rateWebServiceClient"; // 本地util 报价预估接口
    // fedex -end


    // ebay-start
    public  static final String TEST_EBAY_AUTHORIZE_URL = "https://auth.sandbox.ebay.com/oauth2/authorize"; // 测试授权地址
    public  static final String TEST_EBAY_TOKEN_URL = "https://api.sandbox.ebay.com/identity/v1/oauth2/token"; // 测试获取token地址/刷新token
    public  static final String TEST_EBAY_APULL_ORDER = "https://api.sandbox.ebay.com/sell/fulfillment/v1/order"; // 测试拉单接口

    public static final String EBAY_AUTHORIZE_URL = "https://auth.ebay.com/oauth2/authorize"; // 生产授权地址
    public static final String EBAY_TOKEN_URL = "https://api.ebay.com/identity/v1/oauth2/token"; // 生产获取token地址/刷新token
    public static final String EBAY_APULL_ORDER = "https://api.ebay.com/sell/fulfillment/v1/order"; // 生产拉单接口

    public static final String AMAZON_AUTHORIZE_URL = "https://www.amazon.com/ap/oa"; // 生产授权地址
    public static final String AMAZON_TOKEN_URL= "https://api.amazon.com/auth/o2/token"; // 生产获取token地址/刷新token
    public static final String AMAZON_APULL_ORDER = "https://api.amzon.com/orders/v0/orders"; // 生产获取订单接口
    // ebay-end


    /***
     *
     * @param thirdPartyType 平台类型 UPS Fedex Ebay Amazon Walmart NEWegg Magento
     * @param apiType  接口类型
     * apiType 可选如下
     *     1.UPS
     *
     *     2.Fedex
     *
     *     3.ebay
     *     EBAY_AUTHORIZE_URL Ebay授权地址
     *     EBAY_TOKEN_URL Ebay获取TOKEN地址
     *     EBAY_APULL_ORDER  Ebay拉取订单接口
     *     4.Amazon
     *
     *     5.Walmart
     *
     *     6.NEWegg
     *
     *     7.Magento
     * @return
     */
    public static String ProductionOrTest(String thirdPartyType,String apiType) {
        String url = ""; // 返回的接口地址
        String productionOrTestType = "Test"; // 是否生产环境 可选值 Production  Test
        if(productionOrTestType.equals("Production")){ // 生产
            if(thirdPartyType.equals("UPS")){
                if(apiType.equals("UPS_ADDRESS_VALIDATION")){
                    url = UPS_ADDRESS_VALIDATION;
                }else  if(apiType.equals("UPS_TOKEN_URL")){
                    url = UPS_TOKEN_URL;
                }else  if(apiType.equals("UPS_FREIGHT_SHIPMENTS")){
                    url = UPS_FREIGHT_SHIPMENTS;
                }else  if(apiType.equals("UPS_LANDED_COST")){
                    url = UPS_LANDED_COST;
                }
            }else if (thirdPartyType.equals("Fedex")){
                if(apiType.equals("FEDEX_ADDRESS_VALIDATION")){
                    url = FEDEX_ADDRESS_VALIDATION;
                }else  if(apiType.equals("FEDEX_FREIGHT_SHIPMENTS")){
                    url = FEDEX_FREIGHT_SHIPMENTS;
                }else  if(apiType.equals("FEDEX_UTIL_ADDRESS_VALIDATION")){
                    url = FEDEX_UTIL_ADDRESS_VALIDATION;
                }else  if(apiType.equals("FEDEX_UTIL_AIR_LIFT")){
                    url = FEDEX_UTIL_AIR_LIFT;
                }else  if(apiType.equals("FEDEX_UTIL_LAND_CARRIAGE")){
                    url = FEDEX_UTIL_LAND_CARRIAGE;
                }else if(apiType.equals("FEDEX_UTIL_RATE_SERVICE")){
                    url = FEDEX_UTIL_RATE_SERVICE;
                }
            }else if (thirdPartyType.equals("Ebay")){
                    if(apiType.equals("EBAY_AUTHORIZE_URL")){
                        url = EBAY_AUTHORIZE_URL;
                    }else  if(apiType.equals("EBAY_TOKEN_URL")){
                        url = EBAY_TOKEN_URL;
                    }else  if(apiType.equals("EBAY_APULL_ORDER")){
                        url = EBAY_APULL_ORDER;
                    }
            }else if (thirdPartyType.equals("Amazon")){
            }else if (thirdPartyType.equals("Walmart")){
            }else if (thirdPartyType.equals("NEWegg")){
            }else if (thirdPartyType.equals("Magento")){
            }
        }else if(productionOrTestType.equals("Test")){
            if(thirdPartyType.equals("UPS")){
                if(apiType.equals("UPS_ADDRESS_VALIDATION")){
                    url = TEST_UPS_ADDRESS_VALIDATION;
                }else  if(apiType.equals("UPS_TOKEN_URL")){
                    url = TEST_UPS_TOKEN_URL;
                }else  if(apiType.equals("UPS_FREIGHT_SHIPMENTS")){
                    url = TEST_UPS_FREIGHT_SHIPMENTS;
                }else  if(apiType.equals("UPS_LANDED_COST")){
                    url = TEST_UPS_LANDED_COST;
                }
            }else if (thirdPartyType.equals("Fedex")){
                if(apiType.equals("FEDEX_ADDRESS_VALIDATION")){
                    url = FEDEX_ADDRESS_VALIDATION;
                }else  if(apiType.equals("FEDEX_FREIGHT_SHIPMENTS")){
                    url = FEDEX_FREIGHT_SHIPMENTS;
                }else  if(apiType.equals("FEDEX_UTIL_ADDRESS_VALIDATION")){
                    url = FEDEX_UTIL_ADDRESS_VALIDATION;
                }else  if(apiType.equals("FEDEX_UTIL_AIR_LIFT")){
                    url = FEDEX_UTIL_AIR_LIFT;
                }else  if(apiType.equals("FEDEX_UTIL_LAND_CARRIAGE")){
                    url = FEDEX_UTIL_LAND_CARRIAGE;
                }else if(apiType.equals("FEDEX_UTIL_RATE_SERVICE")){
                    url = FEDEX_UTIL_RATE_SERVICE;
                }
            }else if (thirdPartyType.equals("Ebay")){
                if(apiType.equals("EBAY_AUTHORIZE_URL")){
                    url = TEST_EBAY_AUTHORIZE_URL;
                }else  if(apiType.equals("EBAY_TOKEN_URL")){
                    url = TEST_EBAY_TOKEN_URL;
                }else  if(apiType.equals("EBAY_APULL_ORDER")){
                    url = TEST_EBAY_APULL_ORDER;
                }
            }else if (thirdPartyType.equals("Amazon")){
                if(apiType.equals("AMAZON_AUTHORIZE_URL")){
                    url = AMAZON_AUTHORIZE_URL;
                }else  if(apiType.equals("AMAZON_TOKEN_URL")){
                    url = AMAZON_TOKEN_URL;
                }else  if(apiType.equals("AMAZON_APULL_ORDER")){
                    url = AMAZON_APULL_ORDER;
                }
            }else if (thirdPartyType.equals("Walmart")){
            }else if (thirdPartyType.equals("NEWegg")){
            }else if (thirdPartyType.equals("Magento")){
            }
        }












        return url;
    }
}
