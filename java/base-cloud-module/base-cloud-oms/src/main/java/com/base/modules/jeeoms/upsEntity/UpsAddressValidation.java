package com.base.modules.jeeoms.upsEntity;

import cn.hutool.core.bean.BeanUtil;
import com.alibaba.fastjson.JSONObject;
import com.base.common.api.vo.Result;
import com.base.common.util.StringUtil;
import com.base.modules.jeeoms.entity.OmsExpressplatformAccount;
import com.base.modules.jeeoms.entity.OmsOrderDeal;
import com.base.modules.jeeoms.entity.OmsOrderDealDetail;
import com.base.modules.jeeoms.util.orderPull.UpsUtil;
import com.base.modules.jeeoms.upsEntity.vo.OmsOrderDealPage;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.*;

@Component
public class UpsAddressValidation {

    public Result<?> upsAddrAuth(String Addr1, String Addr2, String Addr3, String Addr4, String Addr5, OmsExpressplatformAccount one, OmsOrderDeal omsOrderDeals) {
        String token = null;
        try {
            token = UpsUtil.getToken(
                    one.getOmsTokenUrl(),
                    one.getOmsGrantType(),
                    one.getOmsAppkey(),
                    one.getOmsAppsecret()
            );
        } catch (IOException e) {
            e.printStackTrace();
        }
        if(token == null){
            return Result.error("token获取失败");
        }
        // 拼接地址验证参数
        AddrAuthParams addrauthparams = new AddrAuthParams();
        addrauthparams.setConsigneeName(omsOrderDeals.getOmsReceiverName()); // 收货人 企业、公司或个人的名称 "Alison"
//        addrauthparams.setBuildingName("Innoplex"); // 建筑物的名称 "Innoplex"
        List<String> list = new ArrayList<>();
        list.add(Addr1);
//        list.add("STE D");
//        list.add("ALISO VIEJO TOWN CENTER");
        addrauthparams.setAddressLine(list); // 详细地址 ["26601 ALISO CREEK ROAD","STE D","ALISO VIEJO TOWN CENTER"]
//        addrauthparams.setRegion("ROSWELL,GA,30076-1521"); // 地区 ROSWELL,GA,30076-1521
        addrauthparams.setPoliticalDivision2(Addr2); // 城市 ALISO VIEJO
        addrauthparams.setPoliticalDivision1(Addr3); // 州代码 CA
        addrauthparams.setPostcodePrimaryLow(Addr4); // 邮政编码 92656
        addrauthparams.setCountryCode(Addr5); // 国家代码 "US"

        Map<String, Object> map1 = BeanUtil.beanToMap(addrauthparams);
        Map<String, Object> map2 = new HashMap<>();
        map2.put( "AddressKeyFormat",map1);
        Map<String, Object> map3 = new HashMap<>();
        map3.put("XAVRequest",map2);
        String bodys = JSONObject.toJSONString(map3);
        // 调用地址验证接口
        Map<String, Object> maps = null;
        if (StringUtil.isNotEmpty(token)) {
            try {
                maps = UpsUtil.addrAuth(
                        token,
                        one.getOmsTokenUrl(),
                        one.getOmsAddrUrl(),
                        one.getOmsGrantType(),
                        one.getOmsAppkey(),
                        one.getOmsAppsecret(),
                        bodys);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        return Result.OK(maps);
    }

    /**
     * 获取UPS 预估价格
     * @param one 快递信息
     * @param omsOrderDealPage 订单信息
     * @return
     */
    public Result<?> upsLandedCost(OmsExpressplatformAccount one, OmsOrderDealPage omsOrderDealPage, String LandedCostUrl,String transactionSrc){
        Map<String, Object> maps = null;
        String token = null;
        try {
            token = UpsUtil.getToken(
                    one.getOmsTokenUrl(),
                    one.getOmsGrantType(),
                    one.getOmsAppkey(),
                    one.getOmsAppsecret()
            );
        } catch (IOException e) {
            e.printStackTrace();
        }
        if(token == null){
            return Result.error("token获取失败");
        }
        String transID = "325467165";
        Map<String,Object> map = new HashMap<>();
        map.put("currencyCode","USD"); // 指定交易或购买的货币。
        map.put("transID",transID); // 请求的唯一事务ID。
        map.put("allowPartialLandedCostResult",false); // true:返回部分着陆成本结果 false:全部或没有结果将返回-(默认)

        Map<String,Object> shipment = new HashMap<>();
        shipment.put("id",omsOrderDealPage.getOmsOrderCode()); // 任意字符串
        shipment.put("importCountryCode",omsOrderDealPage.getOmsReceiverCountry()); // 指定货物的进口/装运到/目的地/最终国家。检查附录中的国家列表
        shipment.put("importProvince",""); //
        shipment.put("shipDate","");
        shipment.put("exportCountryCode","CHN"); // 指定货物的出口/装运/原产国。检查附录部分的国家列表。注意:出口国家代码和进口国家代码不能相同
        shipment.put("transModes",""); // 交通方式
        shipment.put("shipmentType","Sale");  // 支持的发货类型:1。礼品2。商业3。出售4。示例5。修复6。返回7。

        List shipmentItems = new ArrayList();
        List<OmsOrderDealDetail> omsOrderDealDetailList = omsOrderDealPage.getOmsOrderDealDetailList();
        for (OmsOrderDealDetail item : omsOrderDealDetailList) {
            Map<String,Object> shipmentItem = new HashMap<>();
            shipmentItem.put("commodityId",item.getOmsGoodsCode());  // 物料ID
            shipmentItem.put("grossWeight","0.5"); // 物料毛重
            shipmentItem.put("grossWeightUnit","KG"); // 重量单位 LB、KG
            shipmentItem.put("priceEach","0.5"); // 单价
            shipmentItem.put("quantity",item.getOmsBuyorderNumber()); // 数量
            shipmentItem.put("UOM","Each"); // 指定度量单位
            shipmentItem.put("originCountryCode","GB"); // 价格单位
            shipmentItem.put("commodityCurrencyCode","CHN"); // 制造或原产国
            shipmentItem.put("hsCode","9615190090"); // 海关物料编码
            shipmentItems.add(shipmentItem);
        }

        shipment.put("shipmentItems",shipmentItems);
        map.put("shipment",shipment);
        String bodys = JSONObject.toJSONString(map);
        if (StringUtil.isNotEmpty(token)) {
            try {
                maps = UpsUtil.LandedCost(
                        token,
                        LandedCostUrl,
                        bodys,transID,transactionSrc);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        return Result.OK(maps);
    }
}
