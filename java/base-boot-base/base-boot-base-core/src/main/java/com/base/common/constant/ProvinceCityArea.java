package com.base.common.constant;

import com.alibaba.fastjson.JSONObject;
import com.base.common.util.oConvertUtils;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * 省市区编码工具类
 * 用于省市区编码与文本互转
 */
@Component("pca")
public class ProvinceCityArea {

    private volatile List<Area> areaList;

    /**
     * 根据编码获取省市区文本（用 / 分隔）
     */
    public String getText(String code) {
        initAreaList();
        if (areaList == null || areaList.isEmpty()) {
            return "";
        }
        List<String> list = new ArrayList<>();
        getAreaByCode(code, list);
        return String.join("/", list);
    }

    /**
     * 根据文本获取编码
     */
    public String getCode(String text) {
        initAreaList();
        if (areaList == null || areaList.isEmpty()) {
            return null;
        }
        for (int i = areaList.size() - 1; i >= 0; i--) {
            Area area = areaList.get(i);
            if (text.contains(area.getText())) {
                return area.getId();
            }
        }
        return null;
    }

    /**
     * 递归获取上级区域
     */
    private void getAreaByCode(String code, List<String> list) {
        for (Area area : areaList) {
            if (area.getId().equals(code)) {
                list.add(0, area.getText());
                getAreaByCode(area.getPid(), list);
                break;
            }
        }
    }

    /**
     * 初始化省市区数据（双重校验锁，线程安全）
     */
    private void initAreaList() {
        if (areaList == null) {
            synchronized (this) {
                if (areaList == null) {
                    areaList = new ArrayList<>();
                    try {
                        String jsonData = oConvertUtils.readStatic("classpath:static/pca.json");
                        JSONObject baseJson = JSONObject.parseObject(jsonData);

                        // 省
                        JSONObject provinceJson = baseJson.getJSONObject("86");
                        for (String provinceKey : provinceJson.keySet()) {
                            Area province = new Area(provinceKey, provinceJson.getString(provinceKey), "86");
                            areaList.add(province);

                            // 市
                            JSONObject cityJson = baseJson.getJSONObject(provinceKey);
                            for (String cityKey : cityJson.keySet()) {
                                Area city = new Area(cityKey, cityJson.getString(cityKey), provinceKey);
                                areaList.add(city);

                                // 区
                                JSONObject areaJson = baseJson.getJSONObject(cityKey);
                                if (areaJson != null) {
                                    for (String areaKey : areaJson.keySet()) {
                                        Area area = new Area(areaKey, areaJson.getString(areaKey), cityKey);
                                        areaList.add(area);
                                    }
                                }
                            }
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            }
        }
    }

    /**
     * 区域内部类
     */
    static class Area {
        private final String id;
        private final String text;
        private final String pid;

        public Area(String id, String text, String pid) {
            this.id = id;
            this.text = text;
            this.pid = pid;
        }

        public String getId() {
            return id;
        }

        public String getText() {
            return text;
        }

        public String getPid() {
            return pid;
        }
    }
}