package com.base.modules.feign;

import com.alibaba.fastjson.JSONObject;
import com.base.common.api.vo.Result;
import com.base.modules.entity.BusiStockWv;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import javax.servlet.http.HttpServletRequest;
import java.util.Map;

@FeignClient(value = "base-system")
@Component
public interface CqwzFeign {
    /**
     * 数据转换
     *
     * @param
     * @return
     */
    @PostMapping(value = "/Hl/Hlcallinginterface/convertEntity")
    Result<?>  convertEntity(@RequestBody Map<String,Object> map);

    @PostMapping(value = "/Hl/Hlcallinginterface/getStorage")
    Result<?> getStorage(@RequestBody JSONObject jsonObject);

    @PostMapping(value = "/Hl/Hlcallinginterface/getImInfo")
    Result<?> getImInfo(@RequestBody String imNo);
}
