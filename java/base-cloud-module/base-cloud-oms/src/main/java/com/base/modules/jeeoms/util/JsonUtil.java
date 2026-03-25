package com.base.modules.jeeoms.util;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * @Description: TODO
 * @author: lee
 * @date: 2022年07月19日 9:23
 */
public class JsonUtil {

    /**
     * 修改键名
     * @param jsonObject
     * @return
     */
    public static JSONObject transObject(JSONObject jsonObject) {

        JSONObject jSONArray2 = new JSONObject();

        Iterator it = jsonObject.keys();

        while (it.hasNext()) {

            String key = (String) it.next();

            Object object = jsonObject.get(key);

            if (object.getClass().toString().endsWith("String")) {

                jSONArray2.accumulate(key.substring(key.indexOf(":")+1), object);

            } else if (object.getClass().toString().endsWith("JSONObject")) {

                jSONArray2.accumulate(key.substring(key.indexOf(":")+1), transObject((JSONObject) object));

            } else if (object.getClass().toString().endsWith("JSONArray")) {

                jSONArray2.accumulate(key.substring(key.indexOf(":")+1), jsonToArray(jsonObject.getJSONArray(key)));
            }
        }
        return jSONArray2;

    }


    //jsonArray转jsonArray
    public static JSONArray jsonToArray(JSONArray jSONArray1) {

        JSONArray jSONArray2 = new JSONArray();

        for (int i = 0; i < jSONArray1.length(); i++) {

            Object jArray = jSONArray1.getJSONObject(i);

            if (jArray.getClass().toString().endsWith("JSONObject")) {

                jSONArray2.put(transObject((JSONObject) jArray));

            } else if (jArray.getClass().toString().endsWith("JSONArray")) {

                jSONArray2.put(jsonToArray((JSONArray) jArray));
            }
        }
        return jSONArray2;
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
