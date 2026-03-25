package com.base.modules.jeeoms.util.orderPull;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import org.apache.http.HttpEntity;
import org.apache.http.client.config.RequestConfig;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpPut;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;

import java.io.IOException;

/**
 *
 */
public class MagentoUtil {


    //获取已下达订单
    public static String getPlacedOrders(String hosturl,String authorization,String secretKey,String contentType,String accept,
                                         String operationType,String sellerid,String version) throws IOException {
        RequestConfig clientConfig = RequestConfig.custom().setConnectionRequestTimeout(30000).setSocketTimeout(30000).setConnectTimeout(30000).build();
        CloseableHttpClient client = HttpClients.custom().setDefaultRequestConfig(clientConfig).build();

        HttpPut httpPut =new HttpPut(hosturl);
        httpPut.addHeader("sellerid",sellerid);
        httpPut.addHeader("version",version);
        httpPut.addHeader("token",null);
        httpPut.setEntity(new StringEntity(operationType,"utf-8"));
        CloseableHttpResponse execute = client.execute(httpPut);//发送请求
        JSONObject jsonObject = null;
        int statusCode = execute.getStatusLine().getStatusCode();
        //if (statusCode == 200){
            HttpEntity entity = execute.getEntity();
            //String s = EntityUtils.toString(entity);
            String s="{\"ResponseDate\":\"01/05/2022 14:16:28\",\"Memo\":\"\",\"IsSuccess\":true,\"OperationType\":\"GetOrderInfoResponse\",\"SellerID\":\"A2EU\",\"ResponseBody\":{\"PageInfo\":{\"TotalCount\":1,\"TotalPageCount\":1,\"PageIndex\":1,\"PageSize\":100},\"OrderInfoList\":[{\"SellerID\":\"A2EU\",\"OrderNumber\":511952652,\"InvoiceNumber\":0,\"OrderDownloaded\":false,\"OrderDate\":\"11/10/2021 19:12:33\",\"OrderStatus\":4,\"OrderStatusDescription\":\"Voided\",\"CustomerName\":\"tesstordend testtordend\",\"CustomerPhoneNumber\":\"523-534-5234\",\"CustomerEmailAddress\":\"cusa.q7zw1u4erbgt9e@marketplace.newegg.com\",\"ShipToAddress1\":\"17708 Rowland St\",\"ShipToAddress2\":\"Test32\",\"ShipToCityName\":\"Rowland Heights\",\"ShipToStateCode\":\"CA\",\"ShipToZipCode\":\"91748-1119\",\"ShipToCountryCode\":\"UNITED STATES\",\"ShipService\":\"Standard Shipping (5-7 business days)\",\"ShipToFirstName\":\"tesstordend\",\"ShipToLastName\":\"testtordend\",\"ShipToCompany\":\"update 0012 test021\",\"OrderItemAmount\":0.02,\"ShippingAmount\":0,\"DiscountAmount\":0,\"RefundAmount\":0,\"OrderTotalAmount\":0.02,\"OrderQty\":2,\"IsAutoVoid\":false,\"SalesChannel\":0,\"FulfillmentOption\":0,\"ItemInfoList\":[{\"SellerPartNumber\":\"TT20-PU-Cloud9\",\"NeweggItemNumber\":\"BL001\",\"MfrPartNumber\":\"27155422019684\",\"UPCCode\":\"\",\"Description\":\"Bath Towel\",\"OrderedQty\":1,\"ShippedQty\":0,\"UnitPrice\":0.01,\"ExtendUnitPrice\":0.01,\"ExtendShippingCharge\":0,\"Status\":3,\"StatusDescription\":\"Cancelled\",\"AutoRegWarranty\":false}],\"PackageInfoList\":[]}]}}";
            //String s="{\"ResponseDate\":\"01/05/2022 14:16:28\",\"Memo\":\"\",\"IsSuccess\":true,\"OperationType\":\"GetOrderInfoResponse\",\"SellerID\":\"A2EU\",\"ResponseBody\":{\"PageInfo\":{\"TotalCount\":1,\"TotalPageCount\":1,\"PageIndex\":1,\"PageSize\":100},\"OrderInfoList\":[{\"SellerID\":\"A2EU\",\"OrderNumber\":511952652,\"InvoiceNumber\":0,\"OrderDownloaded\":false,\"OrderDate\":\"11/10/2021 19:12:33\",\"OrderStatus\":4,\"OrderStatusDescription\":\"Voided\",\"CustomerName\":\"tesstordend testtordend\",\"CustomerPhoneNumber\":\"523-534-5234\",\"CustomerEmailAddress\":\"cusa.q7zw1u4erbgt9e@marketplace.newegg.com\",\"ShipToAddress1\":\"17708 Rowland St\",\"ShipToAddress2\":\"Test32\",\"ShipToCityName\":\"Rowland Heights\",\"ShipToStateCode\":\"CA\",\"ShipToZipCode\":\"91748-1119\",\"ShipToCountryCode\":\"UNITED STATES\",\"ShipService\":\"Standard Shipping (5-7 business days)\",\"ShipToFirstName\":\"tesstordend\",\"ShipToLastName\":\"testtordend\",\"ShipToCompany\":\"update 0012 test021\",\"OrderItemAmount\":0.02,\"ShippingAmount\":0,\"DiscountAmount\":0,\"RefundAmount\":0,\"OrderTotalAmount\":0.02,\"OrderQty\":2,\"IsAutoVoid\":false,\"SalesChannel\":0,\"FulfillmentOption\":0,\"ItemInfoList\":[],\"PackageInfoList\":[]}]}}";
            //jsonObject = JsonUtil.transObject(JSON.parseObject(s));
            jsonObject = JSON.parseObject(s);
        //}
        if (execute != null) {
            execute.close();
        }
        if (client != null) {
            client.close();
        }
        return jsonObject.toString();
    }
}
