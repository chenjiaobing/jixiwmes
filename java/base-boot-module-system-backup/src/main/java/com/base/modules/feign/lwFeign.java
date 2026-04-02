package com.base.modules.feign;


import com.base.common.api.vo.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import javax.servlet.http.HttpServletRequest;

/**
 * @Description: TODO
 * @author: lee
 * @date: 2022年07月25日 10:46
 */
@FeignClient(value = "base-lw")
@Component
public interface lwFeign {

    @PostMapping("/wms/api/doucumentApilist")
    Result<?> doucumentApi(@RequestBody LwDocumentExtpage dou);

    @PostMapping("/wms/api/doucumentApi")
    Result<?> doucumentApi2(@RequestBody LwDocumentExt dou);


    @GetMapping("/base/lwpdaGapi/getList")
    Result<?> getlist(@RequestParam(name="listType", required = true) String listType,
//                             @RequestParam(name="username", required = false) String username,
                      @RequestParam(name="query02", required = false) String query02,
                      @RequestParam(name="query03", required = false) String query03,
                      @RequestParam(name="query04", required = false) String query04,
                      @RequestParam(name="query05", required = false) String query05,
                      @RequestParam(name="query06", required = false) String query06,
                      @RequestParam(name="query07", required = false) String query07,
                      @RequestParam(name="query08", required = false) String query08,
                      @RequestParam(name="query09", required = false) String query09,
                      @RequestParam(name="query10", required = false) String query10,
                      @RequestParam(name="pageNo", required = false, defaultValue="1") Integer pageNo,
                      @RequestParam(name="pageSize", required = false, defaultValue="15") Integer pageSize,
                      HttpServletRequest req);


}
