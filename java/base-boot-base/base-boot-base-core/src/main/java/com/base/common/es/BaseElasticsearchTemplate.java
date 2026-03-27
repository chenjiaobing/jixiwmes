package com.base.common.es;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import com.base.common.util.RestUtil;
import com.base.common.util.oConvertUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;

import java.util.*;

/**
 * ElasticSearch 通用工具类
 * 提供索引创建、数据增删改查、批量操作、查询构建
 */
@Slf4j
@Component
public class BaseElasticsearchTemplate {

    public static final int ES_MAX_SIZE = 10000;
    private static final String FORMAT_JSON = "format=json";
    private final String baseUrl;
    private String version;

    public BaseElasticsearchTemplate(
            @Value("${base.elasticsearch.cluster-nodes}") String baseUrl,
            @Value("${base.elasticsearch.check-enabled:false}") boolean checkEnabled) {
        log.debug("BaseElasticsearchTemplate BaseURL：{}", baseUrl);
        this.baseUrl = baseUrl;
        if (checkEnabled && StringUtils.isNotBlank(baseUrl)) {
            try {
                getElasticsearchVersion();
                log.info("ElasticSearch 服务连接成功，版本：{}", this.version);
            } catch (Exception e) {
                this.version = StringUtils.EMPTY;
                log.warn("ElasticSearch 服务连接失败，将拒绝执行任何方法！", e);
            }
        }
    }

    private void getElasticsearchVersion() {
        if (version == null) {
            JSONObject result = RestUtil.get(getBaseUrl().toString());
            if (result != null) {
                version = result.getJSONObject("version").getString("number");
            }
        }
    }

    public StringBuilder getBaseUrl(String indexName, String typeName) {
        return getBaseUrl(indexName).append('/').append(typeName.trim().toLowerCase());
    }

    public StringBuilder getBaseUrl(String indexName) {
        return getBaseUrl().append('/').append(indexName.trim().toLowerCase());
    }

    public StringBuilder getBaseUrl() {
        return new StringBuilder("http://").append(baseUrl);
    }

    public <T> ResponseEntity<T> _cat(String urlAfter, Class<T> responseType) {
        String url = getBaseUrl().append("/_cat").append(urlAfter).append('?').append(FORMAT_JSON).toString();
        return RestUtil.request(url, HttpMethod.GET, null, null, null, responseType);
    }

    public JSONArray getIndices() {
        return getIndices(null);
    }

    public JSONArray getIndices(String indexName) {
        StringBuilder urlAfter = new StringBuilder("/indices");
        if (StringUtils.isNotBlank(indexName)) {
            urlAfter.append('/').append(indexName.trim().toLowerCase());
        }
        return _cat(urlAfter.toString(), JSONArray.class).getBody();
    }

    public boolean indexExists(String indexName) {
        try {
            JSONArray array = getIndices(indexName);
            return array != null;
        } catch (org.springframework.web.client.HttpClientErrorException ex) {
            if (HttpStatus.NOT_FOUND == ex.getStatusCode()) {
                return false;
            }
            throw ex;
        }
    }

    public JSONObject getDataById(String indexName, String typeName, String dataId) {
        String url = getBaseUrl(indexName, typeName).append('/').append(dataId).toString();
        log.info("getDataById url:{}", url);
        JSONObject result = RestUtil.get(url);
        if (Boolean.TRUE.equals(result.getBoolean("found"))) {
            return result.getJSONObject("_source");
        }
        return null;
    }

    public boolean createIndex(String indexName) {
        String url = getBaseUrl(indexName).toString();
        try {
            return RestUtil.put(url).getBoolean("acknowledged");
        } catch (org.springframework.web.client.HttpClientErrorException ex) {
            if (HttpStatus.BAD_REQUEST == ex.getStatusCode()) {
                log.warn("索引已存在：{}", indexName);
            } else {
                log.error("创建索引失败", ex);
            }
        }
        return false;
    }

    public boolean removeIndex(String indexName) {
        String url = getBaseUrl(indexName).toString();
        try {
            return RestUtil.delete(url).getBoolean("acknowledged");
        } catch (org.springframework.web.client.HttpClientErrorException ex) {
            if (HttpStatus.NOT_FOUND == ex.getStatusCode()) {
                log.warn("索引不存在：{}", indexName);
            } else {
                log.error("删除索引失败", ex);
            }
        }
        return false;
    }

    public JSONObject getIndexMapping(String indexName, String typeName) {
        StringBuilder url = getBaseUrl(indexName, typeName).append("/_mapping?").append(FORMAT_JSON);
        getElasticsearchVersion();
        if (StringUtils.isNotBlank(version) && version.startsWith("7")) {
            url.append("&include_type_name=true");
        }
        log.info("getIndexMapping url:{}", url);
        try {
            return RestUtil.get(url.toString());
        } catch (org.springframework.web.client.HttpClientErrorException e) {
            if (e.getMessage() != null && e.getMessage().contains("404 Not Found")) {
                return null;
            }
            throw e;
        }
    }

    public <T> Map<String, T> getIndexMappingFormat(String indexName, String typeName, Class<T> clazz) {
        JSONObject mapping = getIndexMapping(indexName, typeName);
        Map<String, T> map = new HashMap<>();
        if (mapping == null) {
            return map;
        }
        JSONObject properties = mapping.getJSONObject(indexName)
                .getJSONObject("mappings")
                .getJSONObject(typeName)
                .getJSONObject("properties");
        for (String key : properties.keySet()) {
            T entity = properties.getJSONObject(key).toJavaObject(clazz);
            map.put(key, entity);
        }
        return map;
    }

    public boolean save(String indexName, String typeName, String dataId, JSONObject data) {
        return saveOrUpdate(indexName, typeName, dataId, data);
    }

    public boolean update(String indexName, String typeName, String dataId, JSONObject data) {
        return saveOrUpdate(indexName, typeName, dataId, data);
    }

    public boolean saveOrUpdate(String indexName, String typeName, String dataId, JSONObject data) {
        String url = getBaseUrl(indexName, typeName).append('/').append(dataId).append("?refresh=wait_for").toString();

        try {
            Set<String> keys = data.keySet();
            List<String> emptyKeys = new ArrayList<>(keys.size());
            for (String key : keys) {
                String value = data.getString(key);
                if (oConvertUtils.isEmpty(value) || "[]".equals(value)) {
                    emptyKeys.add(key);
                }
                if (oConvertUtils.isNotEmpty(value) && value.startsWith("[{") && value.endsWith("}]")) {
                    emptyKeys.add(key);
                    log.info("剔除上传控件字段：{}", key);
                }
            }
            emptyKeys.forEach(data::remove);
        } catch (Exception e) {
            log.error("清理数据失败", e);
        }

        try {
            String result = RestUtil.put(url, data).getString("result");
            return "created".equals(result) || "updated".equals(result);
        } catch (Exception e) {
            log.error("保存数据失败，url:{}, data:{}", url, data.toJSONString(), e);
            return false;
        }
    }

    public boolean saveBatch(String indexName, String typeName, JSONArray dataList) {
        String url = getBaseUrl().append("/_bulk?refresh=wait_for").toString();
        StringBuilder body = new StringBuilder();
        for (int i = 0; i < dataList.size(); i++) {
            JSONObject data = dataList.getJSONObject(i);
            String id = data.getString("id");

            JSONObject actionInfo = new JSONObject();
            actionInfo.put("_id", id);
            actionInfo.put("_index", indexName);
            actionInfo.put("_type", typeName);

            JSONObject action = new JSONObject();
            action.put("create", actionInfo);
            body.append(action.toJSONString()).append('\n');

            data.remove("id");
            body.append(data.toJSONString()).append('\n');
        }
        HttpHeaders headers = RestUtil.getHeaderApplicationJson();
        RestUtil.request(url, HttpMethod.PUT, headers, null, body, JSONObject.class);
        return true;
    }

    public boolean delete(String indexName, String typeName, String dataId) {
        String url = getBaseUrl(indexName, typeName).append('/').append(dataId).toString();
        try {
            return "deleted".equals(RestUtil.delete(url).getString("result"));
        } catch (org.springframework.web.client.HttpClientErrorException ex) {
            if (HttpStatus.NOT_FOUND == ex.getStatusCode()) {
                return false;
            }
            throw ex;
        }
    }

    public JSONObject search(String indexName, String typeName, JSONObject queryObject) {
        String url = getBaseUrl(indexName, typeName).append("/_search").toString();
        log.info("search url:{}, query:{}", url, queryObject.toJSONString());
        JSONObject res = RestUtil.post(url, queryObject);
        log.debug("search result:{}", res.toJSONString());
        return res;
    }

    public JSONObject buildQuery(List<String> source, JSONObject query, int from, int size) {
        JSONObject json = new JSONObject();
        if (source != null) {
            json.put("_source", source);
        }
        json.put("query", query);
        json.put("from", from);
        json.put("size", size);
        return json;
    }

    public JSONObject buildBoolQuery(JSONArray must, JSONArray mustNot, JSONArray should) {
        JSONObject bool = new JSONObject();
        if (must != null) {
            bool.put("must", must);
        }
        if (mustNot != null) {
            bool.put("must_not", mustNot);
        }
        if (should != null) {
            bool.put("should", should);
        }
        JSONObject json = new JSONObject();
        json.put("bool", bool);
        return json;
    }

    public JSONObject buildQueryString(String field, String... args) {
        if (field == null) {
            return null;
        }
        StringBuilder sb = new StringBuilder(field).append(":(");
        if (args != null) {
            for (String arg : args) {
                sb.append(arg).append(' ');
            }
        }
        sb.append(')');
        return buildQueryString(sb.toString());
    }

    public JSONObject buildQueryString(String query) {
        JSONObject queryString = new JSONObject();
        queryString.put("query", query);
        JSONObject json = new JSONObject();
        json.put("query_string", queryString);
        return json;
    }

    public JSONObject buildRangeQuery(String field, Object min, Object max, boolean containMin, boolean containMax) {
        JSONObject inner = new JSONObject();
        if (min != null) {
            inner.put(containMin ? "gte" : "gt", min);
        }
        if (max != null) {
            inner.put(containMax ? "lte" : "lt", max);
        }
        JSONObject range = new JSONObject();
        range.put(field, inner);
        JSONObject json = new JSONObject();
        json.put("range", range);
        return json;
    }
}