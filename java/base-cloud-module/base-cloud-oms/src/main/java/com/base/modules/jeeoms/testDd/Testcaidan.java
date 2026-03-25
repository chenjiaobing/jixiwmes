package com.base.modules.jeeoms.testDd;

import com.base.modules.jeeoms.upsEntity.vo.OmsOrderDealPage;
import com.base.modules.jeeoms.upsEntity.vo.OmsOrderDealPage2;

import java.beans.PropertyDescriptor;
import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

/**
 * @Description: TODO
 * @author: lee
 * @date: 2022年07月22日 14:19
 */
public class Testcaidan {


    public Map<String, OmsOrderDealPage> ordernotnull(){
        OmsOrderDealPage2 yeChuanJiang = new OmsOrderDealPage2();
        OmsOrderDealPage omsOrderDealPage = new OmsOrderDealPage();
        omsOrderDealPage.setOmsCustomerCode("89777111");
        omsOrderDealPage.setOmsCommercePlatform("zxcvzscv");
        yeChuanJiang.setQuery0(omsOrderDealPage);
        yeChuanJiang.setQuery1(null);
        HashMap<String, OmsOrderDealPage> map = new HashMap<>();

        Class<? extends OmsOrderDealPage2> aClass = yeChuanJiang.getClass();
        Field[] fields = aClass.getDeclaredFields();
        for (Field field : fields) {
            String name = field.getName();
            PropertyDescriptor pd = null;
            OmsOrderDealPage invoke =null;
            try {
                pd = new PropertyDescriptor(field.getName(), aClass);
                invoke = (OmsOrderDealPage) pd.getReadMethod().invoke(yeChuanJiang);
            } catch (Exception e) {
                e.printStackTrace();
            }
            OmsOrderDealPage s = invoke;
            if (s!=null){
                map.put(name,s);
            }
        }
        return map;
    }

    public static void main(String[] args) {
        Testcaidan testcaidan = new Testcaidan();
        Map<String, OmsOrderDealPage> map = testcaidan.ordernotnull();
        if(map.isEmpty()){
            System.out.println("为空");
        }else {
            for (Map.Entry<String, OmsOrderDealPage> m : map.entrySet()) {
                System.out.println("key" + m.getKey() + " value:" + m.getValue());
            }
        }
    }
}
