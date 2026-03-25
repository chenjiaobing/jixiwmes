package com.base.modules.jeeoms.testDd;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.base.modules.jeeoms.fedexEntity.Address;
import com.base.modules.jeeoms.fedexEntity.Pickups;
import org.apache.http.HttpEntity;
import org.apache.http.client.config.RequestConfig;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.util.EntityUtils;
import org.junit.Test;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @Description: fedex
 * @author: scott
 * @date: 2022年04月16日 15:37
 */

public class TestFedex {

    //获取token
    @Test
    public void test1()  {
        String granttype = "client_credentials";
        String clientid = "l7623c97abde0c42b6a938c98245fc0dc1";
        String clientsecret = "146852cd78cc40248c0d408de63cd594";
        String tokenUrl= "https://apis-sandbox.fedex.com/oauth/token";

        String token = null;
        try {
            token = getToken(tokenUrl,granttype,clientid,clientsecret);
        } catch (IOException e) {
            e.printStackTrace();
        }
        System.out.println(token);
    }


    //地址验证
    @Test
    public void test2()  {
        String granttype = "client_credentials";
        String clientid = "l7623c97abde0c42b6a938c98245fc0dc1";
        String clientsecret = "146852cd78cc40248c0d408de63cd594";
        String tokenUrl= "https://apis-sandbox.fedex.com/oauth/token";
        String AddrUrl= "https://apis-sandbox.fedex.com/address/v1/addresses/resolve";
        Map<String, Object> map = null;
        try {
            map = addrAuth(tokenUrl, AddrUrl, granttype, clientid, clientsecret,"");
        } catch (IOException e) {
            e.printStackTrace();
        }
        String s = JSONObject.toJSONString(map);
        System.out.println(s);
    }


    //取件请求
    @Test
    public void test3()  {
        String granttype = "client_credentials";
        String clientid = "l7623c97abde0c42b6a938c98245fc0dc1";
        String clientsecret = "146852cd78cc40248c0d408de63cd594";
        String tokenUrl= "https://apis-sandbox.fedex.com/oauth/token";
        String pickupUrl= "https://apis-sandbox.fedex.com/pickup/v1/pickups";
        Map<String, Object> pickup = null;
        try {
            pickup = createPickup(tokenUrl, pickupUrl, granttype, clientid, clientsecret,"");
        } catch (IOException e) {
            e.printStackTrace();
        }
        System.out.println(pickup);
    }


    //获取token
    public String getToken(String tokenUrl,String granttype,String clientid,String clientsecret) throws IOException {
        String body = "grant_type="+granttype+"&"+"client_id="+clientid+"&"+"client_secret="+clientsecret;
        RequestConfig clientConfig = RequestConfig.custom().setConnectionRequestTimeout(30000).setSocketTimeout(30000).setConnectTimeout(30000).build();
        CloseableHttpClient client = HttpClients.custom().setDefaultRequestConfig(clientConfig).build();

        HttpPost httpPost = new HttpPost(tokenUrl);
        StringEntity stringEntity = new StringEntity(body);
        stringEntity.setContentType("application/x-www-form-urlencoded");
        httpPost.setEntity(stringEntity);

        CloseableHttpResponse execute = client.execute(httpPost);
        int statusCode = execute.getStatusLine().getStatusCode();
        String token = "";
        if (statusCode == 200){
            HttpEntity entity = execute.getEntity();
            JSONObject jsonObject = JSON.parseObject(EntityUtils.toString(entity));
            System.out.println(jsonObject);
            token = jsonObject.getString("access_token");
        }
        if (execute != null) {
            execute.close();
        }
        if (client != null) {
            client.close();
        }
        return token;
    }

    //地址验证
    public Map<String, Object> addrAuth(String tokenUrl,String addrUrl,String granttype,String clientId,String clientSecret,String bodys) throws IOException {

        String token = null;
        try {
            token = getToken(tokenUrl,granttype,clientId,clientSecret);
        } catch (IOException e) {
            e.printStackTrace();
        }
        System.out.println(token);

        RequestConfig clientConfig = RequestConfig.custom().setConnectionRequestTimeout(30000).setSocketTimeout(30000).setConnectTimeout(30000).build();
        CloseableHttpClient client = HttpClients.custom().setDefaultRequestConfig(clientConfig).build();

        HttpPost httpPost = new HttpPost(addrUrl);
        httpPost.addHeader("Authorization", "Bearer " + token);
        httpPost.addHeader("Content-type", "application/json");

        //组装body体
        List<String> list = new ArrayList<>();
        list.add("7372 PARKRIDGE BLVDq");
        list.add("APT 286");
        Address address = new Address();
        address.setCity("IRVING");
        address.setStateOrProvinceCode("TX");
        address.setPostalCode("75063-8659");
        address.setCountryCode("US");
        address.setStreetLines(list);
        Map<String, Object> map = new HashMap<>();
        map.put("address",address);
        List<Map> list1 = new ArrayList<>();
        list1.add(map);
        Map<String, Object> map1 = new HashMap<>();
        map1.put("addressesToValidate",list1);
        String body = JSONObject.toJSONString(map1);

        StringEntity stringEntity = new StringEntity(body);
        httpPost.setEntity(stringEntity);
        CloseableHttpResponse execute = client.execute(httpPost);
        Map<String, Object> map2 = new HashMap<>();
        int statusCode = execute.getStatusLine().getStatusCode();
        HttpEntity entity = execute.getEntity();
        map2 = JSON.parseObject(EntityUtils.toString(entity));
        System.out.println("-----打印---"+map2);
        return map2;
    }

    //取件
    public Map<String, Object> createPickup(String tokenUrl,String pickupUrl,String granttype,String clientId,String clientSecret,String bodys) throws IOException {

        String token = null;
        try {
            token = getToken(tokenUrl,granttype,clientId,clientSecret);
        } catch (IOException e) {
            e.printStackTrace();
        }
        System.out.println(token);

        RequestConfig clientConfig = RequestConfig.custom().setConnectionRequestTimeout(30000).setSocketTimeout(30000).setConnectTimeout(30000).build();
        CloseableHttpClient client = HttpClients.custom().setDefaultRequestConfig(clientConfig).build();

        HttpPost httpPost = new HttpPost(pickupUrl);
        httpPost.addHeader("Authorization", "Bearer " + token);
        httpPost.addHeader("Content-type", "application/json");

        //组装body体
        Pickups pickups = new Pickups();
        //associatedAccountNumber
        pickups.setAssociatedAccountNumbervalue("Your account number");
        //originDetail
        pickups.setPickupAddressType("ACCOUNT");
        //pickupLocation
        //contact
        pickups.setCompanyName("Fedex");
        pickups.setPersonName("John Taylor");
        pickups.setPhoneNumber("7194446666");
        pickups.setPhoneExtension("phone extension");
        //address
        //streetLines
        pickups.setStreet("123 Ship Street");
        pickups.setSuite("Suite 302");
        pickups.setUrbanizationCode("URB FAIR OAKS");
        pickups.setCity("Memphis");
        pickups.setStateOrProvinceCode("TN");
        pickups.setPostalCode("38017");
        pickups.setCountryCode("US");
        pickups.setResidential("false");
        pickups.setAddressClassification("MIXED");
        //accountNumber
        pickups.setAccountNumbervalue("XXX289837");
        pickups.setDeliveryInstructions("deliveryInstructions");
        pickups.setReadyDateTimestamp("2020-04-21T11:00:00Z");
        pickups.setCustomerCloseTime("18:00:00");
        pickups.setPickupDateType("SAME_DAY");
        pickups.setPackageLocation("FRONT");
        pickups.setBuildingPart("APARTMENT");
        pickups.setBuildingPartDescription("111");
        pickups.setEarlyPickup("false");
        pickups.setSuppliesRequested("Supplies requested by customer");
        pickups.setGeographicalPostalCode("geographicalPostalCode");
        pickups.setAssociatedAccountNumberType("FEDEX_OFFICE");
        //totalWeight
        pickups.setTotalWeightunits("KG");
        pickups.setTotalWeightvalue("20");
        pickups.setPackageCount("5");
        pickups.setCarrierCode("FDXE");
        //accountAddressOfRecord
        //streetLines
        pickups.setStreetLines("123 Ship Street");
        pickups.setOfRecordcity("Memphis");
        pickups.setOfRecordstateOrProvinceCode("TN");
        pickups.setPostalCode("38017");
        pickups.setOfRecordstatecountryCode("US");
        pickups.setResidential("false");
        pickups.setAddressClassification("MIXED");
        pickups.setRemarks("Please ring bell at loading dock.");
        pickups.setCountryRelationships("DOMESTIC");
        pickups.setPickupType("ON_CALL, PACKAGE_RETURN_PROGRAM, REGULAR_STOP.");
        pickups.setTrackingNumber("795803657326");
        pickups.setCommodityDescription("This field contains CommodityDescription");
        //expressFreightDetail
        pickups.setTruckType("DROP_TRAILER_AGREEMENT");
        pickups.setService("FEDEX_1_DAY_FREIGHT");
        pickups.setTrailerLength("TRAILER_28_FT");
        pickups.setBookingNumber("1234AGTT");
        //dimensions
        pickups.setDimensionslength("20");
        pickups.setDimensionswidth("15");
        pickups.setDimensionsheight("12");
        pickups.setDimensionsunits("CM");
        pickups.setOversizePackageCount("2");
        //pickupNotificationDetail
        //emailDetails
        pickups.setAddress("sample@gmail.com");
        pickups.setLocale("en_US");
        pickups.setFormat("HTML");
        pickups.setUserMessage("This is the user message");


        Map<String, Object> mapz = new HashMap<>();

        Map<String, Object> map1 = new HashMap<>();
        map1.put("address",pickups.getAddress());
        map1.put("locale",pickups.getLocale());
        List<Map> list1 = new ArrayList<>();
        list1.add(map1);

        //pickupNotificationDetail -->  map2
        Map<String, Object> map2 = new HashMap<>();
        map2.put("emailDetails",list1);
        map2.put("format",pickups.getFormat());
        map2.put("userMessage",pickups.getUserMessage());

        mapz.put("pickupNotificationDetail",map2);
        mapz.put("oversizePackageCount",pickups.getOversizePackageCount());

        Map<String, Object> map3 = new HashMap<>();
        map3.put("length",pickups.getDimensionslength());
        map3.put("width",pickups.getDimensionswidth());
        map3.put("height",pickups.getDimensionsheight());
        map3.put("units",pickups.getDimensionsunits());

        Map<String, Object> map5 = new HashMap<>();
        map5.put("truckType",pickups.getTruckType());
        map5.put("service",pickups.getService());
        map5.put("trailerLength",pickups.getTrailerLength());
        map5.put("bookingNumber",pickups.getBookingNumber());
        map5.put("dimensions",map3);

        mapz.put("expressFreightDetail",map5);
        mapz.put("commodityDescription",pickups.getCommodityDescription());
        mapz.put("trackingNumber",pickups.getTrackingNumber());
        mapz.put("pickupType",pickups.getPickupType());
        mapz.put("countryRelationships",pickups.getCountryRelationships());
        mapz.put("remarks",pickups.getRemarks());

        Map<String, Object> map6 = new HashMap<>();
        List<String> list2 = new ArrayList<>();
        list2.add(pickups.getStreetLines());
        map6.put("streetLines",list2);
        map6.put("city",pickups.getCity());
        map6.put("stateOrProvinceCode",pickups.getStateOrProvinceCode());
        map6.put("postalCode",pickups.getPostalCode());
        map6.put("countryCode",pickups.getCountryCode());
        map6.put("residential",pickups.getResidential());
        map6.put("addressClassification",pickups.getAddressClassification());

        //accountAddressOfRecord
        mapz.put("accountAddressOfRecord",map6);
        mapz.put("carrierCode",pickups.getCarrierCode());
        mapz.put("packageCount",pickups.getPackageCount());

        Map<String, Object> map7 = new HashMap<>();
        map7.put("units",pickups.getTotalWeightunits());
        map7.put("value",pickups.getTotalWeightvalue());
        mapz.put("totalWeight",map7);
        mapz.put("associatedAccountNumberType",pickups.getAssociatedAccountNumberType());

        Map<String, Object> map8 = new HashMap<>();
        map8.put("deliveryInstructions",pickups.getDeliveryInstructions());

        Map<String, Object> map9 = new HashMap<>();
        map9.put("value",pickups.getAccountNumbervalue());
        map8.put("accountNumber",map9);

        Map<String, Object> map10 = new HashMap<>();
        map10.put("addressClassification",pickups.getAddressClassification());
        map10.put("residential",pickups.getResidential());
        map10.put("countryCode",pickups.getCountryCode());
        map10.put("postalCode",pickups.getPostalCode());
        map10.put("stateOrProvinceCode",pickups.getStateOrProvinceCode());
        map10.put("city",pickups.getCity());
        map10.put("urbanizationCode",pickups.getUrbanizationCode());
        List<String> list3 = new ArrayList<>();
        list3.add(pickups.getStreet());
        list3.add(pickups.getSuite());
        map10.put("streetLines",list3);
        map8.put("address",map10);

        Map<String, Object> map11 = new HashMap<>();
        map11.put("companyName",pickups.getCompanyName());
        map11.put("personName",pickups.getPersonName());
        map11.put("phoneNumber",pickups.getPhoneNumber());
        map11.put("phoneExtension",pickups.getPhoneExtension());
        map8.put("contact",map11);

        Map<String, Object> map12 = new HashMap<>();
        map12.put("pickupAddressType",pickups.getPickupAddressType());
        map12.put("pickupLocation",map8);
        map12.put("readyDateTimestamp",pickups.getReadyDateTimestamp());
        map12.put("customerCloseTime",pickups.getCustomerCloseTime());
        map12.put("pickupDateType",pickups.getPickupDateType());
        map12.put("packageLocation",pickups.getPackageLocation());
        map12.put("buildingPart",pickups.getBuildingPart());
        map12.put("buildingPartDescription",pickups.getBuildingPartDescription());
        map12.put("earlyPickup",pickups.getEarlyPickup());
        map12.put("suppliesRequested",pickups.getSuppliesRequested());
        map12.put("geographicalPostalCode",pickups.getGeographicalPostalCode());
        mapz.put("originDetail",map12);

        Map<String, Object> map13 = new HashMap<>();
        map13.put("value",pickups.getAssociatedAccountNumbervalue());
        mapz.put("associatedAccountNumber",map13);
        String body = JSONObject.toJSONString(mapz);

        StringEntity stringEntity = new StringEntity(body);
        httpPost.setEntity(stringEntity);
        CloseableHttpResponse execute = client.execute(httpPost);
        Map<String, Object> maps = new HashMap<>();
        int statusCode = execute.getStatusLine().getStatusCode();
        HttpEntity entity = execute.getEntity();
        maps = JSON.parseObject(EntityUtils.toString(entity));
        System.out.println("-----打印---"+maps);
        return maps;
    }


}
