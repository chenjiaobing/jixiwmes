package com.base.modules.wms.print.service.impl;

import com.base.modules.wms.print.entity.PrintServer;
import com.base.modules.wms.print.mapper.PrintServerMapper;
import com.base.modules.wms.print.service.IPrintServerService;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

/**
 * @Description: 打印服务配置
 * @Author: base-boot
 * @Date:   2022-04-05
 * @Version: V1.0
 */
@Service
public class PrintServerServiceImpl extends ServiceImpl<PrintServerMapper, PrintServer> implements IPrintServerService {

}
