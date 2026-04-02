package com.base.boot.basecloud.wms.basic.util;

// @Deprecated - 缺失的依赖，待修复
// import com.base.boot.basecloud.wms.basic.config.service.IConfCodeService;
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

}

