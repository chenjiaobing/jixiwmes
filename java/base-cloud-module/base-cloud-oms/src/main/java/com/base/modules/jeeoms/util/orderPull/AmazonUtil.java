package com.base.modules.jeeoms.util.orderPull;

import com.alibaba.fastjson.JSON;
import com.amazon.SellingPartnerAPIAA.AWSAuthenticationCredentials;
import com.amazon.SellingPartnerAPIAA.AWSAuthenticationCredentialsProvider;
import com.amazon.SellingPartnerAPIAA.LWAAuthorizationCredentials;
import com.base.modules.jeeoms.util.voutil.AmazonOrderVO;
import io.swagger.client.api.OrdersV0Api;
import io.swagger.client.api.ShipmentApi;
import io.swagger.client.api.ShippingApi;
import io.swagger.client.model.*;
import org.springframework.beans.BeanUtils;

import java.util.*;

/**
 * @Description: Amazon
 * @author: lee
 * @date: 2022年08月10日 14:00
 */
public class AmazonUtil {
    private static final String ROLE_ARN = "arn:aws:iam::830009216969:role/SellerPartnerApiRole";
    private static final String APP_CLIENT_ID = "amzn1.application-oa2-client.e6b11edd028c46acxxxxxxxxx";
    private static final String APP_CLIENT_SECRET = "1da61e15dff9a0775d903ec62ae58a360c1dbc7f1ca0xxxxxxx";
    private static final String REFRESH_TOKEN="Atzr|IwEBIBmcR1mFuQa1Wrsmwhwe420CQ-KCRuzMQnQHG0MDS1E-SpSwrYwKEWeneYPTRDpo-k6emzGRPxLtZeimyuQ6RnvGuQSyKsvzsZcTsDM-jZJPe9_3ihPWxON15oAoXzva-PYMbXN-CEd4YROn_dhP9u36y5jhzmpO2ovV5w0AYFU9A7-8IyOAh61cdNPX0ULLT8S9r8YD1LmZPATc-WwgkVkDiDnwjfAL_ldmOjvUfS8Y76E1vm0wmMFH9Au5rchcLDG0mhluJghmx6a4FIeNomiFf-fcLtxxxxx";
    private static final String USER_ACCESS_KEY_ID = "AKIAWNIMHQKxxxx";
    private static final String USER_SECRET_ACCESS_KEY = "TFvcpdabWcDELCvDHUWZuXFAVZfiFpp8nQfxxxx";

    public static HashMap<String, Object> getAuth(String ROLE_ARN,String APP_CLIENT_ID,
                                           String APP_CLIENT_SECRET,String REFRESH_TOKEN,
                                           String USER_ACCESS_KEY_ID,String USER_SECRET_ACCESS_KEY){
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

        HashMap<String, Object> map = new HashMap<>();
        map.put("awsAuthenticationCredentialsProvider",awsAuthenticationCredentialsProvider);
        map.put("awsAuthenticationCredentials",awsAuthenticationCredentials);
        map.put("lwaAuthorizationCredentials",lwaAuthorizationCredentials);
        return map;
    }

    public static List<AmazonOrderVO>  getOrders(HashMap<String, Object> auth) throws Exception {

        AWSAuthenticationCredentialsProvider awsAuthenticationCredentialsProvider = (AWSAuthenticationCredentialsProvider) auth.get("awsAuthenticationCredentialsProvider");
        LWAAuthorizationCredentials lwaAuthorizationCredentials = (LWAAuthorizationCredentials) auth.get("lwaAuthorizationCredentials");
        AWSAuthenticationCredentials awsAuthenticationCredentials = (AWSAuthenticationCredentials) auth.get("awsAuthenticationCredentials");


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
        System.out.println("开始请求接口");
//        try {
//            GetOrderResponse order = ordersV0Api.getOrder("111-5635427-13442xx");
//        } catch (io.swagger.client.ApiException e) {
//            e.printStackTrace();
//        }

        List<String> marketplaceIds = Arrays.asList("ATVPDKIKX0DER");
        GetOrdersResponse orders = null;

        //marketplaceIds 卖家注册销售的任何市场
        try {
            //这里需要写入时间段参数，才能下载对应的增量订单数据
            orders = ordersV0Api.getOrders(marketplaceIds, null, null, null,
                    null, null, null, null, null,
                    null, null, null, null, null,
                    null, null, null);
        } catch (io.swagger.client.ApiException e) {
            e.printStackTrace();
        }

        if(null == orders) {
            throw new RuntimeException();
        }
        System.out.println(orders.getPayload().getOrders());

        //ReportsApi来自swagger-java-client-1.0.0.jar  未给它重命名
//        ReportsApi reportsApi = new ReportsApi.Builder().awsAuthenticationCredentials(awsAuthenticationCredentials)
//                .awsAuthenticationCredentialsProvider(awsAuthenticationCredentialsProvider)
//                .lwaAuthorizationCredentials(lwaAuthorizationCredentials)
//                .endpoint("https://sellingpartnerapi-na.amazon.com")//请求地区
//                .build();
//        System.out.println("响应结束,响应数据为：" + reportsApi);
        OrderList orderlist = orders.getPayload().getOrders();
        List<AmazonOrderVO> retlist = new ArrayList<>();
        String nexttoken = orders.getPayload().getNextToken();
        //下载订单头之后，需要依次下载订单详细
        for (Order order : orderlist) {
            AmazonOrderVO ordervo = new AmazonOrderVO();
            BeanUtils.copyProperties(order, ordervo);
            GetOrderItemsResponse itemres = ordersV0Api.getOrderItems(order.getAmazonOrderId(), nexttoken);
            nexttoken = itemres.getPayload().getNextToken();
            List<OrderItem> items = itemres.getPayload().getOrderItems();
            ordervo.setOrderitems(items);
            retlist.add(ordervo);
        }
        return retlist;
    }

    public static void shipping(HashMap<String, Object> auth,String orderid,String shipfrom,String shipto,String marketid) throws Exception{
        AWSAuthenticationCredentialsProvider awsAuthenticationCredentialsProvider = (AWSAuthenticationCredentialsProvider) auth.get("awsAuthenticationCredentialsProvider");
        LWAAuthorizationCredentials lwaAuthorizationCredentials = (LWAAuthorizationCredentials) auth.get("lwaAuthorizationCredentials");
        AWSAuthenticationCredentials awsAuthenticationCredentials = (AWSAuthenticationCredentials) auth.get("awsAuthenticationCredentials");

        ShippingApi shippingApi = new ShippingApi.Builder()
                .awsAuthenticationCredentialsProvider(awsAuthenticationCredentialsProvider)
                .lwaAuthorizationCredentials(lwaAuthorizationCredentials)
                .awsAuthenticationCredentials(awsAuthenticationCredentials)
                //注意，这里的endpoint分北美，欧洲，远东三个地域，每个区域的链接是不一样的
                //北美，https://sellingpartnerapi-na.amazon.com
                //欧洲，https://sellingpartnerapi-eu.amazon.com
                //远东，https://sellingpartnerapi-fe.amazon.com
                .endpoint("https://sellingpartnerapi-na.amazon.com")
                .build();
        System.out.println("开始请求接口");
        CreateShipmentRequest body = new CreateShipmentRequest();
        body.setClientReferenceId(orderid);
        Address fromaddr = new Address();
        Address toaddr = new Address();
        //设置发货地址  name addressLine1 stateOrRegion-编码  city-编码 countryCode-编码  postalCode-编码  为必填

        //设置收货地址
        body.setShipFrom(fromaddr);
        body.setShipTo(toaddr);
        ContainerList conlist = new ContainerList();
        Container container = new Container();
        //设置包裹信息 containerReferenceId value  dimensions  items  weight为必填
        List<ContainerItem> conitem= new ArrayList<>();

        //设置包裹内物品详细信息   quantity unitPrice unitWeight title为必填

        //添加发货快递信息
        body.setContainers(conlist);
        CreateShipmentResponse shippingres = shippingApi.createShipment(body);

        if(shippingres!=null && shippingres.getErrors()!=null && shippingres.getErrors().size()>0){
            System.out.println("创建发货信息失败:"+ JSON.toJSONString(shippingres.getErrors()));
            throw new Exception("创建发货信息失败");
        }
        //修改订单发运状态
        ShipmentApi shipmentApi = new ShipmentApi.Builder()
                .awsAuthenticationCredentialsProvider(awsAuthenticationCredentialsProvider)
                .lwaAuthorizationCredentials(lwaAuthorizationCredentials)
                .awsAuthenticationCredentials(awsAuthenticationCredentials)
                //注意，这里的endpoint分北美，欧洲，远东三个地域，每个区域的链接是不一样的
                //北美，https://sellingpartnerapi-na.amazon.com
                //欧洲，https://sellingpartnerapi-eu.amazon.com
                //远东，https://sellingpartnerapi-fe.amazon.com
                .endpoint("https://sellingpartnerapi-na.amazon.com")
                .build();

        UpdateShipmentStatusRequest ureq = new UpdateShipmentStatusRequest();
        ureq.setMarketplaceId(marketid);
        ureq.setShipmentStatus(ShipmentStatus.READYFORPICKUP);
        OrderItems orderitems = new OrderItems();
        OrderItemsInner iteminner = new OrderItemsInner();

        orderitems.add(iteminner);
        ureq.setOrderItems(orderitems);
        shipmentApi.updateShipmentStatus(orderid,ureq);
    }

    /**
     * 获取随机字符串
     *
     * @return String
     */
    private static String getRandomNonce() {
        return UUID.randomUUID().toString().replace("-", "");
    }
}
