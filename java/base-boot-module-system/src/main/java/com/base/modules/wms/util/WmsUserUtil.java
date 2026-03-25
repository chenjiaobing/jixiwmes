package com.base.modules.wms.util;

import com.base.modules.wms.config.service.IConfCodeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

/**
 * @Package com.base.modules.basic.util
 * @date 2021/11/10 5:45 下午
 * @description
 */
@Component
public class WmsUserUtil {


    @Autowired
    private JdbcTemplate jdbcTemplate;
    @Autowired
    private IConfCodeService codeService;

    @Autowired
    private WmsRedisUtil wmsRedisUtil;



}
