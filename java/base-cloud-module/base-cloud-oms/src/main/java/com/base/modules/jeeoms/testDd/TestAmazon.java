package com.base.modules.jeeoms.testDd;

import com.amazon.SellingPartnerAPIAA.AWSAuthenticationCredentials;
import com.amazon.SellingPartnerAPIAA.AWSAuthenticationCredentialsProvider;
import com.amazon.SellingPartnerAPIAA.LWAAuthorizationCredentials;
import com.ebay.sdk.ApiException;
import io.swagger.client.api.OrdersV0Api;
import io.swagger.client.api.ReportsApi;
import io.swagger.client.model.GetOrderResponse;
import io.swagger.client.model.GetOrdersResponse;
import org.json.JSONArray;
import org.json.JSONObject;
import org.json.XML;
import org.junit.Test;

import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import java.util.UUID;

/**
 * @Description: TODO
 * @author: scott
 * @date: 2022年04月16日 15:37
 */

public class TestAmazon {
    //操作说明：
    //1.首先根据swagger-codegen-cli-2.4.13.jar和json文件生成对应的项目
    //2.打包报错，加入sellingpartnerapi-aa-java-1.0.jar 依赖，<dependency>
    //            <groupId>com.google.guava</groupId>
    //            <artifactId>guava</artifactId>
    //            <version>23.6.1-jre</version>
    //        </dependency>
    //        <dependency>
    //            <groupId>com.sellingpartnerapi</groupId>
    //            <artifactId>sellingpartnerapi</artifactId>
    //            <version>1.0</version>
    //        </dependency>
    //3.properties加入<maven.test.skip>true</maven.test.skip>
    //               <maven.javadoc.skip>true</maven.javadoc.skip>
    //4.打包好的项目加入到lib包下
    private static final String ROLE_ARN = "arn:aws:iam::830009216969:role/SellerPartnerApiRole";
    private static final String APP_CLIENT_ID = "amzn1.application-oa2-client.e6b11edd028c46acxxxxxxxxx";
    private static final String APP_CLIENT_SECRET = "1da61e15dff9a0775d903ec62ae58a360c1dbc7f1ca0xxxxxxx";
    private static final String REFRESH_TOKEN="Atzr|IwEBIBmcR1mFuQa1Wrsmwhwe420CQ-KCRuzMQnQHG0MDS1E-SpSwrYwKEWeneYPTRDpo-k6emzGRPxLtZeimyuQ6RnvGuQSyKsvzsZcTsDM-jZJPe9_3ihPWxON15oAoXzva-PYMbXN-CEd4YROn_dhP9u36y5jhzmpO2ovV5w0AYFU9A7-8IyOAh61cdNPX0ULLT8S9r8YD1LmZPATc-WwgkVkDiDnwjfAL_ldmOjvUfS8Y76E1vm0wmMFH9Au5rchcLDG0mhluJghmx6a4FIeNomiFf-fcLtxxxxx";
    private static final String USER_ACCESS_KEY_ID = "AKIAWNIMHQKxxxx";
    private static final String USER_SECRET_ACCESS_KEY = "TFvcpdabWcDELCvDHUWZuXFAVZfiFpp8nQfxxxx";

    @Test
    public void getOrdersTest() throws ApiException {

        //配置AWS凭据提供程序  配置AWS凭证提供商
        AWSAuthenticationCredentialsProvider awsAuthenticationCredentialsProvider = AWSAuthenticationCredentialsProvider.builder()
                //创建IAM职权的时候会生成这个ARN
                .roleArn(ROLE_ARN)
                //唯一值，可以使用UUID
                .roleSessionName(getRandomNonce())
                .build();

        //配置AWS身份验证凭据 注意这个地方的region分北美，欧洲，远东三个AWS区域  配置AWS凭证
        AWSAuthenticationCredentials awsAuthenticationCredentials = AWSAuthenticationCredentials.builder()
                //注册成为开发者时生成的AWS访问密钥ID
                .accessKeyId(USER_ACCESS_KEY_ID)
                //注册成为开发者时生成的AWS访问密钥
                .secretKey(USER_SECRET_ACCESS_KEY)
                //注意，这里的region分北美(us-east-1)，欧洲(eu-west-1)，远东(us-west-2)
                .region("us-east-1")
                .build();

        //配置您的LWA凭据  配置LWA凭证
        LWAAuthorizationCredentials lwaAuthorizationCredentials = LWAAuthorizationCredentials.builder()
                //查看开发者信息的时候可看到LWA的客户端编码
                .clientId(APP_CLIENT_ID)
                //查看开发者信息的时候可看到LWA的客户端秘钥
                .clientSecret(APP_CLIENT_SECRET)
                //根据上面的客户端编码和客户端秘钥请求客户端令牌
                .refreshToken(REFRESH_TOKEN)
                .endpoint("https://api.amazon.com/auth/o2/token")
                .build();

        OrdersV0Api ordersV0Api = new OrdersV0Api.Builder()
                .awsAuthenticationCredentialsProvider(awsAuthenticationCredentialsProvider)
                .lwaAuthorizationCredentials(lwaAuthorizationCredentials)
                .awsAuthenticationCredentials(awsAuthenticationCredentials)
                //注意，这里的endpoint分北美，欧洲，远东三个地域，每个区域的链接是不一样的
                //北美，https://sellingpartnerapi-na.amazon.com
                //欧洲，https://sellingpartnerapi-eu.amazon.com
                //远东，https://sellingpartnerapi-fe.amazon.com
                .endpoint("https://sellingpartnerapi-na.amazon.com")
                .build();
//        GetOrdersResponse orders = ordersV0Api.getOrders();

        System.out.println("开始请求接口");
        try {
            GetOrderResponse order = ordersV0Api.getOrder("111-5635427-13442xx");
        } catch (io.swagger.client.ApiException e) {
            e.printStackTrace();
        }

        List<String> marketplaceIds = Arrays.asList("ATVPDKIKX0DER");
        GetOrdersResponse orders = null;

        //marketplaceIds 卖家注册销售的任何市场
        try {
            orders = ordersV0Api.getOrders(marketplaceIds,null,null,null,
                    null,null,null,null,null,
                    null,null,null,null,null,
                    null,null,null);
        } catch (io.swagger.client.ApiException e) {
            e.printStackTrace();
        }

        //ReportsApi来自swagger-java-client-1.0.0.jar  未给它重命名
        ReportsApi reportsApi = new ReportsApi.Builder().awsAuthenticationCredentials(awsAuthenticationCredentials)
                .awsAuthenticationCredentialsProvider(awsAuthenticationCredentialsProvider)
                .lwaAuthorizationCredentials(lwaAuthorizationCredentials)
                .endpoint("https://sellingpartnerapi-na.amazon.com")//请求地区
                .build();
        System.out.println("响应结束,响应数据为：" + reportsApi);
    }

    /**
     * 获取随机字符串
     *
     * @return String
     */
    private String getRandomNonce() {
        return UUID.randomUUID().toString().replace("-", "");
    }

    /*//获取已下达订单
    public String getPlacedOrders(String clientSecret,String clientId,String tokenAPIURL,String svcName,String grantFeed,String token) throws IOException {
        String str = clientId+ ":" + clientSecret;
        RequestConfig clientConfig = RequestConfig.custom().setConnectionRequestTimeout(30000).setSocketTimeout(30000).setConnectTimeout(30000).build();
        CloseableHttpClient client = HttpClients.custom().setDefaultRequestConfig(clientConfig).build();

        HttpGet httpGet = new HttpGet(tokenAPIURL);
        httpGet.addHeader("Authorization", "Basic " + Base64.encodeBase64String(str.getBytes()));
        httpGet.addHeader("Content-Type", "application/x-www-form-urlencoded");
        httpGet.addHeader("WM_SVC.NAME", svcName);
        httpGet.addHeader("WM_QOS.CORRELATION_ID", UUID.randomUUID().toString());
        httpGet.addHeader("WM_SEC.ACCESS_TOKEN", token);

        CloseableHttpResponse execute = client.execute(httpGet);
        JSONObject jsonObject = null;
        int statusCode = execute.getStatusLine().getStatusCode();
        if (statusCode == 200){
            HttpEntity entity = execute.getEntity();
            String s = EntityUtils.toString(entity);
            jsonObject = XML.toJSONObject(s);
        }
        if (execute != null) {
            execute.close();
        }
        if (client != null) {
            client.close();
        }
        return jsonObject.toString();
    }*/

    @Test
    public void test3() {

        String xml = "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>\n" +
                "<ns3:list xmlns:ns2=\"http://walmart.com/mp/orders\" xmlns:ns3=\"http://walmart.com/mp/v3/orders\" xmlns:ns4=\"com.walmart.services.common.model.money\" xmlns:ns5=\"com.walmart.services.common.model.name\" xmlns:ns6=\"com.walmart.services.common.model.address\" xmlns:ns7=\"com.walmart.services.common.model.address.validation\" xmlns:ns8=\"http://walmart.com/\">\n" +
                "    <ns3:meta>\n" +
                "        <ns3:totalCount>78449</ns3:totalCount>\n" +
                "        <ns3:limit>10</ns3:limit>\n" +
                "        <ns3:nextCursor>?limit=10&amp;hasMoreElements=true&amp;soIndex=78449&amp;poIndex=10&amp;partnerId=100009&amp;sellerId=8&amp;status=Created&amp;createdStartDate=2013-08-16&amp;createdEndDate=2019-10-24T17:41:15.701Z</ns3:nextCursor>\n" +
                "    </ns3:meta>\n" +
                "    <ns3:elements>\n" +
                "        <ns3:order>\n" +
                "            <ns3:purchaseOrderId>4792982839409</ns3:purchaseOrderId>\n" +
                "            <ns3:customerOrderId>5681962097195</ns3:customerOrderId>\n" +
                "            <ns3:customerEmailId>9336DEB95193429EA032F07770C3E48A@relay.walmart.com</ns3:customerEmailId>\n" +
                "            <ns3:orderType>REPLACEMENT</ns3:orderType>\n" +
                "            <ns3:originalCustomerOrderID>1234567891234</ns3:originalCustomerOrderID>\n" +
                "            <ns3:orderDate>2019-10-24T07:52:30.000Z</ns3:orderDate>\n" +
                "            <ns3:shippingInfo>\n" +
                "                <ns3:phone>7992381678</ns3:phone>\n" +
                "                <ns3:estimatedDeliveryDate>2019-10-29T19:00:00.000Z</ns3:estimatedDeliveryDate>\n" +
                "                <ns3:estimatedShipDate>2019-10-26T06:00:00.000Z</ns3:estimatedShipDate>\n" +
                "                <ns3:methodCode>Express</ns3:methodCode>\n" +
                "                <ns3:postalAddress>\n" +
                "                    <ns3:name>SFirst1340778269137n SLast1340778269137n</ns3:name>\n" +
                "                    <ns3:address1>13227 City Square Dr</ns3:address1>\n" +
                "                    <ns3:city>Jacksonville</ns3:city>\n" +
                "                    <ns3:state>CA</ns3:state>\n" +
                "                    <ns3:postalCode>12901</ns3:postalCode>\n" +
                "                    <ns3:country>USA</ns3:country>\n" +
                "                    <ns3:addressType>RESIDENTIAL</ns3:addressType>\n" +
                "                </ns3:postalAddress>\n" +
                "            </ns3:shippingInfo>\n" +
                "            <ns3:orderLines>\n" +
                "                <ns3:orderLine>\n" +
                "                    <ns3:lineNumber>3</ns3:lineNumber>\n" +
                "                    <ns3:item>\n" +
                "                        <ns3:productName>Dummystresstest_MP_Home_29</ns3:productName>\n" +
                "                        <ns3:sku>StressTestHome_29</ns3:sku>\n" +
                "                    </ns3:item>\n" +
                "                    <ns3:charges>\n" +
                "                        <ns3:charge>\n" +
                "                            <ns3:chargeType>PRODUCT</ns3:chargeType>\n" +
                "                            <ns3:chargeName>ItemPrice</ns3:chargeName>\n" +
                "                            <ns3:chargeAmount>\n" +
                "                                <ns3:currency>USD</ns3:currency>\n" +
                "                                <ns3:amount>99.00</ns3:amount>\n" +
                "                            </ns3:chargeAmount>\n" +
                "                            <ns3:tax>\n" +
                "                                <ns3:taxName>Tax1</ns3:taxName>\n" +
                "                                <ns3:taxAmount>\n" +
                "                                    <ns3:currency>USD</ns3:currency>\n" +
                "                                    <ns3:amount>7.92</ns3:amount>\n" +
                "                                </ns3:taxAmount>\n" +
                "                            </ns3:tax>\n" +
                "                        </ns3:charge>\n" +
                "                        <ns3:charge>\n" +
                "                            <ns3:chargeType>SHIPPING</ns3:chargeType>\n" +
                "                            <ns3:chargeName>Shipping</ns3:chargeName>\n" +
                "                            <ns3:chargeAmount>\n" +
                "                                <ns3:currency>USD</ns3:currency>\n" +
                "                                <ns3:amount>60.00</ns3:amount>\n" +
                "                            </ns3:chargeAmount>\n" +
                "                        </ns3:charge>\n" +
                "                    </ns3:charges>\n" +
                "                    <ns3:orderLineQuantity>\n" +
                "                        <ns3:unitOfMeasurement>EACH</ns3:unitOfMeasurement>\n" +
                "                        <ns3:amount>1</ns3:amount>\n" +
                "                    </ns3:orderLineQuantity>\n" +
                "                    <ns3:statusDate>2019-10-24T07:55:48.000Z</ns3:statusDate>\n" +
                "                    <ns3:orderLineStatuses>\n" +
                "                        <ns3:orderLineStatus>\n" +
                "                            <ns3:status>Created</ns3:status>\n" +
                "                            <ns3:statusQuantity>\n" +
                "                                <ns3:unitOfMeasurement>EACH</ns3:unitOfMeasurement>\n" +
                "                                <ns3:amount>1</ns3:amount>\n" +
                "                            </ns3:statusQuantity>\n" +
                "                        </ns3:orderLineStatus>\n" +
                "                    </ns3:orderLineStatuses>\n" +
                "                    <ns3:fulfillment>\n" +
                "                        <ns3:fulfillmentOption>S2H</ns3:fulfillmentOption>\n" +
                "                        <ns3:shipMethod>EXPEDITED</ns3:shipMethod>\n" +
                "                        <ns3:pickUpDateTime>2019-10-28T19:00:00.000Z</ns3:pickUpDateTime>\n" +
                "                    </ns3:fulfillment>\n" +
                "                </ns3:orderLine>\n" +
                "            </ns3:orderLines>\n" +
                "            <ns3:shipNode/>\n" +
                "        </ns3:order>\n" +
                "        <ns3:order>\n" +
                "            <ns3:purchaseOrderId>2792982839545</ns3:purchaseOrderId>\n" +
                "            <ns3:customerOrderId>5681963507621</ns3:customerOrderId>\n" +
                "            <ns3:customerEmailId>608603150B4049338B773566484C0591@relay.walmart.com</ns3:customerEmailId>\n" +
                "            <ns3:orderType>REGULAR</ns3:orderType>\n" +
                "            <ns3:orderDate>2019-10-24T07:52:19.000Z</ns3:orderDate>\n" +
                "            <ns3:shippingInfo>\n" +
                "                <ns3:phone>7998673792</ns3:phone>\n" +
                "                <ns3:estimatedDeliveryDate>2019-10-29T19:00:00.000Z</ns3:estimatedDeliveryDate>\n" +
                "                <ns3:estimatedShipDate>2019-10-26T06:00:00.000Z</ns3:estimatedShipDate>\n" +
                "                <ns3:methodCode>Express</ns3:methodCode>\n" +
                "                <ns3:postalAddress>\n" +
                "                    <ns3:name>SFirst1340778269137n SLast1340778269137n</ns3:name>\n" +
                "                    <ns3:address1>2200 Wheatsheaf Ln</ns3:address1>\n" +
                "                    <ns3:city>Philadelphia</ns3:city>\n" +
                "                    <ns3:state>CA</ns3:state>\n" +
                "                    <ns3:postalCode>28078</ns3:postalCode>\n" +
                "                    <ns3:country>USA</ns3:country>\n" +
                "                    <ns3:addressType>RESIDENTIAL</ns3:addressType>\n" +
                "                </ns3:postalAddress>\n" +
                "            </ns3:shippingInfo>\n" +
                "            <ns3:orderLines>\n" +
                "                <ns3:orderLine>\n" +
                "                    <ns3:lineNumber>11</ns3:lineNumber>\n" +
                "                    <ns3:item>\n" +
                "                        <ns3:productName>Dummystresstest_MP_Home_55</ns3:productName>\n" +
                "                        <ns3:sku>StressTestHome_55</ns3:sku>\n" +
                "                    </ns3:item>\n" +
                "                    <ns3:charges>\n" +
                "                        <ns3:charge>\n" +
                "                            <ns3:chargeType>PRODUCT</ns3:chargeType>\n" +
                "                            <ns3:chargeName>ItemPrice</ns3:chargeName>\n" +
                "                            <ns3:chargeAmount>\n" +
                "                                <ns3:currency>USD</ns3:currency>\n" +
                "                                <ns3:amount>99.00</ns3:amount>\n" +
                "                            </ns3:chargeAmount>\n" +
                "                        </ns3:charge>\n" +
                "                        <ns3:charge>\n" +
                "                            <ns3:chargeType>SHIPPING</ns3:chargeType>\n" +
                "                            <ns3:chargeName>Shipping</ns3:chargeName>\n" +
                "                            <ns3:chargeAmount>\n" +
                "                                <ns3:currency>USD</ns3:currency>\n" +
                "                                <ns3:amount>60.00</ns3:amount>\n" +
                "                            </ns3:chargeAmount>\n" +
                "                        </ns3:charge>\n" +
                "                    </ns3:charges>\n" +
                "                    <ns3:orderLineQuantity>\n" +
                "                        <ns3:unitOfMeasurement>EACH</ns3:unitOfMeasurement>\n" +
                "                        <ns3:amount>1</ns3:amount>\n" +
                "                    </ns3:orderLineQuantity>\n" +
                "                    <ns3:statusDate>2019-10-24T07:56:03.000Z</ns3:statusDate>\n" +
                "                    <ns3:orderLineStatuses>\n" +
                "                        <ns3:orderLineStatus>\n" +
                "                            <ns3:status>Created</ns3:status>\n" +
                "                            <ns3:statusQuantity>\n" +
                "                                <ns3:unitOfMeasurement>EACH</ns3:unitOfMeasurement>\n" +
                "                                <ns3:amount>1</ns3:amount>\n" +
                "                            </ns3:statusQuantity>\n" +
                "                        </ns3:orderLineStatus>\n" +
                "                    </ns3:orderLineStatuses>\n" +
                "                    <ns3:fulfillment>\n" +
                "                        <ns3:fulfillmentOption>S2H</ns3:fulfillmentOption>\n" +
                "                        <ns3:shipMethod>EXPEDITED</ns3:shipMethod>\n" +
                "                        <ns3:pickUpDateTime>2019-10-28T19:00:00.000Z</ns3:pickUpDateTime>\n" +
                "                    </ns3:fulfillment>\n" +
                "                </ns3:orderLine>\n" +
                "            </ns3:orderLines>\n" +
                "            <ns3:shipNode/>\n" +
                "        </ns3:order>\n" +
                "        <ns3:order>\n" +
                "            <ns3:purchaseOrderId>2792982839414</ns3:purchaseOrderId>\n" +
                "            <ns3:customerOrderId>5681962895313</ns3:customerOrderId>\n" +
                "            <ns3:customerEmailId>BC058103AF6C400E99FDEC95795F16AF@relay.walmart.com</ns3:customerEmailId>\n" +
                "            <ns3:orderType>REPLACEMENT</ns3:orderType>\n" +
                "            <ns3:originalCustomerOrderID>1234567891235</ns3:originalCustomerOrderID>\n" +
                "            <ns3:orderDate>2019-10-24T07:52:18.000Z</ns3:orderDate>\n" +
                "            <ns3:shippingInfo>\n" +
                "                <ns3:phone>7998211844</ns3:phone>\n" +
                "                <ns3:estimatedDeliveryDate>2019-10-29T19:00:00.000Z</ns3:estimatedDeliveryDate>\n" +
                "                <ns3:estimatedShipDate>2019-10-26T06:00:00.000Z</ns3:estimatedShipDate>\n" +
                "                <ns3:methodCode>Express</ns3:methodCode>\n" +
                "                <ns3:postalAddress>\n" +
                "                    <ns3:name>SFirst1340778912575r SLast1340778912575r</ns3:name>\n" +
                "                    <ns3:address1>444 Castro St</ns3:address1>\n" +
                "                    <ns3:city>Mountain View</ns3:city>\n" +
                "                    <ns3:state>CA</ns3:state>\n" +
                "                    <ns3:postalCode>94041</ns3:postalCode>\n" +
                "                    <ns3:country>USA</ns3:country>\n" +
                "                    <ns3:addressType>RESIDENTIAL</ns3:addressType>\n" +
                "                </ns3:postalAddress>\n" +
                "            </ns3:shippingInfo>\n" +
                "            <ns3:orderLines>\n" +
                "                <ns3:orderLine>\n" +
                "                    <ns3:lineNumber>4</ns3:lineNumber>\n" +
                "                    <ns3:item>\n" +
                "                        <ns3:productName>Dummystresstest_MP_Home_13</ns3:productName>\n" +
                "                        <ns3:sku>StressTestHome_13</ns3:sku>\n" +
                "                    </ns3:item>\n" +
                "                    <ns3:charges>\n" +
                "                        <ns3:charge>\n" +
                "                            <ns3:chargeType>PRODUCT</ns3:chargeType>\n" +
                "                            <ns3:chargeName>ItemPrice</ns3:chargeName>\n" +
                "                            <ns3:chargeAmount>\n" +
                "                                <ns3:currency>USD</ns3:currency>\n" +
                "                                <ns3:amount>99.00</ns3:amount>\n" +
                "                            </ns3:chargeAmount>\n" +
                "                            <ns3:tax>\n" +
                "                                <ns3:taxName>Tax1</ns3:taxName>\n" +
                "                                <ns3:taxAmount>\n" +
                "                                    <ns3:currency>USD</ns3:currency>\n" +
                "                                    <ns3:amount>8.89</ns3:amount>\n" +
                "                                </ns3:taxAmount>\n" +
                "                            </ns3:tax>\n" +
                "                        </ns3:charge>\n" +
                "                        <ns3:charge>\n" +
                "                            <ns3:chargeType>SHIPPING</ns3:chargeType>\n" +
                "                            <ns3:chargeName>Shipping</ns3:chargeName>\n" +
                "                            <ns3:chargeAmount>\n" +
                "                                <ns3:currency>USD</ns3:currency>\n" +
                "                                <ns3:amount>60.00</ns3:amount>\n" +
                "                            </ns3:chargeAmount>\n" +
                "                        </ns3:charge>\n" +
                "                    </ns3:charges>\n" +
                "                    <ns3:orderLineQuantity>\n" +
                "                        <ns3:unitOfMeasurement>EACH</ns3:unitOfMeasurement>\n" +
                "                        <ns3:amount>1</ns3:amount>\n" +
                "                    </ns3:orderLineQuantity>\n" +
                "                    <ns3:statusDate>2019-10-24T07:55:47.000Z</ns3:statusDate>\n" +
                "                    <ns3:orderLineStatuses>\n" +
                "                        <ns3:orderLineStatus>\n" +
                "                            <ns3:status>Created</ns3:status>\n" +
                "                            <ns3:statusQuantity>\n" +
                "                                <ns3:unitOfMeasurement>EACH</ns3:unitOfMeasurement>\n" +
                "                                <ns3:amount>1</ns3:amount>\n" +
                "                            </ns3:statusQuantity>\n" +
                "                        </ns3:orderLineStatus>\n" +
                "                    </ns3:orderLineStatuses>\n" +
                "                    <ns3:fulfillment>\n" +
                "                        <ns3:fulfillmentOption>S2H</ns3:fulfillmentOption>\n" +
                "                        <ns3:shipMethod>EXPEDITED</ns3:shipMethod>\n" +
                "                        <ns3:pickUpDateTime>2019-10-28T19:00:00.000Z</ns3:pickUpDateTime>\n" +
                "                    </ns3:fulfillment>\n" +
                "                </ns3:orderLine>\n" +
                "            </ns3:orderLines>\n" +
                "            <ns3:shipNode/>\n" +
                "        </ns3:order>\n" +
                "        <ns3:order>\n" +
                "            <ns3:purchaseOrderId>4792982839305</ns3:purchaseOrderId>\n" +
                "            <ns3:customerOrderId>5681962393943</ns3:customerOrderId>\n" +
                "            <ns3:customerEmailId>B100013EF5B6415E97F13A1E2F76D33E@relay.walmart.com</ns3:customerEmailId>\n" +
                "            <ns3:orderType>REPLACEMENT</ns3:orderType>\n" +
                "            <ns3:originalCustomerOrderID>1234567891236</ns3:originalCustomerOrderID>\n" +
                "            <ns3:orderDate>2019-10-24T07:52:17.000Z</ns3:orderDate>\n" +
                "            <ns3:shippingInfo>\n" +
                "                <ns3:phone>7997281822</ns3:phone>\n" +
                "                <ns3:estimatedDeliveryDate>2019-10-29T19:00:00.000Z</ns3:estimatedDeliveryDate>\n" +
                "                <ns3:estimatedShipDate>2019-10-26T06:00:00.000Z</ns3:estimatedShipDate>\n" +
                "                <ns3:methodCode>Express</ns3:methodCode>\n" +
                "                <ns3:postalAddress>\n" +
                "                    <ns3:name>SFirst1340778914882k SLast1340778914882k</ns3:name>\n" +
                "                    <ns3:address1>444 Castro St</ns3:address1>\n" +
                "                    <ns3:city>Mountain View</ns3:city>\n" +
                "                    <ns3:state>CA</ns3:state>\n" +
                "                    <ns3:postalCode>94041</ns3:postalCode>\n" +
                "                    <ns3:country>USA</ns3:country>\n" +
                "                    <ns3:addressType>RESIDENTIAL</ns3:addressType>\n" +
                "                </ns3:postalAddress>\n" +
                "            </ns3:shippingInfo>\n" +
                "            <ns3:orderLines>\n" +
                "                <ns3:orderLine>\n" +
                "                    <ns3:lineNumber>4</ns3:lineNumber>\n" +
                "                    <ns3:item>\n" +
                "                        <ns3:productName>Dummystresstest_MP_Home_31</ns3:productName>\n" +
                "                        <ns3:sku>StressTestHome_31</ns3:sku>\n" +
                "                    </ns3:item>\n" +
                "                    <ns3:charges>\n" +
                "                        <ns3:charge>\n" +
                "                            <ns3:chargeType>PRODUCT</ns3:chargeType>\n" +
                "                            <ns3:chargeName>ItemPrice</ns3:chargeName>\n" +
                "                            <ns3:chargeAmount>\n" +
                "                                <ns3:currency>USD</ns3:currency>\n" +
                "                                <ns3:amount>99.00</ns3:amount>\n" +
                "                            </ns3:chargeAmount>\n" +
                "                            <ns3:tax>\n" +
                "                                <ns3:taxName>Tax1</ns3:taxName>\n" +
                "                                <ns3:taxAmount>\n" +
                "                                    <ns3:currency>USD</ns3:currency>\n" +
                "                                    <ns3:amount>8.90</ns3:amount>\n" +
                "                                </ns3:taxAmount>\n" +
                "                            </ns3:tax>\n" +
                "                        </ns3:charge>\n" +
                "                        <ns3:charge>\n" +
                "                            <ns3:chargeType>SHIPPING</ns3:chargeType>\n" +
                "                            <ns3:chargeName>Shipping</ns3:chargeName>\n" +
                "                            <ns3:chargeAmount>\n" +
                "                                <ns3:currency>USD</ns3:currency>\n" +
                "                                <ns3:amount>60.00</ns3:amount>\n" +
                "                            </ns3:chargeAmount>\n" +
                "                        </ns3:charge>\n" +
                "                    </ns3:charges>\n" +
                "                    <ns3:orderLineQuantity>\n" +
                "                        <ns3:unitOfMeasurement>EACH</ns3:unitOfMeasurement>\n" +
                "                        <ns3:amount>1</ns3:amount>\n" +
                "                    </ns3:orderLineQuantity>\n" +
                "                    <ns3:statusDate>2019-10-24T07:55:46.000Z</ns3:statusDate>\n" +
                "                    <ns3:orderLineStatuses>\n" +
                "                        <ns3:orderLineStatus>\n" +
                "                            <ns3:status>Created</ns3:status>\n" +
                "                            <ns3:statusQuantity>\n" +
                "                                <ns3:unitOfMeasurement>EACH</ns3:unitOfMeasurement>\n" +
                "                                <ns3:amount>1</ns3:amount>\n" +
                "                            </ns3:statusQuantity>\n" +
                "                        </ns3:orderLineStatus>\n" +
                "                    </ns3:orderLineStatuses>\n" +
                "                    <ns3:fulfillment>\n" +
                "                        <ns3:fulfillmentOption>S2H</ns3:fulfillmentOption>\n" +
                "                        <ns3:shipMethod>EXPEDITED</ns3:shipMethod>\n" +
                "                        <ns3:pickUpDateTime>2019-10-28T19:00:00.000Z</ns3:pickUpDateTime>\n" +
                "                    </ns3:fulfillment>\n" +
                "                </ns3:orderLine>\n" +
                "            </ns3:orderLines>\n" +
                "            <ns3:shipNode/>\n" +
                "        </ns3:order>\n" +
                "        <ns3:order>\n" +
                "            <ns3:purchaseOrderId>4792982839157</ns3:purchaseOrderId>\n" +
                "            <ns3:customerOrderId>5681962094947</ns3:customerOrderId>\n" +
                "            <ns3:customerEmailId>F26C0523EB674390ABD87D8148A9CF9A@relay.walmart.com</ns3:customerEmailId>\n" +
                "            <ns3:orderType>REPLACEMENT</ns3:orderType>\n" +
                "            <ns3:originalCustomerOrderID>1234567891237</ns3:originalCustomerOrderID>\n" +
                "            <ns3:orderDate>2019-10-24T07:52:16.000Z</ns3:orderDate>\n" +
                "            <ns3:shippingInfo>\n" +
                "                <ns3:phone>7994363541</ns3:phone>\n" +
                "                <ns3:estimatedDeliveryDate>2019-10-29T19:00:00.000Z</ns3:estimatedDeliveryDate>\n" +
                "                <ns3:estimatedShipDate>2019-10-26T06:00:00.000Z</ns3:estimatedShipDate>\n" +
                "                <ns3:methodCode>Express</ns3:methodCode>\n" +
                "                <ns3:postalAddress>\n" +
                "                    <ns3:name>SFirst1340778269137n SLast1340778269137nt</ns3:name>\n" +
                "                    <ns3:address1>14507 Plank Rd</ns3:address1>\n" +
                "                    <ns3:city>Baker</ns3:city>\n" +
                "                    <ns3:state>CA</ns3:state>\n" +
                "                    <ns3:postalCode>70714</ns3:postalCode>\n" +
                "                    <ns3:country>USA</ns3:country>\n" +
                "                    <ns3:addressType>RESIDENTIAL</ns3:addressType>\n" +
                "                </ns3:postalAddress>\n" +
                "            </ns3:shippingInfo>\n" +
                "            <ns3:orderLines>\n" +
                "                <ns3:orderLine>\n" +
                "                    <ns3:lineNumber>3</ns3:lineNumber>\n" +
                "                    <ns3:item>\n" +
                "                        <ns3:productName>Dummystresstest_MP_Home_55</ns3:productName>\n" +
                "                        <ns3:sku>StressTestHome_55</ns3:sku>\n" +
                "                    </ns3:item>\n" +
                "                    <ns3:charges>\n" +
                "                        <ns3:charge>\n" +
                "                            <ns3:chargeType>PRODUCT</ns3:chargeType>\n" +
                "                            <ns3:chargeName>ItemPrice</ns3:chargeName>\n" +
                "                            <ns3:chargeAmount>\n" +
                "                                <ns3:currency>USD</ns3:currency>\n" +
                "                                <ns3:amount>99.00</ns3:amount>\n" +
                "                            </ns3:chargeAmount>\n" +
                "                        </ns3:charge>\n" +
                "                        <ns3:charge>\n" +
                "                            <ns3:chargeType>SHIPPING</ns3:chargeType>\n" +
                "                            <ns3:chargeName>Shipping</ns3:chargeName>\n" +
                "                            <ns3:chargeAmount>\n" +
                "                                <ns3:currency>USD</ns3:currency>\n" +
                "                                <ns3:amount>60.00</ns3:amount>\n" +
                "                            </ns3:chargeAmount>\n" +
                "                        </ns3:charge>\n" +
                "                    </ns3:charges>\n" +
                "                    <ns3:orderLineQuantity>\n" +
                "                        <ns3:unitOfMeasurement>EACH</ns3:unitOfMeasurement>\n" +
                "                        <ns3:amount>1</ns3:amount>\n" +
                "                    </ns3:orderLineQuantity>\n" +
                "                    <ns3:statusDate>2019-10-24T07:55:32.000Z</ns3:statusDate>\n" +
                "                    <ns3:orderLineStatuses>\n" +
                "                        <ns3:orderLineStatus>\n" +
                "                            <ns3:status>Created</ns3:status>\n" +
                "                            <ns3:statusQuantity>\n" +
                "                                <ns3:unitOfMeasurement>EACH</ns3:unitOfMeasurement>\n" +
                "                                <ns3:amount>1</ns3:amount>\n" +
                "                            </ns3:statusQuantity>\n" +
                "                        </ns3:orderLineStatus>\n" +
                "                    </ns3:orderLineStatuses>\n" +
                "                    <ns3:fulfillment>\n" +
                "                        <ns3:fulfillmentOption>S2H</ns3:fulfillmentOption>\n" +
                "                        <ns3:shipMethod>EXPEDITED</ns3:shipMethod>\n" +
                "                        <ns3:pickUpDateTime>2019-10-28T19:00:00.000Z</ns3:pickUpDateTime>\n" +
                "                    </ns3:fulfillment>\n" +
                "                </ns3:orderLine>\n" +
                "            </ns3:orderLines>\n" +
                "            <ns3:shipNode/>\n" +
                "        </ns3:order>\n" +
                "        <ns3:order>\n" +
                "            <ns3:purchaseOrderId>4792982839565</ns3:purchaseOrderId>\n" +
                "            <ns3:customerOrderId>5681963200599</ns3:customerOrderId>\n" +
                "            <ns3:customerEmailId>B442C0D25766479DA1D98D0BEE18AA4E@relay.walmart.com</ns3:customerEmailId>\n" +
                "            <ns3:orderType>REPLACEMENT</ns3:orderType>\n" +
                "            <ns3:originalCustomerOrderID>1234567891238</ns3:originalCustomerOrderID>\n" +
                "            <ns3:orderDate>2019-10-24T07:52:16.000Z</ns3:orderDate>\n" +
                "            <ns3:shippingInfo>\n" +
                "                <ns3:phone>7997678284</ns3:phone>\n" +
                "                <ns3:estimatedDeliveryDate>2019-10-29T19:00:00.000Z</ns3:estimatedDeliveryDate>\n" +
                "                <ns3:estimatedShipDate>2019-10-26T06:00:00.000Z</ns3:estimatedShipDate>\n" +
                "                <ns3:methodCode>Express</ns3:methodCode>\n" +
                "                <ns3:postalAddress>\n" +
                "                    <ns3:name>SFirst1340778269137n SLast1340778269137nt</ns3:name>\n" +
                "                    <ns3:address1>925 Keyser Ave</ns3:address1>\n" +
                "                    <ns3:city>Natchitoches</ns3:city>\n" +
                "                    <ns3:state>CA</ns3:state>\n" +
                "                    <ns3:postalCode>43311</ns3:postalCode>\n" +
                "                    <ns3:country>USA</ns3:country>\n" +
                "                    <ns3:addressType>RESIDENTIAL</ns3:addressType>\n" +
                "                </ns3:postalAddress>\n" +
                "            </ns3:shippingInfo>\n" +
                "            <ns3:orderLines>\n" +
                "                <ns3:orderLine>\n" +
                "                    <ns3:lineNumber>3</ns3:lineNumber>\n" +
                "                    <ns3:item>\n" +
                "                        <ns3:productName>Dummystresstest_MP_Home_55</ns3:productName>\n" +
                "                        <ns3:sku>StressTestHome_55</ns3:sku>\n" +
                "                    </ns3:item>\n" +
                "                    <ns3:charges>\n" +
                "                        <ns3:charge>\n" +
                "                            <ns3:chargeType>PRODUCT</ns3:chargeType>\n" +
                "                            <ns3:chargeName>ItemPrice</ns3:chargeName>\n" +
                "                            <ns3:chargeAmount>\n" +
                "                                <ns3:currency>USD</ns3:currency>\n" +
                "                                <ns3:amount>99.00</ns3:amount>\n" +
                "                            </ns3:chargeAmount>\n" +
                "                            <ns3:tax>\n" +
                "                                <ns3:taxName>Tax1</ns3:taxName>\n" +
                "                                <ns3:taxAmount>\n" +
                "                                    <ns3:currency>USD</ns3:currency>\n" +
                "                                    <ns3:amount>7.18</ns3:amount>\n" +
                "                                </ns3:taxAmount>\n" +
                "                            </ns3:tax>\n" +
                "                        </ns3:charge>\n" +
                "                        <ns3:charge>\n" +
                "                            <ns3:chargeType>SHIPPING</ns3:chargeType>\n" +
                "                            <ns3:chargeName>Shipping</ns3:chargeName>\n" +
                "                            <ns3:chargeAmount>\n" +
                "                                <ns3:currency>USD</ns3:currency>\n" +
                "                                <ns3:amount>60.00</ns3:amount>\n" +
                "                            </ns3:chargeAmount>\n" +
                "                        </ns3:charge>\n" +
                "                    </ns3:charges>\n" +
                "                    <ns3:orderLineQuantity>\n" +
                "                        <ns3:unitOfMeasurement>EACH</ns3:unitOfMeasurement>\n" +
                "                        <ns3:amount>1</ns3:amount>\n" +
                "                    </ns3:orderLineQuantity>\n" +
                "                    <ns3:statusDate>2019-10-24T07:56:05.000Z</ns3:statusDate>\n" +
                "                    <ns3:orderLineStatuses>\n" +
                "                        <ns3:orderLineStatus>\n" +
                "                            <ns3:status>Created</ns3:status>\n" +
                "                            <ns3:statusQuantity>\n" +
                "                                <ns3:unitOfMeasurement>EACH</ns3:unitOfMeasurement>\n" +
                "                                <ns3:amount>1</ns3:amount>\n" +
                "                            </ns3:statusQuantity>\n" +
                "                        </ns3:orderLineStatus>\n" +
                "                    </ns3:orderLineStatuses>\n" +
                "                    <ns3:fulfillment>\n" +
                "                        <ns3:fulfillmentOption>S2H</ns3:fulfillmentOption>\n" +
                "                        <ns3:shipMethod>EXPEDITED</ns3:shipMethod>\n" +
                "                        <ns3:pickUpDateTime>2019-10-28T19:00:00.000Z</ns3:pickUpDateTime>\n" +
                "                    </ns3:fulfillment>\n" +
                "                </ns3:orderLine>\n" +
                "            </ns3:orderLines>\n" +
                "            <ns3:shipNode/>\n" +
                "        </ns3:order>\n" +
                "        <ns3:order>\n" +
                "            <ns3:purchaseOrderId>1796673089007</ns3:purchaseOrderId>\n" +
                "            <ns3:customerOrderId>5681962798220</ns3:customerOrderId>\n" +
                "            <ns3:customerEmailId>7DF73CDD9E134A8C9E5096111698FE5B@relay.walmart.com</ns3:customerEmailId>\n" +
                "            <ns3:orderType>REPLACEMENT</ns3:orderType>\n" +
                "            <ns3:originalCustomerOrderID>1234567891239</ns3:originalCustomerOrderID>\n" +
                "            <ns3:orderDate>2019-10-24T07:52:15.000Z</ns3:orderDate>\n" +
                "            <ns3:shippingInfo>\n" +
                "                <ns3:phone>7993811707</ns3:phone>\n" +
                "                <ns3:estimatedDeliveryDate>2019-10-29T19:00:00.000Z</ns3:estimatedDeliveryDate>\n" +
                "                <ns3:estimatedShipDate>2019-10-26T06:00:00.000Z</ns3:estimatedShipDate>\n" +
                "                <ns3:methodCode>Express</ns3:methodCode>\n" +
                "                <ns3:postalAddress>\n" +
                "                    <ns3:name>SFirst1340778269137n SLast1340778269137n</ns3:name>\n" +
                "                    <ns3:address1>2765 10Th Ave N</ns3:address1>\n" +
                "                    <ns3:city>Palm Springs</ns3:city>\n" +
                "                    <ns3:state>CA</ns3:state>\n" +
                "                    <ns3:postalCode>27612</ns3:postalCode>\n" +
                "                    <ns3:country>USA</ns3:country>\n" +
                "                    <ns3:addressType>RESIDENTIAL</ns3:addressType>\n" +
                "                </ns3:postalAddress>\n" +
                "            </ns3:shippingInfo>\n" +
                "            <ns3:orderLines>\n" +
                "                <ns3:orderLine>\n" +
                "                    <ns3:lineNumber>2</ns3:lineNumber>\n" +
                "                    <ns3:item>\n" +
                "                        <ns3:productName>Dummystresstest_MP_Home_29</ns3:productName>\n" +
                "                        <ns3:sku>StressTestHome_29</ns3:sku>\n" +
                "                    </ns3:item>\n" +
                "                    <ns3:charges>\n" +
                "                        <ns3:charge>\n" +
                "                            <ns3:chargeType>PRODUCT</ns3:chargeType>\n" +
                "                            <ns3:chargeName>ItemPrice</ns3:chargeName>\n" +
                "                            <ns3:chargeAmount>\n" +
                "                                <ns3:currency>USD</ns3:currency>\n" +
                "                                <ns3:amount>99.00</ns3:amount>\n" +
                "                            </ns3:chargeAmount>\n" +
                "                        </ns3:charge>\n" +
                "                        <ns3:charge>\n" +
                "                            <ns3:chargeType>SHIPPING</ns3:chargeType>\n" +
                "                            <ns3:chargeName>Shipping</ns3:chargeName>\n" +
                "                            <ns3:chargeAmount>\n" +
                "                                <ns3:currency>USD</ns3:currency>\n" +
                "                                <ns3:amount>55.00</ns3:amount>\n" +
                "                            </ns3:chargeAmount>\n" +
                "                        </ns3:charge>\n" +
                "                    </ns3:charges>\n" +
                "                    <ns3:orderLineQuantity>\n" +
                "                        <ns3:unitOfMeasurement>EACH</ns3:unitOfMeasurement>\n" +
                "                        <ns3:amount>1</ns3:amount>\n" +
                "                    </ns3:orderLineQuantity>\n" +
                "                    <ns3:statusDate>2019-10-24T07:56:20.000Z</ns3:statusDate>\n" +
                "                    <ns3:orderLineStatuses>\n" +
                "                        <ns3:orderLineStatus>\n" +
                "                            <ns3:status>Created</ns3:status>\n" +
                "                            <ns3:statusQuantity>\n" +
                "                                <ns3:unitOfMeasurement>EACH</ns3:unitOfMeasurement>\n" +
                "                                <ns3:amount>1</ns3:amount>\n" +
                "                            </ns3:statusQuantity>\n" +
                "                        </ns3:orderLineStatus>\n" +
                "                    </ns3:orderLineStatuses>\n" +
                "                    <ns3:fulfillment>\n" +
                "                        <ns3:fulfillmentOption>S2H</ns3:fulfillmentOption>\n" +
                "                        <ns3:shipMethod>EXPEDITED</ns3:shipMethod>\n" +
                "                        <ns3:pickUpDateTime>2019-10-28T19:00:00.000Z</ns3:pickUpDateTime>\n" +
                "                    </ns3:fulfillment>\n" +
                "                </ns3:orderLine>\n" +
                "                <ns3:orderLine>\n" +
                "                    <ns3:lineNumber>13</ns3:lineNumber>\n" +
                "                    <ns3:item>\n" +
                "                        <ns3:productName>Dummystresstest_MP_Home_29</ns3:productName>\n" +
                "                        <ns3:sku>StressTestHome_29</ns3:sku>\n" +
                "                    </ns3:item>\n" +
                "                    <ns3:charges>\n" +
                "                        <ns3:charge>\n" +
                "                            <ns3:chargeType>PRODUCT</ns3:chargeType>\n" +
                "                            <ns3:chargeName>ItemPrice</ns3:chargeName>\n" +
                "                            <ns3:chargeAmount>\n" +
                "                                <ns3:currency>USD</ns3:currency>\n" +
                "                                <ns3:amount>99.00</ns3:amount>\n" +
                "                            </ns3:chargeAmount>\n" +
                "                        </ns3:charge>\n" +
                "                        <ns3:charge>\n" +
                "                            <ns3:chargeType>SHIPPING</ns3:chargeType>\n" +
                "                            <ns3:chargeName>Shipping</ns3:chargeName>\n" +
                "                            <ns3:chargeAmount>\n" +
                "                                <ns3:currency>USD</ns3:currency>\n" +
                "                                <ns3:amount>55.00</ns3:amount>\n" +
                "                            </ns3:chargeAmount>\n" +
                "                        </ns3:charge>\n" +
                "                    </ns3:charges>\n" +
                "                    <ns3:orderLineQuantity>\n" +
                "                        <ns3:unitOfMeasurement>EACH</ns3:unitOfMeasurement>\n" +
                "                        <ns3:amount>1</ns3:amount>\n" +
                "                    </ns3:orderLineQuantity>\n" +
                "                    <ns3:statusDate>2019-10-24T07:56:20.000Z</ns3:statusDate>\n" +
                "                    <ns3:orderLineStatuses>\n" +
                "                        <ns3:orderLineStatus>\n" +
                "                            <ns3:status>Created</ns3:status>\n" +
                "                            <ns3:statusQuantity>\n" +
                "                                <ns3:unitOfMeasurement>EACH</ns3:unitOfMeasurement>\n" +
                "                                <ns3:amount>1</ns3:amount>\n" +
                "                            </ns3:statusQuantity>\n" +
                "                        </ns3:orderLineStatus>\n" +
                "                    </ns3:orderLineStatuses>\n" +
                "                    <ns3:fulfillment>\n" +
                "                        <ns3:fulfillmentOption>S2H</ns3:fulfillmentOption>\n" +
                "                        <ns3:shipMethod>EXPEDITED</ns3:shipMethod>\n" +
                "                        <ns3:pickUpDateTime>2019-10-28T19:00:00.000Z</ns3:pickUpDateTime>\n" +
                "                    </ns3:fulfillment>\n" +
                "                </ns3:orderLine>\n" +
                "            </ns3:orderLines>\n" +
                "            <ns3:shipNode/>\n" +
                "        </ns3:order>\n" +
                "        <ns3:order>\n" +
                "            <ns3:purchaseOrderId>3796673088300</ns3:purchaseOrderId>\n" +
                "            <ns3:customerOrderId>5681962299170</ns3:customerOrderId>\n" +
                "            <ns3:customerEmailId>A78E13850B234D4599FD6B42DB0EFB19@relay.walmart.com</ns3:customerEmailId>\n" +
                "            <ns3:orderType>REGULAR</ns3:orderType>\n" +
                "            <ns3:orderDate>2019-10-24T07:52:15.000Z</ns3:orderDate>\n" +
                "            <ns3:shippingInfo>\n" +
                "                <ns3:phone>7999539847</ns3:phone>\n" +
                "                <ns3:estimatedDeliveryDate>2019-10-29T19:00:00.000Z</ns3:estimatedDeliveryDate>\n" +
                "                <ns3:estimatedShipDate>2019-10-26T06:00:00.000Z</ns3:estimatedShipDate>\n" +
                "                <ns3:methodCode>Express</ns3:methodCode>\n" +
                "                <ns3:postalAddress>\n" +
                "                    <ns3:name>SFirst1340778269137n SLast1340778269137nt</ns3:name>\n" +
                "                    <ns3:address1>4542 Kenowa Ave Sw</ns3:address1>\n" +
                "                    <ns3:city>Grandville</ns3:city>\n" +
                "                    <ns3:state>CA</ns3:state>\n" +
                "                    <ns3:postalCode>33155</ns3:postalCode>\n" +
                "                    <ns3:country>USA</ns3:country>\n" +
                "                    <ns3:addressType>RESIDENTIAL</ns3:addressType>\n" +
                "                </ns3:postalAddress>\n" +
                "            </ns3:shippingInfo>\n" +
                "            <ns3:orderLines>\n" +
                "                <ns3:orderLine>\n" +
                "                    <ns3:lineNumber>3</ns3:lineNumber>\n" +
                "                    <ns3:item>\n" +
                "                        <ns3:productName>Dummystresstest_MP_Home_55</ns3:productName>\n" +
                "                        <ns3:sku>StressTestHome_55</ns3:sku>\n" +
                "                    </ns3:item>\n" +
                "                    <ns3:charges>\n" +
                "                        <ns3:charge>\n" +
                "                            <ns3:chargeType>PRODUCT</ns3:chargeType>\n" +
                "                            <ns3:chargeName>ItemPrice</ns3:chargeName>\n" +
                "                            <ns3:chargeAmount>\n" +
                "                                <ns3:currency>USD</ns3:currency>\n" +
                "                                <ns3:amount>99.00</ns3:amount>\n" +
                "                            </ns3:chargeAmount>\n" +
                "                        </ns3:charge>\n" +
                "                        <ns3:charge>\n" +
                "                            <ns3:chargeType>SHIPPING</ns3:chargeType>\n" +
                "                            <ns3:chargeName>Shipping</ns3:chargeName>\n" +
                "                            <ns3:chargeAmount>\n" +
                "                                <ns3:currency>USD</ns3:currency>\n" +
                "                                <ns3:amount>60.00</ns3:amount>\n" +
                "                            </ns3:chargeAmount>\n" +
                "                        </ns3:charge>\n" +
                "                    </ns3:charges>\n" +
                "                    <ns3:orderLineQuantity>\n" +
                "                        <ns3:unitOfMeasurement>EACH</ns3:unitOfMeasurement>\n" +
                "                        <ns3:amount>1</ns3:amount>\n" +
                "                    </ns3:orderLineQuantity>\n" +
                "                    <ns3:statusDate>2019-10-24T07:55:16.000Z</ns3:statusDate>\n" +
                "                    <ns3:orderLineStatuses>\n" +
                "                        <ns3:orderLineStatus>\n" +
                "                            <ns3:status>Created</ns3:status>\n" +
                "                            <ns3:statusQuantity>\n" +
                "                                <ns3:unitOfMeasurement>EACH</ns3:unitOfMeasurement>\n" +
                "                                <ns3:amount>1</ns3:amount>\n" +
                "                            </ns3:statusQuantity>\n" +
                "                        </ns3:orderLineStatus>\n" +
                "                    </ns3:orderLineStatuses>\n" +
                "                    <ns3:fulfillment>\n" +
                "                        <ns3:fulfillmentOption>S2H</ns3:fulfillmentOption>\n" +
                "                        <ns3:shipMethod>EXPEDITED</ns3:shipMethod>\n" +
                "                        <ns3:pickUpDateTime>2019-10-28T19:00:00.000Z</ns3:pickUpDateTime>\n" +
                "                    </ns3:fulfillment>\n" +
                "                </ns3:orderLine>\n" +
                "            </ns3:orderLines>\n" +
                "            <ns3:shipNode/>\n" +
                "        </ns3:order>\n" +
                "        <ns3:order>\n" +
                "            <ns3:purchaseOrderId>1796673088779</ns3:purchaseOrderId>\n" +
                "            <ns3:customerOrderId>5681963402652</ns3:customerOrderId>\n" +
                "            <ns3:customerEmailId>B7F3DF65F7DB47CD9F4108B5C2BA89BF@relay.walmart.com</ns3:customerEmailId>\n" +
                "            <ns3:orderType>REGULAR</ns3:orderType>\n" +
                "            <ns3:orderDate>2019-10-24T07:52:15.000Z</ns3:orderDate>\n" +
                "            <ns3:shippingInfo>\n" +
                "                <ns3:phone>7995572470</ns3:phone>\n" +
                "                <ns3:estimatedDeliveryDate>2019-10-29T19:00:00.000Z</ns3:estimatedDeliveryDate>\n" +
                "                <ns3:estimatedShipDate>2019-10-26T06:00:00.000Z</ns3:estimatedShipDate>\n" +
                "                <ns3:methodCode>Express</ns3:methodCode>\n" +
                "                <ns3:postalAddress>\n" +
                "                    <ns3:name>SFirst1340778269137n SLast1340778269137n</ns3:name>\n" +
                "                    <ns3:address1>1450 Johns Lake Rd</ns3:address1>\n" +
                "                    <ns3:city>Clermont</ns3:city>\n" +
                "                    <ns3:state>CA</ns3:state>\n" +
                "                    <ns3:postalCode>30529</ns3:postalCode>\n" +
                "                    <ns3:country>USA</ns3:country>\n" +
                "                    <ns3:addressType>RESIDENTIAL</ns3:addressType>\n" +
                "                </ns3:postalAddress>\n" +
                "            </ns3:shippingInfo>\n" +
                "            <ns3:orderLines>\n" +
                "                <ns3:orderLine>\n" +
                "                    <ns3:lineNumber>3</ns3:lineNumber>\n" +
                "                    <ns3:item>\n" +
                "                        <ns3:productName>Dummystresstest_MP_Home_13</ns3:productName>\n" +
                "                        <ns3:sku>StressTestHome_13</ns3:sku>\n" +
                "                    </ns3:item>\n" +
                "                    <ns3:charges>\n" +
                "                        <ns3:charge>\n" +
                "                            <ns3:chargeType>PRODUCT</ns3:chargeType>\n" +
                "                            <ns3:chargeName>ItemPrice</ns3:chargeName>\n" +
                "                            <ns3:chargeAmount>\n" +
                "                                <ns3:currency>USD</ns3:currency>\n" +
                "                                <ns3:amount>99.00</ns3:amount>\n" +
                "                            </ns3:chargeAmount>\n" +
                "                        </ns3:charge>\n" +
                "                        <ns3:charge>\n" +
                "                            <ns3:chargeType>SHIPPING</ns3:chargeType>\n" +
                "                            <ns3:chargeName>Shipping</ns3:chargeName>\n" +
                "                            <ns3:chargeAmount>\n" +
                "                                <ns3:currency>USD</ns3:currency>\n" +
                "                                <ns3:amount>60.00</ns3:amount>\n" +
                "                            </ns3:chargeAmount>\n" +
                "                        </ns3:charge>\n" +
                "                    </ns3:charges>\n" +
                "                    <ns3:orderLineQuantity>\n" +
                "                        <ns3:unitOfMeasurement>EACH</ns3:unitOfMeasurement>\n" +
                "                        <ns3:amount>1</ns3:amount>\n" +
                "                    </ns3:orderLineQuantity>\n" +
                "                    <ns3:statusDate>2019-10-24T07:55:48.000Z</ns3:statusDate>\n" +
                "                    <ns3:orderLineStatuses>\n" +
                "                        <ns3:orderLineStatus>\n" +
                "                            <ns3:status>Created</ns3:status>\n" +
                "                            <ns3:statusQuantity>\n" +
                "                                <ns3:unitOfMeasurement>EACH</ns3:unitOfMeasurement>\n" +
                "                                <ns3:amount>1</ns3:amount>\n" +
                "                            </ns3:statusQuantity>\n" +
                "                        </ns3:orderLineStatus>\n" +
                "                    </ns3:orderLineStatuses>\n" +
                "                    <ns3:fulfillment>\n" +
                "                        <ns3:fulfillmentOption>S2H</ns3:fulfillmentOption>\n" +
                "                        <ns3:shipMethod>EXPEDITED</ns3:shipMethod>\n" +
                "                        <ns3:pickUpDateTime>2019-10-28T19:00:00.000Z</ns3:pickUpDateTime>\n" +
                "                    </ns3:fulfillment>\n" +
                "                </ns3:orderLine>\n" +
                "            </ns3:orderLines>\n" +
                "            <ns3:shipNode/>\n" +
                "        </ns3:order>\n" +
                "        <ns3:order>\n" +
                "            <ns3:purchaseOrderId>4792982839536</ns3:purchaseOrderId>\n" +
                "            <ns3:customerOrderId>5681963403079</ns3:customerOrderId>\n" +
                "            <ns3:customerEmailId>C087D231D7F846C3BBE04B1AC869F3FB@relay.walmart.com</ns3:customerEmailId>\n" +
                "            <ns3:orderType>REGULAR</ns3:orderType>\n" +
                "            <ns3:orderDate>2019-10-24T07:52:15.000Z</ns3:orderDate>\n" +
                "            <ns3:shippingInfo>\n" +
                "                <ns3:phone>7998487320</ns3:phone>\n" +
                "                <ns3:estimatedDeliveryDate>2019-10-29T19:00:00.000Z</ns3:estimatedDeliveryDate>\n" +
                "                <ns3:estimatedShipDate>2019-10-26T06:00:00.000Z</ns3:estimatedShipDate>\n" +
                "                <ns3:methodCode>Express</ns3:methodCode>\n" +
                "                <ns3:postalAddress>\n" +
                "                    <ns3:name>SFirst1340778269137n SLast1340778269137n</ns3:name>\n" +
                "                    <ns3:address1>100 Mcginnis Dr</ns3:address1>\n" +
                "                    <ns3:city>Wayne</ns3:city>\n" +
                "                    <ns3:state>CA</ns3:state>\n" +
                "                    <ns3:postalCode>33323</ns3:postalCode>\n" +
                "                    <ns3:country>USA</ns3:country>\n" +
                "                    <ns3:addressType>RESIDENTIAL</ns3:addressType>\n" +
                "                </ns3:postalAddress>\n" +
                "            </ns3:shippingInfo>\n" +
                "            <ns3:orderLines>\n" +
                "                <ns3:orderLine>\n" +
                "                    <ns3:lineNumber>4</ns3:lineNumber>\n" +
                "                    <ns3:item>\n" +
                "                        <ns3:productName>Dummystresstest_MP_Home_32</ns3:productName>\n" +
                "                        <ns3:sku>StressTestHome_32</ns3:sku>\n" +
                "                    </ns3:item>\n" +
                "                    <ns3:charges>\n" +
                "                        <ns3:charge>\n" +
                "                            <ns3:chargeType>PRODUCT</ns3:chargeType>\n" +
                "                            <ns3:chargeName>ItemPrice</ns3:chargeName>\n" +
                "                            <ns3:chargeAmount>\n" +
                "                                <ns3:currency>USD</ns3:currency>\n" +
                "                                <ns3:amount>99.00</ns3:amount>\n" +
                "                            </ns3:chargeAmount>\n" +
                "                        </ns3:charge>\n" +
                "                        <ns3:charge>\n" +
                "                            <ns3:chargeType>SHIPPING</ns3:chargeType>\n" +
                "                            <ns3:chargeName>Shipping</ns3:chargeName>\n" +
                "                            <ns3:chargeAmount>\n" +
                "                                <ns3:currency>USD</ns3:currency>\n" +
                "                                <ns3:amount>60.00</ns3:amount>\n" +
                "                            </ns3:chargeAmount>\n" +
                "                        </ns3:charge>\n" +
                "                    </ns3:charges>\n" +
                "                    <ns3:orderLineQuantity>\n" +
                "                        <ns3:unitOfMeasurement>EACH</ns3:unitOfMeasurement>\n" +
                "                        <ns3:amount>1</ns3:amount>\n" +
                "                    </ns3:orderLineQuantity>\n" +
                "                    <ns3:statusDate>2019-10-24T07:56:02.000Z</ns3:statusDate>\n" +
                "                    <ns3:orderLineStatuses>\n" +
                "                        <ns3:orderLineStatus>\n" +
                "                            <ns3:status>Created</ns3:status>\n" +
                "                            <ns3:statusQuantity>\n" +
                "                                <ns3:unitOfMeasurement>EACH</ns3:unitOfMeasurement>\n" +
                "                                <ns3:amount>1</ns3:amount>\n" +
                "                            </ns3:statusQuantity>\n" +
                "                        </ns3:orderLineStatus>\n" +
                "                    </ns3:orderLineStatuses>\n" +
                "                    <ns3:fulfillment>\n" +
                "                        <ns3:fulfillmentOption>S2H</ns3:fulfillmentOption>\n" +
                "                        <ns3:shipMethod>EXPEDITED</ns3:shipMethod>\n" +
                "                        <ns3:pickUpDateTime>2019-10-28T19:00:00.000Z</ns3:pickUpDateTime>\n" +
                "                    </ns3:fulfillment>\n" +
                "                </ns3:orderLine>\n" +
                "            </ns3:orderLines>\n" +
                "            <ns3:shipNode/>\n" +
                "        </ns3:order>\n" +
                "    </ns3:elements>\n" +
                "</ns3:list>";

        JSONObject jsonObject = XML.toJSONObject(xml);
        JSONObject jsonObject1 = transToLowerObject(jsonObject);
        System.out.println(jsonObject1);
    }

    /**
     * json大写转小写
     * @param jSONArray1 jSONArray1
     * @return JSONObject
     */

    public static JSONObject transToLowerObject(JSONObject jSONArray1) {

        JSONObject jSONArray2 = new JSONObject();

        Iterator it = jSONArray1.keys();

        while (it.hasNext()) {

            String key = (String) it.next();

            Object object = jSONArray1.get(key);

            if (object.getClass().toString().endsWith("String")) {

                jSONArray2.accumulate(key.substring(key.indexOf(":")+1), object);

            } else if (object.getClass().toString().endsWith("JSONObject")) {

                jSONArray2.accumulate(key.substring(key.indexOf(":")+1), transToLowerObject((JSONObject) object));

            } else if (object.getClass().toString().endsWith("JSONArray")) {

                jSONArray2.accumulate(key.substring(key.indexOf(":")+1), transToArray(jSONArray1.getJSONArray(key)));
            }
        }

        return jSONArray2;

    }


    //jsonArray转jsonArray
    public static JSONArray transToArray(JSONArray jSONArray1) {

        JSONArray jSONArray2 = new JSONArray();

        for (int i = 0; i < jSONArray1.length(); i++) {

            Object jArray = jSONArray1.getJSONObject(i);

            if (jArray.getClass().toString().endsWith("JSONObject")) {

                jSONArray2.put(transToLowerObject((JSONObject) jArray));

            } else if (jArray.getClass().toString().endsWith("JSONArray")) {

                jSONArray2.put(transToArray((JSONArray) jArray));
            }
        }
        return jSONArray2;
    }
}


