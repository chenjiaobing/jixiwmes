package com.base.modules.wms.startexec;

import com.base.modules.wms.busi.service.IWmsPdaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class loadConfApplicationRunner implements CommandLineRunner {

    @Autowired
    private IWmsPdaService wmsPdaService;

    @Override
    public void run(String... args) throws Exception {
        // 启动加载任务配置
        wmsPdaService.loadTaskConf();
    }
}
