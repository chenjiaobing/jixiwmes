package com.base.modules.client;

import com.base.common.constant.ServiceNameConstants;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.stereotype.Component;

/**
 * @Package com.base.modules.client
 * @date 2021/11/23 11:12 上午
 * @description
 */
@Component
@FeignClient(contextId = "MomClient", value = ServiceNameConstants.MOM_SERVICE)
public interface MomClient {


}
