package com.base.modules.ngalain.service;

import com.alibaba.fastjson.JSONArray;

import java.util.List;
import java.util.Map;

public interface NgAlainService {
    JSONArray getMenu(String id) throws Exception;
    JSONArray getBaseMenu(String id) throws Exception;
    List<Map<String, String>> getDictByTable(String table, String key, String value);
}
