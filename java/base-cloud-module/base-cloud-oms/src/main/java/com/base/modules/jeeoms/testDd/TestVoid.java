package com.base.modules.jeeoms.testDd;

import com.base.modules.jeeoms.upsEntity.vo.OmsOrderDealPage;
import com.base.modules.jeeoms.upsEntity.vo.OmsOrderDealPage2;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * @Description: TODO
 * @author: scott
 * @date: 2022年04月16日 15:37
 */

public class TestVoid {

    //1.获取社和地址
    @Test
    public void test1()  {
       String str ="! 0 250 530 505 1\\r\\n\n" +
               "BARCODE QR 10 90 M 2 U 9\\r\\n\n" +
               "MA,[goodsId]\\r\\n\n" +
               "ENDQR\\r\\n\n" +
               "SETMAG 1 2\\r\\n\n" +
               "TEXT 8 0 260 55 品名:[oodsIdname]\\r\\n\n" +
               "TEXT 8 0 260 105 颜色: [color]\\r\\n\n" +
               "TEXT 8 0 260 155 批号: [batch]\\r\\n\n" +
               "TEXT 8 0 260 205 备注: [Remark]\\r\\n\n" +
               "TEXT 8 0 260 305 数量:[qry]\\r\\n\n" +
               "SETMAG 1 1\\r\\n\n" +
               "TEXT 8 0 65 320 [goodsId]\\r\\n\n" +
               "PRINT\\r\\n";


       List<Map<String, String>> list = new ArrayList<>();
        HashMap<String, String> map = new HashMap<>();
        map.put("goodsId","sadf");
        list.add(map);

    }


    @Test
    public void test2()  {
        OmsOrderDealPage2 omsOrderDealPages = new OmsOrderDealPage2();
        OmsOrderDealPage omsOrderDealPage = new OmsOrderDealPage();
        omsOrderDealPage.setId("1asdfwef");

        OmsOrderDealPage omsOrderDealPage1 = new OmsOrderDealPage();
        omsOrderDealPage.setId("2zxcv");

        OmsOrderDealPage omsOrderDealPag2e = new OmsOrderDealPage();
        omsOrderDealPage.setId("3dsf");
        omsOrderDealPages.setQuery0(omsOrderDealPage);
        omsOrderDealPages.setQuery1(omsOrderDealPage1);
        omsOrderDealPages.setQuery20(omsOrderDealPag2e);

        readAttributeValue(omsOrderDealPages);

//        System.out.println(s);

    }
    //根据反射获取有值的key
    public static void readAttributeValue(Object obj){
        String nameVlues="";
        //得到class
        Class cls = obj.getClass();
        //得到所有属性
        Field[] fields = cls.getDeclaredFields();
        for (int i=0;i<fields.length;i++){//遍历
            try {
                //得到属性
                Field field = fields[i];
                //打开私有访问
                field.setAccessible(true);
                //获取属性
                String name = field.getName();
                //获取属性值
                Object value = field.get(obj);
                if (value != null) {
                    nameVlues += field.getName()+":"+value+",";
                }
                //一个个赋值
            } catch (IllegalAccessException e) {
                e.printStackTrace();
            }
        }
        System.out.println(nameVlues);
    }


    /**
     * 使用正则表达式提取中括号中的内容
     * @param msg
     * @return
     */
    public static List<String> extractMessageByRegular(String msg){

        List<String> list=new ArrayList<String>();
        Pattern p = Pattern.compile("(\\[[^\\]]*\\])");
        Matcher m = p.matcher(msg);
        while(m.find()){
            list.add(m.group().substring(1, m.group().length()-1));
        }
        return list;
    }
}
