/*
 **
 ** Filename: JAXWSPickupClient.java 
 ** Authors: United Parcel Service of America
 ** 
 ** The use, disclosure, reproduction, modification, transfer, or transmittal 
 ** of this work for any purpose in any form or by any means without the 
 ** written permission of United Parcel Service is strictly prohibited. 
 ** 
 ** Confidential, Unpublished Property of United Parcel Service. 
 ** Use and Distribution Limited Solely to Authorized Personnel. 
 ** 
 ** Copyright 2009 United Parcel Service of America, Inc.  All Rights Reserved. 
 ** 
 */
package com.base.modules.jeeoms.testDd;

import cn.hutool.core.bean.BeanUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.base.modules.jeeoms.upsEntity.AddrAuthParams;
import com.base.modules.jeeoms.upsEntity.PickupCreationRequest;
import com.base.modules.jeeoms.upsEntity.pickupCreation.*;
import org.apache.commons.codec.binary.Base64;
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

public class TestUps {


	/**
	 * Address_Validation   地址验证
	 * Address_Validation_Street_Level  地址验证街道级别
	 * Dangerous_Goods  危险物品
	 * Landed_Cost  到岸成本
	 * Locator  定位器
	 * Paperless_Document  无纸化文件
	 * Pickup_Pkg_Gnd  取件 Pkg Gnd
	 *
	 *
	 * PickupCreationRequest   创建请求
	 * Testing:  https://onlinetools.ups.com/ship/v1607/pickups
	 * Production: https://onlinetools.ups.com/ship/{version}/pickups
	 *PickupCreationREST Elements and Details
	 *  {
	 * 	"PickupCreationRequest": {
	 * 		"速率拾取指示器RatePickupIndicator": "N",
	 * 		（
	 * 	String 是否对随叫随到代答进行评分。有效值:Y =加速N =不评级这个皮卡(默认)
	 * 	）
	 * 		"托运人Shipper": {
	 * 			"帐户Account": {
	 * 				"帐号AccountNumber": "1009YY",
	 * 				"帐户国家代码AccountCountryCode": "US"
	 *                        }
	 *                        （
	 *                        随叫随到的提货托运人或请求者信息。当选择支付提货时必须提供托运人账号。
	 *                        如果发货人选择其他付款方式，这是可选的。但是，如果有的话，强烈建议提供。
	 *                        ）
	 *       },
	 * 		"取件日期信息PickupDateInfo": {
	 * 			"CloseTime": "1400",
	 * 			"ReadyTime": "0500",
	 * 			"PickupDate": "20190131"
	 * 		（CloseTime取件地点的当地关门时间。
	 * 		用户提供的关门时间必须晚于客户允许的最早关门时间。
	 * 		最早允许客户关闭时间由UPS取件操作系统定义。
	 * 		CloseTime减去ReadyTime必须大于前置时间。
	 * 		交货时间由UPS取货操作系统决定。
	 * 		提前时间是指从客户要求取件到司机到达取件地点之间UPS所要求的最短时间）
	 * 	（ReadyTime取件地点的当地准备时间。
	 * 	ReadyTime是指您的货物可以准备好让UPS来取货的时间。
	 * 	—用户提供的Ready Time必须早于CallByTime。
	 * 	呼出时间由UPS取件操作系统确定。“CallByTime”是指用户在UPS.com上呼叫UPS或自助服务，并完成“代答请求”，
	 * 	且UPS仍可提出“代答请求”的最近时间。
	 * 	—如果“ReadyTime”时间早于当前本地时间，
	 * 	则UPS以当前本地时间作为“ReadyTime”）
	 *        },
	 * 		"取货地址PickupAddress": {
	 * 			"公司名称CompanyName": "Pickup Proxy",
	 * 			"联系人姓名ContactName": "Pickup Manager",
	 * 			"地址栏AddressLine": "315 Saddle Bridge Drive",
	 * 			"Room": "R01",
	 * 			"Floor": "2",
	 * 			"City": "Allendale",
	 * 			"州省StateProvince": "NJ",
	 * 			"城市化Urbanization": "",
	 * 			"邮政编码PostalCode": "07401",
	 * 			"国家代码CountryCode": "US",
	 * 			"住宅指标ResidentialIndicator": "Y",
	 * 			"接送的地点PickupPoint": "Lobby",
	 * 			"Phone": {
	 * 				"Number": "6785851399",
	 * 				"Extension": "911"
	 *            }
	 *        },
	 * 		"备用地址指示器AlternateAddressIndicator": "Y",
	 * 		"收货器PickupPiece": [{
	 * 				"服务代码ServiceCode": "001",
	 * 				"数量Quantity": "27",
	 * 				"目的地国家代码DestinationCountryCode": "US",
	 * 				"容器代码ContainerCode": "01"
	 *            },
	 *            {
	 * 				"ServiceCode": "012",
	 * 				"Quantity": "4",
	 * 				"DestinationCountryCode": "US",
	 * 				"ContainerCode": "01"
	 *            }
	 *            (容器提供了关于多少物品应该被捡起的信息。返回和转发的包裹总数不能超过9.999个。)
	 *            (ContainerCode容器类型。有效值:01 =包02 = ups信03 =托盘注:03仅用于世界经济论坛服务)
	 * 		],
	 * 		"总重量TotalWeight": {
	 * 			"Weight": "5.5",
	 * 			"测量单位UnitOfMeasurement": "LBS"
	 *        },
	 * 		"超重指标OverweightIndicator": "N",
	 * 	(表示是否有超过70磅或32公斤的包。有效值:Y = /重量N =不超过权重(默认))
	 * 		"付款方式PaymentMethod": "01",
	 * 	(支付方式是随叫随到。
	 * 	00 =无需付款
	 * 	01 =由托运人账户支付
	 * 	03 =用赊账卡支付
	 * 	04 =按1Z跟踪号支付用支票或汇票付款现金(仅适用于这些国家或地区
	 * 	BE,FR,DE,IT,MX,NL,PL,ES,GB,CZ,HU,FI,NO)07年=
	 * 	用贝宝付款对于免费领取邮编的国家或地区，
	 * 	请提交00，即不需要付款。如果01是支付方式，
	 * 	则必须提供ShipperAccountNumber和ShipperAccount CountryCode。
	 * 	如选择03，则应提供CreditCard资料。
	 * 	—如果选择04，则托运人需要支付提货费用。
	 * 	如果选择05，那么托运人将用支票或汇票支付提货包裹。)
	 * 		"特别说明SpecialInstruction": "Jias Test ",
	 * 		"参考编号ReferenceNumber": "CreatePickupRefJia",
	 * 		"通知Notification": {
	 * 			"确认电子邮件地址ConfirmationEmailAddress": "vholloway@ups.com",
	 * 			"无法送达的电子邮件地址UndeliverableEmailAddress": "vholloway@ups.com"
	 *        },
	 * 		"CSR": {
	 * 			"个人资料 ProfileId": "1 Q83 122",
	 * 			"个人资料国家代码ProfileCountryCode": "US"
	 *        }
	 *    }
	 * }
	 *
	 * {
	 *  "PickupCreationResponse": {
	 *  "Response": {
	 *  "ResponseStatus": {
	 *  "Code": "1",
	 *  "Description": "Success"
	 *  }
	 *  },
	 *  "PRN": "2930O2BER9R",
	 *  "RateStatus": {
	 *  "Code": "04",
	 *  "Description": "Rate not requested"
	 *  }
	 *  } }
	 *
	 *Pickup Ground Freight
	 */
	//获取token
	@Test
	public void test1()  {
		String granttype = "client_credentials";
		String clientid = "YkdG2aDmUCbRb3HM9AXLa54wAsQHCvMYH44U2mSASETn4GTS";
		String clientsecret = "pCHPgQ4oXLJhuYODTAB7GAN7iKwmn4fAdGXRQp3f04rqxVoKMZPRFjMbSM3qTp4q";
		String tokenUrl= "https://wwwcie.ups.com/security/v1/oauth/token";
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
	public void test2() throws IOException {
		String granttype = "client_credentials";
		String clientid = "YkdG2aDmUCbRb3HM9AXLa54wAsQHCvMYH44U2mSASETn4GTS";
		String clientsecret = "pCHPgQ4oXLJhuYODTAB7GAN7iKwmn4fAdGXRQp3f04rqxVoKMZPRFjMbSM3qTp4q";
		String tokenUrl= "https://wwwcie.ups.com/security/v1/oauth/token";

		String token = null;
		try {
			token = getToken(tokenUrl,granttype,clientid,clientsecret);
		} catch (IOException e) {
			e.printStackTrace();
		}
		System.out.println(token);

		String addrUrl= "https://wwwcie.ups.com/api/addressvalidation/v1/3";

		RequestConfig clientConfig = RequestConfig.custom().setConnectionRequestTimeout(30000).setSocketTimeout(30000).setConnectTimeout(30000).build();
		CloseableHttpClient client = HttpClients.custom().setDefaultRequestConfig(clientConfig).build();

		HttpPost httpPost = new HttpPost(addrUrl);
		httpPost.addHeader("Authorization", "Bearer " + token);

		List<String> list = new ArrayList<>();
		list.add("26601 ALISO CREEK ROAD");
		list.add("STE D");
		list.add("ALISO VIEJO TOWN CENTER");

		AddrAuthParams authParams = new AddrAuthParams();
		authParams.setAddressLine(list);
		authParams.setBuildingName("Innoplex");
		authParams.setConsigneeName("RITZ CAMERA CENTERS-1749");
		authParams.setCountryCode("US");
		authParams.setPoliticalDivision1("CA");
		authParams.setPoliticalDivision2("ALISO VIEJO");
		authParams.setPostcodeExtendedLow("1521");
		authParams.setPostcodePrimaryLow("92656");
		authParams.setRegion("ROSWELL,GA,30076-1521");
		authParams.setUrbanization("porto arundal");

		Map<String, Object> map1 = BeanUtil.beanToMap(authParams);
		Map<String, Object> map2 = new HashMap<>();
		map2.put( "AddressKeyFormat",map1);

		Map<String, Object> map3 = new HashMap<>();
		map3.put("XAVRequest",map2);

		String body = JSONObject.toJSONString(map3);
		StringEntity stringEntity = new StringEntity(body);
		httpPost.setEntity(stringEntity);
		CloseableHttpResponse execute = client.execute(httpPost);

		int statusCode = execute.getStatusLine().getStatusCode();
		if (statusCode == 200){
			HttpEntity entity = execute.getEntity();
			Map<String, Object> map = JSON.parseObject(EntityUtils.toString(entity));
			Map<String, Object> xavResponse = (Map<String, Object>) map.get("XAVResponse");
			System.out.println("-----12---"+xavResponse);
		}
	}


	//创建运单
	@Test
	public void test3()  throws IOException {
		String granttype = "client_credentials";
		String clientid = "YkdG2aDmUCbRb3HM9AXLa54wAsQHCvMYH44U2mSASETn4GTS";
		String clientsecret = "pCHPgQ4oXLJhuYODTAB7GAN7iKwmn4fAdGXRQp3f04rqxVoKMZPRFjMbSM3qTp4q";
		String tokenUrl= "https://wwwcie.ups.com/security/v1/oauth/token";

		String token = null;
		try {
			token = getToken(tokenUrl,granttype,clientid,clientsecret);
		} catch (IOException e) {
			e.printStackTrace();
		}
		System.out.println(token);

		String pickupUrl= "https://wwwcie.ups.com/api/pickupcreation/v1/pickup";


		PickupCreationRequest creationRequest = new PickupCreationRequest();
		creationRequest.setRatePickupIndicator("N");

		Account account = new Account();
		account.setAccountCountryCode("US");
		account.setAccountNumber("ShipperNumber");
		Map<String, Object> accountmap1 = new HashMap<>();
		accountmap1.put("Shipper",BeanUtil.beanToMap(account));
		creationRequest.setShipper(accountmap1);

		PickupDateInfo dateInfo = new PickupDateInfo();
		dateInfo.setCloseTime("1400");
		dateInfo.setReadyTime("0500");
		dateInfo.setPickupDate("20221214");
		creationRequest.setPickupDateInfo(BeanUtil.beanToMap(dateInfo));


		PickupAddress pickupAddress = new PickupAddress();
		pickupAddress.setCompanyName("Pickup Proxy");
		pickupAddress.setContactName("Pickup Manager");
		pickupAddress.setAddressLine("123 Main Street");
		pickupAddress.setRoom("R01");
		pickupAddress.setFloor("2");
		pickupAddress.setCity("Allendale");
		pickupAddress.setStateProvince("NJ");
		pickupAddress.setUrbanization("");
		pickupAddress.setPostalCode("07401");
		pickupAddress.setResidentialIndicator("Y");
		pickupAddress.setCountryCode("US");
		pickupAddress.setPickupPoint("Lobby");
		Phone phone = new Phone();
		phone.setNumber("5555555555");
		phone.setExtension("911");
		pickupAddress.setPhone(BeanUtil.beanToMap(phone));
		creationRequest.setPickupAddress(BeanUtil.beanToMap(pickupAddress));

		creationRequest.setAlternateAddressIndicator("Y");

		List<PickupPiece> pickupPieces = new ArrayList<>();
		PickupPiece pickupPiece = new PickupPiece();
		pickupPiece.setServiceCode("001");
		pickupPiece.setQuantity("27");
		pickupPiece.setDestinationCountryCode("US");
		pickupPiece.setContainerCode("01");
		pickupPieces.add(pickupPiece);
		creationRequest.setPickupPiece(pickupPieces);

		TotalWeight totalWeight = new TotalWeight();
		totalWeight.setUnitOfMeasurement("LBS");
		totalWeight.setWeight("5.5");
		creationRequest.setTotalWeight(BeanUtil.beanToMap(totalWeight));
		creationRequest.setOverweightIndicator("N");
		creationRequest.setPaymentMethod("01");
		creationRequest.setSpecialInstruction("Test");
		creationRequest.setReferenceNumber("CreatePickupRef");

		Notification notification = new Notification();
		notification.setConfirmationEmailAddress("test@ups.com");
		notification.setUndeliverableEmailAddress("test@ups.com");
		creationRequest.setNotification(BeanUtil.beanToMap(notification));

		Csr csr = new Csr();
		csr.setProfileId("1 Q83 122");
		csr.setProfileCountryCode("US");
		creationRequest.setCsr(BeanUtil.beanToMap(csr));

		Map<String, Object> map1 = new HashMap<>();
		map1.put("PickupCreationRequest",creationRequest);
		String bodys = JSONObject.toJSONString(map1);
		Map<String, Object> pickup = createPickup(tokenUrl, pickupUrl, granttype, clientid, clientsecret, bodys);
		System.out.println(pickup);
	}


	@Test
	public void test4()  {
		PickupCreationRequest creationRequest = new PickupCreationRequest();
		TotalWeight totalWeight = new TotalWeight();
		totalWeight.setUnitOfMeasurement("LBS");
		totalWeight.setWeight("5.5");
		creationRequest.setTotalWeight(BeanUtil.beanToMap(totalWeight));
		String s = JSONObject.toJSONString(creationRequest);
		System.out.println(s);
	}
	//获取token
	public String getToken(String tokenUrl,String granttype,String clientId,String clientSecret) throws IOException {
		String body = "grant_type="+granttype;
		String str = clientId+ ":" + clientSecret;
		RequestConfig clientConfig = RequestConfig.custom().setConnectionRequestTimeout(30000).setSocketTimeout(30000).setConnectTimeout(30000).build();
		CloseableHttpClient client = HttpClients.custom().setDefaultRequestConfig(clientConfig).build();
		HttpPost httpPost = new HttpPost(tokenUrl);
		httpPost.addHeader("Authorization", "Basic " + Base64.encodeBase64String(str.getBytes()));
		httpPost.addHeader("Content-Type", "application/x-www-form-urlencoded");

		StringEntity stringEntity = new StringEntity(body);
		stringEntity.setContentType("application/x-www-form-urlencoded");
		httpPost.setEntity(stringEntity);

		CloseableHttpResponse execute = client.execute(httpPost);
		int statusCode = execute.getStatusLine().getStatusCode();
		System.out.println(statusCode+"-----------------");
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
	public Map<String, Object> addrAuth(String tokenUrl,String addrUrl,String granttype,String clientId,String clientSecret) throws IOException {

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

		List<String> list = new ArrayList<>();
		list.add("26601 ALISO CREEK ROAD");
		list.add("STE D");
		list.add("ALISO VIEJO TOWN CENTER");

		AddrAuthParams authParams = new AddrAuthParams();
		authParams.setAddressLine(list);
		authParams.setBuildingName("Innoplex");
		authParams.setConsigneeName("RITZ CAMERA CENTERS-1749");
		authParams.setCountryCode("US");
		authParams.setPoliticalDivision1("CA");
		authParams.setPoliticalDivision2("ALISO VIEJO");
		authParams.setPostcodeExtendedLow("1521");
		authParams.setPostcodePrimaryLow("92656");
		authParams.setRegion("ROSWELL,GA,30076-1521");
		authParams.setUrbanization("porto arundal");

		Map<String, Object> map1 = BeanUtil.beanToMap(authParams);
		Map<String, Object> map2 = new HashMap<>();
		map2.put( "AddressKeyFormat",map1);

		Map<String, Object> map3 = new HashMap<>();
		map3.put("XAVRequest",map2);

		String body = JSONObject.toJSONString(map3);
		StringEntity stringEntity = new StringEntity(body);
		httpPost.setEntity(stringEntity);
		CloseableHttpResponse execute = client.execute(httpPost);

		Map<String, Object> xavResponse = new HashMap<>();
		int statusCode = execute.getStatusLine().getStatusCode();
		if (statusCode == 200){
			HttpEntity entity = execute.getEntity();
			Map<String, Object> map = JSON.parseObject(EntityUtils.toString(entity));
			xavResponse = (Map<String, Object>) map.get("XAVResponse");
			System.out.println("-----12---"+xavResponse);
			return xavResponse;
		}
		return xavResponse;
	}
	//创建运单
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

		StringEntity stringEntity = new StringEntity(bodys);
		httpPost.setEntity(stringEntity);
		CloseableHttpResponse execute = client.execute(httpPost);
		HttpEntity entity = execute.getEntity();
		Map<String, Object> map = JSON.parseObject(EntityUtils.toString(entity));
		System.out.println("-----12---"+map);
		return map;
	}

}
