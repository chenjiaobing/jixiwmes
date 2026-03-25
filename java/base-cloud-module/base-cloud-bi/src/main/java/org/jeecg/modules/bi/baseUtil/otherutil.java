package org.jeecg.modules.bi.baseUtil;

import org.apache.commons.collections.map.HashedMap;
import org.apache.commons.lang.StringUtils;
import org.jeecg.modules.online.cgreport.entity.OnlCgreportHead;
import org.jeecg.modules.online.cgreport.service.IOnlCgreportHeadService;
import org.jeecgframework.core.util.ApplicationContextUtil;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class otherutil {
    public  String  getBione(String configId)  {
        String  result = "0";
        try{
          result =   this.getdatars(configId,null,null,null,null,null).get(0).getQuery01();
        }catch (Exception e){

        }
        return  result;
    }
    public List<FxjoutputEntity>   getbilist(String configId,String page,String rows,String order,String query01,String query02) {

        return  this.getdatars(configId,page,rows,order,query01,query02);
    }

    public  List<FxjoutputEntity> getdatars(String configId,String page,String rows,String order,String query01,String query02) {
        IOnlCgreportHeadService cgReportService = ApplicationContextUtil.getContext().getBean(IOnlCgreportHeadService.class);
        OnlCgreportHead var3 = cgReportService.getById(configId);
        String var4 = var3.getCgrSql().trim();
        String var5 = var3.getDbSource();
        Map<String, Object> var7 = new HashedMap();
        try {
            Map<String, Object> var6 = new HashedMap();
            var6.put("getAll",null);
            var6.put("pageNo",page);
            var6.put("pageSize",rows);
            var6.put("_t","");
            var6.put("order",order);
            var6.put("query01",query01);
            var6.put("query02",query02);

            if (StringUtils.isNotBlank(var5)) {
                var7 = cgReportService.executeSelectSqlDynamic(var5, var4, var6, var3.getId());
            } else {


                var7 = cgReportService.executeSelectSql(var4, var3.getId(), var6);
            }
        }catch (Exception e){

        }

        List<Map<String,Object>> result = (List<Map<String,Object>>)var7.get("records");
        List<FxjoutputEntity>  reslist =  this.convertMapListToBeanList(result,FxjoutputEntity.class);
        return  reslist;
    }

    /**
     * 将一个map组成的list转成实体类bean组成的list
     * @param mapList 存了map对象的list
     * @param clazz 需要将这些map转成哪个实体类对象
     * @return
     */
    public <T> List<T> convertMapListToBeanList(List<Map<String,Object>> mapList,Class<T> clazz){
        List<T> list=new ArrayList<T>();
        try{
            for(Map map:mapList){
                try {
                    T obj=clazz.newInstance();//创建bean的实例对象
                    int i=0;
                    for(Object o:map.keySet()){//遍历map的key
                        for(Method m:clazz.getMethods()){//遍历bean的类中的方法，找到set方法进行赋值
                            if(m.getName().toLowerCase().equals("set"+o.toString().toLowerCase())){
                                try{
                                    m.invoke(obj, map.get(o).toString());

                                }catch (Exception e){

                                }

                            }
                        }
                    }
                    list.add(obj);
                }catch (Exception e1) {
                    e1.printStackTrace();
                }
            }
        }catch (Exception e){

        }

        return list;
    }


}


