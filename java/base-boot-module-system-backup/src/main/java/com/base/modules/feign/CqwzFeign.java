package com.base.modules.feign;


import com.alibaba.fastjson.JSONObject;
import com.base.common.api.vo.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(value = "base-cqwz")
@Component
public interface CqwzFeign {

    @PostMapping(value = "/cqwz/receive/pushStoreIn")
    Result<?> pushStoreIn(@RequestBody JSONObject jsonObject);

    @PostMapping(value = "/cqwz/receive/pushStoreIn2")
    Result<?> pushStoreIn2(@RequestBody JSONObject jsonObject);

}
